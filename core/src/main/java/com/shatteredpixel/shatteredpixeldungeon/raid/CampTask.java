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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Glowing;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Mannequin;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Mower;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.MutantPigeon;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Scavenger;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Something to do on raids, for camp xp and gold. Progress adds up over many raids. */
public class CampTask implements Bundlable {

	public enum Type {
		//      amount range, camp xp, gold
		KILL    ( 40, 80,  40, 150 ),
		HUNT    ( 6, 12,   40, 150 ),   //one kind of enemy
		FLOORS  ( 10, 20,  40, 150 ),
		RETURN  ( 2, 3,    60, 200 ),
		GOLD    ( 6, 12,   40, 200 ),   //in hundreds
		BOSS    ( 1, 1,    80, 400 ),
		LONG    ( 1, 1,    80, 300 ),
		VISIT   ( 1, 1,    50, 200 ),
		GATE    ( 1, 2,    60, 250 ),
		MINIBOSS( 1, 2,    60, 250 ),
		SECRETS ( 3, 6,    40, 150 ),
		MEETINGS( 2, 4,    40, 150 ),
		ITEMS   ( 15, 30,  40, 150 ),
		CONTRACTS( 2, 3,   60, 250 );

		final int min, max, xp, gold;

		Type( int min, int max, int xp, int gold ){
			this.min = min;
			this.max = max;
			this.xp = xp;
			this.gold = gold;
		}
	}

	public Type type;
	public int target;
	public int progress;
	public Biome biome = Biome.SEWERS;
	public int xp;
	public int gold;
	//on top of the rest, or null
	public Item prize;
	//for hunts
	public Class<? extends Mob> prey = Rat.class;

	private static final int PRIZE_CHANCE = 30;

	//two of the most common enemies of each biome come first
	private static final Class<?>[][] PREY = {
			{ Rat.class, Gnoll.class, Snake.class, Slime.class, MutantPigeon.class },
			{ Skeleton.class, Thief.class, DM100.class, Guard.class, Scavenger.class },
			{ Bat.class, Brute.class, Shaman.class, Spinner.class, Mower.class },
			{ Ghoul.class, Elemental.class, Warlock.class, Monk.class, Mannequin.class },
			{ Succubus.class, Eye.class, Scorpio.class, Glowing.class }
	};

	//needed for loading
	public CampTask(){}

	/** A new task that suits how far the player has got, of a type that isn't on the board yet. */
	@SuppressWarnings("unchecked")
	public static CampTask random( ArrayList<CampTask> current ){
		ArrayList<Type> types = new ArrayList<>();
		for (Type t : Type.values()) types.add( t );
		for (CampTask t : current) types.remove( t.type );

		CampTask task = new CampTask();
		task.type = Random.element( types );
		task.target = Random.IntRange( task.type.min, task.type.max );
		task.biome = Biome.values()[ Random.IntRange( 0, Camp.unlocked ) ];
		if (task.type == Type.GOLD) task.target *= 100 * (1 + Camp.unlocked);
		if (task.type == Type.HUNT) task.prey = (Class<? extends Mob>)Random.element( PREY[task.biome.ordinal()] );
		if (Random.Int( 100 ) < PRIZE_CHANCE) task.prize = UpgradeKit.any();
		float scale = 1f + 0.5f*Camp.unlocked;
		task.xp = Math.round( task.type.xp * scale );
		task.gold = Math.round( task.type.gold * scale );
		return task;
	}

	/** Counts what was done on a raid that just ended. */
	public void count( Raid.Result result ){
		progress = progress( result );
	}

	/** What the progress would be if a raid ended like this. */
	public int progress( Raid.Result result ){
		int progress = this.progress;
		switch (type){
			case KILL:      progress += result.kills; break;
			case HUNT:
				for (Class<?> cls : result.slain.keySet()){
					if (prey.isAssignableFrom( cls )) progress += result.slain.get( cls );
				}
				break;
			case FLOORS:    progress += result.floors; break;
			case RETURN:    if (result.extracted) progress++; break;
			case GOLD:      progress += result.gold; break;
			case BOSS:      if (result.boss) progress++; break;
			case LONG:      if (result.extracted && RaidLength.of( Raid.floors ) == RaidLength.LONG) progress++; break;
			case VISIT:     if (result.extracted && Raid.biome == biome) progress++; break;
			case GATE:      progress += result.feats[Raid.Feat.GATE.ordinal()]; break;
			case MINIBOSS:  progress += result.feats[Raid.Feat.MINIBOSS.ordinal()]; break;
			case SECRETS:   progress += result.feats[Raid.Feat.SECRET.ordinal()]; break;
			case MEETINGS:  progress += result.feats[Raid.Feat.MEETING.ordinal()]; break;
			case CONTRACTS: if (result.contractDone) progress++; break;
			case ITEMS:     if (result.extracted || result.evacuated) progress += result.items; break;
		}
		return Math.min( progress, target );
	}

	/** Whether the current raid could bring it any further. */
	public boolean possibleHere(){
		switch (type){
			case HUNT:
				if (Raid.biome == biome) return true;
				for (Class<?> cls : Raid.slain.keySet()) if (prey.isAssignableFrom( cls )) return true;
				return false;
			case VISIT:     return Raid.biome == biome;
			case LONG:      return RaidLength.of( Raid.floors ) == RaidLength.LONG;
			default:        return true;
		}
	}

	/** As short as it gets, like: Rat 2/10. */
	public String brief( Raid.Result result ){
		String name = type == Type.HUNT ? Messages.titleCase( Messages.get(prey, "name") ) : Messages.get(CampTask.class, type.name() + "_brief");
		return name + " " + progress( result ) + "/" + target;
	}

	public boolean done(){
		return progress >= target;
	}

	public String desc(){
		switch (type){
			case VISIT:     return Messages.get(CampTask.class, type.name(), biome.title());
			case HUNT:      return Messages.get(CampTask.class, type.name(), Messages.titleCase( Messages.get(prey, "name") ), target, biome.title());
			default:        return Messages.get(CampTask.class, type.name(), target);
		}
	}

	private static final String TYPE        = "type";
	private static final String TARGET      = "target";
	private static final String PROGRESS    = "progress";
	private static final String BIOME       = "biome";
	private static final String XP          = "xp";
	private static final String GOLD        = "gold";
	private static final String PRIZE       = "prize";
	private static final String PREY_CLASS  = "prey";

	@Override
	public void storeInBundle( Bundle bundle ){
		bundle.put( TYPE, type );
		bundle.put( TARGET, target );
		bundle.put( PROGRESS, progress );
		bundle.put( BIOME, biome );
		bundle.put( XP, xp );
		bundle.put( GOLD, gold );
		if (prize != null) bundle.put( PRIZE, prize );
		bundle.put( PREY_CLASS, prey );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		//replaced a task for the highest difficulty, from when raids had a choice of them
		type = bundle.getString( TYPE ).equals( "HARD" ) ? Type.LONG : bundle.getEnum( TYPE, Type.class );
		target = bundle.getInt( TARGET );
		progress = bundle.getInt( PROGRESS );
		biome = bundle.getEnum( BIOME, Biome.class );
		xp = bundle.getInt( XP );
		gold = bundle.getInt( GOLD );
		if (bundle.contains( PRIZE )) prize = (Item)bundle.get( PRIZE );
		if (bundle.contains( PREY_CLASS ) && bundle.getClass( PREY_CLASS ) != null) prey = bundle.getClass( PREY_CLASS );
	}
}
