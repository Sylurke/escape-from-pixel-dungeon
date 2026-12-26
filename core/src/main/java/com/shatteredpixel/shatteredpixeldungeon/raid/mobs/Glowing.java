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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** Spent too much time next to the reactor. It isn't safe to stand close when it falls. */
public class Glowing extends Mob {

	{
		spriteClass = GlowingSprite.class;

		HP = HT = 85;
		defenseSkill = 20;

		EXP = 13;
		maxLvl = 27;

		loot = Generator.Category.POTION;
		lootChance = 0.25f;

		immunities.add( ToxicGas.class );
		immunities.add( Poison.class );
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 20, 32 );
	}

	@Override
	public int attackSkill( Char target ){
		return 32;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public int attackProc( Char enemy, int damage ){
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 3 ) == 0) Buff.affect( enemy, Poison.class ).extend( 4f );
		return damage;
	}

	@Override
	public void die( Object cause ){
		super.die( cause );
		if (Dungeon.level.pit[pos]) return;
		GameScene.add( Blob.seed( pos, 120, ToxicGas.class ) );
		if (Dungeon.level.heroFOV[pos]) GLog.w( Messages.get(this, "burst") );
	}
}
