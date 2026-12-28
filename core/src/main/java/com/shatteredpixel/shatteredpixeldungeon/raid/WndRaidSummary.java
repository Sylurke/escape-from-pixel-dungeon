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

import com.watabou.noosa.ui.Component;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

import java.util.ArrayList;

/** What came of the raid that just ended: how it went, the loot or the losses, gold, and everything new in the camp. */
public class WndRaidSummary extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 200;
	private static final int GAP = 4;
	private static final int SLOT = 19;
	private static final int BTN_HEIGHT = 16;

	private static final int GOOD  = 0x66CC66;
	private static final int BAD   = 0xFF6644;

	private final CampScene scene;
	private final Component content = new Component();
	private final ArrayList<InventorySlot> slots = new ArrayList<>();
	private float pos = 0;

	public WndRaidSummary( CampScene scene, Raid.Result result, String news ){
		super();
		this.scene = scene;
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		RaidRecord record = result.record;
		boolean home = record.outcome != RaidRecord.Outcome.DIED;

		IconTitle title = new IconTitle( Icons.get( home ? Icons.STAIRS : Icons.WARNING ), Messages.get(this, record.outcome.name()) );
		title.color( home ? TITLE_COLOR : BAD );
		title.setRect( 0, 0, width, 0 );
		add( title );

		text( record.title(), TITLE_COLOR );
		if (!home && !record.cause.isEmpty()) text( Messages.get(this, "cause", record.cause), BAD );
		text( Messages.get(this, "hero", record.level, record.kills, Math.max( 1, record.minutes )), 0xFFFFFF );
		if (!home){
			if (!result.unused.isEmpty()){
				String names = "";
				for (String name : result.unused) names += (names.isEmpty() ? "" : ", ") + name;
				text( Messages.get(this, "unused", names), TITLE_COLOR );
			}
			if (result.unknown > 0) text( Messages.get(this, "unknown", result.unknown), 0x999999 );
		}

		if (home){
			text( Messages.get(this, result.loot.isEmpty() ? "no_loot" : "loot"), GOOD );
			grid( result.loot, true );
			int reward = result.gold - result.goldFound - (result.contractDone ? result.contract.gold : 0);
			text( reward > 0 ? Messages.get(this, "gold_reward", result.goldFound + reward, result.goldFound, reward) :
					Messages.get(this, "gold", result.goldFound), 0xFFFFFF );
		} else {
			if (!result.lost.isEmpty()){
				text( Messages.get(this, "lost"), BAD );
				grid( result.lost, false );
			}
			if (record.gold > 0) text( Messages.get(this, "lost_gold", record.gold), 0xFFFFFF );
			if (!result.recovered.isEmpty()){
				text( Messages.get(this, "recovered"), GOOD );
				grid( result.recovered, true );
			}
			text( Messages.get(this, "stash_safe"), 0x999999 );
		}
		if (result.contract != null){
			if (result.contractDone)    text( Messages.get(this, "contract_done", result.contract.gold), GOOD );
			else                        text( Messages.get(this, "contract_failed"), 0x999999 );
		}
		text( Messages.get(this, "xp", result.xp), 0xFFFFFF );
		if (!news.isEmpty()) text( news, 0xFFFFFF );

		//letters reach a little below their line
		pos += 3;
		float top = title.bottom() + GAP;
		float room = PixelScene.uiCamera.height - 24 - top - GAP - BTN_HEIGHT;
		float height = Math.min( pos - GAP, room );
		content.setSize( width, pos - GAP );

		RedButton ok = new RedButton( Messages.get(CampScene.class, "ok") ){
			@Override
			protected void onClick() { hide(); }
		};
		ok.setRect( 0, top + height + GAP, width, BTN_HEIGHT );
		add( ok );
		resize( width, (int)Math.ceil( ok.bottom() ) );

		ScrollPane pane = new ScrollPane( content ){
			@Override
			public void onClick( float x, float y ) {
				for (InventorySlot slot : slots){
					if (slot.inside( x, y )) scene.addToFront( new WndInfoItem( slot.item() ) );
				}
			}
		};
		add( pane );
		pane.setRect( 0, top, width, height );
	}

	private void text( String text, int color ){
		RenderedTextBlock block = PixelScene.renderTextBlock( text, 6 );
		block.maxWidth( width - 3 );
		if (color != 0xFFFFFF) block.hardlight( color );
		block.setPos( 0, pos );
		content.add( block );
		pos = block.bottom() + GAP;
	}

	private void grid( ArrayList<Item> items, boolean compared ){
		if (items.isEmpty()) return;
		int columns = (width - 3) / (SLOT + 1);
		for (int i = 0; i < items.size(); i++){
			//items take on the looks they have in the camp
			Item item = items.get( i ).duplicate();
			item.identify( false );
			InventorySlot slot = new InventorySlot( item );
			if (!compared) slot.hideArrow();
			slot.setRect( (i % columns) * (SLOT+1), pos + (i / columns) * (SLOT+1), SLOT, SLOT );
			content.add( slot );
			slots.add( slot );
		}
		pos += (items.size() + columns - 1) / columns * (SLOT+1) + GAP - 1;
	}
}
