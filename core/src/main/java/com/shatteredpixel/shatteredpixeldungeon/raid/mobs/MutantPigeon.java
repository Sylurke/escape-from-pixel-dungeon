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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.MysteryCan;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Weak and quick. Its aim is better than one would like. */
public class MutantPigeon extends Mob {

	{
		spriteClass = MutantPigeonSprite.class;

		HP = HT = 9;
		defenseSkill = 5;
		baseSpeed = 1.5f;

		EXP = 2;
		maxLvl = 8;

		flying = true;

		loot = MysteryCan.class;
		lootChance = 0.12f;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	public int attackSkill( Char target ){
		return 10;
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 5 ) == 0){
			Buff.prolong( enemy, Blindness.class, 3f );
			if (enemy == Dungeon.hero) GLog.w( Messages.get(this, "bullseye") );
		}
		return damage;
	}

	@Override
	public void die( Object cause ){
		flying = false;
		super.die( cause );
	}
}
