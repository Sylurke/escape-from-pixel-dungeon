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
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;

/** What currently changes the raid, both its traits and the curses taken from altars. */
public class WndRaidTraits extends WndTitledMessage {

	public WndRaidTraits(){
		super( Icons.get(Icons.MAGNIFY), Messages.get(WndRaidTraits.class, "title"), text() );
	}

	private static String text(){
		String text = "";
		if (Raid.contract != null){
			text += "_" + Messages.get(WndRaidTraits.class, "contract") + "_\n" + Raid.contract.desc( Raid.biome ) + " "
					+ Messages.get(WndRaidTraits.class, "contract_progress", Raid.contractProgress(), Raid.contract.target, Raid.contract.gold) + "\n\n";
		}
		if (Raid.meal != null) text += "_" + Raid.meal.title() + "_\n" + Raid.meal.desc() + "\n\n";
		for (RaidTrait t : Raid.activeTraits()) text += "_" + t.title() + "_\n" + t.desc() + "\n\n";
		for (RaidCurse c : Raid.curses)         text += "_" + Messages.get(WndRaidTraits.class, "curse", c.title()) + "_\n" + c.desc() + "\n\n";
		return text + Messages.get(WndRaidTraits.class, "note", RaidTrait.FLOORS_PER_TRAIT);
	}
}
