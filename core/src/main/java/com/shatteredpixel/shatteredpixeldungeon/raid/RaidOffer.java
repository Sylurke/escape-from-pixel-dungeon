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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

/** A raid that can be chosen in the camp. There are a few at a time, and new ones after each raid. */
public class RaidOffer implements Bundlable {

	public static final int AMOUNT = RaidLength.values().length;

	public Biome biome = Biome.SEWERS;
	public int floors = Biome.MIN_FLOORS;
	//in the order they join. Only the first one is shown before leaving
	public ArrayList<RaidTrait> traits = new ArrayList<>();

	//may be null in offers from earlier versions
	public RaidContract contract;

	//the gentle first outing of a new camp: short, with nothing that can surprise
	public boolean recon;

	//needed for loading
	public RaidOffer(){}

	public RaidOffer( Biome biome, int floors, ArrayList<RaidTrait> traits ){
		this.biome = biome;
		this.floors = floors;
		this.traits = traits;
	}

	//returns after which everything the game has to offer is in play
	public static final int ALL_UNLOCKED = 3;
	private static final int CONTRACTS_AFTER = 2;
	private static final int RECON_TRIES = 3;

	/** What's on offer for a camp, which shows its systems one at a time. */
	public static ArrayList<RaidOffer> forCamp( int unlocked, int raids, int returns ){
		if (returns == 0 && raids < RECON_TRIES){
			ArrayList<RaidOffer> offers = new ArrayList<>();
			offers.add( recon() );
			return offers;
		}
		ArrayList<RaidOffer> offers = random( unlocked );
		if (returns >= ALL_UNLOCKED) return offers;
		ArrayList<RaidTrait> taken = new ArrayList<>();
		for (RaidOffer offer : offers){
			offer.traits = RaidTrait.random( offer.floors, taken, true );
			taken.add( offer.traits.get( 0 ) );
			if (returns < CONTRACTS_AFTER) offer.contract = null;
		}
		return offers;
	}

	public static RaidOffer recon(){
		RaidOffer offer = new RaidOffer( Biome.SEWERS, Biome.MIN_FLOORS, new ArrayList<>() );
		offer.recon = true;
		return offer;
	}

	/** One offer of each length. The furthest biome is always among them, so there's always a way forward. */
	public static ArrayList<RaidOffer> random( int unlocked ){
		ArrayList<Integer> biomes = new ArrayList<>();
		biomes.add( unlocked );
		while (biomes.size() < AMOUNT) biomes.add( Random.IntRange( 0, unlocked ) );
		Collections.sort( biomes );

		ArrayList<RaidLength> lengths = new ArrayList<>();
		Collections.addAll( lengths, RaidLength.values() );
		Random.shuffle( lengths );

		//pieces of the cipher only wait at the end of long raids, so more of those lead to where one is missing
		for (int i = 0; i < AMOUNT; i++){
			if (Camp.cipher[biomes.get( i )] || Random.Int( 2 ) == 0) continue;
			Collections.swap( lengths, i, lengths.indexOf( RaidLength.LONG ) );
			break;
		}

		ArrayList<RaidOffer> offers = new ArrayList<>();
		ArrayList<RaidTrait> taken = new ArrayList<>();
		ArrayList<RaidContract.Type> jobs = new ArrayList<>();
		for (int i = 0; i < AMOUNT; i++){
			int floors = lengths.get( i ).random();
			Biome biome = Biome.values()[biomes.get( i )];
			ArrayList<RaidTrait> traits = RaidTrait.random( floors, taken );
			taken.add( traits.get( 0 ) );
			RaidOffer offer = new RaidOffer( biome, floors, traits );
			offer.contract = RaidContract.random( floors, biome, jobs );
			offers.add( offer );
		}
		return offers;
	}

	/** Whether there's certainly a boss at the end, with a piece of the cipher that isn't in the camp yet. */
	public boolean cipherWaits(){
		return RaidLength.of( floors ) == RaidLength.LONG && !Camp.cipher[biome.ordinal()];
	}

	private static final String BIOME   = "biome";
	private static final String FLOORS  = "floors";
	private static final String TRAITS  = "traits";
	private static final String CONTRACT = "contract";
	private static final String RECON    = "recon";

	@Override
	public void storeInBundle( Bundle bundle ){
		bundle.put( BIOME, biome );
		bundle.put( FLOORS, floors );
		storeTraits( bundle, TRAITS, traits );
		if (contract != null) bundle.put( CONTRACT, contract );
		bundle.put( RECON, recon );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		biome = bundle.getEnum( BIOME, Biome.class );
		floors = bundle.getInt( FLOORS );
		traits = restoreTraits( bundle, TRAITS );
		contract = bundle.contains( CONTRACT ) ? (RaidContract)bundle.get( CONTRACT ) : null;
		recon = bundle.getBoolean( RECON );
	}

	static void storeTraits( Bundle bundle, String key, ArrayList<RaidTrait> traits ){
		String[] names = new String[traits.size()];
		for (int i = 0; i < names.length; i++) names[i] = traits.get( i ).name();
		bundle.put( key, names );
	}

	static ArrayList<RaidTrait> restoreTraits( Bundle bundle, String key ){
		ArrayList<RaidTrait> traits = new ArrayList<>();
		if (bundle.contains( key )){
			for (String name : bundle.getStringArray( key )) traits.add( RaidTrait.valueOf( name ) );
		}
		return traits;
	}
}
