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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Stands still and does nothing, until somebody hits it. The less health it has left,
 * the stronger the enemies that come through. Leaves a good item behind.
 */
public class HellGate extends Mob {

	private static final int WAVES = 4;
	private static final float BOW_DAMAGE = 0.35f;

	//enemies in each wave, and how many of them are champions
	private static final int[] ENEMIES   = { 1, 2, 2, 3 };
	private static final int[] CHAMPIONS = { 0, 0, 1, 2 };

	{
		spriteClass = HellGateSprite.class;

		HP = HT = 30 + 6*Dungeon.depth;
		defenseSkill = 0;

		EXP = 2 + Dungeon.depth/2;

		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.MINIBOSS);
		properties.add(Property.INORGANIC);
		properties.add(Property.STATIC);
	}

	private int waves;

	public int waves(){
		return waves;
	}

	@Override
	public void beckon( int cell ){
		//can't move
	}

	@Override
	public boolean reset(){
		return true;
	}

	@Override
	protected boolean act(){
		alerted = false;
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ){
		//one strong hit can't skip the waves
		dmg = Math.min( dmg, HT/WAVES );
		if (waves < WAVES) dmg = Math.min( dmg, HP-1 );
		super.damage( dmg, src );
		while (isAlive() && waves < WAVES && HP <= HT * (1f - (waves+0.5f)/WAVES)){
			summon( waves++ );
		}
	}

	//otherwise a bow would be a safe way to break it from afar
	@Override
	public int defenseProc( Char enemy, int damage ){
		damage = super.defenseProc( enemy, damage );
		if (enemy instanceof Hero && ((Hero)enemy).belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow){
			damage = Math.round( damage * BOW_DAMAGE );
		}
		return damage;
	}

	private void summon( int wave ){
		//enemies from further into the biome come through a damaged gate
		int last = Raid.biome.firstDepth + 3;
		int depth = Math.max( 2, Math.min( last, Dungeon.depth + wave/2 ) );
		ArrayList<Class<? extends Mob>> rotation = MobSpawner.getMobRotation( depth );

		PathFinder.buildDistanceMap( pos, BArray.not( Dungeon.level.solid, null ), 3 );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int distance = 1; distance <= 3; distance++){
			ArrayList<Integer> ring = new ArrayList<>();
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (PathFinder.distance[i] == distance && Dungeon.level.passable[i] && Actor.findChar( i ) == null) ring.add( i );
			}
			Random.shuffle( ring );
			cells.addAll( ring );
		}

		for (int i = 0; i < ENEMIES[wave] && !cells.isEmpty(); i++){
			Mob mob = Reflection.newInstance( rotation.get( i % rotation.size() ) );
			if (i < CHAMPIONS[wave]) ChampionEnemy.makeChampion( mob );

			int cell = -1;
			for (int c : cells){
				if (!Char.hasProp( mob, Property.LARGE ) || Dungeon.level.openSpace[c]){
					cell = c;
					break;
				}
			}
			if (cell == -1) continue;
			cells.remove( (Integer)cell );

			mob.pos = cell;
			mob.state = mob.HUNTING;
			GameScene.add( mob, 1 );
			Dungeon.level.occupyCell( mob );
			if (sprite != null && sprite.visible) Actor.add( new Pushing( mob, pos, mob.pos ) );
		}

		if (Dungeon.level.heroFOV[pos]){
			GLog.n( Messages.get(this, wave == WAVES-1 ? "last_wave" : "wave") );
			Sample.INSTANCE.play( Assets.Sounds.CURSED );
		}
	}

	@Override
	public void die( Object cause ){
		Raid.did( Raid.Feat.GATE );
		GLog.p( Messages.get(this, "destroyed") );
		if (Random.Int( 2 ) == 0) Dungeon.level.drop( UpgradeKit.any(), pos ).sprite.drop();
		Dungeon.level.drop( Raid.goodItem( Random.IntRange( 2, 3 ) ), pos ).sprite.drop();
		Dungeon.level.drop( new Gold().random(), pos ).sprite.drop();
		Trophy trophy = Trophy.random( Raid.trophies );
		if (trophy != null && Random.Float() < Trophy.GATE_CHANCE) Dungeon.level.drop( new TrophyItem( trophy ), pos ).sprite.drop();
		super.die( cause );
	}

	private static final String WAVE = "wave";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( WAVE, waves );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		waves = bundle.getInt( WAVE );
	}
}
