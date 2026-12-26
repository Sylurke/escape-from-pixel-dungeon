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
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Rare finds that stay in the camp for good, each with a small bonus. There's one of each. */
public enum Trophy {

	//saved with raids in this order, so new ones go at the end

	CANDLE  ( ItemSpriteSheet.CANDLE ),     //+4 max health
	FANG    ( ItemSpriteSheet.SHARD ),      //+3% weapon damage
	SCALE   ( ItemSpriteSheet.ORE ),        //-3% damage taken
	EYE     ( ItemSpriteSheet.BLOB ),       //+3% accuracy
	BOOK    ( ItemSpriteSheet.MASTERY ),    //+5% experience
	COIN    ( ItemSpriteSheet.TOKEN ),      //+5% gold on return
	EMBER   ( ItemSpriteSheet.EMBER ),      //+5% camp xp
	STATUE  ( ItemSpriteSheet.STATUE );     //+5 stash slots

	public static final float BOSS_CHANCE = 0.35f;
	public static final float GATE_CHANCE = 0.15f;

	static final int   HEALTH   = 4;
	static final float POWER    = 0.03f;
	static final float ARMOR    = 0.97f;
	static final float ACCURACY = 0.03f;
	static final float EXP      = 0.05f;
	static final float GOLD     = 0.05f;
	static final float CAMP_XP  = 0.05f;
	static final int   SLOTS    = 5;

	public final int image;

	Trophy( int image ){
		this.image = image;
	}

	public boolean owned(){
		return Camp.trophies[ordinal()];
	}

	/** One that isn't in the given collection yet, or null if it's complete. */
	public static Trophy random( boolean[] owned ){
		ArrayList<Trophy> missing = new ArrayList<>();
		for (Trophy t : values()) if (!owned[t.ordinal()]) missing.add( t );
		return missing.isEmpty() ? null : Random.element( missing );
	}

	public String title(){
		return Messages.get(Trophy.class, name());
	}

	public String desc(){
		return Messages.get(Trophy.class, name() + "_desc");
	}
}
