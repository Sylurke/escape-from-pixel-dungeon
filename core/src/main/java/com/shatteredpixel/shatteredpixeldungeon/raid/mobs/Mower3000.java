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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.raid.Miniboss;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

/** The deluxe model. Fills the place with fumes when damaged. */
public class Mower3000 extends DM200 implements Miniboss.Enraged {

	{
		spriteClass = Mower3000Sprite.class;

		HP = HT = 170;
		defenseSkill = 12;
		EXP = 20;

		//gives experience on every raid, however strong the hero is
		maxLvl = 30;
		loot = null;
		lootChance = 0f;

		properties.add(Property.MINIBOSS);
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 10, 25 );
	}

	@Override
	public int attackSkill( Char target ){
		return 21;
	}

	@Override
	public float lootChance(){
		return 0f;
	}

	@Override
	public void enrage(){
		GameScene.add( Blob.seed( pos, 250, ToxicGas.class ) );
		Buff.affect( this, Haste.class, 5f );
	}

	{
		immunities.add( ToxicGas.class );
	}
}
