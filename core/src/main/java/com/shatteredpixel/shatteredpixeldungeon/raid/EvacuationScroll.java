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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** The only way back to the camp before the last floor. Saves the loot, but the raid isn't completed. */
public class EvacuationScroll extends Item {

	private static final String AC_READ = "READ";

	//its value is what the trader pays, so selling and buying back isn't free
	private static final int VALUE = 200;
	private static final int PRICE = 1500;

	{
		image = ItemSpriteSheet.SCROLL_ODAL;
		stackable = true;
		defaultAction = AC_READ;
	}

	//tells it apart from regular scrolls, as they can have the same look
	@Override
	public ItemSprite.Glowing glowing(){
		return new ItemSprite.Glowing( 0xFFCC33 );
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_READ );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (!action.equals( AC_READ )) return;

		//bosses can't be escaped once the fight starts
		if (Dungeon.level.locked){
			GLog.w( Messages.get(this, "locked") );
			return;
		}

		GameScene.show( new WndOptions( new ItemSprite( this ), Messages.titleCase( name() ),
				Messages.get(this, "confirm"), Messages.get(this, "yes"), Messages.get(this, "no") ){
			@Override
			protected void onSelect( int index ){
				if (index != 0 || !Raid.active || !hero.isAlive()) return;
				detach( hero.belongings.backpack );
				Sample.INSTANCE.play( Assets.Sounds.READ );
				Raid.evacuate();
				ShatteredPixelDungeon.switchScene( CampScene.class );
			}
		} );
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return VALUE * quantity;
	}

	public static int price(){
		return PRICE * (2+Camp.unlocked) / 2;
	}
}
