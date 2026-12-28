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

/** Something from the pot over the camp fire. One can be eaten before a raid, and lasts until its end. */
public enum Meal {

	SOUP,       //more health
	PANCAKES,   //hunger comes slower
	COFFEE,     //more experience
	BEANS,      //more gold is found
	TEA;        //more damage

	static final float HEALTH   = 1.15f;
	static final float HUNGER   = 0.7f;
	static final float EXP      = 0.25f;
	static final float GOLD     = 1.2f;
	static final float POWER    = 0.1f;

	private static final int PRICE = 250;

	/** Grows with how far the player has got, like everything that is earned. */
	public static int price(){
		return Math.round( PRICE * (1f + 0.5f*Camp.unlocked) );
	}

	public String title(){
		return Messages.get(Meal.class, name());
	}

	public String desc(){
		return Messages.get(Meal.class, name() + "_desc");
	}
}
