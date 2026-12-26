/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.raid;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

import java.util.ArrayList;

/** One of the buildings: what it offers, and what it takes to build or improve it. */
public class WndCampPlace extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 180;
	private static final int SLOT = 22;
	private static final int BTN_HEIGHT = 18;
	private static final int GAP = 4;
	//more than this wouldn't fit on a phone
	private static final int FORGE_ROWS = 3;

	private final CampScene scene;
	private final CampBuilding building;
	private float pos;

	public WndCampPlace( CampScene scene, CampBuilding building ){
		super();
		this.scene = scene;
		this.building = building;
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		String title = building.built() ?
				Messages.get(this, "title", building.title(), building.level(), building.maxLevel()) : building.title();
		text( title, 9, TITLE_COLOR );
		text( Messages.get(this, "gold", Camp.gold), 6, 0xCCBB66 );
		text( building.desc(), 6, 0xFFFFFF );

		if (building.built()){
			if (building == CampBuilding.BOARD)         tasks();
			else if (building == CampBuilding.FORGE)    forge();
			else                                        stock();
		}

		if (!building.maxed()){
			if (building.built()) text( Messages.get(this, "next", building.nextDesc()), 6, 0x99DD99 );
			RedButton btn = new RedButton( Messages.get(this, building.built() ? "improve" : "build", building.cost()), 7 ){
				@Override
				protected void onClick() {
					if (Camp.build( building )) refresh();
				}
			};
			btn.setRect( 0, pos, width, BTN_HEIGHT );
			btn.enable( Camp.gold >= building.cost() );
			add( btn );
			pos = btn.bottom() + GAP;
		}

		resize( width, (int)Math.ceil( pos - GAP ) );
	}

	private void text( String text, int size, int color ){
		RenderedTextBlock block = PixelScene.renderTextBlock( text, size );
		block.maxWidth( width );
		if (color != 0xFFFFFF) block.hardlight( color );
		block.setPos( 0, pos );
		add( block );
		pos = block.bottom() + GAP;
	}

	private void refresh(){
		hide();
		scene.changed();
		scene.addToFront( new WndCampPlace( scene, building ) );
	}

	private void tasks(){
		for (CampTask task : Camp.tasks){
			text( task.desc(), 6, TITLE_COLOR );
			pos -= GAP - 2;
			String reward = Messages.get(this, "progress", task.progress, task.target, task.xp, task.gold);
			if (task.prize != null) reward += Messages.get(this, "prize", task.prize.name());
			text( reward, 6, 0xFFFFFF );
		}
		text( Messages.get(this, "tasks_note"), 6, 0x999999 );
	}

	private void stock(){
		ArrayList<Item> stock = Camp.stock( building );
		text( Messages.get(this, stock.isEmpty() ? "empty" : "stock_note"), 6, 0x999999 );
		grid( stock, true );
	}

	private void forge(){
		text( Messages.get(this, Camp.forgeUsed ? "forge_used" : "forge_ready", Camp.forgeChance()), 6, Camp.forgeUsed ? 0x999999 : 0xFFFFFF );
		if (Camp.forgeLuck > 0) text( Messages.get(this, "forge_luck", Camp.forgeLuck), 6, 0x99DD99 );
		if (Camp.forgeUsed) return;

		ArrayList<Item> items = new ArrayList<>();
		for (Item item : Camp.worn) if (item != null && Camp.canForge( item )) items.add( item );
		for (Item item : Camp.pack) if (Camp.canForge( item )) items.add( item );
		for (Item item : Camp.stash) if (Camp.canForge( item )) items.add( item );
		while (items.size() > FORGE_ROWS * columns()) items.remove( items.size()-1 );
		if (items.isEmpty()) text( Messages.get(this, "forge_empty"), 6, 0x999999 );
		grid( items, false );
	}

	private int columns(){
		return width / 30;
	}

	//goods have prices below them, and gear costs what the smith takes for it
	private void grid( ArrayList<Item> items, boolean goods ){
		if (items.isEmpty()) return;
		int columns = columns();
		float colWidth = width / (float)columns;
		float top = pos;
		for (int i = 0; i < items.size(); i++){
			Item item = items.get( i );
			float x = (i % columns) * colWidth;
			float y = top + (i / columns) * (SLOT + 11);

			InventorySlot slot = new InventorySlot( item ){
				@Override
				protected void onClick() {
					scene.addToFront( goods ? new WndBuy( item ) : new WndForge( item ) );
				}
			};
			slot.setRect( x + (colWidth - SLOT)/2f, y, SLOT, SLOT );
			add( slot );

			int cost = goods ? Camp.price( item ) : Camp.forgeCost( item );
			RenderedTextBlock price = PixelScene.renderTextBlock( Messages.get(this, "price", cost), 6 );
			if (cost > Camp.gold) price.hardlight( 0xFF6644 );
			price.setPos( x + (colWidth - price.width())/2f, slot.bottom() + 1 );
			PixelScene.align( price );
			add( price );
			pos = y + SLOT + 11 + GAP;
		}
	}

	private class WndBuy extends WndInfoItem {

		WndBuy( Item item ){
			super( item );
			RedButton buy = new RedButton( Messages.get(WndCampPlace.class, "buy", Camp.price( item )) ){
				@Override
				protected void onClick() {
					hide();
					if (!Camp.buy( building, item )){
						scene.message( Messages.get(WndCampItem.class, "stash_full") );
						return;
					}
					WndCampPlace.this.refresh();
				}
			};
			buy.setRect( 0, height + 2, width, 16 );
			buy.enable( Camp.gold >= Camp.price( item ) );
			add( buy );
			resize( width, (int)buy.bottom() );
		}
	}

	private class WndForge extends WndInfoItem {

		WndForge( Item item ){
			super( item );
			RedButton btn = forgeButton( scene, item, () -> {
				hide();
				WndCampPlace.this.refresh();
			} );
			btn.setRect( 0, height + 2, width, 16 );
			add( btn );
			resize( width, (int)btn.bottom() );
		}
	}

	/** Also used by the window of each item. */
	static RedButton forgeButton( CampScene scene, Item item, Runnable after ){
		RedButton btn = new RedButton( Messages.get(WndCampPlace.class, "forge", Camp.forgeChance(), Camp.forgeCost( item )), 7 ){
			@Override
			protected void onClick() {
				if (Camp.gold < Camp.forgeCost( item )) return;
				boolean worked = Camp.forge( item );
				after.run();
				scene.message( worked ?
						Messages.get(WndCampPlace.class, "forge_worked", item.title()) :
						Messages.get(WndCampPlace.class, "forge_failed", item.title(), Camp.forgeChance()) );
			}
		};
		btn.enable( Camp.gold >= Camp.forgeCost( item ) );
		return btn;
	}
}
