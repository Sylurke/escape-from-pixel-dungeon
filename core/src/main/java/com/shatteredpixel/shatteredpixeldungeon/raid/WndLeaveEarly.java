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

import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

/** Every few floors the way down also leads out, for a smaller reward than the whole raid. */
public class WndLeaveEarly extends WndOptions {

	private final LevelTransition transition;

	public WndLeaveEarly( LevelTransition transition ){
		super( Icons.get(Icons.STAIRS),
				Messages.get(WndLeaveEarly.class, "title"),
				body(),
				Messages.get(WndLeaveEarly.class, "deeper"),
				Messages.get(WndLeaveEarly.class, "leave"),
				Messages.get(WndLeaveEarly.class, "stay") );
		this.transition = transition;
	}

	//what going on puts at risk, and what it can bring
	private static String body(){
		ArrayList<Item> stake = Raid.atStake();
		String best = "";
		for (int i = 0; i < Math.min( 3, stake.size() ); i++) best += (i == 0 ? "" : ", ") + stake.get( i ).name();

		String text = Messages.get(WndLeaveEarly.class, "body", Raid.floors - Raid.floor, Raid.FLOORS_PER_EXIT);
		text += "\n\n" + Messages.get(WndLeaveEarly.class, "risk", stake.size(), Dungeon.gold);
		if (!best.isEmpty()) text += " (" + best + (stake.size() > 3 ? "..." : "") + ")";
		text += "\n\n" + Messages.get(WndLeaveEarly.class, "gain", Raid.goldStep(), Raid.goldForFinishing());
		if (Raid.traitJoining( Raid.floor + 1 ) != null) text += " " + Messages.get(WndLeaveEarly.class, "new_trait");
		return text;
	}

	@Override
	protected void onSelect( int index ){
		//the window could have been left open while something else happened
		if (!Raid.active || !Dungeon.hero.isAlive() || index > 1) return;
		if (index == 0){
			Dungeon.level.transition( transition );
		} else {
			Raid.leaveEarly();
			ShatteredPixelDungeon.switchScene( CampScene.class );
		}
	}
}
