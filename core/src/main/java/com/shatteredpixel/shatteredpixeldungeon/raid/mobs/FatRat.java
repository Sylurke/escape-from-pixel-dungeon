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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.raid.Miniboss;
import com.watabou.utils.Random;

/** Stefan. Calls his family when he gets hurt. */
public class FatRat extends Rat implements Miniboss.Enraged {

	{
		spriteClass = FatRatSprite.class;

		HP = HT = 42;
		defenseSkill = 4;
		EXP = 6;

		//gives experience on every raid, however strong the hero is
		maxLvl = 30;
		loot = null;
		lootChance = 0f;

		properties.add(Property.MINIBOSS);
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 2, 7 );
	}

	@Override
	public int attackSkill( Char target ){
		return 12;
	}

	@Override
	public void enrage(){
		Miniboss.summon( this, new Rat(), new Rat(), new Rat() );
	}
}
