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

package com.shatteredpixel.shatteredpixeldungeon.raid.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.Junk;
import com.shatteredpixel.shatteredpixeldungeon.raid.Raid;
import com.shatteredpixel.shatteredpixeldungeon.raid.UpgradeKit;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** A sealed letter that never got where it was going. The name of the class is older than what it is now, and saves need it. */
public class ScratchCard extends Item {

	private static final String AC_SCRATCH = "SCRATCH";

	{
		image = ItemSpriteSheet.SCRATCH_CARD;
		stackable = true;
		defaultAction = AC_SCRATCH;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_SCRATCH );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (!action.equals( AC_SCRATCH )) return;

		detach( hero.belongings.backpack );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		int prize = Random.chances( new float[]{ 50, 30, 15, 5 } );
		switch (prize){
			case 0: default:
				GLog.w( Messages.get(this, "nothing") );
				break;
			case 1: case 3:
				Gold gold = new Gold( Random.IntRange( 20, 40 ) * (2 + Raid.biome.ordinal()) * (prize == 3 ? 5 : 1) );
				GLog.p( Messages.get(this, prize == 3 ? "plenty" : "gold", gold.quantity()) );
				gold.doPickUp( hero );
				break;
			case 2:
				Item item = Random.Int( 3 ) == 0 ? UpgradeKit.any() : Junk.gadget();
				GLog.p( Messages.get(this, "item", item.title()) );
				if (!item.collect()) Dungeon.level.drop( item, hero.pos ).sprite.drop();
		}
		hero.sprite.operate( hero.pos );
		hero.busy();
		hero.spend( 1f );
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
		return 15 * quantity;
	}
}
