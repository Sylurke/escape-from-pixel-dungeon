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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.raid.Junk;
import com.watabou.utils.Random;

/** Throws whatever is at hand, from as far as it can see. */
public class Scavenger extends Mob {

	{
		spriteClass = ScavengerSprite.class;

		HP = HT = 20;
		defenseSkill = 10;

		EXP = 6;
		maxLvl = 13;

		loot = Gold.class;
		lootChance = 0.5f;
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 2, 8 );
	}

	@Override
	public int attackSkill( Char target ){
		return 12;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}

	//throwing takes longer than hitting
	@Override
	public float attackDelay(){
		boolean near = enemy == null || Dungeon.level.adjacent( pos, enemy.pos );
		return super.attackDelay() * (near ? 1f : 1.5f);
	}

	@Override
	protected boolean canAttack( Char enemy ){
		return super.canAttack( enemy )
				|| new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public Item createLoot(){
		return Random.Int( 3 ) == 0 ? Junk.random() : super.createLoot();
	}
}
