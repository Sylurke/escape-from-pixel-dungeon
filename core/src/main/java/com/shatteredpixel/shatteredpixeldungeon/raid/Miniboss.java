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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.FatRat;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Manager;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Mower3000;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.PatientZero;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Warden;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Marks somebody with a name, who is much tougher than the others and does something special once half dead.
 * Carries the rules that they all share, so that each of them can be based on a regular enemy.
 */
public class Miniboss extends ChampionEnemy {

	/** Implemented by the enemies themselves. */
	public interface Enraged {
		void enrage();
	}

	{
		color = 0xFF5522;
		rays = 6;
	}

	/** A habit that makes two meetings with the same one differ. */
	public enum Temper {
		HARDENED,       //takes less damage
		NIMBLE,         //moves faster
		REGENERATING;   //slowly heals
	}

	private static final float HARDENED_TAKES   = 0.8f;
	public static final float NIMBLE_SPEED      = 1.3f;
	private static final int TURNS_PER_HEAL     = 2;

	public Temper temper = Temper.HARDENED;

	private boolean noticed;
	private boolean enraged;
	private int sinceHeal;

	public static Mob forBiome( Biome biome ){
		Mob mob;
		switch (biome){
			case SEWERS: default:   mob = new FatRat(); break;
			case PRISON:            mob = new Warden(); break;
			case CAVES:             mob = new Mower3000(); break;
			case CITY:              mob = new Manager(); break;
			case HALLS:             mob = new PatientZero(); break;
		}
		Buff.affect( mob, Miniboss.class ).temper = Random.element( Temper.values() );
		return mob;
	}

	@Override
	public boolean act(){
		Mob mob = (Mob)target;
		if (!noticed && Dungeon.level.heroFOV[mob.pos] && mob.state != mob.SLEEPING){
			noticed = true;
			GLog.n( Messages.get(mob, "notice") );
			GLog.w( Messages.get(Miniboss.class, temper.name()) );
			BossHealthBar.assignBoss( mob );
			Dungeon.hero.interrupt();
		}
		if (!enraged && mob.isAlive() && mob.HP <= mob.HT/2 && mob instanceof Enraged){
			enraged = true;
			if (Dungeon.level.heroFOV[mob.pos]) GLog.n( Messages.get(mob, "enrage") );
			((Enraged)mob).enrage();
		}
		if (temper == Temper.REGENERATING && noticed && mob.isAlive() && mob.HP < mob.HT && ++sinceHeal >= TURNS_PER_HEAL){
			sinceHeal = 0;
			mob.HP++;
		}
		spend( TICK );
		return true;
	}

	/** Called when any enemy dies, before it's removed. */
	public static void slain( Mob mob ){
		if (mob.buff( Miniboss.class ) == null) return;
		Raid.did( Raid.Feat.MINIBOSS );
		GLog.p( Messages.get(Miniboss.class, "slain", Messages.titleCase( mob.name() )) );
		drop( Raid.goodItem( Random.IntRange( 1, 2 ) ), mob.pos );
		drop( UpgradeKit.any(), mob.pos );
		drop( new Gold().random(), mob.pos );
		if (Random.Int( 3 ) == 0) drop( new ProtectionScroll(), mob.pos );
		Trophy trophy = Trophy.random( Raid.trophies );
		if (trophy != null && Random.Float() < TROPHY_CHANCE) drop( new TrophyItem( trophy ), mob.pos );
	}

	private static final float TROPHY_CHANCE = 0.1f;

	private static void drop( Item item, int pos ){
		Dungeon.level.drop( item, pos ).sprite.drop();
	}

	/** Puts allies of an enemy next to it. */
	public static void summon( Mob from, Mob... mobs ){
		int next = 0;
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = from.pos + i;
			if (next == mobs.length) return;
			if (!Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			Mob mob = mobs[next++];
			mob.pos = cell;
			mob.state = mob.HUNTING;
			GameScene.add( mob, 1 );
			Dungeon.level.occupyCell( mob );
			Actor.add( new Pushing( mob, from.pos, mob.pos ) );
		}
	}

	@Override
	public float damageTakenFactor(){
		return temper == Temper.HARDENED ? HARDENED_TAKES : 1f;
	}

	@Override
	public float meleeDamageFactor(){
		return 1.15f;
	}

	private static final String NOTICED = "noticed";
	private static final String ENRAGED = "enraged";
	private static final String TEMPER  = "temper";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( NOTICED, noticed );
		bundle.put( ENRAGED, enraged );
		bundle.put( TEMPER, temper );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		//the health bar has to be shown again after loading
		enraged = bundle.getBoolean( ENRAGED );
		if (bundle.contains( TEMPER )) temper = bundle.getEnum( TEMPER, Temper.class );
	}
}
