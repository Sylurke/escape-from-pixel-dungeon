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
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/** An item in the camp, along with the places it can be moved to. */
public class WndCampItem extends WndInfoItem {

	private static final int BTN_HEIGHT = 16;
	private static final int GAP = 2;

	private final CampScene scene;
	private final Item item;

	public WndCampItem( CampScene scene, Item item ){
		super( item );
		this.scene = scene;
		this.item = item;

		boolean inStash = Camp.stash.contains( item );
		boolean inPack = Camp.pack.contains( item );

		if (!Camp.isWorn( item ) && Camp.slotFor( item ) != -1){
			addButton( "equip", new Action() {
				@Override
				public String run() { return Camp.equip( item ) ? null : "duplicate"; }
			});
		}
		if (!inPack){
			addButton( "to_pack", new Action() {
				@Override
				public String run() { if (Camp.secondTrinket( item )) return "one_trinket";
					return Camp.toPack( item ) ? null : "pack_full"; }
			});
		}
		if (!inStash){
			addButton( "to_stash", new Action() {
				@Override
				public String run() { return Camp.toStash( item ) ? null : "stash_full"; }
			});
		}

		if (Camp.canForge( item )){
			RedButton forge = WndCampPlace.forgeButton( scene, item, () -> {
				hide();
				scene.changed();
			} );
			place( forge );
		}

		final int value = Math.max( 0, item.value() );
		final boolean sellable = CampBuilding.TRADER.built() && value > 0;
		place( new RedButton( sellable ? Messages.get(this, "sell", value) : Messages.get(this, "discard") ){
			@Override
			protected void onClick() {
				hide();
				if (sellable){
					Camp.sell( item );
					scene.changed();
				} else {
					confirmDiscard();
				}
			}
		} );
	}

	private void confirmDiscard(){
		scene.addToFront( new WndOptions( Messages.titleCase( item.title() ),
				Messages.get(this, "discard_body"),
				Messages.get(this, "discard"), Messages.get(CampScene.class, "cancel") ){
			@Override
			protected void onSelect( int index ) {
				if (index != 0) return;
				Camp.discard( item );
				scene.changed();
			}
		} );
	}

	private interface Action {
		//key of the message to show if it wasn't possible
		String run();
	}

	private void addButton( String key, Action action ){
		place( new RedButton( Messages.get(this, key) ){
			@Override
			protected void onClick() {
				hide();
				String problem = action.run();
				if (problem != null) scene.message( Messages.get(WndCampItem.class, problem) );
				else                 scene.changed();
			}
		});
	}

	private void place( RedButton btn ){
		add( btn );
		btn.setRect( 0, height + GAP, width, BTN_HEIGHT );
		resize( width, (int)btn.bottom() );
	}
}
