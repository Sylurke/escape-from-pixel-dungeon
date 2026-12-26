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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

/** What the player gets to know about how long a raid will be. Longer ones pay better. */
public enum RaidLength {

	//      up to this many floors, reward multiplier for camp xp, extra gold on return
	SHORT   ( 7,  1f,    0f ),
	MEDIUM  ( 11, 1.25f, 0.15f ),
	LONG    ( Biome.MAX_FLOORS, 1.5f, 0.3f );   //also gives an extra item, like bosses do

	public final int maxFloors;
	public final float xp;
	public final float gold;

	RaidLength( int maxFloors, float xp, float gold ){
		this.maxFloors = maxFloors;
		this.xp = xp;
		this.gold = gold;
	}

	public static RaidLength of( int floors ){
		for (RaidLength l : values()) if (floors <= l.maxFloors) return l;
		return LONG;
	}

	public int random(){
		int shorter = this == SHORT ? Biome.MIN_FLOORS-1 : values()[ordinal()-1].maxFloors;
		return Random.IntRange( shorter+1, maxFloors );
	}

	public String title(){
		return Messages.get(RaidLength.class, name());
	}
}
