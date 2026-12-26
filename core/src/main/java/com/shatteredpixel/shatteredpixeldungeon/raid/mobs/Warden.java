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

package com.shatteredpixel.shatteredpixeldungeon.raid.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.raid.Miniboss;
import com.watabou.utils.Random;

/** Zenon. Never went home after his last shift, and can use his chains a second time. */
public class Warden extends Guard implements Miniboss.Enraged {

	{
		spriteClass = WardenSprite.class;

		HP = HT = 95;
		defenseSkill = 12;
		EXP = 14;

		//gives experience on every raid, however strong the hero is
		maxLvl = 30;
		loot = null;
		lootChance = 0f;

		properties.add(Property.MINIBOSS);
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 5, 14 );
	}

	@Override
	public int attackSkill( Char target ){
		return 15;
	}

	@Override
	public float lootChance(){
		return 0f;
	}

	@Override
	public void enrage(){
		chainsUsed = false;
		Buff.affect( this, Adrenaline.class, 8f );
	}
}
