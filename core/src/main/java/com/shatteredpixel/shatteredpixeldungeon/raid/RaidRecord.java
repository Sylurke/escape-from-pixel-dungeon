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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

/** How a raid went, for the journal in the camp. */
public class RaidRecord implements Bundlable {

	public enum Outcome { EXTRACTED, EVACUATED, DIED, EARLY }

	public Outcome outcome = Outcome.DIED;
	public Biome biome = Biome.SEWERS;
	//the furthest floor that was reached, and how many there were
	public int floor;
	public int floors;
	public int level;
	public int kills;
	//brought home, or lost if the hero died
	public int items;
	public int gold;
	public String cause = "";
	public int minutes;
	//what the raid was like, for reports from tests
	public String details = "";

	//needed for loading
	public RaidRecord(){}

	RaidRecord( Raid.Result result ){
		outcome = result.extracted ? Outcome.EXTRACTED : result.early ? Outcome.EARLY : result.evacuated ? Outcome.EVACUATED : Outcome.DIED;
		biome = Raid.biome;
		floor = Math.min( Raid.floors, Statistics.deepestFloor );
		floors = Raid.floors;
		level = Dungeon.hero.lvl;
		kills = result.kills;
		boolean died = outcome == Outcome.DIED;
		items = died ? result.lostItems - result.recovered.size() : result.items;
		gold = died ? Dungeon.gold : result.gold;
		cause = result.cause;
		minutes = result.minutes;
		for (RaidTrait t : Raid.traits) details += (details.isEmpty() ? "" : ",") + t.name();
		if (Raid.recon)             details += "recon";
		if (result.contract != null) details += "; " + result.contract.type.name() + (result.contractDone ? " done" : " not done");
		if (Raid.meal != null)      details += "; " + Raid.meal.name();
		if (!result.unused.isEmpty() || result.unknown > 0){
			details += "; unused " + result.unused + " unknown " + result.unknown;
		}
	}

	/** Readable name of whatever dealt the last blow. */
	static String nameOf( Object cause ){
		if (cause instanceof Char) return ((Char)cause).name();
		Class<?> cls = cause == null ? null : cause instanceof Class ? (Class<?>)cause : cause.getClass();
		//enemies often attack with things that are defined within them
		while (cls != null){
			String name = Messages.get( cls, "name" );
			if (!name.contains( Messages.NO_TEXT_FOUND )) return name;
			cls = cls.getEnclosingClass();
		}
		return Messages.get( RaidRecord.class, "unknown" );
	}

	public String title(){
		return Messages.get( this, "title", biome.title(), floor, floors );
	}

	public String desc(){
		return Messages.get( this, outcome.name(), items, gold, cause ) + " " + Messages.get( this, "hero", level, kills )
				+ (minutes > 0 ? " " + Messages.get( this, "time", minutes ) : "");
	}

	private static final String DETAILS = "details";
	private static final String OUTCOME = "outcome";
	private static final String BIOME   = "biome";
	private static final String FLOOR   = "floor";
	private static final String FLOORS  = "floors";
	private static final String LEVEL   = "level";
	private static final String KILLS   = "kills";
	private static final String ITEMS   = "items";
	private static final String GOLD    = "gold";
	private static final String CAUSE   = "cause";
	private static final String MINUTES = "minutes";

	@Override
	public void storeInBundle( Bundle bundle ){
		bundle.put( OUTCOME, outcome );
		bundle.put( BIOME, biome );
		bundle.put( FLOOR, floor );
		bundle.put( FLOORS, floors );
		bundle.put( LEVEL, level );
		bundle.put( KILLS, kills );
		bundle.put( ITEMS, items );
		bundle.put( GOLD, gold );
		bundle.put( CAUSE, cause );
		bundle.put( MINUTES, minutes );
		bundle.put( DETAILS, details );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		outcome = bundle.getEnum( OUTCOME, Outcome.class );
		biome = bundle.getEnum( BIOME, Biome.class );
		floor = bundle.getInt( FLOOR );
		floors = bundle.getInt( FLOORS );
		level = bundle.getInt( LEVEL );
		kills = bundle.getInt( KILLS );
		items = bundle.getInt( ITEMS );
		gold = bundle.getInt( GOLD );
		cause = bundle.getString( CAUSE );
		minutes = bundle.getInt( MINUTES );
		details = bundle.getString( DETAILS );
	}
}
