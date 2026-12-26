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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.watabou.utils.Random;

/** Barely moves while the hero can see it, and is very quick when nobody looks. */
public class Mannequin extends Mob {

	{
		spriteClass = MannequinSprite.class;

		HP = HT = 55;
		defenseSkill = 14;

		EXP = 11;
		maxLvl = 22;

		loot = Generator.Category.ARMOR;
		lootChance = 0.1f;

		properties.add(Property.INORGANIC);
	}

	@Override
	public float speed(){
		boolean watched = Dungeon.level.heroFOV[pos] && Dungeon.hero.isAlive();
		return super.speed() * (watched ? 0.5f : 3f);
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 14, 26 );
	}

	@Override
	public int attackSkill( Char target ){
		return 25;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}
}
