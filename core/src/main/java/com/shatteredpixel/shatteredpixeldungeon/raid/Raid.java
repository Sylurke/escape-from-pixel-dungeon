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

import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Scavenger;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.MutantPigeon;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Mower;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Mannequin;
import com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Glowing;
import java.util.HashMap;
import java.util.Collections;
import java.util.Arrays;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.LostBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

/**
 * A single trip from the camp into a biome. The exit of the last floor leads back to the camp.
 * The hero, their level and their class gear only exist during the raid.
 */
public class Raid {

	//raids always use the same save slot, as there can only be one at a time
	public static final int SLOT = 1;

	public static boolean active = false;
	public static Biome biome = Biome.SEWERS;
	public static Threat threat = new Threat( 0 );

	//per floor
	public static final float EVACUATION_CHANCE = 0.015f;
	public static int floors;

	/**
	 * The floor the hero is on, starting from 1. Raids can be longer than their biome, so several floors
	 * share the same Dungeon.depth. Depth sets what a floor is like and how strong its enemies are,
	 * while this number tells floors apart: in saves, for keys, and for anything that leads back to them.
	 */
	public static int floor = 1;

	//not every raid ends with the biome's boss
	private static final float BOSS_CHANCE = 0.35f;
	public static boolean hasBoss;

	private static RaidOffer offer = new RaidOffer();
	//all of the raid's traits, in the order they join
	static ArrayList<RaidTrait> traits = new ArrayList<>();
	public static ArrayList<RaidCurse> curses = new ArrayList<>();
	//owned when the raid started
	static boolean[] trophies = new boolean[Trophy.values().length];

	//for each floor that can have them
	private static final float GATE_CHANCE  = 0.25f;
	private static final int   MAX_GATES    = 2;
	private static final float ALTAR_CHANCE = 0.15f;
	private static final int   MAX_CURSES   = 3;
	//where the raid's hell gates stand
	static ArrayList<Integer> gateFloors = new ArrayList<>();

	//something the player lost on an earlier raid, and the floor where an enemy has it
	private static final float TRACE_CHANCE = 0.4f;
	private static final int   MAX_LOST     = 10;
	public static Item lostItem;
	static int lostItemFloor;

	//camp skills as they were when the raid started
	private static int[] ranks = new int[CampSkill.values().length];
	private static float expCarry;

	//things that tasks can ask for
	public enum Feat { GATE, MINIBOSS, SECRET, MEETING }
	static int[] feats = new int[Feat.values().length];
	//defeated enemies of each kind
	static HashMap<Class<?>, Integer> slain = new HashMap<>();

	//an evacuation point is next to the exit of every one of these floors
	public static final int FLOORS_PER_EXIT = 5;

	//in percents, how much more likely the next upgrade kit is to work after failures. Stays between raids
	public static int kitLuck;

	//somebody with a name, waiting on one of the floors
	private static final float MINIBOSS_CHANCE = 0.4f;
	static int minibossFloor;

	//kinds of oddities that are left for the raid
	private static final float ODDITY_CHANCE = 0.4f;
	static ArrayList<Oddity.Kind> oddities = new ArrayList<>();

	//what floors have on top of the usual loot
	private static final float KIT_CHANCE  = 0.14f;
	private static final float JUNK_CHANCE = 0.4f;

	//the job that came with the offer, and whether it was paid
	public static RaidContract contract;
	private static int parcelFloor;
	//what was eaten before leaving
	public static Meal meal;
	//the gentle first outing of a new camp
	public static boolean recon;

	//minutes, as the player would count them
	public static float minutes;

	//what happened in the raid that just ended, shown once in the camp
	public static Result lastResult;

	public static class Result {
		public boolean extracted;
		//came back early with an evacuation scroll
		public boolean evacuated;
		//left through an evacuation point
		public boolean early;
		public boolean boss;
		public int kills;
		public HashMap<Class<?>, Integer> slain = new HashMap<>();
		public int[] feats = new int[Feat.values().length];
		public int minutes;
		public int floors;
		//items that somebody found and brought to the camp after a death
		public ArrayList<Item> recovered = new ArrayList<>();
		public ArrayList<CampTask> tasks = new ArrayList<>();
		public ArrayList<Trophy> trophies = new ArrayList<>();
		//what killed the hero, and how much was lost
		public String cause = "";
		public int lostItems;
		//what could have helped, and how many potions and scrolls were never tried
		public ArrayList<String> unused = new ArrayList<>();
		public int unknown;
		//copies of them, and of what wasn't there before the raid
		public ArrayList<Item> lost = new ArrayList<>();
		public ArrayList<Item> loot = new ArrayList<>();
		//gold without the reward for coming back
		public int goldFound;
		public RaidRecord record;
		public int items;
		public int gold;
		public int xp;
		public boolean levelUp;
		public Biome unlocked;
		//the job of this raid, if there was one, and what it paid
		public RaidContract contract;
		public boolean contractDone;
		//where a new piece of the cipher comes from
		public Biome cipher;
	}

	// *** Starting ***

	/** Takes the hero out of the camp. The rest happens as the first floor loads. */
	public static void depart( RaidOffer chosen ){
		Camp.rememberSet();
		Camp.save();

		offer = chosen;
		biome = offer.biome;
		GamesInProgress.selectedClass = Camp.heroClass;
		GamesInProgress.curSlot = SLOT;

		SPDSettings.customSeed("");
		SPDSettings.challenges(0);
		Dungeon.hero = null;
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.initSeed();

		ActionIndicator.clearAction();
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	/** Called at the end of Dungeon.init(), when the hero only has their class gear. */
	public static void begin( Hero hero ){
		active = true;
		expCarry = 0;

		//item looks are random each raid, so the loadout has to be read again after they are set
		Camp.load();
		biome = offer.biome;
		floors = offer.floors;
		traits = new ArrayList<>( offer.traits );
		curses.clear();
		trophies = Camp.trophies.clone();
		contract = offer.contract;
		meal = Camp.meal;
		recon = offer.recon;

		//offset seed so this doesn't line up with other uses of it
		Random.pushGenerator( Dungeon.seed+2 );
			hasBoss = !recon && (Random.Float() < BOSS_CHANCE || offer.cipherWaits());
			knowKinds();
			traceLostItem();
			planGates( 1 );
			planEncounters( 1 );
			planContract();
			if (recon) minibossFloor = 0;
		Random.popGenerator();
		setFloor( 1 );

		ranks = Camp.ranks.clone();
		threat = Threat.of( biome );

		hero.STR += rank(CampSkill.STRENGTH);
		hero.updateHT( true );
		prepareFor( hero );

		giveLoadout( hero );
		if (hero.heroClass == HeroClass.WARRIOR) Buff.affect( hero, BrokenSeal.WarriorShield.class );
		healed = 0;
		freeSpell = true;
		feats = new int[Feat.values().length];
		slain.clear();
		minutes = 0;
		kitLuck = Camp.kitLuck;
	}

	//most potions and scrolls are known on the shortest raids, and none on the longest.
	//Anything brought from the camp is known on top of that
	private static void knowKinds(){
		float share = 0.8f * (Biome.MAX_FLOORS - floors) / (Biome.MAX_FLOORS - Biome.MIN_FLOORS);
		Potion.knowRandom( Math.round( share * Generator.Category.POTION.classes.length ) );
		Scroll.knowRandom( Math.round( share * Generator.Category.SCROLL.classes.length ) );
	}

	/** Those who come without a weapon or armor find the simplest ones next to the entrance. */
	public static void placeBasicGear( Level level ){
		Hero hero = Dungeon.hero;
		if (hero.belongings.weapon == null)  dropAtEntrance( level, hero.heroClass.basicWeapon() );
		if (hero.belongings.armor == null)   dropAtEntrance( level, new ClothArmor() );
	}

	private static void dropAtEntrance( Level level, Item item ){
		int cell = level.entrance();
		for (int i : PathFinder.NEIGHBOURS8){
			int c = level.entrance() + i;
			if (level.passable[c] && level.heaps.get( c ) == null && level.traps.get( c ) == null
					&& level.map[c] != Terrain.DOOR){
				cell = c;
				break;
			}
		}
		level.drop( item.identify( false ), cell ).seen = true;
	}

	//deeper biomes expect a hero who has been through the earlier ones
	private static void prepareFor( Hero hero ){
		int region = biome.ordinal();
		if (region == 0) return;

		hero.startAtLevel( biome.heroLevel );
		hero.STR += 2*region;

		//class items can't be brought from the camp, so they keep up on their own
		for (Item item : hero.belongings){
			if (isClassItem( item )){
				item.upgrade( 2*region );
			}
		}
		if (region >= Biome.CAVES.ordinal()) new TengusMask().identify().collect();
	}

	private static void giveLoadout( Hero hero ){
		Belongings b = hero.belongings;

		for (Item item : Camp.worn) if (item != null) item.identify( false );
		for (Item item : Camp.pack) item.identify( false );

		if (Camp.worn[Camp.WEAPON] != null){
			KindOfWeapon starter = b.weapon;
			KindOfWeapon weapon = (KindOfWeapon)Camp.worn[Camp.WEAPON];
			b.weapon = weapon;
			if (starter != null) starter.collect( b.backpack );
			if (hero.heroClass == HeroClass.DUELIST){
				//weapon abilities are used from there
				Dungeon.quickslot.setSlot( 0, weapon );
			}
			weapon.activate( hero );
		}

		if (Camp.worn[Camp.ARMOR] != null){
			BrokenSeal seal = b.getItem( BrokenSeal.class );
			if (seal != null) seal.detach( b.backpack );
			b.armor = (Armor)Camp.worn[Camp.ARMOR];
			if (seal != null) b.armor.affixSeal( seal );
			b.armor.activate( hero );
		}

		if (Camp.worn[Camp.MISC] != null){
			b.misc = (KindofMisc)Camp.worn[Camp.MISC];
			b.misc.activate( hero );
		}

		if (Camp.worn[Camp.RING] != null){
			b.ring = (Ring)Camp.worn[Camp.RING];
			b.ring.activate( hero );
		}

		if (Camp.worn[Camp.ARTIFACT] != null){
			Artifact artifact = (Artifact)Camp.worn[Camp.ARTIFACT];
			//rogues and clerics already have an artifact of their own
			if (b.artifact == null){
				b.artifact = artifact;
				artifact.activate( hero );
			} else if (b.misc == null){
				b.misc = artifact;
				artifact.activate( hero );
			} else {
				artifact.collect( b.backpack );
			}
		}

		//bags first, so that things go straight into them
		for (Bag bag : Camp.ownedBags()){
			if (b.getItem( bag.getClass() ) == null) bag.collect( b.backpack );
			markDropped( bag );
		}

		for (Item item : Camp.pack){
			//the backpack is bigger than the pack of the camp, but nothing may ever get lost here
			if (!item.collect( b.backpack )) b.backpack.items.add( item );
		}

		//artifacts are one of a kind, so ones that were brought can't be found again
		for (Artifact a : b.getAllItems( Artifact.class )){
			Generator.removeArtifact( a.getClass() );
		}

		hero.updateHT( true );
	}

	//what comes along doesn't need to be found again
	private static void markDropped( Bag bag ){
		if (bag instanceof VelvetPouch)          Dungeon.LimitedDrops.VELVET_POUCH.drop();
		else if (bag instanceof ScrollHolder)    Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		else if (bag instanceof PotionBandolier) Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
		else if (bag instanceof MagicalHolster)  Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();
	}

	/** Called once the raid's own save exists. From here on the loadout is at risk. */
	public static void departed(){
		Camp.pack.clear();
		Camp.worn = new Item[Camp.WORN_SLOTS];
		//they're out on the raid with the hero
		Camp.bags.clear();
		Camp.raids++;
		Camp.meal = null;
		Camp.offers.clear();
		if (lostItem != null) Camp.lost.remove( lostItem );
		Camp.save();
	}

	//once in a while something the player lost turns up in the hands of an enemy
	private static void traceLostItem(){
		lostItem = null;
		lostItemFloor = 0;
		if (Camp.lost.isEmpty() || Random.Float() >= TRACE_CHANCE) return;
		lostItem = Random.element( Camp.lost );
		lostItem.identify( false );
		lostItemFloor = Random.IntRange( 2, hasBoss ? floors-1 : floors );
	}

	/** Up to two gates on the floors that are left, and at least one if the raid is long. */
	static void planGates( int from ){
		gateFloors.clear();
		int first = Math.max( from, biome == Biome.SEWERS ? RaidTrait.FLOORS_PER_TRAIT+1 : 2 );
		int last = hasBoss ? floors-1 : floors;

		ArrayList<Integer> possible = new ArrayList<>();
		int amount = RaidLength.of( floors ) == RaidLength.LONG ? 1 : 0;
		int rolled = 0;
		for (int i = first; i <= last; i++){
			possible.add( i );
			if (Random.Float() < GATE_CHANCE) rolled++;
		}
		amount = Math.min( MAX_GATES, Math.max( amount, rolled ) );
		if (traits.contains( RaidTrait.GATES )) amount = MAX_GATES;

		Random.shuffle( possible );
		while (gateFloors.size() < amount && !possible.isEmpty()) gateFloors.add( possible.remove( 0 ) );
	}

	//makes sure that what the job asks for can be found
	private static void planContract(){
		parcelFloor = 0;
		if (contract == null) return;
		int last = hasBoss ? floors-1 : floors;
		if (contract.type == RaidContract.Type.PARCEL){
			parcelFloor = Random.IntRange( Math.max( 2, floors/2 ), last );
		} else if (contract.type == RaidContract.Type.DEMOLISH && gateFloors.isEmpty()){
			int first = biome == Biome.SEWERS ? RaidTrait.FLOORS_PER_TRAIT+1 : 2;
			gateFloors.add( first <= last ? Random.IntRange( first, last ) : last );
		} else if (contract.type == RaidContract.Type.BOUNTY && minibossFloor == 0){
			minibossFloor = Random.IntRange( Math.min( 3, last ), last );
		}
	}

	/** How far the job has got, out of its target. Returning alive is always needed on top. */
	public static int contractProgress(){
		if (contract == null) return 0;
		int progress = 0;
		switch (contract.type){
			case CULL:      progress = Statistics.enemiesSlain; break;
			case PEST:
				for (Class<? extends Mob> pest : localMobs( 2 )){
					Integer amount = slain.get( pest );
					return Math.min( contract.target, amount == null ? 0 : amount );
				}
				break;
			case PARCEL:    progress = Dungeon.hero.belongings.getItem( Parcel.class ) != null ? 1 : 0; break;
			case BOUNTY:    progress = feats[Feat.MINIBOSS.ordinal()]; break;
			case DEMOLISH:  progress = feats[Feat.GATE.ordinal()]; break;
		}
		return Math.min( contract.target, progress );
	}

	/** Longer raids always have a miniboss. */
	private static void planEncounters( int from ){
		oddities = new ArrayList<>( Arrays.asList( Oddity.Kind.values() ) );
		Random.shuffle( oddities );
		int last = hasBoss ? floors-1 : floors;
		boolean sure = RaidLength.of( floors ) != RaidLength.SHORT;
		int first = Math.max( from, 3 );
		minibossFloor = first <= last && (sure || Random.Float() < MINIBOSS_CHANCE) ? Random.IntRange( first, last ) : 0;
	}

	/** Fewer rooms on longer raids, so that even those can be played in one sitting. */
	public static int rooms( int standard ){
		if (!active) return standard;
		switch (RaidLength.of( floors )){
			case SHORT:             return standard;
			case MEDIUM:            return Math.max( 3, Math.round( standard * 0.85f ) );
			case LONG: default:     return Math.max( 3, Math.round( standard * 0.7f ) );
		}
	}

	/** Enemies that only live in this version of the dungeon, one for each biome. */
	public static List<Class<? extends Mob>> localMobs( int depth ){
		//the first floor is for getting used to things
		if (depth <= 1) return new ArrayList<>();
		Class<? extends Mob> local;
		switch (biome){
			case SEWERS: default:   local = MutantPigeon.class; break;
			case PRISON:            local = Scavenger.class; break;
			case CAVES:             local = Mower.class; break;
			case CITY:              local = Mannequin.class; break;
			case HALLS:             local = Glowing.class; break;
		}
		return Collections.nCopies( depth % 5 == 1 ? 1 : 2, local );
	}

	// *** During a raid ***

	public static void did( Feat feat ){
		if (active) feats[feat.ordinal()]++;
	}

	public static void played( float seconds ){
		//a phone that was put away for a while doesn't count
		if (active) minutes += Math.min( seconds, 1f ) / 60f;
	}

	public static int rank( CampSkill skill ){
		return active ? ranks[skill.ordinal()] : Camp.rank( skill );
	}

	public static void setFloor( int target ){
		floor = target;
		Dungeon.depth = depthOf( target );
	}

	/** Spreads the four regular depths of the biome evenly over the raid, with the boss depth after them. */
	public static int depthOf( int floor ){
		if (isBossFloor( floor )) return biome.firstDepth + 4;
		int regular = hasBoss ? floors-1 : floors;
		int step;
		if (biome == Biome.SEWERS){
			//depth 1 is the way in from the surface, so there can only be one of it
			step = floor <= 1 ? 0 : 1 + (floor-2)*3 / (regular-1);
		} else {
			step = (floor-1)*4 / regular;
		}
		return biome.firstDepth + Math.max( 0, Math.min( step, 3 ) );
	}

	public static boolean isBossFloor( int floor ){
		return hasBoss && floor == floors;
	}

	/** Traders only live in the camp, so the bags that they used to sell are found on some of the floors. */
	public static boolean bagOnFloor(){
		return active && floor % 5 == 3;
	}

	// *** Traits, curses and trophies ***

	/** Traits that have joined by the current floor. */
	public static List<RaidTrait> activeTraits(){
		if (!active) return new ArrayList<>();
		return traits.subList( 0, Math.min( traits.size(), RaidTrait.countOn( floor ) ) );
	}

	public static boolean has( RaidTrait trait ){
		return active && activeTraits().contains( trait );
	}

	/** The trait that is new on this floor, or null. */
	public static RaidTrait traitJoining( int floor ){
		int count = RaidTrait.countOn( floor );
		if (!active || count > traits.size() || (floor > 1 && count == RaidTrait.countOn( floor-1 ))) return null;
		return traits.get( count-1 );
	}

	private static boolean has( RaidCurse curse ){
		return active && curses.contains( curse );
	}

	private static boolean has( Trophy trophy ){
		return active ? trophies[trophy.ordinal()] : trophy.owned();
	}

	/** Takes on a curse until the end of the raid. */
	public static void accept( RaidCurse curse ){
		curses.add( curse );
		Dungeon.hero.updateHT( false );
	}

	public static int bonusHealth(){
		return has( Trophy.CANDLE ) ? Trophy.HEALTH : 0;
	}

	private static boolean ate( Meal food ){
		return active && meal == food;
	}

	public static float healthMultiplier(){
		return (has( RaidCurse.FRAILTY ) ? RaidCurse.HEALTH : 1f) * (ate( Meal.SOUP ) ? Meal.HEALTH : 1f);
	}

	public static float accuracy(){
		float accuracy = has( Trophy.EYE ) ? 1f + Trophy.ACCURACY : 1f;
		if (has( RaidCurse.CLUMSINESS )) accuracy *= RaidCurse.ACCURACY;
		return accuracy;
	}

	public static int heroDamage( int dmg ){
		float power = 1f + 0.05f*rank(CampSkill.POWER);
		if (has( Trophy.FANG ))         power += Trophy.POWER;
		if (ate( Meal.TEA ))            power += Meal.POWER;
		if (has( RaidCurse.WEAKNESS ))  power *= RaidCurse.POWER;
		return power == 1f || dmg <= 0 ? dmg : randomRound( dmg * power );
	}

	public static float hungerSpeed(){
		float speed = 1f;
		if (has( RaidTrait.HUNGER )) speed *= RaidTrait.HUNGER_SPEED;
		if (has( RaidCurse.HUNGER )) speed *= RaidCurse.HUNGER_SPEED;
		if (ate( Meal.PANCAKES ))    speed *= Meal.HUNGER;
		return speed * Perks.hunger();
	}

	public static float regenDelay(){
		float delay = 1f / Perks.regeneration();
		if (has( RaidTrait.WOUNDS )) delay *= RaidTrait.REGEN_DELAY;
		if (has( RaidCurse.WOUNDS )) delay *= RaidCurse.REGEN_DELAY;
		return delay;
	}

	//money lies deeper, so that going on is worth the risk
	private static final float GOLD_PER_FLOOR = 0.06f;

	public static float goldFound(){
		float gold = 1f + GOLD_PER_FLOOR*(floor-1);
		if (has( RaidTrait.GOLD_RUSH )) gold *= RaidTrait.GOLD;
		if (has( RaidCurse.GREED ))     gold *= RaidCurse.GOLD;
		if (ate( Meal.BEANS ))          gold *= Meal.GOLD;
		return gold * Perks.gold();
	}

	public static int sight( int distance, Level.Feeling feeling ){
		//dark floors are already like this
		if (!has( RaidTrait.DARKNESS ) || feeling == Level.Feeling.DARK) return distance;
		return Math.round( distance * RaidTrait.SIGHT );
	}

	public static int mobs( int amount ){
		return has( RaidTrait.SWARM ) ? (int)Math.ceil( amount * RaidTrait.MOBS ) : amount;
	}

	public static int extraItems(){
		return threat.extraItems() + (has( RaidTrait.TREASURE ) ? RaidTrait.ITEMS : 0);
	}

	public static ArrayList<Item> extraFinds(){
		ArrayList<Item> finds = new ArrayList<>();
		if (!active) return finds;
		if (Random.Float() < KIT_CHANCE)    finds.add( UpgradeKit.any() );
		if (Random.Float() < JUNK_CHANCE)   finds.add( Junk.random() );
		if (has( RaidTrait.HERBS ))     finds.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
		if (has( RaidTrait.SCROLLS ))   finds.add( Generator.randomUsingDefaults( Generator.Category.SCROLL ) );
		if (has( RaidTrait.CANTEEN ))   finds.add( new Food() );
		if (has( RaidTrait.SCRAPYARD )) for (int i = 0; i < RaidTrait.SCRAP; i++) finds.add( Junk.random() );
		if (has( RaidTrait.ARMORY ))    finds.add( Random.Int( 2 ) == 0 ? Generator.randomWeapon() : Generator.randomArmor() );
		return finds;
	}

	/** What all floors look like, or null if they are random as usual. */
	public static Level.Feeling feeling(){
		for (RaidTrait t : activeTraits()) if (t.feeling() != null) return t.feeling();
		return null;
	}

	//extra camp xp and gold for the dangers that were faced until the end
	private static float dangerReward(){
		float reward = 0;
		for (RaidTrait t : traits) if (t.kind == RaidTrait.Kind.DANGER) reward += RaidTrait.DANGER_REWARD;
		return reward;
	}

	// *** Class rules, so that each of them can start a raid with nothing ***

	private static final float SEAL_RECOVERY    = 0.5f;     //of the shield's cooldown, on each new floor
	private static final int   SEAL_KNOCKBACK   = 2;
	private static final float STAFF_KILL       = 0.5f;     //charges for each defeated enemy
	private static final int   RAPIER_FLOORS    = 3;        //until the training rapier gets better
	private static final int   ARROWS_PER_FLOOR = 4;
	private static final int   CLOAK_TURNS      = 3;        //of invisibility per charge, 4 in the original game
	private static final float ROGUE_SECRETS    = 0.5f;     //more secret rooms on each floor
	private static final float ROGUE_DETECTION  = 1.5f;     //chance to notice hidden doors
	private static final int   SPELL_HEALING    = 2;        //health per charge of the tome
	private static final float LAY_ON_HANDS     = 1.25f;
	private static final float HEALING_LIMIT    = 0.4f;     //of max health, on each floor

	//health and shielding the cleric already got from spells on this floor
	private static int healed;
	//the first spell on each floor doesn't need a charge
	private static boolean freeSpell;

	private static boolean playing( HeroClass cls ){
		return active && Dungeon.hero != null && Dungeon.hero.heroClass == cls;
	}

	/** Called on the way down, but not when returning to earlier floors. */
	public static void reachedNewFloor(){
		healed = 0;
		freeSpell = true;
		if (!active) return;
		Perks.reachedNewFloor();
		Hero hero = Dungeon.hero;
		if (has( RaidTrait.MEDIC ) && floor > 1 && hero.HP < hero.HT){
			int heal = Math.min( hero.HT - hero.HP, Math.round( hero.HT * RaidTrait.MEDIC_HEAL ) );
			hero.HP += heal;
			if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
		switch (hero.heroClass){
			case WARRIOR:
				BrokenSeal.WarriorShield shield = hero.buff( BrokenSeal.WarriorShield.class );
				if (shield != null) shield.recover( SEAL_RECOVERY );
				break;
			case HUNTRESS:
				SpiritBow bow = hero.belongings.getItem( SpiritBow.class );
				if (bow != null) bow.addArrows( ARROWS_PER_FLOOR );
				break;
			case DUELIST:
				TrainingRapier rapier = hero.belongings.getItem( TrainingRapier.class );
				if (rapier != null && floor > 1 && (floor-1) % RAPIER_FLOORS == 0){
					rapier.upgrade();
					GLog.p( Messages.get(Raid.class, "rapier_better", rapier.level()) );
				}
				break;
			default:
		}
	}

	/** The seal's shield pushes away everyone who stands next to the warrior. */
	public static void sealTriggered(){
		if (!playing( HeroClass.WARRIOR )) return;
		int from = Dungeon.hero.pos;
		for (int i : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar( from + i );
			if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
			WandOfBlastWave.throwChar( ch, new Ballistica( ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT ), SEAL_KNOCKBACK, false, false, Dungeon.hero );
		}
		WandOfBlastWave.BlastWave.blast( from );
	}

	public static void enemySlain( Mob mob ){
		if (!active) return;
		Integer before = slain.get( mob.getClass() );
		slain.put( mob.getClass(), before == null ? 1 : before+1 );
		if (!playing( HeroClass.MAGE )) return;
		MagesStaff staff = Dungeon.hero.belongings.getItem( MagesStaff.class );
		if (staff == null) return;
		staff.gainCharge( STAFF_KILL );
		Item.updateQuickslot();
	}

	public static void foundDoor(){
		did( Feat.SECRET );
		foundSecret();
	}

	/** Hidden doors and chests recharge the rogue's cloak. */
	public static void foundSecret(){
		if (!playing( HeroClass.ROGUE )) return;
		CloakOfShadows cloak = Dungeon.hero.belongings.getItem( CloakOfShadows.class );
		if (cloak != null) cloak.directCharge( 1 );
	}

	public static boolean hasFreeSpell(){
		return freeSpell && playing( HeroClass.CLERIC );
	}

	/** Whether this spell is the free one. If so, the next one won't be. */
	public static boolean useFreeSpell(){
		if (!hasFreeSpell()) return false;
		freeSpell = false;
		return true;
	}

	/** The staff recharges 1.5x as fast on the first floor, as usual around the 8th, and 0.75x as fast from the 11th on. */
	public static float staffRecharge(){
		return playing( HeroClass.MAGE ) ? Math.max( 0.75f, 1.5f - 0.075f*(floor-1) ) : 1f;
	}

	public static int cloakTurns(){
		return active ? CLOAK_TURNS : 4;
	}

	public static float extraSecrets(){
		return playing( HeroClass.ROGUE ) ? ROGUE_SECRETS : 0f;
	}

	public static float doorDetection( float chance ){
		return playing( HeroClass.ROGUE ) ? Math.max( chance, 0.05f ) * ROGUE_DETECTION : chance;
	}

	public static float layOnHands(){
		return playing( HeroClass.CLERIC ) ? LAY_ON_HANDS : 1f;
	}

	/** How much of this healing or shielding the cleric can still get on this floor. */
	public static int limitHealing( Hero hero, int amount ){
		if (!playing( HeroClass.CLERIC ) || amount <= 0) return amount;
		int allowed = Math.min( amount, Math.max( 0, Math.round( hero.HT * HEALING_LIMIT ) - healed ) );
		healed += allowed;
		if (allowed < amount) GLog.w( Messages.get(Raid.class, "healing_limit") );
		return allowed;
	}

	/** Every spell heals the cleric a little. */
	public static void healFromSpell( Hero hero, float charges ){
		if (!playing( HeroClass.CLERIC )) return;
		int amount = limitHealing( hero, Math.min( Math.round( SPELL_HEALING * charges ), hero.HT - hero.HP ) );
		if (amount <= 0) return;
		hero.HP += amount;
		hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING );
	}

	public static String classRules( HeroClass cls ){
		return Messages.get(Raid.class, cls.name() + "_rules");
	}

	/** Weapon, armor, ring or wand that is worth a risk. */
	public static Item goodItem( int upgrades ){
		Item item;
		switch (Random.Int( 4 )){
			case 0: default:    item = Generator.randomWeapon(); break;
			case 1:             item = Generator.randomArmor(); break;
			case 2:             item = Generator.randomUsingDefaults( Generator.Category.RING ); break;
			case 3:             item = Generator.randomUsingDefaults( Generator.Category.WAND ); break;
		}
		uncurse( item );
		item.level( Math.max( 0, item.level() ) + upgrades );
		return item.identify( false );
	}

	static void uncurse( Item item ){
		item.cursed = false;
		if (item instanceof Weapon && ((Weapon)item).hasCurseEnchant()) ((Weapon)item).enchant( null );
		if (item instanceof Armor && ((Armor)item).hasCurseGlyph())     ((Armor)item).inscribe( null );
	}

	/** Adds what floors of raids can have on top of the usual rooms: hell gates, cursed altars and traces of an earlier death. */
	public static void placeEncounters( Level level ){
		//without room for a gate the next floor gets it
		if (gateFloors.contains( floor ) && !place( level, new HellGate() )){
			gateFloors.remove( (Integer)floor );
			int next = floor + 1;
			while (gateFloors.contains( next )) next++;
			gateFloors.add( next );
		}

		if (floor > 1 && !recon && curses.size() < MAX_CURSES && Random.Float() < ALTAR_CHANCE){
			ArrayList<RaidCurse> left = new ArrayList<>();
			for (RaidCurse c : RaidCurse.values()) if (!curses.contains( c )) left.add( c );
			place( level, new CursedAltar( goodItem( Random.IntRange( 2, 3 ) ), Random.element( left ) ) );
		}

		if (floor > 1 && !oddities.isEmpty() && Random.Float() < ODDITY_CHANCE){
			if (place( level, new Oddity( oddities.get( 0 ) ) )) oddities.remove( 0 );
		}

		//as with gates, the next floor gets it if there's no room
		if (floor == minibossFloor && !place( level, Miniboss.forBiome( biome ) )) minibossFloor++;

		if (contract != null && contract.type == RaidContract.Type.PARCEL && floor == parcelFloor){
			int cell = level.randomRespawnCell( null );
			if (cell == -1 || level.heaps.get( cell ) != null) parcelFloor++;
			else level.drop( new Parcel(), cell );
		}

		if (lostItem != null && floor == lostItemFloor){
			Mob guard = level.createMob();
			Buff.affect( guard, LostItemGuard.class );
			int cell = level.randomRespawnCell( guard );
			//the next floor gets another chance
			if (cell == -1 || level.findMob( cell ) != null) lostItemFloor++;
			else {
				guard.pos = cell;
				level.mobs.add( guard );
			}
		}
	}

	//in open space, so that nothing is ever blocked by it
	private static boolean place( Level level, Mob mob ){
		for (int tries = 0; tries < 200; tries++){
			int cell = level.randomRespawnCell( null );
			if (cell == -1 || level.distance( cell, level.entrance() ) < 5 || level.distance( cell, level.exit() ) < 3) continue;
			boolean open = level.heaps.get( cell ) == null && level.plants.get( cell ) == null;
			//a miniboss can walk out of the way, so it settles for less in cramped places
			boolean cramped = tries >= 100 && mob.buff( Miniboss.class ) != null;
			for (int i : cramped ? new int[]{ 0 } : PathFinder.NEIGHBOURS9){
				open &= level.passable[cell+i] && level.traps.get( cell+i ) == null && level.findMob( cell+i ) == null
						&& level.map[cell+i] != Terrain.DOOR;
			}
			if (!open) continue;
			if (level.map[cell] == Terrain.HIGH_GRASS || level.map[cell] == Terrain.FURROWED_GRASS){
				level.map[cell] = Terrain.GRASS;
				level.losBlocking[cell] = false;
			}
			mob.pos = cell;
			level.mobs.add( mob );
			return true;
		}
		return false;
	}

	public static int damageToHero( int dmg, Object src ){
		//enemies hurt the hero directly, or through attacks that are classes within them
		if (!active || dmg <= 0 || src == null || !src.getClass().getName().matches( ".*\\.(actors|raid)\\.mobs\\..*" )) return dmg;
		float scale = threat.damage( floor );
		if (has( RaidTrait.FURY ))      scale *= RaidTrait.DAMAGE;
		if (has( RaidCurse.EXPOSURE ))  scale *= RaidCurse.DAMAGE;
		if (has( Trophy.SCALE ))        scale *= Trophy.ARMOR;
		int result = Math.max( 1, randomRound( dmg * scale ) );
		if (has( RaidTrait.LEECH ) && src instanceof Mob) leech( (Mob)src, result );
		return result;
	}

	private static void leech( Mob mob, int dealt ){
		if (!mob.isAlive() || mob.HP >= mob.HT) return;
		int heal = Math.min( mob.HT - mob.HP, randomRound( dealt * RaidTrait.LEECHED ) );
		if (heal <= 0) return;
		mob.HP += heal;
		if (mob.sprite != null) mob.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
	}

	public static float enemySpeed(){
		return has( RaidTrait.HASTE ) ? RaidTrait.ENEMY_SPEED : 1f;
	}

	public static int damageToEnemy( int dmg ){
		if (!active || dmg <= 0) return dmg;
		float scale = threat.toughness( floor );
		if (has( RaidTrait.BRUTES )) scale *= RaidTrait.TOUGHNESS;
		return Math.max( 1, randomRound( dmg / scale ) );
	}

	//plain rounding would change small numbers by much more or less than it should
	static int randomRound( float value ){
		int result = (int)value;
		return Random.Float() < value - result ? result+1 : result;
	}

	public static boolean onLastFloor(){
		return active && Dungeon.branch == 0 && floor >= floors;
	}

	public static int boostExp( int exp ){
		float boost = 0.1f*rank(CampSkill.LEARNING);
		if (has( RaidTrait.LESSONS ))   boost += RaidTrait.EXP;
		if (has( Trophy.BOOK ))         boost += Trophy.EXP;
		if (ate( Meal.COFFEE ))         boost += Meal.EXP;
		expCarry += exp * boost;
		//small margin as 10 * 0.1f isn't exactly 1
		int bonus = (int)(expCarry + 0.001f);
		expCarry -= bonus;
		return exp + bonus;
	}

	/** What is worth knowing before taking a step on a floor that was just reached. */
	public static ArrayList<String> dangers(){
		ArrayList<String> found = new ArrayList<>();
		if (!active) return found;
		if (isBossFloor( floor ))           found.add( Messages.get(Raid.class, "warn_boss") );
		if (floor == minibossFloor)         found.add( Messages.get(Raid.class, "warn_miniboss") );
		if (gateFloors.contains( floor ))   found.add( Messages.get(Raid.class, "warn_gate") );
		return found;
	}

	/** Things with which the hero could have saved themselves. Only those that they knew about. */
	static ArrayList<String> unusedSaves( Hero hero ){
		ArrayList<String> names = new ArrayList<>();
		for (Item item : hero.belongings){
			boolean save = item instanceof PotionOfHealing || item instanceof PotionOfShielding
					|| item instanceof PotionOfInvisibility || item instanceof PotionOfHaste
					|| item instanceof ScrollOfTeleportation || item instanceof ScrollOfTerror
					|| item instanceof ScrollOfLullaby || item instanceof EvacuationScroll
					|| item instanceof StoneOfBlink;
			if (save && item.isIdentified() && !names.contains( item.name() )) names.add( item.name() );
		}
		return names;
	}

	/** Potions and scrolls that were never tried. */
	static int unknownSaves( Hero hero ){
		int amount = 0;
		for (Item item : hero.belongings){
			if ((item instanceof Potion || item instanceof Scroll) && !item.isIdentified()) amount += item.quantity();
		}
		return amount;
	}

	/** Gold and things that a death would take right now, the dearest ones first. */
	static ArrayList<Item> atStake(){
		ArrayList<Item> items = new ArrayList<>();
		for (Item item : Dungeon.hero.belongings) if (canKeep( item )) items.add( item );
		Collections.sort( items, (a, b) -> b.value() - a.value() );
		return items;
	}

	/** How much more gold each further floor gives, in percents. */
	static int goldStep(){
		return Math.round( 100*GOLD_PER_FLOOR );
	}

	/** Extra gold for bringing this raid to its end, in percents. */
	static int goldForFinishing(){
		return Math.round( 100*goldReward() );
	}

	// *** Ending ***

	//class gear is handed out anew each raid, and quest items mean nothing outside of it
	public static boolean canKeep( Item item ){
		if (item instanceof Bag || item instanceof Waterskin || item instanceof BrokenSeal || item instanceof Parcel
				|| isClassItem( item )
				|| item instanceof Key || item instanceof Amulet || item instanceof LostBackpack
				|| item instanceof TengusMask || item instanceof KingsCrown
				|| item instanceof Rotberry.Seed || item instanceof TrophyItem){
			return false;
		}
		if (item.getClass().getName().contains( ".items.quest." )
				&& !(item instanceof GooBlob) && !(item instanceof MetalShard)){
			return false;
		}
		return true;
	}

	public static boolean isClassItem( Item item ){
		return item instanceof MagesStaff || item instanceof SpiritBow || item instanceof CloakOfShadows
				|| item instanceof HolyTome || item instanceof TrainingRapier;
	}

	private static final float XP_SCALE = 1.25f;

	private static int xpFor( boolean extracted ){
		int cleared = Statistics.deepestFloor - 1;
		int levels = Dungeon.hero.lvl - biome.heroLevel;
		float xp = extracted ? 8*floors + 3*levels : 3*cleared + levels;
		if (extracted && hasBoss) xp += 40;
		if (extracted) xp *= RaidLength.of( floors ).xp + dangerReward();
		if (has( Trophy.EMBER )) xp *= 1f + Trophy.CAMP_XP;
		return Math.round( xp * XP_SCALE * (1f + 0.5f*biome.ordinal()) );
	}

	private static Result settle( boolean extracted ){
		Camp.load();

		Result result = new Result();
		result.extracted = extracted;
		result.boss = extracted && hasBoss;
		result.kills = Statistics.enemiesSlain;
		result.floors = extracted ? floors : Statistics.deepestFloor - 1;
		result.xp = xpFor( extracted );
		result.slain = new HashMap<>( slain );
		result.feats = feats.clone();
		result.minutes = Math.round( minutes );
		result.contract = contract;
		Camp.kitLuck = kitLuck;
		Camp.settledSeed = Dungeon.seed;
		return result;
	}

	/** What the raid has brought so far, for tasks. Anything that needs a safe return doesn't count yet. */
	public static Result soFar(){
		Result result = new Result();
		//things that were carried this far would count
		result.evacuated = true;
		result.kills = Statistics.enemiesSlain;
		result.floors = Statistics.deepestFloor - 1;
		result.slain = slain;
		result.feats = feats;
		result.gold = Dungeon.gold;
		for (Item item : Dungeon.hero.belongings) if (canKeep( item )) result.items += item.quantity();
		return result;
	}

	/** Brings the hero home with everything they carry. */
	public static void extract(){
		if (active) bringHome( settle( true ) );
	}

	/** Whether the exit of this floor also leads back to the camp. */
	public static boolean canLeaveEarly(){
		return active && Dungeon.branch == 0 && floor < floors && floor % FLOORS_PER_EXIT == 0;
	}

	//of what the same floors would give at the end of a raid
	private static final float EARLY_REWARD = 0.6f;

	/** Brings the hero home through an evacuation point. Better than nothing, but worse than going all the way. */
	public static void leaveEarly(){
		if (!active) return;
		Result result = settle( false );
		result.early = true;
		result.floors = floor;
		result.xp = earlyXp();
		Camp.deathStreak = 0;
		bringHome( result );
	}

	private static int earlyXp(){
		float xp = EARLY_REWARD * (8*floor + 3*(Dungeon.hero.lvl - biome.heroLevel));
		if (has( Trophy.EMBER )) xp *= 1f + Trophy.CAMP_XP;
		return Math.round( xp * XP_SCALE * (1f + 0.5f*biome.ordinal()) );
	}

	/** Brings the hero home early, with their things but without the rewards of a completed raid. */
	public static void evacuate(){
		if (!active) return;
		Result result = settle( false );
		result.evacuated = true;
		bringHome( result );
	}

	private static void bringHome( Result result ){
		Belongings b = Dungeon.hero.belongings;

		if (b.armor != null){
			BrokenSeal seal = b.armor.detachSeal();
			//the seal is class gear, but an upgrade the player spent on it shouldn't be lost
			if (seal != null && seal.level() > 0) b.armor.upgrade();
		}

		Item[] equipped = { b.weapon, b.armor, b.artifact, b.misc, b.ring };
		ArrayList<Item> loot = new ArrayList<>();
		for (Item item : b){
			//items that were lost on death and never recovered stay behind
			if (b.lostInventory() && !item.keptThroughLostInventory()) continue;
			if (canKeep( item )) loot.add( item );
		}

		//the job is paid to whoever comes back with it done
		result.contractDone = contract != null && contractProgress() >= contract.target;
		if (result.contractDone){
			result.xp += contract.xp;
			if (contract.mayGiveKit() && Random.Float() < RaidContract.KIT_CHANCE) loot.add( UpgradeKit.any() );
		}

		//bosses can only be passed by beating them, and guard something valuable. Long raids pay with the same
		int prizes = 0;
		if (result.boss) prizes++;
		if (result.extracted && RaidLength.of( floors ) == RaidLength.LONG) prizes++;
		while (prizes-- > 0){
			Item prize = Generator.random( Random.oneOf(
					Generator.Category.WAND, Generator.Category.RING, Generator.Category.ARTIFACT ) );
			prize.cursed = false;
			loot.add( prize );
		}

		for (TrophyItem found : b.getAllItems( TrophyItem.class )) addTrophy( found.trophy(), result );
		if (result.boss && Random.Float() < Trophy.BOSS_CHANCE) addTrophy( Trophy.random( Camp.trophies ), result );

		for (Item item : loot){
			prepareForCamp( item );
			result.items += item.quantity();
			Item gained = Camp.notInSet( item );
			if (gained != null) result.loot.add( gained );

			boolean kept = false;
			for (int i = 0; i < equipped.length; i++){
				if (equipped[i] == item && Camp.worn[i] == null){
					Camp.worn[i] = item;
					kept = true;
				}
			}
			//more may have been packed while the raid was on hold
			if (!kept) Camp.addTo( Camp.pack, item );
		}

		Camp.bags.clear();
		for (Bag bag : b.getAllItems( Bag.class )) Camp.bags.add( bag.getClass() );

		result.gold = result.goldFound = Dungeon.gold;
		if (result.extracted){
			result.gold += Math.round( Dungeon.gold * goldReward() );
			Camp.extractions++;
			Camp.deathStreak = 0;
			Camp.streak++;
		}
		if (result.contractDone) result.gold += contract.gold;
		Camp.gold += result.gold;
		//every great boss has a piece of it
		if (result.boss && !Camp.cipher[biome.ordinal()]){
			Camp.cipher[biome.ordinal()] = true;
			result.cipher = biome;
		}
		if (result.extracted && biome.ordinal() == Camp.unlocked && Camp.unlocked < Biome.values().length-1){
			Camp.unlocked++;
			result.unlocked = Biome.values()[Camp.unlocked];
		}

		finish( result );
	}

	private static float goldReward(){
		return RaidLength.of( floors ).gold + threat.gold() + dangerReward() + (has( Trophy.COIN ) ? Trophy.GOLD : 0f)
				+ Perks.returnGold() + Camp.streakBonus();
	}

	private static void addTrophy( Trophy trophy, Result result ){
		if (trophy == null || trophy.owned()) return;
		Camp.trophies[trophy.ordinal()] = true;
		result.trophies.add( trophy );
	}

	private static void prepareForCamp( Item item ){
		item.identify( false );
		item.reset();
		item.customNoteID = -1; //notes don't outlast the raid
	}

	/** The hero died. Everything they carried is gone, unless somebody happens to find a part of it. */
	public static void lose( Object cause ){
		if (!active) return;
		ArrayList<String> unused = unusedSaves( Dungeon.hero );
		int unknown = unknownSaves( Dungeon.hero );
		Result result = settle( false );
		result.unused = unused;
		result.unknown = unknown;
		ArrayList<Item> lost = lostItems();
		result.cause = RaidRecord.nameOf( cause );
		result.lostItems = lost.size();
		Camp.deathStreak++;
		Camp.streak = 0;
		//bags are carried like everything else
		Camp.bags.clear();
		if (Random.Float() < recoveryChance()) recover( lost, result );
		for (Item item : lost) result.lost.add( item.duplicate() );
		//somebody in the dungeon finds the rest
		for (Item item : lost){
			if (item instanceof EquipableItem && !(item instanceof MissileWeapon) || item instanceof Wand) leaveBehind( item );
		}
		finish( result );
	}

	public static float recoveryChance(){
		return 0.2f + 0.1f*rank(CampSkill.CONTACTS);
	}

	private static void leaveBehind( Item item ){
		prepareForCamp( item );
		Camp.lost.add( item );
		while (Camp.lost.size() > MAX_LOST) Camp.lost.remove( 0 );
	}

	static ArrayList<Item> lostItems(){
		ArrayList<Item> lost = new ArrayList<>();
		for (Item item : Dungeon.hero.belongings){
			//each raid hands out free food, which isn't worth the trouble
			if (canKeep( item ) && !(item instanceof Food)) lost.add( item );
		}
		return lost;
	}

	static void recover( ArrayList<Item> lost, Result result ){
		int amount = Random.chances( new float[]{ 0, 6, 3, 1 } );
		while (amount-- > 0 && !lost.isEmpty()){
			Item item = Random.element( lost );
			lost.remove( item );
			prepareForCamp( item );
			//nothing is turned away, even if the stash is full
			Camp.addTo( Camp.stash, item );
			result.recovered.add( item );
		}
	}

	private static void finish( Result result ){
		//whoever has it is still out there
		if (lostItem != null) leaveBehind( lostItem );
		lostItem = null;
		//a new biome may have opened
		Camp.offers.clear();

		result.record = new RaidRecord( result );
		Camp.record( result.record );

		int level = Camp.level();
		Camp.xp += result.xp;
		Camp.countTasks( result );
		result.levelUp = Camp.level() > level;
		Camp.restock = true;
		Camp.forgeUsed = false;

		//the camp has to be saved before the raid is deleted, settledSeed covers a crash in between
		Dungeon.quickslot.reset();
		Camp.save();
		lastResult = result;
		active = false;
		Dungeon.deleteGame( SLOT, true );
	}

	/** Drops a raid that is on hold. It gives nothing, not even the camp xp of a death. */
	public static void abandon(){
		GamesInProgress.Info info = GamesInProgress.check( SLOT );
		if (info == null) return;
		Camp.settledSeed = info.seed;
		Camp.offers.clear();
		Camp.save();
		Dungeon.deleteGame( SLOT, true );
	}

	/** Whether there's a raid that can be continued. */
	public static boolean inProgress(){
		GamesInProgress.Info info = GamesInProgress.check( SLOT );
		if (info == null) return false;
		if (info.seed == Camp.settledSeed){
			Dungeon.deleteGame( SLOT, true );
			return false;
		}
		return true;
	}

	// *** Saving ***

	private static final String BIOME   = "biome";
	private static final String FLOORS  = "floors";
	private static final String FLOOR   = "floor";
	private static final String BOSS    = "boss";
	private static final String THREAT  = "threat";
	private static final String RANKS   = "ranks";
	private static final String CARRY   = "exp_carry";
	private static final String TRAITS  = "traits";
	private static final String HEALED  = "healed";
	private static final String FREE_SPELL  = "free_spell";
	private static final String EASED   = "eased";
	private static final String GATES   = "gate_floors";
	private static final String CURSES  = "curses";
	private static final String TROPHIES    = "trophies";
	private static final String LOST        = "lost_item";
	private static final String LOST_FLOOR  = "lost_item_floor";

	private static final String FEATS       = "feats";
	private static final String SLAIN       = "slain";
	private static final String SLAIN_COUNT = "slain_count";
	private static final String ODDITIES    = "oddities";
	private static final String MINIBOSS    = "miniboss_floor";
	private static final String KIT_LUCK    = "kit_luck";
	private static final String MINUTES     = "minutes";
	private static final String CONTRACT    = "contract";
	private static final String PARCEL_FLOOR = "parcel_floor";
	private static final String MEAL        = "meal";
	private static final String RECON       = "recon";

	public static void storeInBundle( Bundle bundle ){
		Perks.storeInBundle( bundle );
		bundle.put( FEATS, feats );
		Class<?>[] kinds = slain.keySet().toArray( new Class<?>[0] );
		int[] counts = new int[kinds.length];
		for (int i = 0; i < counts.length; i++) counts[i] = slain.get( kinds[i] );
		bundle.put( SLAIN, kinds );
		bundle.put( SLAIN_COUNT, counts );
		String[] left = new String[oddities.size()];
		for (int i = 0; i < left.length; i++) left[i] = oddities.get( i ).name();
		bundle.put( ODDITIES, left );
		bundle.put( MINIBOSS, minibossFloor );
		bundle.put( KIT_LUCK, kitLuck );
		bundle.put( MINUTES, minutes );
		if (contract != null) bundle.put( CONTRACT, contract );
		bundle.put( PARCEL_FLOOR, parcelFloor );
		if (meal != null) bundle.put( MEAL, meal );
		bundle.put( RECON, recon );
		bundle.put( BIOME, biome );
		bundle.put( FLOORS, floors );
		bundle.put( FLOOR, floor );
		bundle.put( BOSS, hasBoss );
		bundle.put( THREAT, threat.steps );
		bundle.put( EASED, threat.eased );
		bundle.put( FREE_SPELL, freeSpell );
		int[] gates = new int[gateFloors.size()];
		for (int i = 0; i < gates.length; i++) gates[i] = gateFloors.get( i );
		bundle.put( GATES, gates );
		bundle.put( RANKS, ranks );
		bundle.put( CARRY, expCarry );
		RaidOffer.storeTraits( bundle, TRAITS, traits );
		String[] names = new String[curses.size()];
		for (int i = 0; i < names.length; i++) names[i] = curses.get( i ).name();
		bundle.put( CURSES, names );
		bundle.put( TROPHIES, trophies );
		bundle.put( HEALED, healed );
		if (lostItem != null) bundle.put( LOST, lostItem );
		bundle.put( LOST_FLOOR, lostItemFloor );
	}

	public static int savedFloor( Bundle bundle ){
		return bundle.getInt( FLOOR );
	}

	public static void restoreFromBundle( Bundle bundle ){
		Perks.restoreFromBundle( bundle );
		biome = bundle.getEnum( BIOME, Biome.class );
		floors = bundle.getInt( FLOORS );
		floor = bundle.getInt( FLOOR );
		hasBoss = bundle.getBoolean( BOSS );
		threat = new Threat( bundle.getInt( THREAT ), bundle.getBoolean( EASED ) );
		int[] saved = bundle.getIntArray( RANKS );
		ranks = new int[CampSkill.values().length];
		for (int i = 0; saved != null && i < Math.min( saved.length, ranks.length ); i++) ranks[i] = saved[i];
		expCarry = bundle.getFloat( CARRY );
		traits = RaidOffer.restoreTraits( bundle, TRAITS );
		curses.clear();
		if (bundle.contains( CURSES )){
			for (String name : bundle.getStringArray( CURSES )) curses.add( RaidCurse.valueOf( name ) );
		}
		trophies = new boolean[Trophy.values().length];
		if (bundle.contains( TROPHIES )){
			boolean[] owned = bundle.getBooleanArray( TROPHIES );
			System.arraycopy( owned, 0, trophies, 0, Math.min( owned.length, trophies.length ) );
		}
		lostItem = bundle.contains( LOST ) ? (Item)bundle.get( LOST ) : null;
		lostItemFloor = bundle.getInt( LOST_FLOOR );
		healed = bundle.getInt( HEALED );
		freeSpell = bundle.getBoolean( FREE_SPELL );
		gateFloors.clear();
		if (bundle.contains( GATES ))   for (int f : bundle.getIntArray( GATES )) gateFloors.add( f );
		else                            planGates( floor+1 );

		feats = new int[Feat.values().length];
		slain.clear();
		oddities.clear();
		if (bundle.contains( FEATS )){
			int[] done = bundle.getIntArray( FEATS );
			System.arraycopy( done, 0, feats, 0, Math.min( done.length, feats.length ) );
			Class<?>[] kinds = bundle.getClassArray( SLAIN );
			int[] counts = bundle.getIntArray( SLAIN_COUNT );
			for (int i = 0; i < counts.length; i++) if (kinds[i] != null) slain.put( kinds[i], counts[i] );
			for (String kind : bundle.getStringArray( ODDITIES )) oddities.add( Oddity.Kind.of( kind ) );
			minibossFloor = bundle.getInt( MINIBOSS );
		} else {
			planEncounters( floor+1 );
		}
		kitLuck = bundle.getInt( KIT_LUCK );
		minutes = bundle.getFloat( MINUTES );
		contract = bundle.contains( CONTRACT ) ? (RaidContract)bundle.get( CONTRACT ) : null;
		parcelFloor = bundle.getInt( PARCEL_FLOOR );
		meal = bundle.contains( MEAL ) ? bundle.getEnum( MEAL, Meal.class ) : null;
		recon = bundle.getBoolean( RECON );
		active = true;
	}
}
