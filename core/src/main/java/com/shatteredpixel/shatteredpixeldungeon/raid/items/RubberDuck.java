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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/** Squeaks where it lands, and everybody goes to see what that was. Can be used again. */
public class RubberDuck extends Item {

	{
		image = ItemSpriteSheet.RUBBER_DUCK;
		stackable = true;
		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	private static final int RANGE = 12;

	@Override
	protected void onThrow( int cell ){
		super.onThrow( cell );
		if (Dungeon.level.pit[cell]) return;
		Sample.INSTANCE.play( Assets.Sounds.ALERT, 1f, 1.8f );
		GLog.i( Messages.get(this, "squeak") );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( cell, mob.pos ) <= RANGE
					&& !Dungeon.level.adjacent( mob.pos, Dungeon.hero.pos )){
				mob.beckon( cell );
			}
		}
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
		return 30 * quantity;
	}
}
