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

import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.Moonshine;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.SmellySock;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

/**
 * Everything that lasts between raids: the stash, the loadout for the next raid,
 * gold, and the camp's level and skills. Kept in its own file, so losing a raid never touches it.
 */
public class Camp {

	public static final String FILE         = "camp.dat";
	private static final String BACKUP_FILE = "camp_backup.dat";

	//indexes in worn
	public static final int WEAPON   = 0;
	public static final int ARMOR    = 1;
	public static final int ARTIFACT = 2;
	public static final int MISC     = 3;
	public static final int RING     = 4;
	public static final int WORN_SLOTS = 5;

	private static final int BASE_STASH = 10;
	//a normal backpack has 20 slots, the canteen and the class item use two of them on a raid
	private static final int PACK_SIZE  = 18;
	private static final int EXPANSION_SLOTS = 5;
	private static final int MAX_EXPANSIONS  = 8;
	private static final int BASE_TASKS = 2;

	public static ArrayList<Item> stash = new ArrayList<>();
	public static ArrayList<Item> pack = new ArrayList<>();
	public static Item[] worn = new Item[WORN_SLOTS];
	//bags brought back from raids. The pouch for small things always comes along
	public static ArrayList<Class<? extends Bag>> bags = new ArrayList<>();

	public static int gold;
	public static int xp;
	public static int[] ranks = new int[CampSkill.values().length];
	public static int expansions;
	public static int raids;
	public static int extractions;
	//ordinal of the furthest biome that can be raided
	public static int unlocked;
	//the class is chosen when the camp is founded, and stays for good
	public static boolean founded;
	public static HeroClass heroClass = HeroClass.WARRIOR;

	//level of each of them, 0 if there's nothing yet
	public static int[] buildings = new int[CampBuilding.values().length];
	//the smith only has the strength for one attempt between raids
	public static boolean forgeUsed;
	//in percents, how much more likely the next attempt is to work after failures: of the smith, and of upgrade kits
	public static int forgeLuck;
	public static int kitLuck;
	public static ArrayList<CampTask> tasks = new ArrayList<>();
	//goods of each building that sells something
	private static ArrayList<ArrayList<Item>> stocks = emptyStocks();
	//traders get new goods after each raid
	public static boolean restock;

	//raids to choose from. New ones come after each raid
	public static ArrayList<RaidOffer> offers = new ArrayList<>();

	public static boolean[] trophies = new boolean[Trophy.values().length];
	//gear from raids that ended in death, which enemies may be found with
	public static ArrayList<Item> lost = new ArrayList<>();

	//pieces of the cipher that opens the door to the surface, one from the boss of each biome
	public static boolean[] cipher = new boolean[Biome.values().length];
	private static int[] digits = new int[Biome.values().length];
	//whether the door was opened. The game goes on after that
	public static boolean surfaced;

	//lost raids since the last successful one
	public static int deathStreak;

	//returns in a row, which pay more with each one until a death
	public static int streak;
	public static final float STREAK_GOLD = 0.05f;
	public static final int STREAK_LIMIT = 5;

	//eaten before the next raid, or null
	public static Meal meal;
	//the latest raids, newest first
	public static ArrayList<RaidRecord> journal = new ArrayList<>();
	private static final int MAX_RECORDS = 30;

	//seed of the last raid that ended, so that the same raid can never pay out twice
	public static long settledSeed;

	//what was taken on the last raid: names, kinds, amounts and slots in worn, which are -1 for the pack
	private static String[] setNames = new String[0];
	private static Class<?>[] setKinds = new Class<?>[0];
	private static int[] setAmounts = new int[0];
	private static int[] setSlots = new int[0];
	//how many of each kind weren't seen in the loot yet
	private static int[] setLeft;

	//order of the stash and the pack
	public static boolean byPower;

	private static void reset(){
		setNames = new String[0];
		setKinds = new Class<?>[0];
		setAmounts = new int[0];
		setSlots = new int[0];
		setLeft = null;
		byPower = false;
		stash = new ArrayList<>();
		pack = new ArrayList<>();
		worn = new Item[WORN_SLOTS];
		bags = new ArrayList<>();
		gold = xp = expansions = raids = extractions = unlocked = deathStreak = forgeLuck = kitLuck = streak = 0;
		meal = null;
		journal = new ArrayList<>();
		ranks = new int[CampSkill.values().length];
		buildings = new int[CampBuilding.values().length];
		tasks = new ArrayList<>();
		stocks = emptyStocks();
		offers = new ArrayList<>();
		trophies = new boolean[Trophy.values().length];
		lost = new ArrayList<>();
		cipher = new boolean[Biome.values().length];
		for (int i = 0; i < digits.length; i++) digits[i] = Random.Int( 10 );
		surfaced = false;
		founded = restock = forgeUsed = false;
		heroClass = HeroClass.WARRIOR;
		settledSeed = -1;
	}

	/** Starts over with an empty camp. */
	public static void startOver(){
		reset();
		save();
		Dungeon.deleteGame( Raid.SLOT, true );
	}

	public static int trophiesOwned(){
		int owned = 0;
		for (boolean t : trophies) if (t) owned++;
		return owned;
	}

	public static boolean canOpenDoor(){
		for (boolean piece : cipher) if (!piece) return false;
		return true;
	}

	/** Like 7 _ 3 _ _, with what is known so far. */
	public static String cipherText(){
		String text = "";
		for (int i = 0; i < cipher.length; i++) text += (i > 0 ? " " : "") + (cipher[i] ? digits[i] : "?");
		return text;
	}

	public static void makeOffers(){
		if (offers.isEmpty()) offers = RaidOffer.forCamp( unlocked, raids, extractions );
	}

	public static void record( RaidRecord record ){
		journal.add( 0, record );
		while (journal.size() > MAX_RECORDS) journal.remove( journal.size()-1 );
	}

	// *** Level and skills ***

	//total camp xp needed to reach a level: 0, 50, 125, 225, 350...
	public static int xpForLevel( int level ){
		return 25 * (level-1) * (level+2) / 2;
	}

	public static int maxLevel(){
		return CampSkill.totalRanks() + 1;
	}

	public static int level(){
		int level = 1;
		while (level < maxLevel() && xp >= xpForLevel(level+1)) level++;
		return level;
	}

	public static int rank( CampSkill skill ){
		return ranks[skill.ordinal()];
	}

	public static int skillPoints(){
		int points = level() - 1;
		for (int r : ranks) points -= r;
		return points;
	}

	public static boolean canBuySkill( CampSkill skill ){
		return skillPoints() > 0 && rank(skill) < skill.maxRank && skill.available();
	}

	public static boolean buySkill( CampSkill skill ){
		if (!canBuySkill(skill)) return false;
		ranks[skill.ordinal()]++;
		return true;
	}

	// *** Storage ***

	public static int stashSize(){
		return BASE_STASH + EXPANSION_SLOTS*(expansions + rank(CampSkill.PACKING))
				+ (Trophy.STATUE.owned() ? Trophy.SLOTS : 0);
	}

	public static int packSize(){
		return PACK_SIZE;
	}

	/** New empty bags of every kind that comes along on the next raid. */
	public static ArrayList<Bag> ownedBags(){
		ArrayList<Bag> owned = new ArrayList<>();
		owned.add( new VelvetPouch() );
		for (Class<? extends Bag> kind : bags){
			if (kind != VelvetPouch.class) owned.add( Reflection.newInstance( kind ) );
		}
		return owned;
	}

	/** How many slots of the backpack these things take. What goes into a bag takes none. */
	public static int slotsUsed( ArrayList<Item> list ){
		ArrayList<Bag> owned = ownedBags();
		int used = 0;
		for (Item item : list){
			boolean bagged = false;
			for (Bag bag : owned){
				if (bag.items.size() < bag.capacity() && bag.canHold( item )){
					//only counted, the thing stays where it is
					bag.items.add( item );
					bagged = true;
					break;
				}
			}
			if (!bagged) used++;
		}
		return used;
	}

	private static boolean fitsPack( Item item ){
		if (item.stackable){
			for (Item other : pack){
				if (item.isSimilar(other)) return true;
			}
		}
		ArrayList<Item> after = new ArrayList<>( pack );
		after.add( item );
		return slotsUsed( after ) <= packSize();
	}

	public static boolean canExpand(){
		return expansions < MAX_EXPANSIONS;
	}

	public static int expansionCost(){
		return 200 * (expansions+1);
	}

	public static boolean expandStash(){
		if (!canExpand() || gold < expansionCost()) return false;
		gold -= expansionCost();
		expansions++;
		return true;
	}

	//loot can overfill the pack when returning, it only has to fit before leaving again
	public static boolean packOverfull(){
		return slotsUsed( pack ) > packSize();
	}

	public static void addTo( ArrayList<Item> list, Item item ){
		if (item.stackable){
			for (Item other : list){
				if (other != item && item.isSimilar(other)){
					other.merge(item);
					return;
				}
			}
		}
		list.add(item);
		Collections.sort(list, Item.itemComparator);
	}

	private static boolean fits( ArrayList<Item> list, int size, Item item ){
		if (list.size() < size) return true;
		if (item.stackable){
			for (Item other : list){
				if (item.isSimilar(other)) return true;
			}
		}
		return false;
	}

	private static void remove( Item item ){
		stash.remove(item);
		pack.remove(item);
		for (int i = 0; i < worn.length; i++){
			if (worn[i] == item) worn[i] = null;
		}
	}

	public static boolean toStash( Item item ){
		if (!fits(stash, stashSize(), item)) return false;
		remove(item);
		addTo(stash, item);
		return true;
	}

	public static boolean toPack( Item item ){
		if (secondTrinket( item ) || !fitsPack(item)) return false;
		remove(item);
		addTo(pack, item);
		return true;
	}

	// *** Order ***

	private static final Comparator<Item> BY_VALUE = (a, b) -> Integer.compare( b.value() / b.quantity(), a.value() / a.quantity() );
	private static final Comparator<Item> BY_LEVEL = (a, b) -> Integer.compare( b.trueLevel(), a.trueLevel() );
	private static final Comparator<Item> BY_NAME = (a, b) -> a.name().compareTo( b.name() );

	/** Puts things of the same kind together, or the most upgraded ones first. Item names have to be known. */
	public static void tidy(){
		Comparator<Item> order = byPower ?
				BY_LEVEL.thenComparing( Item.itemComparator ).thenComparing( BY_VALUE ).thenComparing( BY_NAME ) :
				Item.itemComparator.thenComparing( BY_VALUE ).thenComparing( BY_NAME );
		Collections.sort( stash, order );
		Collections.sort( pack, order );
	}

	// *** The last set ***

	/** Remembers what is worn and packed, to get the same things ready again later. */
	public static void rememberSet(){
		ArrayList<Item> items = new ArrayList<>();
		ArrayList<Integer> slots = new ArrayList<>();
		for (int i = 0; i < worn.length; i++){
			if (worn[i] == null) continue;
			items.add( worn[i] );
			slots.add( i );
		}
		for (Item item : pack){
			items.add( item );
			slots.add( -1 );
		}
		//going out with nothing is no set
		if (items.isEmpty()) return;
		int size = items.size();
		setNames = new String[size];
		setKinds = new Class<?>[size];
		setAmounts = new int[size];
		setSlots = new int[size];
		for (int i = 0; i < size; i++){
			setNames[i] = items.get( i ).name();
			setKinds[i] = items.get( i ).getClass();
			setAmounts[i] = items.get( i ).quantity();
			setSlots[i] = slots.get( i );
		}
	}

	public static boolean hasSet(){
		return setKinds.length > 0;
	}

	/** Gets the last set ready again from what the camp has, and returns names of what is missing. */
	public static ArrayList<String> restoreSet(){
		ArrayList<String> missing = new ArrayList<>();
		ArrayList<Item> used = new ArrayList<>();
		for (int i = 0; i < setKinds.length; i++){
			int slot = setSlots[i];
			if (slot == -1) continue;
			if (slot == ARTIFACT && !hasArtifactSlot()) slot = MISC;
			Item best = best( setKinds[i], used );
			if (best == null){
				missing.add( setNames[i] );
				continue;
			}
			used.add( best );
			if (worn[slot] == best) continue;
			Item old = worn[slot];
			ArrayList<Item> from = stash.contains( best ) ? stash : pack;
			remove( best );
			worn[slot] = best;
			if (old != null) addTo( from, old );
		}

		//loot makes room for what is needed
		for (Item item : new ArrayList<>( pack )) toStash( item );
		for (int i = 0; i < setKinds.length; i++){
			if (setSlots[i] != -1) continue;
			int needed = setAmounts[i];
			//some of it may have stayed because the stash is full
			for (Item item : pack) if (item.getClass() == setKinds[i] && !used.contains( item )){
				needed -= item.quantity();
				used.add( item );
			}
			while (needed > 0){
				Item item = best( setKinds[i], used );
				if (item == null || !stash.contains( item ) || secondTrinket( item ) || !fitsPack( item )) break;
				if (item.quantity() > needed){
					Item part = item.split( needed );
					if (part == null) break;
					addTo( pack, part );
					used.add( part );
					needed = 0;
				} else {
					needed -= item.quantity();
					toPack( item );
				}
				used.add( item );
			}
			if (needed > 0) missing.add( setAmounts[i] > 1 ? setNames[i] + " x" + needed : setNames[i] );
		}
		return missing;
	}

	private static Item best( Class<?> kind, ArrayList<Item> used ){
		Item best = null;
		ArrayList<Item> all = new ArrayList<>( Arrays.asList( worn ) );
		all.addAll( pack );
		all.addAll( stash );
		for (Item item : all){
			if (item == null || item.getClass() != kind || used.contains( item )) continue;
			if (best == null || item.trueLevel() > best.trueLevel()) best = item;
		}
		return best;
	}

	/** A copy of what is new since the raid began, or null. Meant to be called once for each item brought home. */
	static Item notInSet( Item item ){
		if (setLeft == null) setLeft = setAmounts.clone();
		int fresh = item.quantity();
		for (int i = 0; i < setKinds.length; i++){
			if (setKinds[i] != item.getClass()) continue;
			int known = Math.min( fresh, setLeft[i] );
			setLeft[i] -= known;
			fresh -= known;
		}
		if (fresh <= 0) return null;
		Item copy = item.duplicate();
		copy.quantity( fresh );
		return copy;
	}

	//rogues and clerics carry an artifact of their own, which leaves no room for another one there
	public static boolean hasArtifactSlot(){
		return heroClass != HeroClass.ROGUE && heroClass != HeroClass.CLERIC;
	}

	//only one of these can ever be found in a game, together they'd be far too strong
	public static boolean secondTrinket( Item item ){
		if (!(item instanceof Trinket)) return false;
		for (Item other : pack){
			if (other != item && other instanceof Trinket) return true;
		}
		return false;
	}

	public static boolean tooManyTrinkets(){
		for (Item item : pack){
			if (secondTrinket( item )) return true;
		}
		return false;
	}

	public static int slotFor( Item item ){
		if (item instanceof MissileWeapon)      return -1;
		if (item instanceof KindOfWeapon)       return WEAPON;
		if (item instanceof Armor)              return ARMOR;
		if (item instanceof Artifact && !hasArtifactSlot()) return MISC;
		if (item instanceof Artifact)           return worn[ARTIFACT] == null || worn[MISC] != null ? ARTIFACT : MISC;
		if (item instanceof Ring)               return worn[RING] == null || worn[MISC] != null ? RING : MISC;
		return -1;
	}

	public static boolean isWorn( Item item ){
		for (Item i : worn) if (i == item) return true;
		return false;
	}

	//the item it replaces takes its place, so this can never run out of room
	public static boolean equip( Item item ){
		int slot = slotFor(item);
		if (slot == -1 || isWorn(item)) return false;
		if (item instanceof Artifact){
			for (Item other : worn){
				if (other != null && other.getClass() == item.getClass()) return false;
			}
		}
		ArrayList<Item> from = stash.contains(item) ? stash : pack;
		Item old = worn[slot];
		remove(item);
		worn[slot] = item;
		if (old != null) addTo(from, old);
		return true;
	}

	public static void discard( Item item ){
		remove(item);
	}

	// *** Buildings ***

	/** Builds it, or improves what is already there. */
	public static boolean build( CampBuilding building ){
		if (building.maxed() || gold < building.cost()) return false;
		gold -= building.cost();
		buildings[building.ordinal()]++;
		if (building == CampBuilding.BOARD) fillBoard();
		//the bigger stall is filled right away
		if (building.isShop())              fillStock( building );
		return true;
	}

	public static int taskSlots(){
		return CampBuilding.BOARD.built() ? BASE_TASKS + CampBuilding.BOARD.level() : 0;
	}

	private static void fillBoard(){
		while (tasks.size() < taskSlots()) tasks.add( CampTask.random( tasks ) );
	}

	/** Counts a raid towards the tasks, pays for the ones it completed and replaces them. */
	public static void countTasks( Raid.Result result ){
		if (!CampBuilding.BOARD.built()) return;
		for (CampTask task : new ArrayList<>( tasks )){
			task.count( result );
			if (task.done()){
				xp += task.xp;
				gold += task.gold;
				//nothing is turned away, even if the stash is full
				if (task.prize != null) addTo( stash, task.prize );
				result.tasks.add( task );
				tasks.remove( task );
			}
		}
		fillBoard();
	}

	public static void sell( Item item ){
		if (!CampBuilding.TRADER.built()) return;
		gold += Math.max(0, item.value());
		remove(item);
	}

	private static ArrayList<ArrayList<Item>> emptyStocks(){
		ArrayList<ArrayList<Item>> empty = new ArrayList<>();
		for (CampBuilding b : CampBuilding.values()) empty.add( new ArrayList<>() );
		return empty;
	}

	public static ArrayList<Item> stock( CampBuilding shop ){
		return stocks.get( shop.ordinal() );
	}

	public static int price( Item item ){
		if (item instanceof EvacuationScroll) return EvacuationScroll.price();
		if (item instanceof UpgradeKit || item instanceof ProtectionScroll) return item.value() * 4;
		if (item instanceof Ankh) return 2*EvacuationScroll.price();
		return Math.max( 10, item.value() * 5 * (2+unlocked) / 2 );
	}

	public static boolean buy( CampBuilding shop, Item item ){
		if (!stock(shop).contains(item) || gold < price(item) || !fits(stash, stashSize(), item)) return false;
		gold -= price(item);
		stock(shop).remove(item);
		addTo(stash, item);
		return true;
	}

	/** Needs a hero and item looks to exist, so only the camp screen can call this. */
	public static void restockIfNeeded(){
		if (!restock) return;
		restock = false;
		for (CampBuilding b : CampBuilding.values()) if (b.isShop() && b.built()) fillStock( b );
	}

	private static void fillStock( CampBuilding shop ){
		ArrayList<Item> stock = stock( shop );
		int level = shop.level();
		stock.clear();
		Generator.fullReset();

		switch (shop){
			case TRADER: default:
				stock.add( new PotionOfHealing() );
				stock.add( Generator.randomUsingDefaults( Generator.Category.SCROLL ) );
				stock.add( Generator.randomUsingDefaults( Random.Int(2) == 0 ? Generator.Category.WAND : Generator.Category.RING ) );
				stock.add( Junk.random() );
				stock.add( Junk.food() );
				if (Random.Int(3) == 0) stock.add( new ScrollOfUpgrade() );
				if (level > 1){
					stock.add( Generator.randomUsingDefaults( Generator.Category.SCROLL ) );
					stock.add( Generator.randomUsingDefaults( Generator.Category.RING ) );
				}
				if (level > 2){
					stock.add( new ScrollOfUpgrade() );
					stock.add( Generator.randomUsingDefaults( Generator.Category.WAND ) );
				}
				if (Random.Int(5) < level) stock.add( new EvacuationScroll() );
				if (Random.Int(2) == 0) stock.add( new Torch() );
				if (Random.Int(8) < level) stock.add( new Ankh() );
				break;

			case ARMORER:
				for (int i = 0; i < 1 + level; i++){
					stock.add( Generator.randomWeapon( unlocked, true ) );
					if (i > 0) stock.add( Generator.randomArmor( unlocked ) );
				}
				stock.add( Junk.weapon() );
				//better stalls have better goods
				for (Item item : stock) if (Random.Int(4) < level) item.upgrade();
				stock.add( Generator.randomMissile( unlocked, true ) );
				stock.add( new UpgradeKit.Tape() );
				if (level > 1) stock.add( new UpgradeKit.Glue() );
				if (level > 1 && Random.Int(2) == 0) stock.add( new ProtectionScroll() );
				if (level > 2 && Random.Int(3) == 0) stock.add( new UpgradeKit.GoldenWrench() );
				break;

			case CHEMIST:
				stock.add( new PotionOfHealing() );
				for (int i = 0; i < 1 + level; i++) stock.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
				stock.add( Generator.randomUsingDefaults( Generator.Category.SEED ) );
				stock.add( new Bomb() );
				stock.add( Random.Int(2) == 0 ? new Moonshine() : new SmellySock() );
				if (level > 1){
					stock.add( new PotionOfHealing() );
					stock.add( Generator.randomUsingDefaults( Generator.Category.STONE ) );
				}
				if (level > 2) stock.add( Random.Int(3) == 0 ? new PotionOfStrength() : new PotionOfExperience() );
				break;
		}

		for (Item item : stock){
			item.cursed = false;
			if (item instanceof Weapon && ((Weapon)item).hasCurseEnchant()) ((Weapon)item).enchant( null );
			if (item instanceof Armor && ((Armor)item).hasCurseGlyph())     ((Armor)item).inscribe( null );
			item.identify( false );
		}
	}

	private static final int FORGE_LUCK_STEP = 10;

	//in percents, for each level of the forge
	public static int forgeChance(){
		return Math.min( 100, 40 + 10*CampBuilding.FORGE.level() + forgeLuck );
	}

	//most of the attempts of a simple forge fail, so they can't cost too much
	public static int forgeCost( Item item ){
		return 150 * (Math.max( 0, item.trueLevel() ) + 1);
	}

	public static boolean canForge( Item item ){
		return CampBuilding.FORGE.built() && !forgeUsed && item.isUpgradable() && !(item instanceof Artifact);
	}

	/** Uses up the smith's only attempt until the next raid. A failure doesn't harm the item. */
	public static boolean forge( Item item ){
		if (!canForge(item) || gold < forgeCost(item)) return false;
		gold -= forgeCost(item);
		forgeUsed = true;
		if (Random.Int( 100 ) >= forgeChance()){
			forgeLuck += FORGE_LUCK_STEP;
			return false;
		}
		forgeLuck = 0;
		improve( item );
		return true;
	}

	//upgrades can wash off enchantments, but a paid smith is careful
	static void improve( Item item ){
		if (item instanceof Weapon){
			Weapon.Enchantment ench = ((Weapon)item).enchantment;
			item.upgrade();
			if (ench != null && !ench.curse()) ((Weapon)item).enchant( ench );
		} else if (item instanceof Armor){
			Armor.Glyph glyph = ((Armor)item).glyph;
			item.upgrade();
			if (glyph != null && !glyph.curse()) ((Armor)item).inscribe( glyph );
		} else {
			item.upgrade();
		}
	}

	// *** Saving ***

	private static final String STASH       = "stash";
	private static final String PACK        = "pack";
	private static final String WORN        = "worn";
	private static final String GOLD        = "gold";
	private static final String XP          = "xp";
	private static final String RANK        = "rank_";
	private static final String EXPANSIONS  = "expansions";
	private static final String RAIDS       = "raids";
	private static final String EXTRACTIONS = "extractions";
	private static final String UNLOCKED    = "unlocked";
	private static final String HERO_CLASS  = "hero_class";
	private static final String OFFERS      = "offers";
	private static final String TROPHY      = "trophy_";
	private static final String LOST        = "lost";
	private static final String CIPHER      = "cipher";
	private static final String RETURNS     = "returns";
	private static final String MEAL        = "meal";
	private static final String DIGITS      = "cipher_digits";
	private static final String SURFACED    = "surfaced";
	private static final String FOUNDED     = "founded";
	//camps from before buildings had levels only have this
	private static final String BUILT       = "built_";
	private static final String BUILDING    = "building_";
	private static final String FORGE_USED  = "forge_used";
	private static final String FORGE_LUCK  = "forge_luck";
	private static final String KIT_LUCK    = "kit_luck";
	private static final String TASK_LIST   = "tasks";
	private static final String STOCK       = "stock";
	private static final String RESTOCK     = "restock";
	private static final String STREAK      = "death_streak";
	private static final String JOURNAL     = "journal";
	private static final String SETTLED     = "settled_seed";
	private static final String SET_NAMES   = "set_names";
	private static final String SET_KINDS   = "set_kinds";
	private static final String SET_AMOUNTS = "set_amounts";
	private static final String BAGS        = "bags";
	private static final String SET_SLOTS   = "set_slots";
	private static final String BY_POWER    = "by_power";

	public static float streakBonus(){
		return STREAK_GOLD * Math.min( streak, STREAK_LIMIT );
	}

	/** Puts a meal on, giving the money back for one that wasn't eaten yet. */
	public static boolean cook( Meal chosen ){
		int cost = meal == null ? Meal.price() : 0;
		if (chosen == meal || gold < cost) return false;
		gold -= cost;
		meal = chosen;
		return true;
	}

	public static void save(){
		Bundle bundle = new Bundle();
		bundle.put( STASH, stash );
		bundle.put( PACK, pack );
		for (int i = 0; i < worn.length; i++){
			if (worn[i] != null) bundle.put( WORN + i, worn[i] );
		}
		bundle.put( GOLD, gold );
		bundle.put( XP, xp );
		for (CampSkill s : CampSkill.values()){
			bundle.put( RANK + s.name(), rank(s) );
		}
		bundle.put( EXPANSIONS, expansions );
		bundle.put( RAIDS, raids );
		bundle.put( EXTRACTIONS, extractions );
		bundle.put( UNLOCKED, unlocked );
		bundle.put( HERO_CLASS, heroClass );
		bundle.put( OFFERS, offers );
		for (Trophy t : Trophy.values()){
			bundle.put( TROPHY + t.name(), t.owned() );
		}
		bundle.put( LOST, lost );
		bundle.put( CIPHER, cipher );
		bundle.put( DIGITS, digits );
		bundle.put( SURFACED, surfaced );
		bundle.put( FOUNDED, founded );
		for (CampBuilding b : CampBuilding.values()){
			bundle.put( BUILDING + b.name(), b.level() );
			bundle.put( STOCK + "_" + b.name(), stock( b ) );
		}
		bundle.put( TASK_LIST, tasks );
		bundle.put( FORGE_USED, forgeUsed );
		bundle.put( FORGE_LUCK, forgeLuck );
		bundle.put( KIT_LUCK, kitLuck );
		bundle.put( RESTOCK, restock );
		bundle.put( STREAK, deathStreak );
		bundle.put( RETURNS, streak );
		if (meal != null) bundle.put( MEAL, meal );
		bundle.put( JOURNAL, journal );
		bundle.put( SETTLED, settledSeed );
		bundle.put( SET_NAMES, setNames );
		bundle.put( SET_KINDS, setKinds );
		bundle.put( SET_AMOUNTS, setAmounts );
		bundle.put( SET_SLOTS, setSlots );
		bundle.put( BY_POWER, byPower );
		bundle.put( BAGS, bags.toArray( new Class<?>[0] ) );

		try {
			FileUtils.bundleToFile( FILE, bundle );
			FileUtils.bundleToFile( BACKUP_FILE, bundle );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	//items get fresh instances here, so potions, scrolls and rings take on the looks of the current raid
	public static void load(){
		reset();
		if (!FileUtils.fileExists(FILE) && !FileUtils.fileExists(BACKUP_FILE)) return;

		try {
			restore( FileUtils.bundleFromFile( FILE ) );
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException(e);
			reset();
			try {
				restore( FileUtils.bundleFromFile( BACKUP_FILE ) );
			} catch (IOException e2) {
				//going on with an empty camp would overwrite the player's stash
				throw new RuntimeException("camp save could not be read", e2);
			}
		}
	}

	private static void restore( Bundle bundle ){
		for (Bundlable b : bundle.getCollection( STASH )) if (b != null) stash.add( (Item)b );
		for (Bundlable b : bundle.getCollection( PACK ))  if (b != null) pack.add( (Item)b );
		for (int i = 0; i < worn.length; i++){
			if (bundle.contains( WORN + i )) worn[i] = (Item)bundle.get( WORN + i );
		}
		gold = bundle.getInt( GOLD );
		xp = bundle.getInt( XP );
		for (CampSkill s : CampSkill.values()){
			if (bundle.contains( RANK + s.name() )) ranks[s.ordinal()] = bundle.getInt( RANK + s.name() );
		}
		expansions = bundle.getInt( EXPANSIONS );
		raids = bundle.getInt( RAIDS );
		extractions = bundle.getInt( EXTRACTIONS );
		unlocked = bundle.getInt( UNLOCKED );
		heroClass = bundle.getEnum( HERO_CLASS, HeroClass.class );
		//camps from before the class was permanent get to choose it once
		founded = bundle.getBoolean( FOUNDED );
		for (CampBuilding b : CampBuilding.values()){
			if (bundle.contains( BUILDING + b.name() )){
				buildings[b.ordinal()] = bundle.getInt( BUILDING + b.name() );
				for (Bundlable i : bundle.getCollection( STOCK + "_" + b.name() )) if (i != null) stock( b ).add( (Item)i );
			} else {
				buildings[b.ordinal()] = bundle.getBoolean( BUILT + b.name() ) ? 1 : 0;
			}
		}
		if (bundle.contains( TASK_LIST )){
			for (Bundlable b : bundle.getCollection( TASK_LIST )) if (b != null) tasks.add( (CampTask)b );
		}
		if (bundle.contains( OFFERS )){
			for (Bundlable b : bundle.getCollection( OFFERS ))    if (b != null) offers.add( (RaidOffer)b );
			for (Bundlable b : bundle.getCollection( LOST ))      if (b != null) lost.add( (Item)b );
			for (Trophy t : Trophy.values()){
				trophies[t.ordinal()] = bundle.getBoolean( TROPHY + t.name() );
			}
		}
		if (bundle.contains( STOCK )){
			for (Bundlable b : bundle.getCollection( STOCK ))     if (b != null) stock( CampBuilding.TRADER ).add( (Item)b );
		}
		forgeUsed = bundle.getBoolean( FORGE_USED );
		forgeLuck = bundle.getInt( FORGE_LUCK );
		kitLuck = bundle.getInt( KIT_LUCK );
		restock = bundle.getBoolean( RESTOCK );
		if (bundle.contains( CIPHER )){
			cipher = bundle.getBooleanArray( CIPHER );
			digits = bundle.getIntArray( DIGITS );
			surfaced = bundle.getBoolean( SURFACED );
		}
		deathStreak = bundle.getInt( STREAK );
		streak = bundle.getInt( RETURNS );
		meal = bundle.contains( MEAL ) ? bundle.getEnum( MEAL, Meal.class ) : null;
		if (bundle.contains( JOURNAL )){
			for (Bundlable b : bundle.getCollection( JOURNAL ))   if (b != null) journal.add( (RaidRecord)b );
		}
		settledSeed = bundle.getLong( SETTLED );
		if (bundle.contains( SET_KINDS )){
			setNames = bundle.getStringArray( SET_NAMES );
			setKinds = bundle.getClassArray( SET_KINDS );
			setAmounts = bundle.getIntArray( SET_AMOUNTS );
			setSlots = bundle.getIntArray( SET_SLOTS );
		}
		byPower = bundle.getBoolean( BY_POWER );
		//earlier versions let every class wear something there
		if (!hasArtifactSlot() && worn[ARTIFACT] != null){
			if (worn[MISC] == null) worn[MISC] = worn[ARTIFACT];
			else                    addTo( stash, worn[ARTIFACT] );
			worn[ARTIFACT] = null;
		}
		if (bundle.contains( BAGS )){
			for (Class<?> kind : bundle.getClassArray( BAGS )){
				if (kind != null) bags.add( kind.asSubclass( Bag.class ) );
			}
		}
	}
}
