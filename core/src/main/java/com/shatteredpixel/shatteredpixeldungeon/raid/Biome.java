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

/** Places a raid can go to. Each one uses the floors of a region. */
public enum Biome {

	SEWERS(1, 1),
	PRISON(6, 6),
	CAVES(11, 11),
	CITY(16, 16),
	HALLS(21, 21);

	public static final int MIN_FLOORS = 5;
	public static final int MAX_FLOORS = 15;

	public final int firstDepth;
	//heroes start each raid at the level they would have on arriving here in the original game
	public final int heroLevel;

	Biome( int firstDepth, int heroLevel ){
		this.firstDepth = firstDepth;
		this.heroLevel = heroLevel;
	}

	/** Biomes open up one by one, by completing a raid in the one before. */
	public boolean unlocked(){
		return ordinal() <= Camp.unlocked;
	}

	public String title(){
		return Messages.get(Biome.class, name());
	}
}
