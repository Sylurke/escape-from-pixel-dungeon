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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * What makes a raid different from others. One is known before leaving, and another joins every few floors.
 * They all stay until the end, so long raids get stranger the deeper they go.
 */
public enum RaidTrait {

	//dangers, which make a completed raid worth more
	DARKNESS    ( Kind.DANGER ),    //the hero can't see far
	SWARM       ( Kind.DANGER ),    //more enemies
	CHAMPIONS   ( Kind.DANGER ),    //some enemies are champions
	BRUTES      ( Kind.DANGER ),    //enemies take less damage
	FURY        ( Kind.DANGER ),    //enemies deal more damage
	MINEFIELD   ( Kind.DANGER ),    //more traps
	HUNGER      ( Kind.DANGER ),    //the hero gets hungry faster
	WOUNDS      ( Kind.DANGER ),    //health regenerates slower
	GATES       ( Kind.DANGER ),    //a hell gate on each floor
	HASTE       ( Kind.DANGER ),    //enemies are faster
	LEECH       ( Kind.DANGER ),    //enemies heal when they hurt the hero

	//help
	GOLD_RUSH   ( Kind.HELP ),      //bigger piles of gold
	TREASURE    ( Kind.HELP ),      //more items
	HERBS       ( Kind.HELP ),      //an extra potion on each floor
	SCROLLS     ( Kind.HELP ),      //an extra scroll on each floor
	ARMORY      ( Kind.HELP ),      //an extra weapon or armor on each floor
	LESSONS     ( Kind.HELP ),      //more experience
	CANTEEN     ( Kind.HELP ),      //food on each floor
	MEDIC       ( Kind.HELP ),      //some health back on each new floor
	SCRAPYARD   ( Kind.HELP ),      //more junk to sell and use

	//the shape of floors. A raid can only have one of these
	LABYRINTH   ( Kind.TERRAIN ),
	FLOODED     ( Kind.TERRAIN ),
	OVERGROWN   ( Kind.TERRAIN );

	public enum Kind { DANGER, HELP, TERRAIN }

	public static final int FLOORS_PER_TRAIT = 5;
	//extra camp xp and gold on return for each danger that was faced
	public static final float DANGER_REWARD = 0.15f;

	static final float SIGHT        = 5/8f;
	static final float MOBS         = 1.4f;
	static final float TOUGHNESS    = 1.25f;
	static final float DAMAGE       = 1.2f;
	static final float HUNGER_SPEED = 1.5f;
	static final float REGEN_DELAY  = 1.75f;
	static final float GOLD         = 1.6f;
	static final int   ITEMS        = 2;
	static final float EXP          = 0.3f;
	static final float ENEMY_SPEED  = 1.25f;
	static final float LEECHED      = 0.5f;
	static final float MEDIC_HEAL   = 0.2f;
	static final int   SCRAP        = 2;

	public final Kind kind;

	RaidTrait( Kind kind ){
		this.kind = kind;
	}

	public Level.Feeling feeling(){
		switch (this){
			case LABYRINTH: return Level.Feeling.LARGE;
			case FLOODED:   return Level.Feeling.WATER;
			case OVERGROWN: return Level.Feeling.GRASS;
			default:        return null;
		}
	}

	/** How many traits a raid gathers by a floor: one from the start, the second on floor 6... */
	public static int countOn( int floor ){
		return 1 + (Math.max( 1, floor ) - 1) / FLOORS_PER_TRAIT;
	}

	/** Traits for a whole raid. The first one is different from those that other offers already have. */
	public static ArrayList<RaidTrait> random( int floors, ArrayList<RaidTrait> taken ){
		return random( floors, taken, false );
	}

	//the plain ones, which are enough to think about at first
	boolean basic(){
		switch (this){
			case DARKNESS: case SWARM: case BRUTES: case FURY:
			case GOLD_RUSH: case TREASURE: case HERBS: case SCROLLS: case CANTEEN: case MEDIC:
			case FLOODED: case OVERGROWN:
				return true;
			default:
				return false;
		}
	}

	static ArrayList<RaidTrait> random( int floors, ArrayList<RaidTrait> taken, boolean basic ){
		ArrayList<RaidTrait> result = new ArrayList<>();
		while (result.size() < countOn( floors )){
			RaidTrait trait = Random.element( values() );
			if (basic && !trait.basic()) continue;
			if (result.contains( trait ) || (result.isEmpty() && taken.contains( trait ))) continue;
			boolean secondTerrain = false;
			for (RaidTrait other : result) secondTerrain |= other.kind == Kind.TERRAIN && trait.kind == Kind.TERRAIN;
			if (!secondTerrain) result.add( trait );
		}
		return result;
	}

	public String title(){
		return Messages.get(RaidTrait.class, name());
	}

	public String desc(){
		return Messages.get(RaidTrait.class, name() + "_desc");
	}
}
