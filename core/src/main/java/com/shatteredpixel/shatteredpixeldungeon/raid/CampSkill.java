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

/**
 * Permanent passive skills, bought with the points that camp levels give.
 * They form a tree of three branches, each skill needs a few ranks in the one before it.
 */
public enum CampSkill {

	//ranks are saved with raids in this order, so new skills go at the end

	VITALITY    (3, 1, 0),  //+3 max HP per rank
	TOUGHNESS   (3, 1, 1),  //blocks an extra 0-1 damage per rank
	STRENGTH    (2, 0, 2),  //+1 strength per rank
	ACCURACY    (3, 0, 0),  //+5% accuracy per rank
	LEARNING    (3, 2, 1),  //+10% experience per rank
	PACKING     (3, 2, 0),  //+2 loadout slots and +5 stash slots per rank
	POWER       (3, 0, 1),  //+5% physical damage per rank
	REGENERATION(3, 1, 2),  //+15% health regeneration per rank
	CONTACTS    (3, 2, 2);  //+10% chance that something is brought back after a death per rank

	public static final int BRANCHES = 3;
	public static final int TIERS = 3;
	private static final int RANKS_NEEDED = 2;

	public final int maxRank;
	public final int branch;
	public final int tier;

	CampSkill( int maxRank, int branch, int tier ){
		this.maxRank = maxRank;
		this.branch = branch;
		this.tier = tier;
	}

	public static CampSkill at( int branch, int tier ){
		for (CampSkill s : values()) if (s.branch == branch && s.tier == tier) return s;
		return null;
	}

	/** The skill that has to be learned first, or null. */
	public CampSkill parent(){
		return tier == 0 ? null : at( branch, tier-1 );
	}

	public boolean available(){
		return parent() == null || Camp.rank( parent() ) >= RANKS_NEEDED;
	}

	public String title(){
		return Messages.get(CampSkill.class, name());
	}

	public String desc(){
		String desc = Messages.get(CampSkill.class, name() + "_desc");
		if (!available()) desc += "\n\n" + Messages.get(CampSkill.class, "needs", parent().title(), RANKS_NEEDED);
		return desc;
	}

	public static int totalRanks(){
		int total = 0;
		for (CampSkill s : values()) total += s.maxRank;
		return total;
	}
}
