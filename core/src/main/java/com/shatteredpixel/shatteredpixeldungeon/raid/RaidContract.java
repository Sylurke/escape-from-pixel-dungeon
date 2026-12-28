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
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

/** A job that comes with an offer. It's paid on return, and only for the raid it was taken on. */
public class RaidContract implements Bundlable {

	public enum Type {
		//      gold for each floor of the raid, needs a raid that is more than short
		CULL    ( 30, false ),  //defeat many enemies
		PEST    ( 30, false ),  //defeat the local pests of the biome
		PARCEL  ( 40, false ),  //find a sealed parcel and bring it home
		BOUNTY  ( 40, true ),   //defeat the miniboss
		DEMOLISH( 50, true );   //destroy a hell gate

		final int pay;
		final boolean longer;

		Type( int pay, boolean longer ){
			this.pay = pay;
			this.longer = longer;
		}
	}

	private static final float BIOME_PAY    = 0.35f;
	private static final int   XP_PER_FLOOR = 3;
	private static final float XP_BIOME     = 0.5f;
	public static final float  KIT_CHANCE   = 0.3f;

	public Type type;
	public int target = 1;
	public int gold;
	public int xp;

	//needed for loading
	public RaidContract(){}

	public RaidContract( Type type, int floors, Biome biome ){
		this.type = type;
		switch (type){
			case CULL:  target = 10*floors; break;
			case PEST:  target = Math.max( 3, floors/2 + 1 ); break;
			default:    target = 1;
		}
		gold = Math.round( type.pay * floors * (1f + BIOME_PAY*biome.ordinal()) );
		xp = Math.round( XP_PER_FLOOR * floors * (1f + XP_BIOME*biome.ordinal()) );
	}

	/** One that fits the length, different from those of the other offers if possible. */
	public static RaidContract random( int floors, Biome biome, ArrayList<Type> taken ){
		boolean longer = RaidLength.of( floors ) != RaidLength.SHORT;
		ArrayList<Type> possible = new ArrayList<>();
		for (Type t : Type.values()) if (longer || !t.longer) possible.add( t );
		ArrayList<Type> fresh = new ArrayList<>( possible );
		fresh.removeAll( taken );
		Type type = Random.element( fresh.isEmpty() ? possible : fresh );
		taken.add( type );
		return new RaidContract( type, floors, biome );
	}

	/** Whether what's needed gives something extra on top of gold, as these are the harder ones. */
	public boolean mayGiveKit(){
		return type == Type.PARCEL || type == Type.BOUNTY || type == Type.DEMOLISH;
	}

	public String desc( Biome biome ){
		if (type == Type.PEST) return Messages.get(RaidContract.class, "PEST_" + biome.name(), target);
		return Messages.get(RaidContract.class, type.name(), target);
	}

	private static final String TYPE    = "type";
	private static final String TARGET  = "target";
	private static final String GOLD    = "gold";
	private static final String XP      = "xp";

	@Override
	public void storeInBundle( Bundle bundle ){
		bundle.put( TYPE, type );
		bundle.put( TARGET, target );
		bundle.put( GOLD, gold );
		bundle.put( XP, xp );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		type = bundle.getEnum( TYPE, Type.class );
		target = bundle.getInt( TARGET );
		gold = bundle.getInt( GOLD );
		xp = bundle.getInt( XP );
	}
}
