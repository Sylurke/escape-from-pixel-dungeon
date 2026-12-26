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
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;

/**
 * How hard a raid is. That mostly depends on the biome, so better gear and a better camp are always worth having.
 * Enemies only grow a little with the level of the camp and the gear that is taken. What stays in the stash never counts.
 * The power of the player's gear is meant to stay hidden, so none of these numbers are shown.
 */
public class Threat {

	//what every raid starts with, compared to the original game
	private static final float BASE_DAMAGE      = 1.2f;
	private static final float BASE_TOUGHNESS   = 1.2f;
	private static final int   BASE_EXTRA_ITEMS = 2;

	//for each biome after the first
	private static final float BIOME_DAMAGE     = 0.03f;
	private static final float BIOME_TOUGHNESS  = 0.05f;
	private static final float BIOME_GOLD       = 0.1f;

	//raids start at the strength of the original game and get tougher over the first floors,
	//as heroes come without the supplies that they would have found on the way
	private static final int   EASY_FLOORS      = 5;

	//where steps come from: these for each camp level above the first, and for each point of item power
	private static final float LEVEL_WEIGHT     = 0.35f;
	private static final float LOADOUT_WEIGHT   = 0.2f;

	//for each step
	private static final float DAMAGE_STEP      = 0.0055f;
	private static final float TOUGHNESS_STEP   = 0.0094f;
	private static final float GOLD_STEP        = 0.02f;
	private static final int   BIOMES_PER_ITEM  = 2;

	//most steps there can be. All of them together make enemies 5.5% stronger and 9.4% tougher
	public static final int LIMIT = 10;

	//after this many deaths in a row enemies are weaker, until the next successful return. The player isn't told
	private static final int   DEATHS_TO_EASE   = 3;
	private static final float EASED            = 0.9f;

	public final int steps;
	public final boolean eased;

	public Threat( int steps ){
		this( steps, false );
	}

	public Threat( int steps, boolean eased ){
		this.steps = Math.max( 0, steps );
		this.eased = eased;
	}

	public static Threat of( Biome biome ){
		return new Threat( Math.min( uncapped(), LIMIT ), Camp.deathStreak >= DEATHS_TO_EASE );
	}

	static int uncapped(){
		int loadout = 0;
		for (Item item : Camp.worn) loadout += power( item );
		for (Item item : Camp.pack) loadout += power( item );

		return Math.round( LEVEL_WEIGHT*(Camp.level()-1) + LOADOUT_WEIGHT*loadout );
	}

	//plain tier 1 gear is worth nothing, and consumables don't count at all
	private static int power( Item item ){
		if (item instanceof MeleeWeapon)                    return Math.max( 0, ((MeleeWeapon)item).tier - 1 + item.trueLevel() );
		if (item instanceof Armor)                          return Math.max( 0, ((Armor)item).tier - 1 + item.trueLevel() );
		if (item instanceof Ring || item instanceof Wand)   return Math.max( 0, 1 + item.trueLevel() );
		if (item instanceof Artifact)                       return Math.max( 0, 1 + item.trueLevel()/2 );
		return 0;
	}

	/** What damage from enemies gets multiplied by. */
	public float damage( int floor ){
		return base( BASE_DAMAGE + BIOME_DAMAGE*Raid.biome.ordinal(), floor ) * (1f + DAMAGE_STEP*steps) * (eased ? EASED : 1f);
	}

	/** What damage to enemies gets divided by. */
	public float toughness( int floor ){
		return base( BASE_TOUGHNESS + BIOME_TOUGHNESS*Raid.biome.ordinal(), floor ) * (1f + TOUGHNESS_STEP*steps) * (eased ? EASED : 1f);
	}

	private static float base( float full, int floor ){
		if (floor > EASY_FLOORS) return full;
		return 1f + (full - 1f) * (floor-1) / EASY_FLOORS;
	}

	/** Per floor. */
	public int extraItems(){
		return BASE_EXTRA_ITEMS + Raid.biome.ordinal()/BIOMES_PER_ITEM;
	}

	/** Extra gold for a successful return. */
	public float gold(){
		return GOLD_STEP*steps + BIOME_GOLD*Raid.biome.ordinal();
	}
}
