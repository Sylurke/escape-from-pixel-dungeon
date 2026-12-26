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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/**
 * What the talents of this version of the game do. They are useful all the time, unlike many of the original ones,
 * which mostly add a point of damage in the right moment. Each method is called where the rules of the game need it.
 */
public class Perks {

	//set as a floor is created, and used once the hero stands on it
	private static boolean arriving;
	//on this floor
	private static boolean stood;

	private static int points( Talent talent ){
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent( talent );
	}

	// *** New floors ***

	static void reachedNewFloor(){
		arriving = true;
		stood = false;
	}

	/** Called when the floor is on the screen. */
	public static void arrive( Hero hero ){
		if (!arriving) return;
		arriving = false;
		if (!hero.isAlive()) return;

		int rank = points( Talent.TIN_PLATE );
		if (rank > 0) shield( hero, 5*rank + hero.lvl/2 );

		rank = points( Talent.EMERGENCY_POWER );
		if (rank > 0){
			for (Wand.Charger charger : hero.buffs( Wand.Charger.class )) charger.gainCharge( 0.5f*rank );
			ScrollOfRecharging.charge( hero );
		}

		rank = points( Talent.SURVEILLANCE );
		if (rank > 0) Buff.prolong( hero, MindVision.class, 15f*rank );

		rank = points( Talent.QUICK_EXIT );
		if (rank > 0) Buff.prolong( hero, Invisibility.class, 4f*rank );

		rank = points( Talent.PATHFINDER );
		if (rank > 0) showMap( Dungeon.level, rank > 1 );

		rank = points( Talent.SECOND_WIND );
		if (rank > 0){
			MeleeWeapon.Charger charger = hero.buff( MeleeWeapon.Charger.class );
			if (hero.heroClass == HeroClass.DUELIST && charger != null)     charger.gainCharge( rank );
			else                                                            Buff.prolong( hero, Haste.class, 3f*rank );
		}

		rank = points( Talent.COLLECTION );
		if (rank > 0){
			int gold = rank * (15 + 5*Dungeon.depth);
			Dungeon.gold += gold;
			hero.sprite.showStatusWithIcon( CharSprite.NEUTRAL, Integer.toString( gold ), FloatingText.GOLD );
			Sample.INSTANCE.play( Assets.Sounds.GOLD );
		}

		if (points( Talent.SURVEILLANCE ) + points( Talent.PATHFINDER ) > 0){
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	private static void showMap( Level level, boolean chests ){
		int exit = level.exit();
		if (exit > 0 && exit < level.length()){
			for (int i : PathFinder.NEIGHBOURS9) if (level.insideMap( exit+i ) || i == 0) level.mapped[exit+i] = true;
		}
		if (!chests) return;
		for (Heap heap : level.heaps.valueList()){
			if (heap.type != Heap.Type.CHEST && heap.type != Heap.Type.LOCKED_CHEST && heap.type != Heap.Type.CRYSTAL_CHEST) continue;
			level.mapped[heap.pos] = true;
			heap.seen = true;
			if (heap.sprite != null) heap.sprite.visible( true );
		}
	}

	private static void shield( Hero hero, int amount ){
		Buff.affect( hero, Barrier.class ).setShield( amount );
		hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.SHIELDING );
	}

	private static void heal( Hero hero, int amount ){
		amount = Math.min( amount, hero.HT - hero.HP );
		if (amount <= 0 || !hero.isAlive()) return;
		hero.HP += amount;
		if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING );
	}

	// *** Items ***

	public static void upgraded( Hero hero, Talent talent ){
		switch (talent){
			case GEAR_SENSE: case WAND_SENSE: case STREET_SMARTS: case CURSE_SENSE:
				//what is already carried counts as just found
				for (Item item : hero.belongings.getAllItems( Item.class )) collected( hero, item );
				Item.updateQuickslot();
				break;
			case STRONG_BACK:
				Item.updateQuickslot();
				break;
			default:
		}
	}

	private static boolean recognizes( Item item ){
		int gear = points( Talent.GEAR_SENSE ), wands = points( Talent.WAND_SENSE ), arms = points( Talent.STREET_SMARTS );
		if (item instanceof Weapon)                             return gear > 1 || arms > 0;
		if (item instanceof Armor)                              return gear > 0 || arms > 1;
		if (item instanceof Wand)                               return wands > 0;
		if (item instanceof Ring || item instanceof Artifact)   return wands > 1;
		return false;
	}

	public static void collected( Hero hero, Item item ){
		if (!item.isIdentified() && recognizes( item ) && !ShardOfOblivion.passiveIDDisabled()) item.identify();

		int rank = points( Talent.CURSE_SENSE );
		if (rank > 0 && !item.cursedKnown && (item instanceof EquipableItem || item instanceof Wand)){
			item.cursedKnown = true;
			if (!item.cursed) return;
			if (rank > 1 && Random.Int( 2 ) == 0){
				Raid.uncurse( item );
				GLog.p( Messages.get(Perks.class, "blessed", item.name()) );
			} else {
				GLog.w( Messages.get(Perks.class, "cursed", item.name()) );
			}
		}
	}

	public static void ate( Hero hero ){
		int rank = points( Talent.LUNCH_BREAK );
		if (rank > 0) heal( hero, Math.round( hero.HT * (rank == 1 ? 0.12f : 0.2f) ) );

		rank = points( Talent.ENERGY_BAR );
		if (rank > 0) Buff.prolong( hero, Haste.class, 5f*rank );
	}

	public static void drank( Hero hero, float factor ){
		int rank = points( Talent.MEDIC );
		if (rank > 0) heal( hero, Math.round( factor * hero.HT * (0.02f + 0.04f*rank) ) );
	}

	public static void read( Class<? extends Item> scroll ){
		int rank = points( Talent.RECYCLING );
		if (rank == 0 || scroll == ScrollOfUpgrade.class || Random.Float() >= 0.05f + 0.1f*rank) return;
		Item copy = Reflection.newInstance( scroll );
		if (copy == null) return;
		if (!copy.collect()) Dungeon.level.drop( copy, Dungeon.hero.pos ).sprite.drop();
		GLog.p( Messages.get(Perks.class, "recycled", copy.name()) );
	}

	public static boolean freeZap(){
		return Random.Float() < 0.1f*points( Talent.OVERLOAD );
	}

	/** In percents, on top of the chance that upgrade kits have by themselves. */
	public static int kitChance(){
		return 10*points( Talent.SOLDERING );
	}

	public static int arrows(){
		return 3*points( Talent.FLETCHER );
	}

	/** Chests and remains can have something more in them. */
	public static void opened( Heap heap, Heap.Type type ){
		if (type != Heap.Type.CHEST && type != Heap.Type.LOCKED_CHEST && type != Heap.Type.SKELETON && type != Heap.Type.REMAINS) return;
		if (Random.Float() >= 0.2f*points( Talent.SCAVENGER )) return;
		Item extra = Generator.random();
		if (extra == null) return;
		heap.items.addLast( extra );
		GLog.p( Messages.get(Perks.class, "false_bottom") );
	}

	// *** Money ***

	public static float gold(){
		return 1f + 0.15f*points( Talent.POCKETS );
	}

	/** Part of the gold from the raid that is added on a safe return. */
	public static float returnGold(){
		return 0.1f*points( Talent.FENCE );
	}

	private static final int BOUNTY = 100;

	/** Called when an enemy dies, before it's removed. */
	public static void slain( Mob mob ){
		Hero hero = Dungeon.hero;
		//as with other loot, enemies that are too weak for the hero have none. Neither do those that others called for help
		boolean worthy = mob.EXP > 0 && hero.lvl <= mob.maxLvl + 2;

		int rank = points( Talent.SCRAP_COLLECTOR );
		if (rank > 0 && worthy && Random.Float() < 0.05f + 0.15f*rank){
			Item gold = new Gold().random();
			gold.quantity( Math.max( 1, gold.quantity()/2 ) );
			drop( gold, mob.pos );
		}

		rank = points( Talent.BOUNTY );
		if (rank > 0 && isWanted( mob )) drop( new Gold( BOUNTY*rank ), mob.pos );

		rank = points( Talent.LAST_RITES );
		if (rank > 0 && Random.Float() < 0.25f*rank) heal( hero, 2 );
	}

	private static void drop( Item item, int pos ){
		Heap heap = Dungeon.level.drop( item, pos );
		if (heap.sprite != null) heap.sprite.drop();
	}

	private static boolean isWanted( Char ch ){
		return ch.properties().contains( Char.Property.BOSS ) || ch.properties().contains( Char.Property.MINIBOSS )
				|| !ch.buffs( ChampionEnemy.class ).isEmpty() || ch instanceof HellGate;
	}

	// *** Moving around ***

	private static boolean calm( Hero hero ){
		return hero.visibleEnemies() == 0;
	}

	public static float speed( Hero hero ){
		float speed = 1f;
		if (calm( hero )) speed += 0.2f*points( Talent.LONG_LEGS );
		int rank = points( Talent.ADRENALINE );
		if (rank > 0 && hero.HP < 0.4f*hero.HT) speed *= 1.05f + 0.15f*rank;
		return speed;
	}

	public static float regeneration(){
		return Dungeon.hero != null && calm( Dungeon.hero ) ? 1f + 0.5f*points( Talent.CAMPFIRE ) : 1f;
	}

	public static float hunger(){
		return 1f - 0.2f*points( Talent.BREAD );
	}

	/** How far the hero looks for hidden things while walking, if it's further than usual. */
	public static int searchDistance( int usual ){
		int rank = points( Talent.TRAP_SENSE );
		return rank == 0 ? usual : Math.max( usual, 1+rank );
	}

	public static float detection( float chance, boolean trap ){
		int rank = points( Talent.TRAP_SENSE );
		if (rank == 0) return chance;
		return trap ? 1f : chance * (1+rank);
	}

	/** Whether the hero steps on a trap without setting it off. */
	public static boolean disarms( Trap trap ){
		if (!trap.active || Random.Float() >= 0.4f*points( Talent.DISARM )) return false;
		Dungeon.level.discover( trap.pos );
		if (trap.disarmedByActivation) trap.disarm();
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		GLog.p( Messages.get(Perks.class, "disarmed", trap.name()) );
		return true;
	}

	public static void trampled( Hero hero ){
		if (Random.Float() < 0.1f*points( Talent.HERBALIST )) heal( hero, 2 );
	}

	public static float grassLoot(){
		return 1f + 0.25f*points( Talent.GARDENER );
	}

	public static int strength(){
		return points( Talent.STRONG_BACK );
	}

	// *** Fighting ***

	public static class Headbutted extends Buff {}

	public static int hit( Hero hero, Char enemy, int dmg ){
		boolean thrown = hero.belongings.attackingWeapon() instanceof MissileWeapon;
		float power = 1f;

		int rank = points( Talent.WRECKER );
		if (rank > 0 && isWanted( enemy )) power += 0.2f*rank;

		rank = points( Talent.BACKSTAB );
		if (rank > 0 && enemy instanceof Mob && ((Mob)enemy).surprisedBy( hero )) power += 0.15f*rank;

		rank = points( Talent.OFF_HAND );
		if (rank > 0 && thrown) power += 0.2f*rank;

		rank = points( Talent.SNARE );
		if (rank > 0 && thrown && Random.Float() < 0.2f*rank) Buff.prolong( enemy, Cripple.class, 3f );

		rank = points( Talent.HEADBUTT );
		if (rank > 0 && !thrown && enemy.buff( Headbutted.class ) == null){
			Buff.affect( enemy, Headbutted.class );
			if (Random.Float() < 0.25f*rank) Buff.prolong( enemy, Paralysis.class, 2f );
		}
		return power == 1f ? dmg : Raid.randomRound( dmg * power );
	}

	public static float evasion(){
		return 1f + 0.1f*points( Talent.DODGE );
	}

	/** The hero was attacked from up close. */
	public static void attacked( Hero hero, Char enemy ){
		int rank = points( Talent.STATIC );
		if (rank == 0 || enemy == null || !enemy.isAlive() || !Dungeon.level.adjacent( hero.pos, enemy.pos )) return;
		enemy.damage( Random.IntRange( 2*rank-1, 1+2*rank ) + Dungeon.depth/5*rank, new Perks() );
	}

	private static boolean isHazard( Object src ){
		return src instanceof Trap || src instanceof Blob || src instanceof Burning || src instanceof Poison
				|| src instanceof Corrosion || src instanceof Ooze || src instanceof Bleeding;
	}

	public static int damageToHero( int dmg, Object src ){
		if (src == null || dmg <= 0) return dmg;
		float scale = 1f;
		if (isHazard( src ))                                scale -= 0.3f*points( Talent.THICK_SKIN );
		if (AntiMagic.RESISTS.contains( src.getClass() ))   scale *= 1f - 0.2f*points( Talent.GROUNDING );
		return scale == 1f ? dmg : Raid.randomRound( dmg * scale );
	}

	/** Called after the hero loses health. */
	public static void hurt( Hero hero ){
		int rank = points( Talent.LAST_STAND );
		if (rank == 0 || stood || !hero.isAlive() || hero.HP >= 0.3f*hero.HT) return;
		stood = true;
		shield( hero, Math.round( hero.HT * (0.05f + 0.1f*rank) ) );
		GLog.p( Messages.get(Perks.class, "not_today") );
	}

	public static boolean isImmune( Class<?> effect ){
		int rank = points( Talent.GYMNAST );
		if (rank == 0) return false;
		return effect == Cripple.class || effect == Roots.class
				|| (rank > 1 && (effect == Slow.class || effect == Vertigo.class || effect == Daze.class));
	}

	private static final String STOOD    = "perk_stood";
	private static final String ARRIVING = "perk_arriving";

	static void storeInBundle( Bundle bundle ){
		bundle.put( STOOD, stood );
		bundle.put( ARRIVING, arriving );
	}

	static void restoreFromBundle( Bundle bundle ){
		stood = bundle.getBoolean( STOOD );
		arriving = bundle.getBoolean( ARRIVING );
	}
}
