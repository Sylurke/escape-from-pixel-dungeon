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

import com.watabou.noosa.Game;

/**
 * A summary of how testing went, as plain text that the player can send on if they want to.
 * It holds nothing but what happened in the game, and never leaves the device by itself.
 */
public class TestReport {

	public static String text(){
		StringBuilder report = new StringBuilder();
		report.append( "Escape from Pixel Depths " ).append( Game.version ).append( " (" ).append( Game.versionCode ).append( ")\n" );
		report.append( "class " ).append( Camp.heroClass ).append( ", camp level " ).append( Camp.level() )
				.append( ", gold " ).append( Camp.gold ).append( "\n" );
		report.append( "raids " ).append( Camp.raids ).append( ", returns " ).append( Camp.extractions )
				.append( ", places open " ).append( Camp.unlocked+1 ).append( "\n" );
		report.append( "buildings" );
		for (CampBuilding b : CampBuilding.values()) report.append( " " ).append( b ).append( "=" ).append( b.level() );
		report.append( "\n" );
		//newest first
		for (RaidRecord record : Camp.journal){
			report.append( "\n" ).append( record.title() ).append( "\n" ).append( record.desc() ).append( "\n" );
			if (!record.details.isEmpty()) report.append( record.details ).append( "\n" );
		}
		return report.toString();
	}
}
