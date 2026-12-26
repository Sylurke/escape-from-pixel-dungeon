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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.watabou.utils.Random;

/** A garden robot that ran out of grass a long time ago. Charges at whatever isn't next to it yet. */
public class Mower extends Mob {

	{
		spriteClass = MowerSprite.class;

		HP = HT = 38;
		defenseSkill = 10;

		EXP = 9;
		maxLvl = 17;

		loot = Gold.class;
		lootChance = 0.2f;

		properties.add(Property.INORGANIC);
	}

	@Override
	public float speed(){
		boolean charging = state == HUNTING && enemy != null && Dungeon.level.distance( pos, enemy.pos ) > 2;
		return super.speed() * (charging ? 2.5f : 1f);
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 6, 16 );
	}

	@Override
	public int attackSkill( Char target ){
		return 17;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc( enemy, damage );
		if (damage > 0 && Random.Int( 4 ) == 0) Buff.affect( enemy, Bleeding.class ).set( damage/3f );
		return damage;
	}
}
