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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/** Marks an enemy that found something the player lost by dying on an earlier raid. See Raid.lostItem. */
public class LostItemGuard extends ChampionEnemy {

	{
		color = 0xFFD700;
		rays = 7;
	}

	private boolean noticed;

	@Override
	public boolean act(){
		if (!noticed && Raid.lostItem != null && Dungeon.level.heroFOV[target.pos]){
			noticed = true;
			GLog.w( Messages.get(this, "noticed", Messages.titleCase( target.name() ), Raid.lostItem.title()) );
			Dungeon.hero.interrupt();
		}
		spend( TICK );
		return true;
	}

	/** Called when any enemy dies, before it's removed. */
	public static void slain( Mob mob ){
		if (Raid.lostItem == null || mob.buff( LostItemGuard.class ) == null) return;
		GLog.p( Messages.get(LostItemGuard.class, "recovered", Raid.lostItem.title()) );
		Dungeon.level.drop( Raid.lostItem, mob.pos ).sprite.drop();
		Raid.lostItem = null;
	}

	@Override
	public float meleeDamageFactor(){
		return 1.25f;
	}

	@Override
	public float damageTakenFactor(){
		return 0.6f;
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", Raid.lostItem == null ? "" : Raid.lostItem.title());
	}

	private static final String NOTICED = "noticed";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( NOTICED, noticed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		noticed = bundle.getBoolean( NOTICED );
	}
}
