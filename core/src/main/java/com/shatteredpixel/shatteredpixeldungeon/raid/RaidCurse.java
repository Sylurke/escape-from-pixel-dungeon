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

/** The price of what cursed altars offer. Lasts until the raid ends, and nothing can remove it. */
public enum RaidCurse {

	FRAILTY,    //less max health
	WEAKNESS,   //less weapon damage
	EXPOSURE,   //more damage taken
	CLUMSINESS, //less accuracy
	HUNGER,     //hungry faster
	WOUNDS,     //slower health regeneration
	GREED;      //less gold found

	static final float HEALTH       = 0.8f;
	static final float POWER        = 0.85f;
	static final float DAMAGE       = 1.2f;
	static final float ACCURACY     = 0.8f;
	static final float HUNGER_SPEED = 1.5f;
	static final float REGEN_DELAY  = 1.75f;
	static final float GOLD         = 0.5f;

	public String title(){
		return Messages.get(RaidCurse.class, name());
	}

	public String desc(){
		return Messages.get(RaidCurse.class, name() + "_desc");
	}
}
