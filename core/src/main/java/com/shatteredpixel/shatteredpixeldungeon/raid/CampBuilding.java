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

/** Places in the camp. Each of them is built and then improved for gold, and looks better with every level. */
public enum CampBuilding {

	BOARD   ( 100, 500, 1200 ),             //tasks, which give camp xp and gold
	TRADER  ( 600, 1200, 2400 ),            //buys loot, and sells a bit of everything
	ARMORER ( 1000, 1800, 3000 ),           //weapons, armor and upgrade kits
	CHEMIST ( 800, 1500, 2600 ),            //potions, bombs and questionable food
	FORGE   ( 1500, 2000, 3000, 4500 );     //one attempt to upgrade something between raids

	//for each level
	private final int[] costs;

	CampBuilding( int... costs ){
		this.costs = costs;
	}

	public int level(){
		return Camp.buildings[ordinal()];
	}

	public int maxLevel(){
		return costs.length;
	}

	public boolean built(){
		return level() > 0;
	}

	public boolean maxed(){
		return level() >= maxLevel();
	}

	/** Of the next level. */
	public int cost(){
		return maxed() ? 0 : costs[level()];
	}

	public boolean isShop(){
		return this == TRADER || this == ARMORER || this == CHEMIST;
	}

	public String title(){
		return Messages.get(CampBuilding.class, name());
	}

	public String desc(){
		return Messages.get(CampBuilding.class, name() + "_desc");
	}

	/** What the next level changes. */
	public String nextDesc(){
		return Messages.get(CampBuilding.class, name() + "_next");
	}
}
