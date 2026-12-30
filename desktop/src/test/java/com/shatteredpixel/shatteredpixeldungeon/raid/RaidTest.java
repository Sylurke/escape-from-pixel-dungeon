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

import com.shatteredpixel.shatteredpixeldungeon.raid.support.Support;
import com.shatteredpixel.shatteredpixeldungeon.raid.support.WndSupport;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3FileHandle;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopPlatformSupport;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Reflection;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/**
 * Plays raids in the real game, from the camp to the last floor and back, and checks what is kept and lost.
 * Needs a display (xvfb is enough). Run it with: NO_ANDROID=1 ./gradlew :desktop:raidTest
 */
public class RaidTest {

	private static File out;
	private static boolean landscape;
	//camp, raids, biomes or the name of a biome, so that they can run side by side
	//pictures for the shop: -Dstore=true, and -Denglish=true for the English ones
	private static final boolean STORE = Boolean.getBoolean( "store" );

	private static String part;
	private static String folder;

	public static void main( String[] args ) throws Exception {
		out = new File( args[0] );
		landscape = args.length > 1 && args[1].equals( "landscape" );
		part = args.length > 2 ? args[2] : "all";
		out.mkdirs();
		String base = args.length > 3 ? args[3] : java.nio.file.Files.createTempDirectory( "raidtest" ).toString() + "/";
		folder = base;

		Game.version = "test";
		Game.versionCode = 947;

		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		if (STORE) config.setWindowedMode( 1080, 1920 );
		else       config.setWindowedMode( landscape ? 1000 : 540, landscape ? 560 : 1000 );
		config.disableAudio( true );
		SPDSettings.set( new Lwjgl3Preferences( new Lwjgl3FileHandle( base + "settings.xml", Files.FileType.Absolute ) ) );
		FileUtils.setDefaultFileProperties( Files.FileType.Absolute, base );

		final Throwable[] failure = new Throwable[1];
		Thread.setDefaultUncaughtExceptionHandler( (t, e) -> { e.printStackTrace(); System.exit( 1 ); } );

		Thread test = new Thread( () -> {
			try {
				run();
				System.out.println( "ALL RAID CHECKS PASSED" );
			} catch (Throwable e) {
				e.printStackTrace();
				try { shot( "failure" ); } catch (Throwable ignored) {}
				failure[0] = e;
			}
			Runtime.getRuntime().halt( failure[0] == null ? 0 : 1 );
		} );
		test.setDaemon( true );

		PlatformSupport platform = new DesktopPlatformSupport(){
			@Override
			public void updateSystemUI() {}
		};
		new Lwjgl3Application( new ShatteredPixelDungeon( platform ){
			private boolean started;
			@Override
			public void render() {
				super.render();
				if (!started){ started = true; test.start(); }
			}
		}, config );
	}

	// *** The checks ***

	private static void run() throws Exception {
		onRender( () -> {
			Languages language = Boolean.getBoolean( "english" ) ? Languages.ENGLISH : Languages.POLISH;
			//LANG=xx checks the screens in another language
			if (System.getenv( "GAMELANG" ) != null) language = Languages.matchCode( System.getenv( "GAMELANG" ) );
			SPDSettings.language( language );
			Messages.setup( language );
			SPDSettings.intro( false );
			//phone layout
			SPDSettings.interfaceSize( 0 );
			SPDSettings.scale( STORE ? 8 : landscape ? 3 : 4 );
			for (int i = 1; i <= 5; i++) Document.INTROS.readPage( i );
			SPDSettings.version( Game.versionCode );
			ShatteredPixelDungeon.switchNoFade( TitleScene.class );
			return null;
		} );
		waitFor( "title", () -> Game.scene() instanceof TitleScene );
		Thread.sleep( 700 );
		shot( "01-title" );

		if (part.equals( "resume" )){
			resumeInNewProcess();
			return;
		}

		openCamp();
		check( Camp.stash.isEmpty() && Camp.level() == 1 && Camp.skillPoints() == 0, "a new camp is empty" );
		check( topWindow() != null && !Camp.founded, "a new camp asks for a class" );
		shot( "02-class" );
		select( 1 );
		shot( "02a-class-confirm" );
		select( 0 );
		check( Camp.founded && Camp.heroClass == HeroClass.MAGE && topWindow() == null, "the class is chosen for good" );
		openCamp();
		check( topWindow() == null && Camp.heroClass == HeroClass.MAGE, "and isn't asked for again" );
		check( Camp.xpForLevel(1) == 0 && Camp.xpForLevel(2) == 50 && Camp.xpForLevel(3) == 125, "camp level costs" );
		shot( "02-camp-new" );

		if (part.equals( "all" ) || part.equals( "camp" )){
			describeEverything();
			windows();
			buildings();
			oldSave();
			startOver();
		}
		if (part.equals( "all" ) || part.equals( "raids" )){
			onRender( () -> { Camp.xp = 130; Camp.expansions = 4; Camp.buySkill( CampSkill.VITALITY ); Camp.ranks[CampSkill.STRENGTH.ordinal()] = 1; ((CampScene)Game.scene()).changed(); return null; } );
			fullRaid();
			resumeAndGiveUp();
			fallingOnLastFloor();
		}
		if (part.equals( "all" ) || part.equals( "classes" )) classes();
		if (part.equals( "all" ) || part.equals( "gear" )){
			for (HeroClass cls : HeroClass.values()) loadout( cls );
			threat();
			death();
		}
		if (part.equals( "pictures" )) pictures();
		if (part.equals( "hold" )) holdAndDie();
		if (part.equals( "all" ) || part.equals( "restart" )) restart();
		if (part.equals( "all" ) || part.equals( "comfort" )) comfort();
		if (part.equals( "all" ) || part.equals( "perks" )) perks();
		if (part.equals( "all" ) || part.equals( "support" )) support();
		if (part.equals( "all" ) || part.equals( "events" )) events();
		if (part.equals( "all" ) || part.equals( "extras" )) extras();
		if (part.equals( "all" ) || part.equals( "gentle" )) gentle();
		//the about page has the links the store asks for
		if (part.equals( "all" ) || part.equals( "about" )){
			onRender( () -> { ShatteredPixelDungeon.switchNoFade( com.shatteredpixel.shatteredpixeldungeon.scenes.AboutScene.class ); return null; } );
			Thread.sleep( 2000 );
			shot( "80-about" );
			onRender( () -> {
				for (com.watabou.noosa.Gizmo g : membersOf( (com.watabou.noosa.Group) Game.scene() )){
					if (g instanceof com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane){
						((com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane) g).scrollTo( 0, 230 );
					}
				}
				return null;
			} );
			Thread.sleep( 500 );
			shot( "80a-about" );
		}
		if (part.equals( "all" ) || part.equals( "meetings" )) meetings();
		if (part.equals( "all" ) || part.equals( "finale" )){
			secretRooms();
			leaveEarly();
			finale();
		}
		if (part.equals( "all" ) || part.equals( "biomes" )) biomes( Biome.values() );
		for (Biome biome : Biome.values()) if (part.equals( biome.name() )) biomes( biome );
	}

	private static void biomes( Biome... biomes ) throws Exception {
		onRender( () -> {
			Camp.unlocked = biomes[0].ordinal();
			Camp.trophies = new boolean[Trophy.values().length];
			Camp.pack.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.ranks = new int[CampSkill.values().length];
			((CampScene)Game.scene()).changed();
			return null;
		} );
		HeroClass[] classes = HeroClass.values();
		for (Biome biome : biomes){
			check( biome.unlocked() && Camp.unlocked == biome.ordinal(), biome + " is open and the next one isn't" );
			//the shortest raid without a boss, and the longest one with it
			for (int run = 0; run < 2; run++){
				boolean longest = run == 1;
				int floors = longest ? Biome.MAX_FLOORS : Biome.MIN_FLOORS;
				HeroClass cls = classes[(biome.ordinal()*2 + run) % classes.length];
				int steps = Threat.of( biome ).steps;
				//between them, the runs go through every trait
				ArrayList<RaidTrait> traits = new ArrayList<>();
				for (int i = 0; i < (longest ? 3 : 1); i++) traits.add( RaidTrait.values()[(biome.ordinal()*4 + run + i) % RaidTrait.values().length] );
				System.out.println( biome + " " + floors + " traits " + traits );
				//a boss may have left one on the raid before
				onRender( () -> { Camp.trophies = new boolean[Trophy.values().length]; return null; } );
				depart( cls, new RaidOffer( biome, floors, traits ), longest );
				String what = biome + " " + floors + " " + cls;
				check( Dungeon.depth == biome.firstDepth && Raid.floor == 1, what + " starts on its first floor" );
				check( Dungeon.hero.lvl == biome.heroLevel && Dungeon.hero.STR == 10 + 2*biome.ordinal(), what + " hero fits the biome" );
				check( Dungeon.hero.HP == Dungeon.hero.HT && Dungeon.hero.HT == 20 + 5*(biome.heroLevel-1), what + " health " + Dungeon.hero.HT );
				check( Potion.getUnknown().size() == (longest ? 12 : 2) && Scroll.getUnknown().size() == (longest ? 12 : 2), what + " unknown potions " + Potion.getUnknown().size() + " scrolls " + Scroll.getUnknown().size() );
				check( Raid.threat.steps == steps, what + " threat " + Raid.threat.steps );
				check( (Dungeon.hero.belongings.weapon == null) == (cls != HeroClass.MAGE && cls != HeroClass.DUELIST) && Dungeon.hero.belongings.armor == null, what + " starts without plain gear" );
				boolean weapon = false, armor = false;
				for (Heap h : Dungeon.level.heaps.valueList()) for (Item item : h.items){
					weapon |= item.getClass() == cls.basicWeapon().getClass() && Dungeon.level.distance( h.pos, Dungeon.level.entrance() ) <= 1;
					armor |= item instanceof ClothArmor && Dungeon.level.distance( h.pos, Dungeon.level.entrance() ) <= 1;
				}
				check( (weapon || cls == HeroClass.MAGE || cls == HeroClass.DUELIST) && armor, what + " basic gear lies at the entrance" );
				if (longest) shot( "12-" + biome.name().toLowerCase() );

				if (biome != Biome.SEWERS){
					boolean up = onRender( () -> Dungeon.level.activateTransition( Dungeon.hero,
							Dungeon.level.getTransition( LevelTransition.Type.REGULAR_ENTRANCE ) ) );
					check( !up, what + " has no way back up" );
					waitFor( "message", () -> topWindow() != null );
					onRender( () -> { topWindow().hide(); return null; } );
				}

				int shops = 0;
				String depths = "";
				while (true){
					depths += Dungeon.depth + " ";
					int floor = Raid.floor;
					check( Dungeon.depth == Raid.depthOf( floor ), what + " depth of floor " + floor );
					check( Dungeon.bossLevel() == (longest && floor == floors), what + " boss only at the end" );
					boolean shop = false;
					for (Mob m : Dungeon.level.mobs) shop |= m instanceof Shopkeeper;
					if (shop && !Dungeon.bossLevel()){
						shops++;
					}
					for (Heap h : Dungeon.level.heaps.valueList()){
						for (Item item : h.items) if (item instanceof Key) check( ((Key)item).depth == floor, what + " key of floor " + ((Key)item).depth + " on " + floor );
					}
					//let the floor's enemies live and fight for a while
					onRender( () -> { Dungeon.hero.HP = Dungeon.hero.HT = 9999; Dungeon.hero.rest( true ); return null; } );
					Thread.sleep( 200 );
					check( Dungeon.hero.isAlive(), what + " survives" );
					if (Raid.onLastFloor()) break;
					descend();
					if (Raid.floor == 3) upAndDown( what );
				}
				System.out.println( what + " depths: " + depths );
				check( Raid.floor == floors && Statistics.deepestFloor == floors && shops == 0, what + " ends on its last floor, shops " + shops );
				for (int i = 1; i <= floors; i++) check( FileUtils.fileExists( GamesInProgress.depthFile( Raid.SLOT, i, 0 ) ), what + " saved floor " + i );
				check( Dungeon.LimitedDrops.UPGRADE_SCROLLS.count == (longest ? 7 : 2), what + " upgrades " + Dungeon.LimitedDrops.UPGRADE_SCROLLS.count );
				if (longest) boss( biome );

				int xp = Camp.xp;
				onRender( () -> { Raid.extract(); return null; } );
				check( Raid.lastResult.boss == longest && Raid.lastResult.items >= (longest ? 2 : 0), what + " boss prize" );
				onRender( () -> { ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
				waitFor( "camp", RaidTest::campReady );
				check( Camp.xp > xp, what + " gives camp xp" );
				System.out.println( what + " camp xp " + (Camp.xp - xp) );
				if (biome == Biome.SEWERS && !longest) shot( "13-unlocked" );
				if (biome == Biome.HALLS && longest) shot( "13-boss" );
				onRender( () -> { if (topWindow() != null) topWindow().hide(); return null; } );
			}
		}
		check( Camp.unlocked == Math.min( biomes[biomes.length-1].ordinal()+1, Biome.values().length-1 ), "the next biome opens" );
	}

	//floors of the same depth must stay separate places
	private static void upAndDown( String what ) throws Exception {
		int[] third = Dungeon.level.map.clone();
		onRender( () -> {
			LevelTransition up = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_ENTRANCE );
			Dungeon.hero.pos = up.cell();
			return Dungeon.level.activateTransition( Dungeon.hero, up );
		} );
		waitFor( "floor 2", () -> gameReady() && Raid.floor == 2 );
		check( !java.util.Arrays.equals( third, Dungeon.level.map ), what + " floor 2 is its own place" );
		check( Statistics.deepestFloor == 3, what + " deepest floor" );
		descend();
		check( third.length == Dungeon.level.map.length, what + " floor 3 is still there" );
	}

	//wakes the boss, then has it lose at once
	private static void boss( Biome biome ) throws Exception {
		//the warning about the boss waits to be read
		waitFor( "boss warning", () -> topWindow() instanceof com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage );
		onRender( () -> { topWindow().hide(); return null; } );
		onRender( () -> {
			if (Dungeon.level instanceof PrisonBossLevel)   ((PrisonBossLevel)Dungeon.level).progress();
			else                                            Dungeon.level.seal();
			//the pylons would have done this during the fight
			if (Dungeon.level instanceof CavesBossLevel) GameScene.add( Blob.seed( 0, 0, CavesBossLevel.PylonEnergy.class ) );
			return null;
		} );
		Thread.sleep( 800 );
		shot( "14-boss-" + biome.name().toLowerCase() );
		check( Dungeon.level.locked && !useExit() && topWindow() == null, biome + " boss blocks the exit" );
		boolean boss = false;
		for (Mob m : Dungeon.level.mobs) boss |= m.properties().contains( com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS );
		check( boss, biome + " boss is there" );
		onRender( () -> { Dungeon.level.unseal(); return null; } );
		check( !useExit(), biome + " exit asks first" );
		waitFor( "extract window", () -> topWindow() instanceof WndExtract );
	}

	//every item that can be found has to be readable, storable and wearable in the camp
	private static void describeEverything() throws Exception {
		int count = onRender( () -> {
			int n = 0;
			for (Generator.Category cat : Generator.Category.values()){
				for (Class<?> cls : cat.classes){
					Item item = (Item)Reflection.newInstance( cls );
					item.identify( false );
					check( item.info() != null && item.name() != null, "info of " + cls );
					item.value();
					if (Camp.slotFor( item ) != -1){
						Camp.stash.add( item );
						check( Camp.equip( item ) || item instanceof Artifact, "equip " + cls );
					}
					n++;
				}
			}
			((CampScene)Game.scene()).changed();
			Camp.stash.clear();
			Camp.pack.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			((CampScene)Game.scene()).changed();
			return n;
		} );
		System.out.println( "described " + count + " items" );
	}

	private static void windows() throws Exception {
		onRender( () -> { Camp.xp = 130; Camp.gold = 400; ((CampScene)Game.scene()).changed(); return null; } );
		check( Camp.level() == 3 && Camp.skillPoints() == 2, "levels give points" );
		onRender( () -> { ((CampScene)Game.scene()).addToFront( new WndCampSkills( (CampScene)Game.scene() ) ); return null; } );
		shot( "03-skills" );
		onRender( () -> { topWindow().hide(); return null; } );
		check( !Camp.buySkill( CampSkill.TOUGHNESS ), "the tree starts from its roots" );
		check( Camp.buySkill( CampSkill.VITALITY ) && !Camp.buySkill( CampSkill.TOUGHNESS ) && Camp.buySkill( CampSkill.VITALITY ), "buy skills" );
		check( CampSkill.TOUGHNESS.available() && !CampSkill.REGENERATION.available(), "ranks open the next skill" );
		check( !Camp.buySkill( CampSkill.VITALITY ), "no points left" );
		check( Camp.expandStash() && Camp.gold == 200, "expand stash" );
		check( Camp.stashSize() == 15, "bigger stash" );
		onRender( () -> { ((CampScene)Game.scene()).changed(); return null; } );
	}

	private static void buildings() throws Exception {
		onRender( () -> { Camp.gold = 99; ((CampScene)Game.scene()).changed(); return null; } );
		visit( CampBuilding.FORGE );
		shot( "03a-not-built" );
		onRender( () -> { topWindow().hide(); return null; } );
		Item sword = new Sword();
		check( !Camp.build( CampBuilding.BOARD ) && !Camp.canForge( sword ), "buildings cost gold" );
		onRender( () -> { ((CampScene)Game.scene()).addToFront( new WndCampItem( (CampScene)Game.scene(), sword ) ); return null; } );
		shot( "03b-item-no-trader" );
		onRender( () -> { topWindow().hide(); return null; } );

		//each level of the camp has its own look
		int spent = 0;
		for (int level = 1; level <= CampBuilding.FORGE.maxLevel(); level++){
			for (CampBuilding b : CampBuilding.values()) if (!b.maxed()) spent += b.cost();
			int up = level;
			onRender( () -> {
				Camp.gold = 100000;
				for (CampBuilding b : CampBuilding.values()){
					boolean maxed = b.maxed();
					check( Camp.build( b ) != maxed && b.level() == Math.min( up, b.maxLevel() ), "build " + b );
					check( !(b.title() + b.desc() + (b.maxed() ? "" : b.nextDesc())).contains( "!!!" ), "text of " + b );
				}
				Camp.gold = 1234;
				((CampScene)Game.scene()).changed();
				return null;
			} );
			check( Camp.tasks.size() == Math.min( 2 + up, 5 ) && Camp.forgeChance() == 40 + 10*up, "level " + up + " works" );
			shot( "03c-camp-level-" + up );
		}
		System.out.println( "all buildings cost " + spent );
		openCamp();
		for (CampBuilding b : CampBuilding.values()) check( b.maxed() && Camp.stock( b ).isEmpty() != b.isShop(), "buildings and goods are saved: " + b );
		for (CampBuilding b : CampBuilding.values()) for (Item item : Camp.stock( b )) check( item.isIdentified(), "goods are known: " + item );
		check( Camp.tasks.size() == 5, "so are tasks" );
		onRender( () -> { Camp.tasks.get( 0 ).prize = UpgradeKit.any(); Camp.addTo( Camp.stash, new Sword() ); Camp.addTo( Camp.stash, new LeatherArmor().upgrade( 2 ) ); return null; } );
		for (CampBuilding b : CampBuilding.values()){
			visit( b );
			shot( "03d-" + b.name().toLowerCase() );
			onRender( () -> { topWindow().hide(); return null; } );
		}
		onRender( () -> { Camp.stash.clear(); invoke( "showDoor" ); return null; } );
		shot( "03e-door" );
		onRender( () -> { topWindow().hide(); return null; } );

		//stock of every kind has to work for every biome
		onRender( () -> {
			for (int i = 0; i < 200; i++){
				Camp.unlocked = i % 5;
				Camp.restock = true;
				Camp.restockIfNeeded();
				for (CampBuilding b : CampBuilding.values()) for (Item item : Camp.stock( b )){
					check( Camp.price( item ) > item.value() && item.isIdentified() && !item.cursed, "price of " + item );
					check( !(item.name() + item.info()).contains( "!!!" ), item.info() );
				}
				ArrayList<CampTask> tasks = new ArrayList<>();
				while (tasks.size() < CampTask.Type.values().length) tasks.add( CampTask.random( tasks ) );
				for (CampTask t : tasks) check( t.target > 0 && !t.done() && !t.desc().contains( "!!!" ), "task " + t.type );
			}
			Camp.unlocked = 0;
			return null;
		} );
		onRender( () -> {
			Camp.gold = 5000;
			for (CampBuilding shop : CampBuilding.values()){
				if (!shop.isShop()) continue;
				int gold = Camp.gold;
				Item bought = Camp.stock( shop ).get( 0 );
				int price = Camp.price( bought );
				int size = Camp.stock( shop ).size();
				check( Camp.buy( shop, bought ) && Camp.gold == gold - price && find( Camp.stash, bought.getClass() ) != null && Camp.stock( shop ).size() == size-1, "buying at " + shop );
			}
			Camp.addTo( Camp.stash, sword );
			((Sword)sword).enchant( new com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing() );
			//one attempt between raids, more likely after each failure
			int worked = 0, failed = 0;
			for (int i = 0; i < 300; i++){
				Camp.gold = 100000;
				Camp.forgeUsed = false;
				int before = sword.level(), chance = Camp.forgeChance(), cost = Camp.forgeCost( sword );
				check( cost == 150 * (before+1), "the smith costs " + cost );
				boolean success = Camp.forge( sword );
				check( Camp.gold == 100000 - cost && !Camp.canForge( sword ) && !Camp.forge( sword ), "one attempt" );
				check( sword.level() == before + (success ? 1 : 0), "a failure does no harm" );
				check( Camp.forgeChance() == (success ? 80 : Math.min( 100, chance+10 )), "chance after it " + Camp.forgeChance() );
				if (success) worked++; else failed++;
			}
			System.out.println( "smith: " + worked + " worked, " + failed + " failed" );
			check( worked > failed*3 && failed > 20 && ((Sword)sword).enchantment != null, "the smith has a chance, and is careful" );
			Camp.gold = 5000;
			int value = sword.value();
			Camp.sell( sword );
			check( Camp.gold == 5000 + value && !Camp.stash.contains( sword ), "selling" );
			Camp.gold = 0;

			//a raid that completes everything
			Raid.Result result = new Raid.Result();
			result.extracted = result.boss = true;
			result.kills = result.floors = result.gold = 99999;
			for (CampTask t : Camp.tasks) t.progress = t.target;
			ArrayList<CampTask> before = new ArrayList<>( Camp.tasks );
			int xp = Camp.xp;
			Camp.countTasks( result );
			check( result.tasks.equals( before ) && Camp.tasks.size() == 5 && Camp.gold > 0 && Camp.xp > xp, "tasks pay out and get replaced" );
			for (CampTask t : before) check( !Camp.tasks.contains( t ), "finished tasks are gone" );
			result.items = 7;
			result.xp = 100;
			result.levelUp = true;
			result.record = new RaidRecord( result );
			for (Item i : Camp.stash) result.loot.add( i.duplicate() );
			result.goldFound = result.gold - 40;
			Raid.lastResult = result;
			((CampScene)Game.scene()).changed();
			return null;
		} );
		openCamp();
		shot( "03f-result-tasks" );
		onRender( () -> {
			topWindow().hide();
			Camp.xp = 9999;
			Camp.ranks[CampSkill.ACCURACY.ordinal()] = 3;
			Camp.ranks[CampSkill.POWER.ordinal()] = 2;
			((CampScene)Game.scene()).changed();
			((CampScene)Game.scene()).addToFront( new WndCampSkills( (CampScene)Game.scene() ) );
			return null;
		} );
		check( Camp.level() == Camp.maxLevel(), "max level" );
		shot( "03g-tree" );
		onRender( () -> { topWindow().hide(); return null; } );
	}

	//as version 0.5 left it on a phone
	private static void oldSave() throws Exception {
		onRender( () -> {
			com.watabou.utils.Bundle old = new com.watabou.utils.Bundle();
			old.put( "gold", 777 );
			old.put( "xp", 300 );
			old.put( "unlocked", 1 );
			old.put( "hero_class", HeroClass.ROGUE );
			old.put( "founded", true );
			old.put( "stash", new ArrayList<Item>( java.util.Arrays.asList( new Sword().upgrade( 6 ), new PotionOfHealing() ) ) );
			old.put( "built_BOARD", true );
			old.put( "built_TRADER", true );
			old.put( "built_FORGE", false );
			old.put( "stock", new ArrayList<Item>( java.util.Arrays.asList( new PotionOfHealing() ) ) );
			ArrayList<CampTask> tasks = new ArrayList<>();
			for (int i = 0; i < 3; i++) tasks.add( CampTask.random( tasks ) );
			old.put( "tasks", tasks );
			FileUtils.bundleToFile( "camp.dat", old );
			return null;
		} );
		openCamp();
		check( Camp.gold == 777 && Camp.xp == 300 && Camp.unlocked == 1 && Camp.heroClass == HeroClass.ROGUE && Camp.stash.size() == 2 && Camp.tasks.size() == 3, "an old camp is still there" );
		check( CampBuilding.BOARD.level() == 1 && CampBuilding.TRADER.level() == 1 && !CampBuilding.FORGE.built() && !CampBuilding.CHEMIST.built(), "with its buildings" );
		check( Camp.stock( CampBuilding.TRADER ).size() == 1 && !Camp.canOpenDoor() && Camp.cipherText().equals( "? ? ? ? ?" ), "and a locked door" );
	}

	private static void startOver() throws Exception {
		onRender( () -> { invoke( "showClass" ); return null; } );
		shot( "03h-class" );
		select( 0 );
		shot( "03i-new-camp" );
		select( 1 );
		Thread.sleep( 500 );
		waitFor( "camp", RaidTest::campReady );
		check( !Camp.founded && Camp.gold == 0 && Camp.stash.isEmpty() && Camp.level() == 1 && !CampBuilding.FORGE.built() && topWindow() != null, "a new camp starts from nothing" );
		select( 0 );
		select( 0 );
		check( Camp.founded && Camp.heroClass == HeroClass.WARRIOR, "with a new class" );
	}

	private static void visit( CampBuilding building ) throws Exception {
		onRender( () -> { ((CampScene)Game.scene()).addToFront( new WndCampPlace( (CampScene)Game.scene(), building ) ); return null; } );
	}

	private static void invoke( String method ) throws Exception {
		java.lang.reflect.Method m = CampScene.class.getDeclaredMethod( method );
		m.setAccessible( true );
		m.invoke( Game.scene() );
	}

	//picks an option of the window on top, as a tap would
	private static void select( int index ) throws Exception {
		onRender( () -> {
			Window w = topWindow();
			java.lang.reflect.Method m = com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions.class.getDeclaredMethod( "onSelect", int.class );
			m.setAccessible( true );
			w.hide();
			m.invoke( w, index );
			return null;
		} );
	}

	private static void fullRaid() throws Exception {
		HashSet<Integer> lengths = new HashSet<>();
		for (int i = 0; i < 6; i++){
			depart( HeroClass.WARRIOR, Biome.SEWERS );
			lengths.add( Raid.floors );
			check( Raid.floors >= 5 && Raid.floors <= 15 && Dungeon.depth == 1, "raid length " + Raid.floors );
			onRender( () -> { Raid.floors = 5; Raid.hasBoss = false; return null; } );
			check( Dungeon.hero.lvl == 1 && Dungeon.hero.HT == 23 && Dungeon.hero.HP == 23 && Dungeon.hero.STR == 11, "skills apply to a fresh hero" );
			if (i == 0) shot( "04-raid" );

			for (int d = 1; d < Raid.floors; d++) descend();
			check( Raid.onLastFloor() && Dungeon.depth == 4, "last floor" );

			int before = Camp.extractions;
			int xp = Camp.xp;
			int gold = Camp.gold + 77 + Math.round( 77 * (Raid.threat.gold() + Camp.streakBonus()) );
			onRender( () -> {
				new Sword().upgrade( 2 ).collect();
				new ScrollOfUpgrade().collect();
				new CorpseDust().collect();
				Dungeon.gold = 77;
				Dungeon.hero.lvl = 5;
				Dungeon.hero.belongings.weapon = (KindOfWeapon)new Sword().upgrade();
				return null;
			} );
			useExit();
			waitFor( "extract window", () -> topWindow() instanceof WndExtract );
			if (i == 0) shot( "05-extract" );
			onRender( () -> { WndExtract w = (WndExtract)topWindow(); w.hide(); w.onSelect( 0 ); return null; } );
			waitFor( "camp", RaidTest::campReady );
			if (i == 0) shot( "06-result" );
			onRender( () -> { if (topWindow() != null) topWindow().hide(); return null; } );

			check( Camp.extractions == before+1 && Camp.gold == gold, "extraction counted" );
			check( Camp.xp == xp + Math.round( 1.25f*(8*5 + 3*4) ), "camp xp" );
			check( !GamesInProgress.gameExists( Raid.SLOT ), "raid save deleted" );
			check( find( Camp.pack, Sword.class ) != null && find( Camp.pack, Sword.class ).level() == 2, "sword kept with its upgrades" );
			check( find( Camp.pack, ScrollOfUpgrade.class ) != null, "scroll kept" );
			check( find( Camp.pack, CorpseDust.class ) == null, "quest item left behind" );
			check( Camp.worn[Camp.WEAPON] != null && Camp.worn[Camp.WEAPON].level() == 1, "weapon stays in hand" );
			check( Camp.worn[Camp.ARMOR] == null && find( Camp.pack, com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal.class ) == null, "class items not kept" );
			if (i == 0){
				gear();
				shot( "07-camp-loot" );
				onRender( () -> { CampScene c = (CampScene)Game.scene(); c.addToFront( new WndCampItem( c, find( Camp.pack, Sword.class ) ) ); return null; } );
				shot( "07b-item" );
				onRender( () -> { topWindow().hide(); return null; } );
				//through the same button the player uses
				onRender( () -> { invoke( "chooseRaid" ); return null; } );
				shot( "07c-biome" );
				onRender( () -> { topWindow().hide(); return null; } );
			}

			onRender( () -> {
				for (Item item : new ArrayList<>( Camp.pack )) Camp.toStash( item );
				Camp.toStash( Camp.worn[Camp.WEAPON] );
				((CampScene)Game.scene()).changed();
				return null;
			} );
			check( Camp.pack.isEmpty() && Camp.worn[Camp.WEAPON] == null, "all stowed" );
		}
		check( find( Camp.stash, ScrollOfUpgrade.class ).quantity() == 6, "scrolls stack in the stash" );
		System.out.println( "raid lengths seen: " + lengths );
	}

	//a phone may end the game at any time once it's in the background, so this uses real processes
	private static void restart() throws Exception {
		String base = java.nio.file.Files.createTempDirectory( "restart" ).toString() + "/";
		for (int i = 1; i <= 3; i++){
			check( child( "hold", base ) == KILLED, "game killed during a raid, time " + i );
			check( child( "resume", base ) == KILLED, "raid resumed in a new process, time " + i );
			java.nio.file.Files.walk( new File( base ).toPath() ).sorted( java.util.Comparator.reverseOrder() ).forEach( p -> p.toFile().delete() );
			new File( base ).mkdirs();
		}
	}

	private static final int KILLED = 9;

	private static int child( String part, String base ) throws Exception {
		return new ProcessBuilder( System.getProperty( "java.home" ) + "/bin/java", "-cp", System.getProperty( "java.class.path" ),
				RaidTest.class.getName(), out.getPath() + "/" + part, landscape ? "landscape" : "portrait", part, base ).inheritIO().start().waitFor();
	}

	private static String raidState(){
		ArrayList<String> mobs = new ArrayList<>();
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) mobs.add( m.getClass().getSimpleName() + "@" + m.pos + ":" + m.HP );
		java.util.Collections.sort( mobs );
		String items = "";
		for (Item i : Dungeon.hero.belongings) items += i.getClass().getSimpleName() + i.quantity() + "+" + i.trueLevel() + " ";
		int ground = 0, seen = 0;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap h : Dungeon.level.heaps.valueList()) ground += h.pos * h.items.size();
		for (boolean b : Dungeon.level.visited) if (b) seen++;
		return Raid.biome + " " + Raid.floor + "/" + Raid.floors + " boss " + Raid.hasBoss + " seed " + Dungeon.seed + " pos " + Dungeon.hero.pos + " hp " + Dungeon.hero.HP + "/" + Dungeon.hero.HT
				+ " xp " + Dungeon.hero.lvl + ":" + Dungeon.hero.exp + " gold " + Dungeon.gold + " traits " + Raid.traits + " miniboss " + Raid.minibossFloor
				+ " items " + items + "ground " + ground + " seen " + seen + " mobs " + mobs;
	}

	private static void holdAndDie() throws Exception {
		depart( HeroClass.HUNTRESS, Biome.SEWERS, 7, true );
		descend();
		descend();
		onRender( () -> {
			new ScrollOfUpgrade().quantity( 3 ).collect();
			Dungeon.hero.HP -= 3;
			Dungeon.gold = 321;
			Dungeon.level.drop( new Sword(), Dungeon.hero.pos );
			return null;
		} );
		//walk somewhere, and leave in the middle of it
		onRender( () -> {
			int target = Dungeon.hero.pos;
			boolean[] pass = Dungeon.level.passable;
			com.watabou.utils.PathFinder.buildDistanceMap( Dungeon.hero.pos, pass );
			for (int i = 0; i < pass.length; i++) {
				int[] far = com.watabou.utils.PathFinder.distance;
				if (Dungeon.level.visited[i] && far[i] < Integer.MAX_VALUE && far[i] > far[target]) target = i;
			}
			check( Dungeon.hero.handle( target ), "somewhere to go" );
			Dungeon.hero.next();
			return null;
		} );
		Thread.sleep( 450 );
		onRender( () -> {
			//what Android calls when the app goes to the background
			Game.instance.pause();
			java.nio.file.Files.write( new File( folder + "expected.txt" ).toPath(), raidState().getBytes( "UTF-8" ) );
			Runtime.getRuntime().halt( KILLED );
			return null;
		} );
	}

	private static void resumeInNewProcess() throws Exception {
		openCamp();
		check( Raid.inProgress() && topWindow() != null, "the camp asks about the raid" );
		check( com.shatteredpixel.shatteredpixeldungeon.GamesInProgress.check( Raid.SLOT ).floor == 3, "and knows the floor" );
		shot( "08-raid-on-hold" );
		select( 0 );
		waitFor( "resumed", RaidTest::gameReady );
		String expected = new String( java.nio.file.Files.readAllBytes( new File( folder + "expected.txt" ).toPath() ), "UTF-8" );
		String actual = onRender( RaidTest::raidState );
		//the hero may see a little more than in the middle of a step
		check( actual.replaceFirst( " seen \\d+", "" ).equals( expected.replaceFirst( " seen \\d+", "" ) ), "the raid is as it was:\n" + expected + "\n" + actual );
		onRender( () -> { GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndGame() ); return null; } );
		shot( "08-menu" );
		onRender( () -> { topWindow().hide(); return null; } );
		descend();
		Runtime.getRuntime().halt( KILLED );
	}

	private static void resumeAndGiveUp() throws Exception {
		depart( HeroClass.ROGUE );
		descend();
		descend();
		int floors = Raid.floors;
		long seed = Dungeon.seed;
		int stash = Camp.stash.size();
		onRender( () -> { Dungeon.saveAll(); return null; } );
		openCamp();
		shot( "08-raid-on-hold" );
		check( Raid.inProgress() && Camp.stash.size() == stash, "raid on hold" );
		check( topWindow() != null, "the camp asks about the raid" );
		onRender( () -> { topWindow().hide(); return null; } );
		shot( "08a-raid-on-hold" );
		onRender( () -> {
			InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
			Dungeon.hero = null;
			Game.switchScene( InterlevelScene.class );
			return null;
		} );
		waitFor( "resumed", RaidTest::gameReady );
		check( Raid.active && Raid.floors == floors && Raid.floor == 3 && Dungeon.seed == seed && Dungeon.hero.HT == 23, "raid resumed as it was" );

		onRender( () -> { Dungeon.saveAll(); return null; } );
		openCamp();
		onRender( () -> { Raid.abandon(); return null; } );
		check( !Raid.inProgress() && Camp.stash.size() == stash, "raid given up" );
	}

	private static void fallingOnLastFloor() throws Exception {
		depart( HeroClass.WARRIOR );
		//through a hole, with an item that fell first
		onRender( () -> {
			Dungeon.dropToChasm( new ScrollOfUpgrade() );
			Dungeon.hero.HP = Dungeon.hero.HT = 200;
			Chasm.heroFall( Dungeon.hero.pos );
			return null;
		} );
		Thread.sleep( 500 );
		waitFor( "fell", () -> gameReady() && Raid.floor == 2 );
		check( Dungeon.droppedItems.get( 2 ) == null, "the item landed on the floor below" );
		while (!Raid.onLastFloor()) descend();
		int floor = Raid.floor;
		onRender( () -> {
			Dungeon.hero.HP = Dungeon.hero.HT = 200;
			Chasm.heroFall( Dungeon.hero.pos );
			return null;
		} );
		Thread.sleep( 500 );
		waitFor( "landed", RaidTest::gameReady );
		check( Raid.floor == floor && Raid.active, "falling on the last floor stays on it" );
		int heaps = Dungeon.level.heaps.size;
		onRender( () -> { Dungeon.dropToChasm( new Sword() ); return null; } );
		check( Dungeon.level.heaps.size >= heaps && (Dungeon.droppedItems.get( floor+1 ) == null), "items stay on the last floor" );
		onRender( () -> { Dungeon.saveAll(); return null; } );
		openCamp();
		onRender( () -> { Raid.abandon(); return null; } );
	}

	//every class has something of its own when it comes with nothing
	private static void classes() throws Exception {
		onRender( () -> { invoke( "showClass" ); return null; } );
		shot( "08b-class" );
		onRender( () -> { topWindow().hide(); Camp.stash.clear(); Camp.pack.clear(); Camp.worn = new Item[Camp.WORN_SLOTS]; ((CampScene)Game.scene()).changed(); return null; } );
		for (HeroClass cls : HeroClass.values()){
			check( !Raid.classRules( cls ).contains( "!!!" ), "rules of " + cls );
			depart( cls, Biome.SEWERS, 15, false );
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero = Dungeon.hero;
			check( Raid.staffRecharge() == (cls == HeroClass.MAGE ? 1.5f : 1f), cls + " on the first floor" );
			Mob rat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
			if (cls == HeroClass.WARRIOR) onRender( () -> {
				com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal.WarriorShield shield = hero.buff( com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal.WarriorShield.class );
				check( hero.belongings.armor == null && shield.maxShield() == 3, "the seal works without armor: " + shield.maxShield() );
				for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) m.destroy();
				int side = 0;
				for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[hero.pos+i] && Dungeon.level.passable[hero.pos+2*i] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( hero.pos+i ) == null) side = i;
				check( side != 0, "there's room for a rat" );
				rat.pos = hero.pos + side;
				GameScene.add( rat );
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( rat, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class, 100 );
				hero.HP = hero.HT/2 + 1;
				hero.damage( 2, hero );
				check( shield.coolingDown() && hero.shielding() > 0, "the shield came up" );
				hero.HP = hero.HT;
				Raid.reachedNewFloor();
				check( shield.coolingDown(), "half of the cooldown is left" );
				Raid.reachedNewFloor();
				check( !shield.coolingDown(), "and then none" );
				shield.recover( 1f );
				check( shield.iconTextDisplay().isEmpty() || hero.shielding() > 0, "nothing is saved up" );
				ClothArmor armor = new ClothArmor();
				hero.belongings.armor = armor;
				check( shield.maxShield() == 0, "armor without the seal has no shield" );
				armor.affixSeal( hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal.class ) );
				armor.activate( hero );
				check( shield.maxShield() == 5, "armor with the seal has a bigger one: " + shield.maxShield() );
				return null;
			} );
			if (cls == HeroClass.WARRIOR){
				check( Dungeon.level.distance( rat.pos, hero.pos ) == 1, "the rat is next to the warrior" );
				onRender( () -> { hero.spendAndNext( 1 ); return null; } );
				waitFor( "the seal to push the rat away", () -> Dungeon.level.distance( rat.pos, hero.pos ) > 1 );
			}
			if (cls == HeroClass.DUELIST) onRender( () -> {
				check( hero.belongings.weapon instanceof TrainingRapier && Dungeon.quickslot.getItem( 0 ) == hero.belongings.weapon, "the duelist is armed" );
				check( hero.belongings.weapon.max( 0 ) == 6 && !Raid.canKeep( hero.belongings.weapon ) && !Shopkeeper.canSell( hero.belongings.weapon ), "with something that stays hers" );
				check( hero.belongings.weapon.info() != null && !hero.belongings.weapon.info().contains( "!!!" ), hero.belongings.weapon.info() );
				GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem( null, hero.belongings.weapon ) );
				return null;
			} );
			if (cls == HeroClass.DUELIST){
				shot( "08c-rapier" );
				onRender( () -> { topWindow().hide(); return null; } );
			}
			if (cls == HeroClass.CLERIC) onRender( () -> {
				hero.HP = 1;
				Raid.healFromSpell( hero, 1 );
				check( hero.HP == 3, "spells heal" );
				for (int i = 0; i < 20; i++) Raid.healFromSpell( hero, 1 );
				check( hero.HP == 1 + Math.round( hero.HT*0.4f ) && Raid.limitHealing( hero, 10 ) == 0, "up to a limit: " + hero.HP );
				Raid.reachedNewFloor();
				Raid.healFromSpell( hero, 2 );
				check( hero.HP == 5 + Math.round( hero.HT*0.4f ), "which is new on each floor" );
				//through a real spell
				hero.HP = 1;
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWard.INSTANCE.onCast( (com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome)hero.belongings.artifact, hero );
				check( hero.HP == 3, "holy ward heals too" );
				hero.HP = hero.HT;
				return null;
			} );
			if (cls == HeroClass.HUNTRESS) onRender( () -> {
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow bow = hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow.class );
				HellGate gate = new HellGate();
				hero.belongings.thrownWeapon = bow.knockArrow();
				check( gate.defenseProc( hero, 100 ) == 35, "arrows barely hurt gates" );
				hero.belongings.thrownWeapon = null;
				check( gate.defenseProc( hero, 100 ) == 100, "other weapons do" );
				check( bow.arrows() == 12 && bow.canShoot() && bow.status().equals( "12" ), "a full quiver" );
				java.lang.reflect.Method use = bow.getClass().getDeclaredMethod( "useArrow" );
				use.setAccessible( true );
				for (int i = 0; i < 12; i++) use.invoke( bow );
				check( bow.arrows() == 0 && !bow.canShoot(), "that runs out" );
				bow.execute( hero, "SHOOT" );
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow.Quiver quiver = hero.buff( com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow.Quiver.class );
				for (int i = 0; i < 12; i++) quiver.act();
				check( bow.arrows() == 1, "arrows return: " + bow.arrows() );
				com.watabou.utils.Bundle saved = new com.watabou.utils.Bundle();
				saved.put( "bow", bow );
				check( ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow)saved.get( "bow" )).arrows() == 1, "and are saved" );
				Raid.reachedNewFloor();
				check( bow.arrows() == 5, "new floors give some: " + bow.arrows() );
				check( !bow.info().contains( "!!!" ), bow.info() );
				GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem( null, bow ) );
				return null;
			} );
			if (cls == HeroClass.HUNTRESS){
				shot( "08d-bow" );
				onRender( () -> { topWindow().hide(); return null; } );
			}
			if (cls == HeroClass.ROGUE) onRender( () -> {
				com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows cloak = (com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows)hero.belongings.artifact;
				cloak.directCharge( -2 );
				String before = cloak.status();
				Raid.foundSecret();
				check( !cloak.status().equals( before ), "secrets recharge the cloak: " + before + " " + cloak.status() );
				return null;
			} );
			if (cls == HeroClass.DUELIST) onRender( () -> {
				for (Raid.floor = 2; Raid.floor <= 7; Raid.floor++) Raid.reachedNewFloor();
				Raid.floor = 1;
				check( hero.belongings.weapon.level() == 2, "the rapier gets better: " + hero.belongings.weapon.level() );
				return null;
			} );
			if (cls == HeroClass.CLERIC) onRender( () -> {
				com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome tome = (com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome)hero.belongings.artifact;
				Raid.reachedNewFloor();
				String full = tome.status();
				tome.spendCharge( 1 );
				check( tome.status().equals( full ) && !Raid.hasFreeSpell(), "the first spell is free" );
				tome.spendCharge( 1 );
				check( !tome.status().equals( full ), "the second isn't" );
				return null;
			} );
			if (cls == HeroClass.MAGE) onRender( () -> {
				com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand wand = null;
				java.lang.reflect.Field f = MagesStaff.class.getDeclaredField( "wand" );
				f.setAccessible( true );
				wand = (com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand)f.get( hero.belongings.getItem( MagesStaff.class ) );
				wand.curCharges = 0;
				wand.partialCharge = 0;
				Raid.enemySlain( rat );
				Raid.enemySlain( rat );
				check( wand.curCharges == 1, "two kills give a charge" );
				Raid.floor = 15;
				check( Raid.staffRecharge() == 0.75f, "the staff is slower on deep floors" );
				Raid.floor = 1;
				return null;
			} );
			check( Raid.cloakTurns() == 3 && Raid.extraSecrets() == (cls == HeroClass.ROGUE ? 0.5f : 0f), "cloak and secrets" );
			onRender( () -> { Dungeon.saveAll(); return null; } );
			openCamp();
			onRender( () -> { Raid.abandon(); return null; } );
		}
	}

	private static void loadout( HeroClass cls ) throws Exception {
		onRender( () -> {
			Camp.stash.clear();
			Camp.pack.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.worn[Camp.WEAPON] = new Sword().upgrade( 3 );
			Camp.worn[Camp.ARMOR] = new LeatherArmor().upgrade( 1 );
			Camp.worn[Camp.ARTIFACT] = new ChaliceOfBlood();
			Camp.worn[Camp.RING] = new RingOfHaste().upgrade( 1 );
			//a bag from an earlier raid, so the potions take no room in the pack
			Camp.bags.clear();
			Camp.bags.add( com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.class );
			Camp.pack.add( new PotionOfHealing().quantity( 2 ) );
			check( Camp.slotsUsed( Camp.pack ) == 0, "what goes into a bag takes no slot" );
			//as many separate stacks as a pack can ever hold
			while (Camp.slotsUsed( Camp.pack ) < Camp.packSize()) Camp.pack.add( new Sword() );
			((CampScene)Game.scene()).changed();
			return null;
		} );
		if (cls == HeroClass.WARRIOR){ gear(); shot( "09-loadout" ); }
		depart( cls );
		Belongings b = Dungeon.hero.belongings;
		check( b.weapon instanceof Sword && b.weapon.level() == 3, cls + " wields the sword" );
		check( b.armor instanceof LeatherArmor && b.armor.level() == 1, cls + " wears the armor" );
		check( b.ring instanceof RingOfHaste && b.ring.isIdentified(), cls + " wears the ring" );
		check( b.artifact instanceof ChaliceOfBlood || b.misc instanceof ChaliceOfBlood, cls + " wears the artifact" );
		check( new PotionOfHealing().isKnown() && b.getItem( PotionOfHealing.class ).quantity() == 2, cls + " has the potions" );
		check( b.getAllItems( Sword.class ).size() == 19, cls + " could carry the whole pack: " + b.getAllItems( Sword.class ).size() );
		if (cls == HeroClass.WARRIOR) check( b.armor.checkSeal() != null, "seal moved to the new armor" );
		if (cls == HeroClass.MAGE)    check( b.getItem( MagesStaff.class ) != null, "mage still has the staff" );
		if (cls == HeroClass.DUELIST) check( Dungeon.quickslot.getItem( 0 ) == b.weapon, "duelist has the new weapon in the quickslot" );
		Camp.load();
		check( Camp.pack.isEmpty() && Camp.worn[Camp.WEAPON] == null, "the loadout left the camp" );
		com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier bandolier = b.getItem( com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.class );
		check( bandolier != null && find( bandolier.items, PotionOfHealing.class ) != null, cls + " has the potions in the bandolier" );
		check( b.getItem( com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch.class ) != null, "and the pouch as always" );

		while (!Raid.onLastFloor()) descend();
		onRender( () -> { Raid.extract(); ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
		waitFor( "camp", RaidTest::campReady );
		check( Camp.worn[Camp.WEAPON] instanceof Sword && Camp.worn[Camp.ARMOR] instanceof LeatherArmor
				&& Camp.worn[Camp.ARMOR].level() == 1 && Camp.worn[Camp.RING] instanceof RingOfHaste, cls + " came back wearing it all" );
		check( find( Camp.pack, ChaliceOfBlood.class ) != null || Camp.worn[Camp.ARTIFACT] instanceof ChaliceOfBlood
				|| Camp.worn[Camp.MISC] instanceof ChaliceOfBlood, cls + " brought the artifact back" );
		for (Item item : Camp.pack) check( !(item instanceof MagesStaff), "staff stays behind" );
		check( find( Camp.pack, PotionOfHealing.class ).quantity() == 2, cls + " brought the potions back" );
		check( Camp.bags.contains( com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.class ), "the bandolier stays in the camp" );
		onRender( () -> {
			HeroClass before = Camp.heroClass;
			Camp.heroClass = cls;
			Item chalice = new ChaliceOfBlood();
			check( Camp.hasArtifactSlot() == (cls != HeroClass.ROGUE && cls != HeroClass.CLERIC), "classes with an artifact have no slot for one" );
			check( Camp.hasArtifactSlot() || Camp.slotFor( chalice ) == Camp.MISC, "another artifact goes to the other slot" );
			Camp.pack.add( new com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull() );
			Item second = new com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap();
			Camp.stash.add( second );
			check( !Camp.toPack( second ) && Camp.stash.contains( second ) && !Camp.tooManyTrinkets(), "one trinket per raid" );
			Camp.pack.remove( Camp.pack.size()-1 );
			Camp.stash.remove( second );
			Camp.heroClass = before;
			return null;
		} );
		Camp.load();
		check( Camp.bags.contains( com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.class ), "and is saved" );
		onRender( () -> { if (topWindow() != null) topWindow().hide(); return null; } );
	}

	private static void threat() throws Exception {
		onRender( () -> {
			Camp.pack.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.stash.clear();
			Camp.xp = 0;
			check( Threat.of( Biome.HALLS ).steps == 0, "a new camp has no extra threat" );
			Camp.worn[Camp.WEAPON] = new Sword().upgrade( 5 );
			check( Threat.uncapped() == 1, "a sword +5 raises it: " + Threat.uncapped() );
			Camp.pack.add( new RingOfHaste().upgrade( 1 ) );
			check( Threat.uncapped() == 2, "so do rings in the pack: " + Threat.uncapped() );
			for (int i = 0; i < 7; i++) Camp.stash.add( new Sword().upgrade( 3 ) );
			check( Threat.uncapped() == 2, "but the stash never does: " + Threat.uncapped() );
			//the place matters much more than what the player has
			Biome current = Raid.biome;
			float[] plain = new float[Biome.values().length], hardest = new float[Biome.values().length];
			for (Biome b : Biome.values()){
				Raid.biome = b;
				Threat none = new Threat( 0 ), most = new Threat( Threat.LIMIT );
				plain[b.ordinal()] = none.damage( 9 ) * none.toughness( 9 );
				hardest[b.ordinal()] = most.damage( 9 ) * most.toughness( 9 );
				check( hardest[b.ordinal()] < plain[b.ordinal()]*1.16f, "light scaling in " + b );
			}
			Raid.biome = current;
			System.out.println( "difficulty " + java.util.Arrays.toString( plain ) + " up to " + java.util.Arrays.toString( hardest ) );
			check( Math.abs( hardest[4] - 2.13f ) < 0.02f, "fights are up to 2.1x as hard" );
			Threat eased = new Threat( 5, true ), normal = new Threat( 5 );
			check( Math.abs( eased.damage( 9 )/normal.damage( 9 ) - 0.9f ) < 0.001f && Math.abs( eased.toughness( 9 )/normal.toughness( 9 ) - 0.9f ) < 0.001f, "easier after a series of deaths" );
			Camp.deathStreak = 2;
			check( !Threat.of( Biome.SEWERS ).eased, "not after two" );
			Camp.deathStreak = 3;
			check( Threat.of( Biome.SEWERS ).eased, "but after three" );
			for (int level : new int[]{ 3, 10, 27 }){
				Camp.xp = Camp.xpForLevel( level );
				check( Threat.uncapped() == Math.round( 0.35f*(level-1) + 1.8f ), "camp level counts" );
				String line = "camp " + level + ":";
				for (Biome b : Biome.values()){
					Threat t = Threat.of( b );
					check( t.steps == Math.min( Threat.uncapped(), Threat.LIMIT ), "threat of level " + level + " in " + b );
					line += String.format( " %s x%.2f/x%.2f items %d", b, t.toughness( 9 ), t.damage( 9 ), t.extraItems() );
				}
				System.out.println( line );
			}
			Camp.pack.clear();
			Camp.stash.clear();
			Camp.pack.add( new EvacuationScroll() );
			((CampScene)Game.scene()).changed();
			Camp.offers.set( 0, new RaidOffer( Biome.SEWERS, 15, RaidTrait.random( 15, new ArrayList<>() ) ) );
			invoke( "chooseRaid" );
			return null;
		} );
		shot( "15-lengths" );
		select( 0 );
		shot( "15a-depart" );
		select( 0 );
		waitFor( "raid", RaidTest::gameReady );
		check( Raid.threat.eased, "the raid is easier" );
		check( Raid.floors == 15 && Raid.threat.steps == Threat.LIMIT, "departed " + Raid.threat.steps );
		descend();
		onRender( () -> { Dungeon.saveAll(); return null; } );
		openCamp();
		onRender( () -> { Raid.threat = new Threat( 0 ); InterlevelScene.mode = InterlevelScene.Mode.CONTINUE; Dungeon.hero = null; Game.switchScene( InterlevelScene.class ); return null; } );
		waitFor( "resumed", RaidTest::gameReady );
		check( Raid.threat.steps == Threat.LIMIT && Raid.threat.eased, "the threat is saved" );

		int unlocked = Camp.unlocked, returned = Camp.extractions, gold = Camp.gold;
		onRender( () -> {
			Dungeon.gold = 50;
			EvacuationScroll scroll = Dungeon.hero.belongings.getItem( EvacuationScroll.class );
			Dungeon.level.locked = true;
			scroll.execute( Dungeon.hero, "READ" );
			check( topWindow() == null, "no escape from a boss" );
			Dungeon.level.locked = false;
			scroll.execute( Dungeon.hero, "READ" );
			return null;
		} );
		waitFor( "scroll window", () -> topWindow() != null );
		shot( "16-evacuation" );
		select( 0 );
		waitFor( "camp", RaidTest::campReady );
		shot( "16a-evacuated" );
		check( Camp.unlocked == unlocked && Camp.extractions == returned && Camp.gold == gold+50, "an evacuation isn't a completed raid" );
		check( Camp.deathStreak == 3 && Camp.journal.get( 0 ).outcome == RaidRecord.Outcome.EVACUATED && Camp.journal.get( 0 ).gold == 50, "nor does it end a series of deaths" );
		check( Camp.worn[Camp.WEAPON] instanceof Sword && find( Camp.pack, EvacuationScroll.class ) == null, "but the gear is safe, and the scroll used up" );
		check( Camp.offers.size() == 3 && !Raid.active, "there are new offers" );
		onRender( () -> { topWindow().hide(); return null; } );
	}

	private static void death() throws Exception {
		onRender( () -> {
			Camp.stash.clear();
			Camp.stash.add( new ScrollOfUpgrade() );
			Camp.pack.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.worn[Camp.WEAPON] = new Sword().upgrade( 3 );
			((CampScene)Game.scene()).changed();
			return null;
		} );
		depart( HeroClass.WARRIOR );
		descend();
		//what somebody could bring back
		onRender( () -> {
			for (int i = 0; i < 50; i++){
				Camp.stash.clear();
				Raid.Result result = new Raid.Result();
				Raid.recover( Raid.lostItems(), result );
				check( result.recovered.size() == 1 && result.recovered.get( 0 ) instanceof Sword && Camp.stash.size() == 1, "only things worth keeping are recovered: " + result.recovered );
			}
			Camp.load();
			return null;
		} );
		check( Math.abs( Raid.recoveryChance() - 0.2f ) < 0.001f, "recovery chance" );
		int xp = Camp.xp, streak = Camp.deathStreak, records = Camp.journal.size();
		onRender( () -> {
			check( RaidRecord.nameOf( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock.DarkBolt() ).equals( Messages.get( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock.class, "name" ) ), "attacks are named after who made them" );
			check( RaidRecord.nameOf( new Object() ).equals( "nieznana" ) && RaidRecord.nameOf( null ).equals( "nieznana" ), "anything else is unknown" );
			Dungeon.hero.HP = 0;
			Dungeon.hero.die( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll() );
			return null;
		} );
		Thread.sleep( 2500 );
		shot( "10-death" );
		check( !Raid.active && !GamesInProgress.gameExists( Raid.SLOT ), "raid over" );
		int recovered = Raid.lastResult.recovered.size();
		check( Camp.lost.size() == 1 - recovered || Camp.lost.isEmpty(), "what wasn't recovered may turn up later: " + Camp.lost );
		openCamp();
		shot( "11-lost" );
		RaidRecord last = Camp.journal.get( 0 );
		check( Camp.deathStreak == streak+1 && Camp.journal.size() == records+1, "deaths are counted" );
		check( last.outcome == RaidRecord.Outcome.DIED && last.floor == 2 && last.floors == 5 && last.items == 1 - recovered && !last.cause.equals( "nieznana" ), "the journal knows: " + last.title() + " " + last.desc() );
		for (RaidRecord r : Camp.journal){
			System.out.println( r.title() + ": " + r.desc() );
			check( !(r.title() + r.desc()).contains( "!!!" ), "journal text" );
		}
		onRender( () -> { while (topWindow() != null) topWindow().hide(); ((CampScene)Game.scene()).addToFront( new WndRaidLog( (CampScene)Game.scene(), 0 ) ); return null; } );
		shot( "11b-journal" );
		check( Camp.stash.size() == 1 + recovered && find( Camp.stash, ScrollOfUpgrade.class ) != null, "stash survives death" );
		check( Camp.worn[Camp.WEAPON] == null && Camp.pack.isEmpty(), "everything carried is lost" );
		check( !Camp.bags.contains( com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.class ), "bags are lost too" );
		check( Camp.xp == xp + 4, "a death on the second floor still gives a little camp xp" );
		Raid.Result result = new Raid.Result();
		result.recovered.add( new Sword().upgrade( 3 ).identify( false ) );
		result.record = new RaidRecord( result );
		Raid.lastResult = result;
		openCamp();
		shot( "11a-recovered" );
	}

	//order in the stash, the last set, comparisons, tasks during raids and the summary
	/** Clicks a button of the top window by its text. */
	private static void press( String text ) throws Exception {
		pressNth( text, 0 );
	}

	private static void pressNth( String text, int number ) throws Exception {
		int[] left = { number };
		onRender( () -> {
			java.lang.reflect.Field members = com.watabou.noosa.Group.class.getDeclaredField( "members" );
			members.setAccessible( true );
			for (Object o : ((ArrayList<?>)members.get( topWindow() )).toArray()){
				if (!(o instanceof com.shatteredpixel.shatteredpixeldungeon.ui.RedButton)) continue;
				if (!((com.shatteredpixel.shatteredpixeldungeon.ui.RedButton)o).text().equalsIgnoreCase( text ) || left[0]-- > 0) continue;
				java.lang.reflect.Method click = null;
				for (Class<?> c = o.getClass(); click == null; c = c.getSuperclass()){
					try { click = c.getDeclaredMethod( "onClick" ); } catch (NoSuchMethodException ignored) {}
				}
				click.setAccessible( true );
				click.invoke( o );
				return null;
			}
			throw new AssertionError( "no button " + text );
		} );
	}

	/** Every talent of this version at its highest rank, and changing gear without the bag closing. */
	private static void perks() throws Exception {
		int[] ranks = Camp.ranks.clone();
		onRender( () -> {
			while (topWindow() != null) topWindow().hide();
			Camp.pack.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			((CampScene)Game.scene()).changed();
			return null;
		} );
		for (HeroClass cls : HeroClass.values()){
			depart( cls );
			onRender( () -> {
				Hero hero = Dungeon.hero;
				hero.lvl = 12;
				hero.updateHT( true );
				for (int tier = 0; tier < 2; tier++) for (Talent t : hero.talents.get( tier ).keySet()){
					for (String text : new String[]{ t.title(), t.desc() }) check( !text.contains( "!!!" ) && !text.contains( "%" + "s" ), t + " has a text" );
					while (hero.pointsInTalent( t ) < t.maxPoints()) hero.upgradeTalent( t );
				}
				GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndHero() );
				((com.shatteredpixel.shatteredpixeldungeon.windows.WndHero)topWindow()).select( 1 );
				return null;
			} );
			shot( "53-talents-" + cls.name().toLowerCase() );
			onRender( () -> {
				Hero hero = Dungeon.hero;
				topWindow().hide();
				hero.HP = hero.HT/2;
				Item sword = new Sword(), wand = new com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost(), ring = new RingOfHaste();
				Item armor = new LeatherArmor();
				for (Item i : new Item[]{ sword, wand, ring, armor }) i.collect();
				if (cls == HeroClass.WARRIOR){
					check( sword.isIdentified() && armor.isIdentified() && !wand.isIdentified(), "the warrior knows gear" );
					check( hero.STR() == hero.STR + Camp.rank( CampSkill.STRENGTH )*0 + 2, "and is strong: " + hero.STR() + " of " + hero.STR );
				}
				if (cls == HeroClass.MAGE) check( wand.isIdentified() && ring.isIdentified() && !armor.isIdentified(), "the mage knows wands" );
				if (cls == HeroClass.CLERIC) check( sword.cursedKnown && ring.cursedKnown, "the cleric senses curses" );
				int hp = hero.HP;
				Talent.onFoodEaten( hero, 300, new com.shatteredpixel.shatteredpixeldungeon.items.food.Food() );
				if (cls == HeroClass.WARRIOR) check( hero.HP > hp, "lunch heals" );
				if (cls == HeroClass.DUELIST) check( hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste.class ) != null, "an energy bar speeds up" );
				if (cls == HeroClass.DUELIST) check( hero.isImmune( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple.class ), "a gymnast isn't crippled" );
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat rat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
				for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[hero.pos+n] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( hero.pos+n ) == null) rat.pos = hero.pos+n;
				rat.HP = rat.HT = 200;
				GameScene.add( rat );
				for (int i = 0; i < 6; i++){ hero.attack( rat ); rat.attack( hero ); hero.HP = hero.HT/2; }
				rat.die( hero );
				return null;
			} );
			int gold = Dungeon.gold;
			descend();
			Thread.sleep( 300 );
			onRender( () -> {
				Hero hero = Dungeon.hero;
				if (cls == HeroClass.WARRIOR) check( hero.shielding() >= 10, "a tin plate on a new floor: " + hero.shielding() );
				if (cls == HeroClass.MAGE)    check( hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision.class ) != null, "cameras on a new floor" );
				if (cls == HeroClass.ROGUE)   check( hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.class ) != null, "a quick exit on a new floor" );
				if (cls == HeroClass.HUNTRESS) check( Dungeon.level.mapped[Dungeon.level.exit()], "the way to the exit" );
				if (cls == HeroClass.CLERIC)  check( Dungeon.gold > gold, "a collection on a new floor" );
				return null;
			} );
			shot( "53a-floor-" + cls.name().toLowerCase() );
			if (cls == HeroClass.WARRIOR) openBag();
			if (cls == HeroClass.HUNTRESS) showItems();
			onRender( () -> { Raid.abandon(); ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
			waitFor( "camp", RaidTest::campReady );
			onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );
		}
		System.arraycopy( ranks, 0, Camp.ranks, 0, ranks.length );
	}

	/** The things for those who support the game: only after paying, and only to look at. */
	private static void support() throws Exception {
		onRender( () -> {
			while (topWindow() != null) topWindow().hide();
			Support.endTrial();
			for (Support.Extra e : Support.Extra.values()){
				for (String o : e.options) check( !e.title( o ).contains( "!!!" ) && !e.title().contains( "!!!" ), e + " " + o + " has a name" );
				e.pick( e.options[1] );
				check( e.active().equals( Support.NONE ), e + " isn't free" );
				e.pick( e == Support.Extra.FINISHER || e == Support.Extra.CAMP ? e.options[e.options.length-1] : e.options[1] );
			}
			((CampScene)Game.scene()).addToFront( new WndSupport( null ) );
			return null;
		} );
		Thread.sleep( 700 );
		shot( "60-support" );
		//each row forward twice and back once, as a player would
		for (int i = 0; i < Support.Extra.values().length; i++){
			Support.Extra extra = Support.Extra.values()[i];
			for (String arrow : new String[]{ ">", ">", "<" }) pressNth( arrow, i );
			String[] options = extra.options;
			int first = java.util.Arrays.asList( options ).indexOf( extra.picked() );
			String now = options[(first+1) % options.length];
			onRender( () -> {
				check( ((WndSupport)topWindow()).label( extra ).contains( "_" + extra.title( now ) + "_" ), extra + " shows " + now );
				return null;
			} );
		}
		shot( "60-support-changed" );
		onRender( () -> { topWindow().hide(); ((CampScene)Game.scene()).addToFront( new WndSupport( null ) ); return null; } );
		press( "15 zł" );
		shot( "60a-trial" );
		check( !Support.owned(), "not before it's confirmed" );
		select( 0 );
		check( Support.owned() && Support.Extra.HAT.active().equals( "cone" ), "one payment gives everything" );
		Thread.sleep( 700 );
		shot( "60b-supporter" );
		onRender( () -> { topWindow().hide(); ((CampScene)Game.scene()).changed(); return null; } );
		shot( "61-camp" );

		String[] hats = Support.Extra.HAT.options, auras = Support.Extra.AURA.options, trails = Support.Extra.TRAIL.options, pets = Support.Extra.PET.options;
		depart( HeroClass.WARRIOR );
		String[] finishers = Support.Extra.FINISHER.options;
		for (int i = 0; i < finishers.length-1; i++){
			String kind = finishers[i];
			int n = i;
			onRender( () -> {
				Support.Extra.FINISHER.pick( kind );
				Support.Extra.HAT.pick( hats[n % hats.length] );
				Support.Extra.AURA.pick( auras[n % auras.length] );
				Support.Extra.TRAIL.pick( trails[n % trails.length] );
				Support.Extra.PET.pick( pets[n % pets.length] );
				ShatteredPixelDungeon.resetScene();
				return null;
			} );
			Thread.sleep( 900 );
			waitFor( "game", () -> Game.scene() instanceof GameScene && Dungeon.hero.sprite != null && Dungeon.hero.ready );
			int from = Dungeon.hero.pos;
			for (int step = 0; step < 2; step++){
				onRender( () -> {
					for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) m.destroy();
					for (int c : com.watabou.utils.PathFinder.NEIGHBOURS4) if (Dungeon.level.passable[Dungeon.hero.pos+c]){ GameScene.handleCell( Dungeon.hero.pos+c ); break; }
					return null;
				} );
				Thread.sleep( 250 );
			}
			onRender( () -> {
				int spot = -1;
				for (int c : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[Dungeon.hero.pos+c]) spot = Dungeon.hero.pos+c;
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll gnoll = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll();
				gnoll.pos = spot;
				GameScene.add( gnoll );
				Dungeon.level.occupyCell( gnoll );
				gnoll.sprite.visible = true;
				gnoll.die( Dungeon.hero );
				check( !gnoll.isAlive() || !Dungeon.level.mobs.contains( gnoll ), "dead all the same" );
				return null;
			} );
			for (int f = 0; f < 3; f++){ Thread.sleep( f == 0 ? 200 : 330 ); shot( "62-" + kind + "-" + f ); }
			Thread.sleep( 700 );
		}
		onRender( () -> {
			Support.endTrial();
			check( Support.Extra.FINISHER.active().equals( Support.NONE ), "the trial ends" );
			Raid.abandon();
			ShatteredPixelDungeon.switchScene( CampScene.class );
			return null;
		} );
		waitFor( "camp", RaidTest::campReady );
		onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );
		store();
	}

	/** The version for Google Play: the shop answers late or not at all, and nothing is given for free. */
	private static void store() throws Exception {
		String[] prices = new String[3];
		boolean[] paid = new boolean[1];
		Support.Shop trial = Support.shop;
		onRender( () -> {
			Support.shop = new Support.Shop(){
				@Override public boolean real() { return true; }
				@Override public String price( int product ) { return prices[product]; }
				@Override public void buy( int product, Runnable done ) { paid[0] = true; done.run(); }
				@Override public boolean owned() { return paid[0]; }
			};
			check( !Support.offered(), "nothing to buy without a connection" );
			((CampScene)Game.scene()).changed();
			return null;
		} );
		shot( "63-camp-without-shop" );
		onRender( () -> { ShatteredPixelDungeon.switchScene( TitleScene.class ); return null; } );
		waitFor( "title", () -> Game.scene() instanceof TitleScene );
		Thread.sleep( 700 );
		shot( "63a-title-without-shop" );
		onRender( () -> { prices[0] = "4,99 zł"; prices[2] = "14,99 zł"; return null; } );
		Thread.sleep( 1200 );
		shot( "63b-title-with-shop" );
		onRender( () -> { Game.scene().addToFront( new WndSupport( null ) ); return null; } );
		shot( "63c-window" );
		press( "4,99 zł" );
		Thread.sleep( 300 );
		onRender( () -> { check( Support.owned() && Support.Extra.HAT.active().equals( Support.Extra.HAT.picked() ), "paid for" ); return null; } );
		shot( "63d-paid" );
		onRender( () -> { Support.tell( "pending" ); return null; } );
		Thread.sleep( 300 );
		shot( "63e-pending" );
		onRender( () -> {
			while (topWindow() != null) topWindow().hide();
			paid[0] = false;
			Support.shop = trial;
			return null;
		} );

		Class<?>[] pages = { com.shatteredpixel.shatteredpixeldungeon.scenes.AboutScene.class, com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene.class };
		for (Class<?> page : pages){
			onRender( () -> { ShatteredPixelDungeon.switchScene( page.asSubclass( com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.class ) ); return null; } );
			waitFor( page.getSimpleName(), () -> Game.scene().getClass() == page );
			Thread.sleep( 700 );
			shot( "64-" + page.getSimpleName() );
		}
		//someone who starts the game for the first time, then after an update
		for (int before : new int[]{ 0, Game.versionCode - 1 }){
			onRender( () -> {
				SPDSettings.version( before );
				SPDSettings.intro( before == 0 );
				ShatteredPixelDungeon.switchScene( com.shatteredpixel.shatteredpixeldungeon.scenes.WelcomeScene.class );
				return null;
			} );
			waitFor( "welcome", () -> Game.scene() instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.WelcomeScene );
			Thread.sleep( 700 );
			shot( "65-welcome-" + (before == 0 ? "new" : "updated") );
		}
		onRender( () -> {
			SPDSettings.version( Game.versionCode );
			SPDSettings.intro( false );
			ShatteredPixelDungeon.switchScene( CampScene.class );
			return null;
		} );
		waitFor( "camp", RaidTest::campReady );
		onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );
	}

	// *** Pictures for the shop, not a check ***

	private static void pictures() throws Exception {
		onRender( () -> {
			Game.version = "1.0";
			Camp.xp = 900;
			Camp.unlocked = 4;
			Camp.gold = 100000;
			for (CampBuilding b : CampBuilding.values()) while (!b.maxed()) Camp.build( b );
			Camp.gold = 950;
			for (CampSkill skill : CampSkill.values()) Camp.ranks[skill.ordinal()] = skill.maxRank;
			for (Trophy t : Trophy.values()) Camp.trophies[t.ordinal()] = t.ordinal() % 4 != 3;
			Camp.addTo( Camp.stash, new Sword() );
			((CampScene)Game.scene()).changed();
			return null;
		} );
		shot( "camp" );
		visit( CampBuilding.ARMORER );
		shot( "shop" );
		onRender( () -> { topWindow().hide(); Camp.offers.clear(); invoke( "chooseRaid" ); return null; } );
		shot( "offers" );
		onRender( () -> { topWindow().hide(); ((CampScene)Game.scene()).addToFront( new WndSupport( null ) ); return null; } );
		onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );

		HeroClass[] heroes = { HeroClass.WARRIOR, HeroClass.HUNTRESS, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.DUELIST };
		for (Biome biome : Biome.values()){
			dressUp();
			depart( heroes[biome.ordinal()], biome, 6, false );
			descend();
			Thread.sleep( 4500 );
			inAction( 4 );
			shot( "raid-" + biome.name().toLowerCase() );
			if (biome == Biome.CAVES){
				onRender( () -> {
					Hero hero = Dungeon.hero;
					hero.lvl = 12;
					for (int tier = 0; tier < 2; tier++) for (Talent t : hero.talents.get( tier ).keySet()) if (hero.pointsInTalent( t ) < t.maxPoints()) hero.upgradeTalent( t );
					GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndHero() );
					((com.shatteredpixel.shatteredpixeldungeon.windows.WndHero)topWindow()).select( 1 );
					return null;
				} );
				shot( "talents" );
				onRender( () -> { topWindow().hide(); return null; } );
			}
			back();
		}

		dressUp();
		depart( HeroClass.WARRIOR, new RaidOffer( Biome.PRISON, 6, new ArrayList<>( java.util.Arrays.asList( RaidTrait.GATES ) ) ), false );
		while (gate() == null && !Raid.onLastFloor()) descend();
		Thread.sleep( 4500 );
		HellGate gate = gate();
		beside( gate );
		onRender( () -> { for (int i = 0; i < 3; i++) gate.damage( 9999, Dungeon.hero ); healthy(); return null; } );
		Thread.sleep( 700 );
		shot( "gate" );
		back();

		dressUp();
		depart( HeroClass.CLERIC, Biome.CITY, 5, true );
		while (!Raid.onLastFloor()) descend();
		onRender( () -> { Dungeon.level.seal(); return null; } );
		Thread.sleep( 4500 );
		onRender( () -> { healthy(); return null; } );
		shot( "boss" );
	}

	/** Nothing covers the view of the dungeon, and the hero isn't in rags. */
	private static void dressUp() throws Exception {
		onRender( () -> {
			Camp.tasks.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.worn[Camp.WEAPON] = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword().upgrade( 4 );
			Camp.worn[Camp.ARMOR] = new com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor().upgrade( 3 );
			Camp.pack.clear();
			Camp.pack.add( new PotionOfHealing().quantity( 2 ) );
			return null;
		} );
	}

	private static void back() throws Exception {
		onRender( () -> { Raid.abandon(); ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
		waitFor( "camp", RaidTest::campReady );
		onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );
	}

	private static void healthy() throws Exception {
		Dungeon.hero.HT = 68;
		Dungeon.hero.HP = 51;
		com.shatteredpixel.shatteredpixeldungeon.ui.GameLog.wipe();
		java.lang.reflect.Field log = GameScene.class.getDeclaredField( "log" );
		log.setAccessible( true );
		((com.shatteredpixel.shatteredpixeldungeon.ui.GameLog)log.get( Game.scene() )).clear();
		if (Dungeon.hero.sprite != null) Dungeon.hero.sprite.idle();
	}

	/** The hero in an open place, with some of the locals around. */
	private static void inAction( int enemies ) throws Exception {
		onRender( () -> {
			while (topWindow() != null) topWindow().hide();
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){ m.destroy(); if (m.sprite != null) m.sprite.killAndErase(); }
			int w = Dungeon.level.width(), best = -1, most = -1;
			boolean[] seen = new boolean[Dungeon.level.length()];
			for (int cell = 0; cell < Dungeon.level.length(); cell++){
				int x = cell % w, y = cell / w;
				if (!Dungeon.level.passable[cell] || x < 6 || x > w-7 || y < 8 || y > Dungeon.level.height()-9) continue;
				com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster.castShadow( x, y, w, seen, Dungeon.level.losBlocking, 6 );
				int open = 0;
				for (int dy = -6; dy <= 6; dy++) for (int dx = -4; dx <= 4; dx++) if (seen[cell + dy*w + dx] && Dungeon.level.passable[cell + dy*w + dx]) open++;
				if (open > most){ most = open; best = cell; }
			}
			Dungeon.hero.pos = best;
			Dungeon.hero.sprite.place( best );
			java.util.Arrays.fill( Dungeon.level.mapped, true );
			Dungeon.observe();
			ArrayList<Integer> places = new ArrayList<>();
			for (int dy = -4; dy <= 4; dy++) for (int dx = -3; dx <= 3; dx++){
				int c = best + dy*w + dx;
				if (Math.abs( dx ) + Math.abs( dy ) > 1 && Dungeon.level.passable[c] && Dungeon.level.heroFOV[c] && Dungeon.level.heaps.get( c ) == null) places.add( c );
			}
			java.util.Collections.shuffle( places );
			for (int i = 0; i < enemies && i < places.size(); i++){
				Mob mob = Dungeon.level.createMob();
				mob.pos = places.get( i );
				mob.state = mob.HUNTING;
				GameScene.add( mob );
				mob.sprite.visible = true;
			}
			healthy();
			GameScene.updateFog();
			com.watabou.noosa.Camera.main.snapTo( Dungeon.hero.sprite.center() );
			return null;
		} );
		Thread.sleep( 600 );
	}

	private static void openBag() throws Exception {
		Item[] gear = onRender( () -> {
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) m.destroy();
			Item sword = Dungeon.hero.belongings.getItem( Sword.class ), armor = Dungeon.hero.belongings.getItem( LeatherArmor.class );
			Dungeon.hero.STR = 20;
			for (Item i : new Item[]{ sword, armor }) i.cursed = false;
			return new Item[]{ sword, armor };
		} );
		for (int i = 0; i < 3; i++){
			Item item = gear[i % 2];
			boolean on = i < 2;
			onRender( () -> {
				if (topWindow() == null) GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndBag( Dungeon.hero.belongings.backpack ) );
				Window bag = topWindow();
				check( bag instanceof com.shatteredpixel.shatteredpixeldungeon.windows.WndBag, "the bag is open" );
				GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem( bag, item ) );
				return null;
			} );
			press( item.actionName( on ? "EQUIP" : "UNEQUIP", Dungeon.hero ) );
			waitFor( "gear to change", () -> item.isEquipped( Dungeon.hero ) == on && Dungeon.hero.ready );
			Thread.sleep( 400 );
			onRender( () -> { check( topWindow() instanceof com.shatteredpixel.shatteredpixeldungeon.windows.WndBag, "the bag stays open" ); return null; } );
			shot( "54-bag-" + i );
		}
		onRender( () -> { topWindow().hide(); check( topWindow() == null, "one bag, not more" ); return null; } );
	}

	private static void showItems() throws Exception {
		onRender( () -> {
			Dungeon.hero.belongings.backpack.clear();
			for (Item i : new Item[]{ new com.shatteredpixel.shatteredpixeldungeon.items.Ankh(), new com.shatteredpixel.shatteredpixeldungeon.items.Torch(), new com.shatteredpixel.shatteredpixeldungeon.items.Stylus(),
					new com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch(), new com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty(), new com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass(),
					new com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb(), new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield(), new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword(),
					new com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink(), new com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight(), new com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor() }) i.identify( false ).collect();
			for (int i = 0; i < 5; i++) for (com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category c : new com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category[]{
					com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.POTION, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.SCROLL, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WAND,
					com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.RING, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MISSILE, com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEP_T3 })
				if (Dungeon.hero.belongings.backpack.items.size() < 20) com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomUsingDefaults( c ).collect();
			//the neighbors and some of the enemies, all in one place
			int w = Dungeon.level.width();
			Mob[] all = { new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp(),
					new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard(),
					new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental.FireElemental(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental.ShockElemental(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman.RedShaman(),
					new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer(), new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon() };
			int k = 0;
			for (int y = -3; y <= 3; y++) for (int x = -2; x <= 2; x++){
				int pos = Dungeon.hero.pos + x + y*w;
				if (k < all.length && Dungeon.level.insideMap( pos ) && Dungeon.level.passable[pos] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( pos ) == null){
					all[k].pos = pos;
					GameScene.add( all[k++], 100 );
				}
			}
			return null;
		} );
		Thread.sleep( 500 );
		shot( "55-everyone" );
		onRender( () -> { GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndBag( Dungeon.hero.belongings.backpack ) ); return null; } );
		shot( "55a-items" );
		onRender( () -> { topWindow().hide(); return null; } );
	}

	private static void comfort() throws Exception {
		int[] buildings = Camp.buildings.clone();
		int unlocked = Camp.unlocked, xp = Camp.xp, gold = Camp.gold, expansions = Camp.expansions;
		onRender( () -> {
			while (topWindow() != null) topWindow().hide();
			Camp.stash.clear();
			Camp.pack.clear();
			Camp.lost.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.heroClass = HeroClass.WARRIOR;
			Camp.expansions = 4;
			Camp.buildings[CampBuilding.BOARD.ordinal()] = CampBuilding.BOARD.maxLevel();

			Item worn = new Sword().upgrade( 1 ).identify( false );
			Item armor = new com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor().identify( false );
			Camp.worn[Camp.WEAPON] = worn;
			Camp.worn[Camp.ARMOR] = armor;
			Camp.addTo( Camp.pack, new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing().quantity( 2 ).identify( false ) );
			Camp.addTo( Camp.pack, new ScrollOfUpgrade().identify( false ) );
			//the set
			Camp.rememberSet();
			Item[] stash = {
					new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger(),
					new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger().upgrade( 6 ),
					new Sword(),
					new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword().upgrade( 5 ),
					new com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor(),
					new com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor().upgrade( 2 ),
					new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing().quantity( 5 ),
					new com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight().upgrade( 1 ) };
			for (Item i : stash) Camp.addTo( Camp.stash, i.identify( false ) );
			((CampScene)Game.scene()).changed();

			for (int i = 1; i < Camp.stash.size(); i++) check( Item.itemComparator.compare( Camp.stash.get( i-1 ), Camp.stash.get( i ) ) <= 0, "sorted by kind" );
			Camp.byPower = true;
			((CampScene)Game.scene()).changed();
			for (int i = 1; i < Camp.stash.size(); i++) check( Camp.stash.get( i-1 ).trueLevel() >= Camp.stash.get( i ).trueLevel(), "sorted by level" );
			Camp.load();
			check( Camp.byPower && Camp.hasSet(), "the order and the set are saved" );
			return null;
		} );
		openCamp();
		onRender( () -> {
			check( ItemCompare.verdict( new Sword().identify( false ) ) == -1, "a plain sword is worse" );
			check( ItemCompare.verdict( new Sword().upgrade( 1 ).identify( false ) ) == 0, "the same sword is the same" );
			check( ItemCompare.verdict( new Sword().upgrade( 3 ).identify( false ) ) == 1, "a better sword is better" );
			check( ItemCompare.verdict( new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe().identify( false ) ) == -1, "too heavy to be any good" );
			check( ItemCompare.verdict( new Sword().upgrade( 3 ) ) == 0 && ItemCompare.text( new Sword().upgrade( 3 ) ).isEmpty(), "unknown gear gives nothing away" );
			check( ItemCompare.verdict( Camp.worn[Camp.WEAPON] ) == 0 && ItemCompare.text( Camp.worn[Camp.WEAPON] ).isEmpty(), "not compared to itself" );
			for (Item i : Camp.stash) check( !ItemCompare.text( i ).contains( "!!!" ), "comparison text" );
			((CampScene)Game.scene()).visit( CampYard.Place.STASH );
			return null;
		} );
		shot( "50-gear" );
		onRender( () -> { ((CampScene)Game.scene()).addToFront( new WndCampItem( (CampScene)Game.scene(), Camp.stash.get( 1 ) ) ); return null; } );
		shot( "50a-compare" );
		onRender( () -> {
			topWindow().hide();
			//as after a death
			Camp.worn = new Item[Camp.WORN_SLOTS];
			Camp.pack.clear();
			Camp.addTo( Camp.pack, new com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb().identify( false ) );
			invoke( "restoreSet" );
			check( Camp.worn[Camp.WEAPON] instanceof Sword && Camp.worn[Camp.WEAPON].level() == 0, "the other sword is ready" );
			check( Camp.worn[Camp.ARMOR].level() == 2, "so is the better armor" );
			check( Camp.pack.size() == 1 && Camp.pack.get( 0 ).quantity() == 2, "and as many potions as last time: " + Camp.pack );
			check( find( Camp.stash, com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing.class ).quantity() == 3, "the rest of them stays" );
			check( find( Camp.stash, com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb.class ) != null, "other things make room" );
			check( topWindow() != null, "the missing scroll is mentioned" );
			return null;
		} );
		shot( "50b-missing" );
		onRender( () -> {
			topWindow().hide();
			int things = Camp.stash.size();
			Camp.restoreSet();
			check( Camp.stash.size() == things && Camp.pack.get( 0 ).quantity() == 2, "doing it again changes nothing" );
			//every kind of task
			Camp.tasks.clear();
			for (CampTask.Type type : CampTask.Type.values()){
				CampTask task = new CampTask();
				task.type = type;
				task.target = type == CampTask.Type.GOLD ? 600 : 10;
				task.xp = 40;
				task.gold = 150;
				if (type == CampTask.Type.HUNT) { task.progress = 2; task.prize = UpgradeKit.any(); }
				Camp.tasks.add( task );
			}
			return null;
		} );
		depart( HeroClass.WARRIOR );
		check( Camp.tasks.size() == CampTask.Type.values().length, "tasks come along" );
		onRender( () -> {
			String all = "";
			for (CampTask t : Camp.tasks) all += t.brief( Raid.soFar() ) + "; ";
			System.out.println( all );
			check( !all.contains( "!!!" ) && all.contains( "szczur 2/10" ), "short tasks" );
			while (Camp.tasks.size() > 5) Camp.tasks.remove( 5 );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat rat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
			rat.pos = -1;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[Dungeon.hero.pos+n]) rat.pos = Dungeon.hero.pos+n;
			GameScene.add( rat );
			rat.die( Dungeon.hero );
			check( Camp.tasks.get( 1 ).brief( Raid.soFar() ).equals( "Kanałowy szczur 3/10" ), "a rat counts at once: " + Camp.tasks.get( 1 ).brief( Raid.soFar() ) );
			new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword().upgrade( 5 ).identify( false ).collect();
			new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger().identify( false ).collect();
			new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace().collect();
			new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing().quantity( 3 ).collect();
			Dungeon.gold = 250;
			return null;
		} );
		Thread.sleep( 900 );
		shot( "51-tasks" );
		onRender( () -> { GameScene.show( new WndTasks() ); return null; } );
		shot( "51a-tasks" );
		onRender( () -> { topWindow().hide(); GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndBag( Dungeon.hero.belongings.backpack ) ); return null; } );
		shot( "51b-bag" );
		onRender( () -> { topWindow().hide(); return null; } );
		while (!Raid.onLastFloor()) descend();
		onRender( () -> {
			Raid.extract();
			Raid.Result result = Raid.lastResult;
			int potions = find( result.loot, com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing.class ).quantity();
			check( potions == 3, "only what is new is loot: " + potions );
			check( find( result.loot, Sword.class ) == null && find( result.loot, com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword.class ) != null, "gear from the camp isn't" );
			check( result.goldFound == 250 && result.gold >= 250, "found gold" );
			ShatteredPixelDungeon.switchScene( CampScene.class );
			return null;
		} );
		waitFor( "camp", RaidTest::campReady );
		check( topWindow() instanceof WndRaidSummary, "a summary of the raid" );
		shot( "52-summary" );
		onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );

		depart( HeroClass.WARRIOR );
		onRender( () -> {
			for (int i = 0; i < 30; i++) com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomUsingDefaults().collect();
			Dungeon.gold = 77;
			Dungeon.hero.HP = 0;
			Dungeon.hero.die( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll() );
			return null;
		} );
		Thread.sleep( 1500 );
		check( !Raid.lastResult.lost.isEmpty(), "losses are listed" );
		openCamp();
		shot( "53-death" );
		//tasks would pay in the raids of the checks that follow
		onRender( () -> {
			while (topWindow() != null) topWindow().hide();
			Camp.tasks.clear();
			Camp.buildings = buildings;
			Camp.unlocked = unlocked;
			Camp.xp = xp;
			Camp.gold = gold;
			Camp.expansions = expansions;
			Camp.byPower = false;
			Camp.stash.clear();
			Camp.pack.clear();
			Camp.lost.clear();
			Camp.worn = new Item[Camp.WORN_SLOTS];
			((CampScene)Game.scene()).changed();
			return null;
		} );
	}

	private static void events() throws Exception {
		onRender( () -> {
			for (int i = 0; i < 2000; i++){
				int unlocked = i % 5;
				ArrayList<RaidOffer> offers = RaidOffer.random( unlocked );
				HashSet<RaidLength> lengths = new HashSet<>();
				HashSet<RaidTrait> first = new HashSet<>();
				boolean furthest = false;
				for (RaidOffer o : offers){
					lengths.add( RaidLength.of( o.floors ) );
					first.add( o.traits.get( 0 ) );
					furthest |= o.biome.ordinal() == unlocked;
					check( o.biome.ordinal() <= unlocked && o.floors >= 5 && o.floors <= 15, "offer is possible" );
					check( o.traits.size() == (o.floors-1)/5 + 1 && new HashSet<>( o.traits ).size() == o.traits.size(), "traits " + o.floors + " " + o.traits );
				}
				check( offers.size() == 3 && lengths.size() == 3 && first.size() == 3 && furthest, "offers differ" );
			}
			for (RaidTrait t : RaidTrait.values()) check( !(t.title() + t.desc()).contains( "!!!" ), "text of " + t );
			for (RaidCurse c : RaidCurse.values()) check( !(c.title() + c.desc()).contains( "!!!" ), "text of " + c );
			for (Trophy t : Trophy.values()) check( !(t.title() + t.desc()).contains( "!!!" ), "text of " + t );
			Camp.extractions = Math.max( Camp.extractions, RaidOffer.ALL_UNLOCKED );
			Camp.unlocked = 2;
			Camp.ranks = new int[CampSkill.values().length];
			Camp.offers.clear();
			invoke( "chooseRaid" );
			return null;
		} );
		shot( "20-offers" );
		ArrayList<RaidOffer> offers = Camp.offers;
		select( 1 );
		shot( "20a-offer" );
		onRender( () -> { topWindow().hide(); return null; } );
		openCamp();
		check( Camp.offers.size() == 3 && Camp.offers.get( 1 ).traits.equals( offers.get( 1 ).traits ) && Camp.offers.get( 1 ).floors == offers.get( 1 ).floors, "offers are saved" );

		//hell gates
		ArrayList<RaidTrait> traits = new ArrayList<>( java.util.Arrays.asList( RaidTrait.GATES, RaidTrait.CHAMPIONS, RaidTrait.DARKNESS ) );
		depart( HeroClass.WARRIOR, new RaidOffer( Biome.PRISON, 15, traits ), false );
		//picking up the guidebook on the first floor wipes the log, which used to crash
		onRender( () -> {
			java.lang.reflect.Field field = GameScene.class.getDeclaredField( "log" );
			field.setAccessible( true );
			GameLog log = (GameLog)field.get( Game.scene() );
			GLog.newLine();
			GLog.i( "one" );
			log.update();
			GameLog.wipe();
			GLog.i( "two" );
			log.update();
			return null;
		} );
		onRender( () -> {
			check( Raid.gateFloors.size() == 2, "the trait brings two gates" );
			ArrayList<RaidTrait> planned = Raid.traits;
			Biome biome = Raid.biome;
			Raid.traits = new ArrayList<>();
			int[] amounts = new int[3];
			for (int i = 0; i < 5000; i++){
				Raid.floors = 5 + i%11;
				Raid.hasBoss = i%2 == 0;
				Raid.biome = i%3 == 0 ? Biome.SEWERS : Biome.CAVES;
				Raid.planGates( 1 );
				amounts[Raid.gateFloors.size()]++;
				check( RaidLength.of( Raid.floors ) != RaidLength.LONG || !Raid.gateFloors.isEmpty(), "long raids have a gate" );
				for (int f : Raid.gateFloors) check( f >= (Raid.biome == Biome.SEWERS ? 6 : 2) && f <= Raid.floors && !Raid.isBossFloor( f ), "gate on floor " + f + " of " + Raid.floors );
			}
			System.out.println( "raids with 0, 1 and 2 gates: " + java.util.Arrays.toString( amounts ) );
			check( amounts[0] > 0 && amounts[1] > 0 && amounts[2] > 0, "up to two gates" );
			Raid.traits = planned;
			Raid.biome = biome;
			Raid.floors = 15;
			Raid.hasBoss = false;
			Raid.gateFloors = new ArrayList<>( java.util.Arrays.asList( 3, 14 ) );
			check( Raid.goldFound() == 1f, "gold on the first floor" );
			Raid.floor = 11;
			check( Math.abs( Raid.goldFound() - 1.6f ) < 0.001f, "more gold on deeper ones" );
			Raid.floor = 1;
			return null;
		} );
		check( Raid.has( RaidTrait.GATES ) && !Raid.has( RaidTrait.CHAMPIONS ) && Dungeon.hero.viewDistance == 8, "one trait at first" );
		descend();
		check( gate() == null, "gates are where they were planned" );
		descend();
		HellGate gate = gate();
		int full = gate.HT;
		beside( gate );
		Thread.sleep( 4000 );
		shot( "21-gate" );
		String waves = "";
		onRender( () -> { gate.damage( 1, Dungeon.hero ); return null; } );
		check( gate.waves() == 0, "a scratch does nothing" );
		while (gate.isAlive()){
			int before = Dungeon.level.mobs.size(), wave = gate.waves();
			onRender( () -> { Dungeon.hero.HP = Dungeon.hero.HT = 9999; gate.damage( 9999, Dungeon.hero ); return null; } );
			waves += " " + gate.HP + "/" + full + ":" + (Dungeon.level.mobs.size() - before);
			check( gate.waves() - wave <= 2, "waves aren't skipped" );
			if (gate.waves() == 3) shot( "21a-gate-waves" );
		}
		System.out.println( "gate" + waves );
		check( gate.waves() == 4 && gate() != gate, "all waves came before it fell" );
		Heap heap = Dungeon.level.heaps.get( gate.pos );
		check( heap != null && heap.items.size() >= 2, "the gate leaves a reward" );
		shot( "21b-gate-reward" );
		onRender( () -> {
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) m.die( Dungeon.hero );
			return null;
		} );

		//more traits join on the way
		while (Raid.floor < 6) descend();
		check( Raid.activeTraits().size() == 2 && topWindow() != null, "the second trait joins on floor 6" );
		shot( "22-trait" );
		onRender( () -> { topWindow().hide(); return null; } );
		int champions = 0;
		while (Raid.floor < 11){
			for (Mob m : Dungeon.level.mobs) if (!m.buffs( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy.class ).isEmpty()) champions++;
			descend();
		}
		System.out.println( "champions on floors 6-10: " + champions );
		check( champions >= 2 && champions <= 20, "champions " + champions );
		check( Raid.activeTraits().size() == 3 && Dungeon.level.viewDistance == 5, "the third one on floor 11, sight " + Dungeon.level.viewDistance );
		onRender( () -> { topWindow().hide(); return null; } );

		//altars
		int ht = Dungeon.hero.HT;
		CursedAltar altar = onRender( () -> {
			CursedAltar a = new CursedAltar( Raid.goodItem( 3 ), RaidCurse.FRAILTY );
			for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int cell = Dungeon.hero.pos + i;
				if (Dungeon.level.passable[cell] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) == null) a.pos = cell;
			}
			GameScene.add( a );
			Dungeon.hero.updateHT( true );
			return a;
		} );
		check( altar.item.level() >= 3 && !altar.item.cursed && altar.item.isIdentified(), "the altar has something good" );
		shot( "23-altar" );
		onRender( () -> { altar.interact( Dungeon.hero ); return null; } );
		waitFor( "altar window", () -> topWindow() != null );
		shot( "23a-altar-offer" );
		int healthy = Dungeon.hero.HT;
		select( 0 );
		check( Raid.curses.contains( RaidCurse.FRAILTY ) && Dungeon.hero.HT == Math.round( healthy*0.8f ), "the curse works" );
		check( Dungeon.hero.belongings.contains( altar.item ) && !Dungeon.level.mobs.contains( altar ), "the item is taken" );
		onRender( () -> { GameScene.show( new WndRaidTraits() ); return null; } );
		shot( "23b-traits" );
		onRender( () -> { topWindow().hide(); GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndGame() ); return null; } );
		shot( "23c-menu" );
		onRender( () -> { topWindow().hide(); return null; } );

		//an enemy with something the player lost
		onRender( () -> { Raid.lostItem = new Sword().upgrade( 4 ).identify( false ); Raid.lostItemFloor = 12; Dungeon.saveAll(); return null; } );
		openCamp();
		onRender( () -> { Raid.lostItem = null; Raid.curses.clear(); Raid.traits = new ArrayList<>(); InterlevelScene.mode = InterlevelScene.Mode.CONTINUE; Dungeon.hero = null; Game.switchScene( InterlevelScene.class ); return null; } );
		waitFor( "resumed", RaidTest::gameReady );
		check( Raid.lostItem instanceof Sword && Raid.curses.size() == 1 && Raid.traits.equals( traits ) && Dungeon.level.viewDistance == 5, "all of it is saved" );
		descend();
		Mob found = null;
		for (Mob m : Dungeon.level.mobs) if (m.buff( LostItemGuard.class ) != null) found = m;
		check( found != null, "the guard is there" );
		Mob guard = found;
		beside( guard );
		onRender( () -> { guard.buff( LostItemGuard.class ).act(); return null; } );
		shot( "24-guard" );
		onRender( () -> { GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob( guard ) ); return null; } );
		shot( "24a-guard-info" );
		onRender( () -> { topWindow().hide(); guard.die( Dungeon.hero ); return null; } );
		boolean sword = false;
		for (Heap h : Dungeon.level.heaps.valueList()) for (Item i : h.items) sword |= i instanceof Sword && i.level() == 4;
		check( sword && Raid.lostItem == null, "it gives the item back" );

		//every kind of encounter finds a place
		int gates = 0, altars = 0, floorsSeen = 0;
		while (true){
			floorsSeen++;
			if (gate() != null) gates++;
			if (Raid.onLastFloor()) break;
			descend();
		}
		System.out.println( "gates on the last floors: " + gates + " of " + floorsSeen );
		check( gates == 1, "the second gate" );

		//trophies
		onRender( () -> {
			new TrophyItem( Trophy.CANDLE ).collect();
			new TrophyItem( Trophy.STATUE ).collect();
			GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem( new TrophyItem( Trophy.CANDLE ) ) );
			return null;
		} );
		shot( "25-trophy" );
		int size = Camp.stashSize(), xp = Camp.xp, floors = Raid.floors, levels = Dungeon.hero.lvl - 6;
		onRender( () -> { Raid.extract(); ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
		waitFor( "camp", RaidTest::campReady );
		shot( "25a-result" );
		check( Camp.trophiesOwned() == 2 && Trophy.CANDLE.owned() && Camp.stashSize() == size+5, "trophies stay in the camp" );
		check( find( Camp.pack, TrophyItem.class ) == null, "they aren't kept as items" );
		//three traits, all of them dangers
		check( Camp.xp - xp == Math.round( (8*floors + 3*levels) * (1.5f + 0.45f) * 1.25f * 1.5f ), "dangers pay: " + (Camp.xp - xp) );
		onRender( () -> { topWindow().hide(); ((CampScene)Game.scene()).addToFront( new WndTrophies( (CampScene)Game.scene() ) ); return null; } );
		shot( "25c-trophies" );
		onRender( () -> { topWindow().hide(); return null; } );
		openCamp();
		check( Camp.trophiesOwned() == 2, "trophies are saved" );
		depart( HeroClass.WARRIOR );
		check( Dungeon.hero.HT == 24 && Raid.curses.isEmpty(), "a trophy helps on the next raid, and curses are gone" );

		//each trait and curse does what it says
		onRender( () -> {
			Raid.traits = new ArrayList<>();
			Raid.trophies = new boolean[Trophy.values().length];
			check( Raid.mobs( 10 ) == 10 && Raid.hungerSpeed() == 1 && Raid.regenDelay() == 1 && Raid.goldFound() == 1 && Raid.accuracy() == 1
					&& Raid.extraFinds().size() <= 2 && Raid.feeling() == null && Raid.heroDamage( 7 ) == 7, "no traits, no changes" );
			int items = Raid.extraItems();
			for (RaidTrait t : RaidTrait.values()) Raid.traits.add( t );
			Raid.floor = 5*RaidTrait.values().length;
			check( Raid.activeTraits().size() == RaidTrait.values().length, "all traits" );
			check( Raid.mobs( 10 ) == 14 && Raid.hungerSpeed() == 1.5f && Raid.regenDelay() == 1.75f && Math.abs( Raid.goldFound() / (1f + 0.06f*(Raid.floor-1)) - 1.6f ) < 0.001f && Raid.extraItems() == items+2
					&& Raid.extraFinds().size() >= 3 && Raid.feeling() == com.shatteredpixel.shatteredpixeldungeon.levels.Level.Feeling.LARGE, "traits work" );
			for (RaidCurse c : RaidCurse.values()) Raid.accept( c );
			check( Raid.hungerSpeed() == 2.25f && Math.abs( Raid.goldFound() / (1f + 0.06f*(Raid.floor-1)) - 0.8f ) < 0.001f && Raid.accuracy() == 0.8f, "curses add up" );
			float total = 0;
			for (int i = 0; i < 20000; i++) total += Raid.heroDamage( 7 );
			check( Math.abs( total/20000 - 7*0.85f ) < 0.05f, "weakness " + total/20000 );
			Raid.traits.clear();
			Raid.floor = 1;
			return null;
		} );
		onRender( () -> { Dungeon.saveAll(); return null; } );
		openCamp();
		onRender( () -> { Raid.abandon(); return null; } );
	}

	/** Everybody and everything new that can be met on a raid. */
	private static void meetings() throws Exception {
		//items that aren't in any of the usual categories
		onRender( () -> {
			ArrayList<Item> items = new ArrayList<>( java.util.Arrays.asList( new UpgradeKit.Tape(), new UpgradeKit.Glue(), new UpgradeKit.GoldenWrench(), new ProtectionScroll() ) );
			for (int i = 0; i < 500; i++){
				Camp.unlocked = i % 5;
				items.add( Junk.random() );
			}
			Camp.unlocked = 0;
			HashSet<Class<?>> kinds = new HashSet<>();
			for (Item item : items){
				kinds.add( item.getClass() );
				item.identify( false );
				check( !(item.name() + item.info() + item.desc()).contains( "!!!" ) && item.value() > 0, "text of " + item.getClass() + " " + item.info() );
				for (String action : item.actions( Dungeon.hero )) check( !item.actionName( action, Dungeon.hero ).contains( "!!!" ), "action " + action + " of " + item.getClass() );
				com.watabou.utils.Bundle saved = new com.watabou.utils.Bundle();
				saved.put( "item", item );
				check( saved.get( "item" ).getClass() == item.getClass(), "saved" );
			}
			check( kinds.size() == 18, "kinds of new items: " + kinds.size() );
			HashSet<Class<?>> shown = new HashSet<>();
			for (Item item : items) if (shown.add( item.getClass() )) Camp.stash.add( item );
			Camp.expansions = 4;
			((CampScene)Game.scene()).changed();
			return null;
		} );
		gear();
		shot( "30-new-items" );
		onRender( () -> { Camp.stash.clear(); return null; } );

		for (Biome biome : Biome.values()){
			depart( HeroClass.WARRIOR, biome, 8, false );
			onRender( () -> { Raid.minibossFloor = 0; Raid.oddities.clear(); return null; } );
			descend();
			int floor = Dungeon.depth;
			check( Raid.localMobs( floor ).size() == 2 || floor % 5 == 1, "locals live on " + floor );
			Mob local = Reflection.newInstance( Raid.localMobs( floor ).get( 0 ) );
			Mob boss = Miniboss.forBiome( biome );
			clearMobs();
			putBeside( local );
			putBeside( boss );
			for (Mob m : new Mob[]{ local, boss }) check( !(m.name() + m.info()).contains( "!!!" ), "text of " + m.getClass() );
			for (String key : new String[]{ "notice", "enrage" }) check( !Messages.get( boss, key ).contains( "!!!" ), key + " of " + boss.getClass() );
			onRender( () -> {
				//seen, then hurt
				boss.state = boss.HUNTING;
				boss.buff( Miniboss.class ).act();
				return null;
			} );
			shot( "31-" + biome.name().toLowerCase() );
			check( boss.sprite.height >= 14, "the miniboss is all there: " + boss.sprite.height );
			int mobs = Dungeon.level.mobs.size();
			onRender( () -> { boss.HP = boss.HT/3; boss.buff( Miniboss.class ).act(); return null; } );
			shot( "31a-" + biome.name().toLowerCase() + "-enraged" );
			if (biome == Biome.SEWERS || biome == Biome.CITY || biome == Biome.HALLS) check( Dungeon.level.mobs.size() > mobs, biome + " miniboss calls for help" );
			//everybody fights for a while
			for (int turn = 0; turn < 15; turn++){
				onRender( () -> { Dungeon.hero.HP = Dungeon.hero.HT = 9999; if (Dungeon.hero.ready) Dungeon.hero.rest( false ); return null; } );
				Thread.sleep( 60 );
			}
			int kills = Raid.slain.containsKey( boss.getClass() ) ? 1 : 0;
			check( kills == 0, "still standing" );
			waitFor( "turn", () -> Dungeon.hero.ready );
			onRender( () -> { boss.die( Dungeon.hero ); local.die( Dungeon.hero ); return null; } );
			check( Raid.feats[Raid.Feat.MINIBOSS.ordinal()] == 1 && Raid.slain.get( boss.getClass() ) == 1 && Raid.slain.get( local.getClass() ) >= 1, "they are counted" );
			boolean kit = false;
			for (Heap h : Dungeon.level.heaps.valueList()) for (Item i : h.items) kit |= i instanceof UpgradeKit;
			check( kit, "a miniboss leaves a kit" );

			if (biome == Biome.SEWERS || biome == Biome.CAVES) oddities( biome );
			if (biome == Biome.PRISON) useItems();
			if (biome == Biome.CITY) kits();
			if (biome == Biome.HALLS) savedEncounters();
			onRender( () -> { while (topWindow() != null) topWindow().hide(); Dungeon.hero.HP = Dungeon.hero.HT = 9999; Dungeon.saveAll(); return null; } );
			openCamp();
			onRender( () -> { Raid.abandon(); return null; } );
		}
	}

	private static void oddities( Biome biome ) throws Exception {
		for (Oddity.Kind kind : Oddity.Kind.values()){
			int meetings = Raid.feats[Raid.Feat.MEETING.ordinal()];
			for (int i = 0; i < 16; i++){
				int option = i % 2;
				clearMobs();
				Oddity oddity = new Oddity( kind );
				onRender( () -> { Dungeon.gold = 10000; Dungeon.hero.belongings.backpack.clear(); new com.shatteredpixel.shatteredpixeldungeon.items.food.Food().collect(); new Sword().identify( false ).collect(); return null; } );
				putBeside( oddity );
				if (i == 0){
					check( !(oddity.name() + oddity.description()).contains( "!!!" ), "text of " + kind );
					onRender( () -> { oddity.interact( Dungeon.hero ); return null; } );
					waitFor( "window of " + kind, () -> topWindow() != null );
					if (biome == Biome.SEWERS) shot( "32-" + kind.name().toLowerCase() );
					onRender( () -> { topWindow().hide(); return null; } );
				}
				onRender( () -> {
					GameLog.wipe();
					Item sword = Dungeon.hero.belongings.getItem( Sword.class );
					if (kind == Oddity.Kind.GNOME && option == 0) oddity.swap( sword );
					else oddity.choose( option );
					if (kind == Oddity.Kind.GNOME && option == 0){
						check( Dungeon.hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon.class ).level() == 1, "the gnome's item is better" );
					}
					return null;
				} );
				waitFor( "turn", () -> Dungeon.hero.ready );
				check( logText().length() > 0 && !logText().contains( "!!!" ), kind + " says: " + logText() );
				check( Dungeon.hero.isAlive(), kind + " isn't deadly" );
			}
			check( Raid.feats[Raid.Feat.MEETING.ordinal()] == meetings + 16, kind + " counts for tasks" );
		}
		onRender( () -> { while (topWindow() != null) topWindow().hide(); return null; } );
	}

	@SuppressWarnings("unchecked")
	private static String logText() throws Exception {
		return onRender( () -> {
			java.lang.reflect.Field field = GameLog.class.getDeclaredField( "entries" );
			field.setAccessible( true );
			String text = "";
			for (Object entry : (ArrayList<Object>)field.get( null )){
				java.lang.reflect.Field line = entry.getClass().getDeclaredField( "text" );
				line.setAccessible( true );
				text += line.get( entry ) + " | ";
			}
			return text;
		} );
	}

	private static void useItems() throws Exception {
		String[] actions = { "EAT", "DRINK", "USE", "SCRATCH" };
		for (int i = 0; i < 60; i++){
			clearMobs();
			Item item = i % 4 == 0 ? Junk.food() : i % 4 == 1 ? Junk.gadget() : i % 4 == 2 ? new com.shatteredpixel.shatteredpixeldungeon.raid.items.MysteryCan() : new com.shatteredpixel.shatteredpixeldungeon.raid.items.ScratchCard();
			onRender( () -> {
				GameLog.wipe();
				Dungeon.hero.HP = Dungeon.hero.HT = 9999;
				Dungeon.hero.belongings.backpack.clear();
				item.collect();
				for (String action : actions) if (item.actions( Dungeon.hero ).contains( action )) item.execute( Dungeon.hero, action );
				if (item.defaultAction() != null && item.defaultAction().equals( Item.AC_THROW )) item.cast( Dungeon.hero, Dungeon.hero.pos + 1 );
				return null;
			} );
			waitFor( "using " + item, () -> Dungeon.hero.ready );
			check( Dungeon.hero.isAlive() && !logText().contains( "!!!" ), item.getClass() + ": " + logText() );
			check( !Dungeon.hero.belongings.contains( item ), item.getClass() + " is used up" );
		}
		//every weapon in a fight
		for (Class<?> cls : new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.raid.items.PoopStick.class, com.shatteredpixel.shatteredpixeldungeon.raid.items.FryingPan.class,
				com.shatteredpixel.shatteredpixeldungeon.raid.items.Plunger.class, com.shatteredpixel.shatteredpixeldungeon.raid.items.CarDoor.class,
				com.shatteredpixel.shatteredpixeldungeon.raid.items.StopSign.class, com.shatteredpixel.shatteredpixeldungeon.raid.items.Chainsaw.class }){
			clearMobs();
			Mob target = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
			putBeside( target );
			onRender( () -> {
				target.HP = target.HT = 9999;
				Dungeon.hero.belongings.weapon = (KindOfWeapon)Reflection.newInstance( cls );
				for (int i = 0; i < 40; i++) Dungeon.hero.attack( target );
				check( target.HP < 9999, cls + " hurts" );
				return null;
			} );
		}
	}

	private static void kits() throws Exception {
		clearMobs();
		Item sword = new Sword().upgrade( 5 ).identify( false );
		ScrollOfUpgrade scrolls = new ScrollOfUpgrade();
		onRender( () -> {
			Dungeon.hero.belongings.backpack.clear();
			java.lang.reflect.Field user = Item.class.getDeclaredField( "curUser" );
			user.setAccessible( true );
			user.set( null, Dungeon.hero );
			sword.collect();
			scrolls.quantity( 500 ).identify( false ).collect();
			GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade( scrolls, sword, true ) );
			return null;
		} );
		shot( "33-no-kit" );
		onRender( () -> {
			topWindow().hide();
			check( UpgradeKit.needed( sword ) && !UpgradeKit.needed( new Sword().upgrade( 4 ) ), "kits are needed from +5" );
			new UpgradeKit.Tape().quantity( 100 ).collect();
			new UpgradeKit.Glue().quantity( 100 ).collect();
			new UpgradeKit.GoldenWrench().quantity( 100 ).collect();
			new ProtectionScroll().quantity( 100 ).collect();
			GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade( scrolls, sword, true ) );
			return null;
		} );
		shot( "33a-kits" );
		int worked = 0, kept = 0, lost = 0;
		for (int i = 0; i < 90; i++){
			boolean safe = i % 2 == 0;
			Class<?> cls = i % 3 == 0 ? UpgradeKit.Tape.class : i % 3 == 1 ? UpgradeKit.Glue.class : UpgradeKit.GoldenWrench.class;
			UpgradeKit kit = null;
			for (UpgradeKit k : Dungeon.hero.belongings.getAllItems( UpgradeKit.class )) if (k.getClass() == cls) kit = k;
			UpgradeKit used = kit;
			int left = kit.quantity(), scroll = scrolls.quantity(), papers = Dungeon.hero.belongings.getItem( ProtectionScroll.class ).quantity(), luck = Raid.kitLuck;
			onRender( () -> {
				while (topWindow() != null) topWindow().hide();
				sword.level( 7 );
				Dungeon.hero.ready = true;
				com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade w = new com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade( scrolls, sword, false );
				GameScene.show( w );
				java.lang.reflect.Field f = w.getClass().getDeclaredField( "protect" );
				f.setAccessible( true );
				((com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox)f.get( w )).checked( safe );
				w.upgrade( used );
				return null;
			} );
			check( kit.quantity() == left-1 && scrolls.quantity() == scroll-1, "a kit and a scroll are used up" );
			check( Dungeon.hero.belongings.getItem( ProtectionScroll.class ).quantity() == papers - (safe && sword.level() == 7 ? 1 : 0), "protection is used when it helps" );
			if (sword.level() == 8)                 { worked++; check( Raid.kitLuck == 0, "luck starts over" ); }
			else if (sword.level() == 7 && safe)    { kept++;   check( Raid.kitLuck == luck+10, "luck grows" ); }
			else if (sword.level() == 6 && !safe)   { lost++;   check( Raid.kitLuck == luck+10, "luck grows" ); }
			else check( false, "level " + sword.level() + " protected " + safe );
			waitFor( "turn", () -> Dungeon.hero.ready );
		}
		System.out.println( "kits: " + worked + " worked, " + kept + " protected, " + lost + " lost a level" );
		check( worked > 45 && kept > 0 && lost > 0, "kits have a chance" );
		check( !logText().contains( "!!!" ), logText() );
	}

	private static void savedEncounters() throws Exception {
		int kills = Raid.slain.size();
		onRender( () -> {
			Raid.minibossFloor = 7;
			Raid.oddities = new ArrayList<>( java.util.Arrays.asList( Oddity.Kind.GNOME, Oddity.Kind.RADIO ) );
			Raid.kitLuck = 30;
			Raid.minutes = 12.5f;
			Raid.feats[2] = 4;
			Dungeon.saveAll();
			return null;
		} );
		openCamp();
		onRender( () -> {
			Raid.minibossFloor = 0; Raid.oddities.clear(); Raid.kitLuck = 0; Raid.minutes = 0; Raid.feats = new int[4]; Raid.slain.clear();
			InterlevelScene.mode = InterlevelScene.Mode.CONTINUE; Dungeon.hero = null; Game.switchScene( InterlevelScene.class );
			return null;
		} );
		waitFor( "resumed", RaidTest::gameReady );
		check( Raid.minibossFloor == 7 && Raid.oddities.size() == 2 && Raid.oddities.get( 0 ) == Oddity.Kind.GNOME && Raid.kitLuck == 30
				&& Raid.minutes >= 12.5f && Raid.minutes < 13 && Raid.feats[2] == 4 && Raid.slain.size() == kills, "encounters are saved" );
		while (Raid.floor < 7) descend();
		boolean boss = false;
		for (Mob m : Dungeon.level.mobs) boss |= m.buff( Miniboss.class ) != null;
		check( boss, "the miniboss waits where it was planned" );
	}

	//the new ones only turn up sometimes, so many floors have to be made
	private static void secretRooms() throws Exception {
		HashSet<Class<?>> seen = new HashSet<>();
		depart( HeroClass.ROGUE, Biome.SEWERS, 5, false );
		//drawing a floor that isn't there yet would crash
		onRender( () -> { Dungeon.saveAll(); return null; } );
		openCamp();
		String found = onRender( () -> {
			Raid.active = true;
			for (int i = 0; i < 120 && seen.size() < 3; i++){
				Dungeon.seed = i;
				Dungeon.depth = 2 + i%3;
				Raid.floor = Dungeon.depth;
				com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel level = new com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel();
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom.initForRun();
				level.create();
				for (com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room r : level.rooms()){
					if (r.getClass().getSimpleName().matches( "Secret(Bunker|Workshop|Hobby)Room" )) seen.add( r.getClass() );
				}
			}
			Raid.active = false;
			return seen.toString();
		} );
		check( seen.size() == 3, "new secret rooms: " + found );
		onRender( () -> { Raid.abandon(); return null; } );
		openCamp();
	}

	private static void leaveEarly() throws Exception {
		onRender( () -> { Camp.unlocked = 0; Camp.deathStreak = 2; ((CampScene)Game.scene()).changed(); return null; } );
		depart( HeroClass.WARRIOR, Biome.SEWERS, 12, true );
		while (Raid.floor < 5) descend();
		check( Raid.canLeaveEarly() && !useExit(), "floor 5 has a way out" );
		waitFor( "window", () -> topWindow() instanceof WndLeaveEarly );
		shot( "34-leave-early" );
		select( 2 );
		check( Raid.active && Raid.floor == 5, "staying is fine" );
		int xp = Camp.xp, gold = Camp.gold, returns = Camp.extractions;
		onRender( () -> { Dungeon.gold = 100; Dungeon.hero.belongings.backpack.clear(); new Sword().upgrade( 1 ).collect(); return null; } );
		check( !useExit(), "asks again" );
		waitFor( "window", () -> topWindow() instanceof WndLeaveEarly );
		select( 1 );
		waitFor( "camp", RaidTest::campReady );
		shot( "34a-left-early" );
		check( Camp.gold == gold+100 && Camp.extractions == returns && Camp.unlocked == 0 && Camp.deathStreak == 0, "leaving early isn't a completed raid" );
		int gained = Camp.xp - xp;
		check( gained > 0 && gained <= Math.round( 1.25f*8*5 ) && find( Camp.pack, Sword.class ) != null, "but it gives something: " + gained );
		check( Camp.journal.get( 0 ).outcome == RaidRecord.Outcome.EARLY && !Camp.journal.get( 0 ).desc().contains( "!!!" ), Camp.journal.get( 0 ).desc() );
		check( !Raid.inProgress(), "and it's over" );
		onRender( () -> { topWindow().hide(); return null; } );
	}

	/** The first outing, systems showing up one by one, warnings, stakes, and the report. */
	private static java.util.List<com.watabou.noosa.Gizmo> membersOf( com.watabou.noosa.Group group ) throws Exception {
		java.lang.reflect.Field field = com.watabou.noosa.Group.class.getDeclaredField( "members" );
		field.setAccessible( true );
		return new ArrayList<>( (ArrayList<com.watabou.noosa.Gizmo>) field.get( group ) );
	}

	private static void gentle() throws Exception {
		onRender( () -> {
			Camp.startOver();
			Camp.founded = true;
			Camp.heroClass = HeroClass.WARRIOR;
			Camp.save();
			ShatteredPixelDungeon.switchNoFade( CampScene.class );
			return null;
		} );
		openCamp();
		onRender( () -> {
			if (topWindow() != null) topWindow().hide();
			for (int i = 0; i < 500; i++){
				ArrayList<RaidOffer> early = RaidOffer.forCamp( 2, 5, 1 );
				ArrayList<RaidOffer> middle = RaidOffer.forCamp( 2, 5, 2 );
				check( early.size() == 3 && middle.size() == 3, "three offers after the recon" );
				for (RaidOffer o : early) check( o.contract == null, "no contracts yet" );
				for (RaidOffer o : middle) check( o.contract != null, "contracts after two returns" );
				for (RaidOffer o : early) for (RaidTrait t : o.traits) check( t.basic(), "only plain traits: " + t );
			}
			check( RaidOffer.forCamp( 0, 3, 0 ).size() == 3 && RaidOffer.forCamp( 0, 2, 0 ).get( 0 ).recon, "the recon can be tried a few times" );
			Camp.offers.clear();
			invoke( "chooseRaid" );
			return null;
		} );
		check( Camp.offers.size() == 1 && Camp.offers.get( 0 ).recon, "a new camp starts with a recon" );
		shot( "70-recon-offer" );
		select( 0 );
		shot( "70a-recon" );
		onRender( () -> { topWindow().hide(); Camp.load(); return null; } );
		check( Camp.offers.get( 0 ).recon, "the recon is saved as one" );
		for (int i = 0; i < 4; i++){
			depart( HeroClass.WARRIOR, RaidOffer.recon(), false );
			check( Raid.recon && !Raid.hasBoss && Raid.minibossFloor == 0 && Raid.gateFloors.isEmpty() && Raid.floors == 5, "nothing to be surprised by" );
			while (!Raid.onLastFloor()){
				descend();
				check( Raid.dangers().isEmpty(), "no dangers " + Raid.dangers() );
				for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs){
					check( !(m instanceof CursedAltar) && !(m instanceof HellGate), "no altars or gates" );
				}
			}
			onRender( () -> { Raid.abandon(); return null; } );
			openCamp();
			onRender( () -> { if (topWindow() != null) topWindow().hide(); return null; } );
		}

		//warnings, what is at stake on the way out, and what was left unused
		onRender( () -> { Camp.extractions = 5; return null; } );
		depart( HeroClass.WARRIOR, new RaidOffer( Biome.PRISON, 9, new ArrayList<>( java.util.Arrays.asList( RaidTrait.FURY, RaidTrait.DARKNESS ) ) ), false );
		onRender( () -> {
			Raid.minibossFloor = 2;
			Raid.gateFloors.clear();
			Raid.gateFloors.add( 2 );
			return null;
		} );
		descend();
		check( Raid.dangers().size() == 2, "warned of both " + Raid.dangers() );
		waitFor( "warning", () -> topWindow() instanceof com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage );
		shot( "71-warning" );
		onRender( () -> { topWindow().hide(); return null; } );
		while (Raid.floor < 5){
			descend();
			onRender( () -> { if (topWindow() != null) topWindow().hide(); return null; } );
		}
		onRender( () -> {
			Dungeon.gold = 350;
			new Sword().upgrade( 3 ).identify().collect();
			return null;
		} );
		check( !useExit(), "a way out" );
		waitFor( "window", () -> topWindow() instanceof WndLeaveEarly );
		shot( "72-stakes" );
		onRender( () -> {
			topWindow().hide();
			new PotionOfHealing().identify().collect();
			new EvacuationScroll().identify().collect();
			Raid.lose( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton() );
			ShatteredPixelDungeon.switchScene( CampScene.class );
			return null;
		} );
		check( Raid.lastResult.unused.size() == 2, "what could have helped: " + Raid.lastResult.unused );
		waitFor( "camp", RaidTest::campReady );
		check( topWindow() != null, "the summary" );
		shot( "73-death" );
		String report = TestReport.text();
		System.out.println( report );
		check( report.contains( "unused [" ) && report.contains( "FURY" ) && !report.contains( "!!!" ), "report" );
		onRender( () -> {
			topWindow().hide();
			((CampScene)Game.scene()).addToFront( new WndRaidLog( (CampScene)Game.scene(), 0 ) );
			return null;
		} );
		shot( "74-journal-report" );
		onRender( () -> {
			topWindow().hide();
			Messages.setup( Languages.ENGLISH );
			((CampScene)Game.scene()).addToFront( new WndRaidLog( (CampScene)Game.scene(), 0 ) );
			return null;
		} );
		shot( "74a-journal-en" );
		onRender( () -> { topWindow().hide(); Messages.setup( Languages.POLISH ); Camp.offers.clear(); invoke( "chooseRaid" ); return null; } );
		shot( "75-offers-info" );
		onRender( () -> { topWindow().hide(); return null; } );
	}

	/** Contracts, meals, the newer traits and the series of returns. */
	private static void extras() throws Exception {
		onRender( () -> {
			Camp.unlocked = 4;
			for (int i = 0; i < 3000; i++){
				ArrayList<RaidOffer> offers = RaidOffer.random( i % 5 );
				HashSet<RaidContract.Type> types = new HashSet<>();
				for (RaidOffer o : offers){
					check( o.contract != null && o.contract.gold > 0 && o.contract.target > 0, "every offer has a job" );
					check( !o.contract.type.longer || o.floors >= 8, "short raids have the simpler jobs: " + o.contract.type );
					check( !o.contract.desc( o.biome ).contains( "!!!" ), "text of " + o.contract.type );
					types.add( o.contract.type );
				}
				check( types.size() == 3, "jobs differ" );
			}
			for (RaidContract.Type t : RaidContract.Type.values()) for (Biome b : Biome.values()){
				check( !new RaidContract( t, 10, b ).desc( b ).contains( "!!!" ), "text of " + t + " " + b );
			}
			for (Meal m : Meal.values()) check( !(m.title() + m.desc()).contains( "!!!" ), "text of " + m );

			Camp.streak = 0;
			Camp.meal = null;
			Camp.gold = Meal.price() - 1;
			check( !Camp.cook( Meal.SOUP ) && Camp.meal == null, "no money, no soup" );
			Camp.gold = Meal.price() + 10;
			check( Camp.cook( Meal.COFFEE ) && Camp.gold == 10, "bought" );
			check( Camp.cook( Meal.SOUP ) && Camp.gold == 10 && Camp.meal == Meal.SOUP, "swapped for free" );
			Camp.extractions = Math.max( Camp.extractions, RaidOffer.ALL_UNLOCKED );
			Camp.offers.clear();
			Camp.unlocked = 0;
			((CampScene)Game.scene()).changed();
			return null;
		} );
		shot( "60-camp-kettle" );
		onRender( () -> { ((CampScene)Game.scene()).showKettle(); return null; } );
		shot( "60a-kettle" );
		onRender( () -> { topWindow().hide(); invoke( "chooseRaid" ); return null; } );
		select( 0 );
		shot( "60b-offer" );
		onRender( () -> { topWindow().hide(); Camp.load(); return null; } );
		check( Camp.meal == Meal.SOUP && Camp.offers.get( 0 ).contract != null, "meal and jobs are saved" );

		//every kind of job can be done, and pays once
		for (RaidContract.Type type : RaidContract.Type.values()){
			openCamp();
			onRender( () -> { if (topWindow() != null) topWindow().hide(); Camp.meal = Meal.SOUP; return null; } );
			RaidOffer offer = new RaidOffer( Biome.PRISON, 9, new ArrayList<>() );
			offer.contract = new RaidContract( type, 9, Biome.PRISON );
			depart( HeroClass.WARRIOR, offer, false );
			check( Raid.meal == Meal.SOUP && Camp.meal == null, "the meal was eaten" );
			check( Dungeon.hero.HT == Math.round( 1.15f * onRender( () -> { Raid.meal = null; Dungeon.hero.updateHT( false ); int plain = Dungeon.hero.HT; Raid.meal = Meal.SOUP; Dungeon.hero.updateHT( false ); return plain; } ) ), "soup gives health: " + Dungeon.hero.HT );
			check( Raid.contractProgress() == 0, "nothing done yet" );
			if (type == RaidContract.Type.DEMOLISH) check( !Raid.gateFloors.isEmpty(), "there is a gate to tear down" );
			if (type == RaidContract.Type.BOUNTY) check( Raid.minibossFloor > 0, "there is somebody to defeat" );
			//go down and look for the parcel on the way
			boolean found = false;
			while (!Raid.onLastFloor()){
				descend();
				found |= onRender( () -> {
					for (com.shatteredpixel.shatteredpixeldungeon.items.Heap h : Dungeon.level.heaps.valueList()){
						for (Item i : h.items) if (i instanceof Parcel){ h.pickUp().collect(); return true; }
					}
					return false;
				} );
			}
			check( found == (type == RaidContract.Type.PARCEL), "a parcel only for its job: " + type + " " + found );
			onRender( () -> {
				switch (type){
					case CULL:      Statistics.enemiesSlain = 100; break;
					case PEST:      Raid.slain.put( com.shatteredpixel.shatteredpixeldungeon.raid.mobs.Scavenger.class, 20 ); break;
					case BOUNTY:    Raid.did( Raid.Feat.MINIBOSS ); break;
					case DEMOLISH:  Raid.did( Raid.Feat.GATE ); break;
					default:
				}
				return null;
			} );
			check( Raid.contractProgress() == offer.contract.target, "done: " + type + " " + Raid.contractProgress() );
			if (type == RaidContract.Type.PARCEL){
				onRender( () -> { GameScene.show( new WndRaidTraits() ); return null; } );
				shot( "61-job-in-raid" );
				onRender( () -> { topWindow().hide(); return null; } );
			}
			int gold = Camp.gold, streak = Camp.streak;
			int expected = onRender( () -> {
				Dungeon.gold = 1000;
				return 1000 + Math.round( 1000 * (RaidLength.MEDIUM.gold + Raid.threat.gold() + Camp.streakBonus()) ) + offer.contract.gold;
			} );
			onRender( () -> { Raid.extract(); ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
			waitFor( "camp", RaidTest::campReady );
			check( Camp.gold - gold == expected, "paid " + (Camp.gold - gold) + " instead of " + expected );
			check( Camp.streak == streak+1 && find( Camp.pack, Parcel.class ) == null, "series grows, parcel is handed over" );
			if (type == RaidContract.Type.CULL) shot( "62-job-paid" );
		}
		check( Camp.streak == 5 && Math.abs( Camp.streakBonus() - 0.25f ) < 0.001f, "series " + Camp.streak );

		//a death ends the series, and pays nothing
		onRender( () -> { if (topWindow() != null) topWindow().hide(); Camp.gold = 0; return null; } );
		RaidOffer offer = new RaidOffer( Biome.SEWERS, 9, new ArrayList<>( java.util.Arrays.asList( RaidTrait.HASTE, RaidTrait.LEECH ) ) );
		offer.contract = new RaidContract( RaidContract.Type.CULL, 9, Biome.SEWERS );
		depart( HeroClass.WARRIOR, offer, false );
		onRender( () -> {
			//the second trait joins on floor 6
			Raid.floor = 6;
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob rat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
			check( Math.abs( rat.speed() - 1.25f ) < 0.001f, "faster enemies " + rat.speed() );
			rat.HP = 1;
			Raid.damageToHero( 6, rat );
			check( rat.HP > 1, "ticks heal " + rat.HP );
			Statistics.enemiesSlain = 500;
			Raid.lose( rat );
			return null;
		} );
		check( Camp.streak == 0 && Camp.gold == 0 && !Raid.lastResult.contractDone, "nothing for the dead" );
		openCamp();
		onRender( () -> { if (topWindow() != null) topWindow().hide(); return null; } );

		//minibosses have habits
		onRender( () -> {
			HashSet<Miniboss.Temper> tempers = new HashSet<>();
			for (int i = 0; i < 200; i++){
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob boss = Miniboss.forBiome( Biome.values()[i%5] );
				Miniboss mark = boss.buff( Miniboss.class );
				tempers.add( mark.temper );
				com.watabou.utils.Bundle saved = new com.watabou.utils.Bundle();
				saved.put( "mark", mark );
				check( ((Miniboss)saved.get( "mark" )).temper == mark.temper, "habit is saved" );
				if (i < 5) check( !Messages.get( Miniboss.class, mark.temper.name() ).contains( "!!!" ), "text of " + mark.temper );
			}
			check( tempers.size() == 3, "all habits show up" );
			return null;
		} );

		//first aid and more to find
		offer = new RaidOffer( Biome.SEWERS, 9, new ArrayList<>( java.util.Arrays.asList( RaidTrait.MEDIC, RaidTrait.CANTEEN, RaidTrait.SCRAPYARD ) ) );
		depart( HeroClass.WARRIOR, offer, false );
		onRender( () -> {
			Raid.floor = 2;
			Dungeon.hero.HP = 1;
			Raid.reachedNewFloor();
			check( Dungeon.hero.HP > 1, "first aid" );
			Raid.traits = new ArrayList<>( java.util.Arrays.asList( RaidTrait.CANTEEN ) );
			int food = 0;
			for (Item i : Raid.extraFinds()) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food) food++;
			check( food >= 1, "food on each floor" );
			Raid.abandon();
			return null;
		} );
		openCamp();
		onRender( () -> {
			Messages.setup( Languages.ENGLISH );
			Camp.meal = Meal.TEA;
			((CampScene)Game.scene()).changed();
			((CampScene)Game.scene()).showKettle();
			return null;
		} );
		shot( "63-kettle-en" );
		onRender( () -> { topWindow().hide(); invoke( "chooseRaid" ); return null; } );
		select( 0 );
		shot( "63a-offer-en" );
		onRender( () -> { topWindow().hide(); Messages.setup( Languages.POLISH ); return null; } );
	}

	/** The cipher and the door to the surface. */
	private static void finale() throws Exception {
		onRender( () -> { Camp.xp = 0; return null; } );
		check( !Camp.canOpenDoor() && !Camp.surfaced, "the door is locked" );
		onRender( () -> {
			for (int i = 0; i < 300; i++){
				Camp.cipher = new boolean[]{ true, true, false, true, true };
				for (RaidOffer o : RaidOffer.random( 4 )) check( o.cipherWaits() == (o.floors >= 12 && o.biome == Biome.CAVES), "where the piece is" );
			}
			((CampScene)Game.scene()).changed();
			return null;
		} );
		String known = Camp.cipherText();
		check( known.split( " " ).length == 5 && known.split( " " )[2].equals( "?" ), known );
		onRender( () -> { invoke( "showDoor" ); return null; } );
		shot( "40-door-locked" );
		onRender( () -> { topWindow().hide(); Camp.unlocked = 2; Raid.depart( new RaidOffer( Biome.CAVES, 12, new ArrayList<>() ) ); return null; } );
		waitFor( "raid", RaidTest::gameReady );
		check( Raid.hasBoss, "the boss with the missing piece is certainly there" );
		while (!Raid.onLastFloor()) descend();
		onRender( () -> { Raid.extract(); ShatteredPixelDungeon.switchScene( CampScene.class ); return null; } );
		waitFor( "camp", RaidTest::campReady );
		check( Camp.canOpenDoor() && !Camp.cipherText().contains( "?" ) && Camp.cipherText().replace( "?", "" ).startsWith( known.substring( 0, 3 ) ), "the whole cipher: " + Camp.cipherText() );
		shot( "41-cipher" );
		onRender( () -> { topWindow().hide(); return null; } );
		shot( "41a-camp" );
		onRender( () -> { invoke( "showDoor" ); return null; } );
		shot( "42-door-ready" );
		select( 0 );
		waitFor( "surface", () -> Game.scene() instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.SurfaceEndingScene );
		shot( "43-surface" );
		openCamp();
		check( Camp.surfaced && Camp.canOpenDoor(), "it stays open" );
		onRender( () -> { invoke( "showDoor" ); return null; } );
		shot( "44-door-open" );
		onRender( () -> { topWindow().hide(); return null; } );
		depart( HeroClass.WARRIOR );
		check( Raid.active, "and the game goes on" );
		onRender( () -> { Raid.abandon(); return null; } );
		openCamp();
		//the same screens in the other language
		onRender( () -> { SPDSettings.language( Languages.ENGLISH ); Messages.setup( Languages.ENGLISH ); return null; } );
		openCamp();
		shot( "45-english" );
		visit( CampBuilding.BOARD );
		shot( "45a-english" );
		onRender( () -> { SPDSettings.language( Languages.POLISH ); Messages.setup( Languages.POLISH ); return null; } );
		openCamp();
	}

	private static void gear() throws Exception {
		onRender( () -> {
			java.lang.reflect.Method m = CampScene.class.getDeclaredMethod( "visit", CampYard.Place.class );
			m.setAccessible( true );
			m.invoke( Game.scene(), CampYard.Place.STASH );
			return null;
		} );
	}

	private static void clearMobs() throws Exception {
		//nobody may disappear in the middle of their turn
		waitFor( "turn", () -> { while (topWindow() != null) topWindow().hide(); return Dungeon.hero.ready; } );
		onRender( () -> {
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){ m.destroy(); if (m.sprite != null) m.sprite.killAndErase(); }
			Dungeon.hero.HP = Dungeon.hero.HT = 9999;
			return null;
		} );
	}

	private static void putBeside( Mob mob ) throws Exception {
		onRender( () -> {
			//somewhere with room for everybody
			int best = Dungeon.hero.pos, most = 0;
			for (int cell = Dungeon.level.width()+1; cell < Dungeon.level.length()-Dungeon.level.width()-1; cell++){
				if (!Dungeon.level.passable[cell] || com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) != null) continue;
				int free = 0;
				for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[cell+i] && Dungeon.level.map[cell+i] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR) free++;
				if (free > most){ most = free; best = cell; }
			}
			boolean alone = true;
			for (Mob m : Dungeon.level.mobs) alone &= !Dungeon.level.adjacent( m.pos, Dungeon.hero.pos );
			if (alone) Dungeon.hero.pos = best;
			Dungeon.hero.sprite.place( Dungeon.hero.pos );
			for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int cell = Dungeon.hero.pos + i;
				if (Dungeon.level.passable[cell] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) == null) mob.pos = cell;
			}
			check( mob.pos > 0, "there's room" );
			GameScene.add( mob );
			Dungeon.observe();
			GameScene.updateFog();
			mob.sprite.visible = true;
			com.watabou.noosa.Camera.main.snapTo( Dungeon.hero.sprite.center() );
			return null;
		} );
	}

	private static HellGate gate(){
		for (Mob m : Dungeon.level.mobs) if (m instanceof HellGate) return (HellGate)m;
		return null;
	}

	//puts the hero next to an enemy
	private static void beside( Mob mob ) throws Exception {
		onRender( () -> {
			for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int cell = mob.pos + i;
				if (Dungeon.level.passable[cell] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) == null) Dungeon.hero.pos = cell;
			}
			Dungeon.hero.sprite.place( Dungeon.hero.pos );
			Dungeon.hero.HP = Dungeon.hero.HT = 9999;
			Dungeon.observe();
			GameScene.updateFog();
			mob.sprite.visible = true;
			com.watabou.noosa.Camera.main.snapTo( Dungeon.hero.sprite.center() );
			return null;
		} );
	}

	// *** Helpers ***

	private static void openCamp() throws Exception {
		onRender( () -> { ShatteredPixelDungeon.switchNoFade( CampScene.class ); return null; } );
		Thread.sleep( 300 );
		waitFor( "camp", RaidTest::campReady );
	}

	private static void depart( HeroClass cls ) throws Exception {
		depart( cls, Biome.SEWERS, 5, false );
	}

	//bosses are random, so tests set them before leaving the first floor
	private static void depart( HeroClass cls, Biome biome, int floors, boolean boss ) throws Exception {
		depart( cls, new RaidOffer( biome, floors, new ArrayList<>() ), boss );
	}

	private static void depart( HeroClass cls, RaidOffer offer, boolean boss ) throws Exception {
		onRender( () -> { Camp.heroClass = cls; Raid.depart( offer ); return null; } );
		waitFor( "raid", RaidTest::gameReady );
		check( Raid.floors == offer.floors && Raid.biome == offer.biome, "the raid is as offered" );
		//tests that look for something the player lost put it there themselves
		onRender( () -> { Raid.hasBoss = boss; Raid.lostItem = null; return null; } );
	}

	private static void depart( HeroClass cls, Biome biome ) throws Exception {
		depart( cls, new RaidOffer( biome, com.watabou.utils.Random.IntRange( Biome.MIN_FLOORS, Biome.MAX_FLOORS ), new ArrayList<>() ), false );
	}

	private static boolean useExit() throws Exception {
		return onRender( () -> {
			LevelTransition exit = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT );
			Dungeon.hero.pos = exit.cell();
			return Dungeon.level.activateTransition( Dungeon.hero, exit );
		} );
	}

	private static void descend() throws Exception {
		int floor = Raid.floor;
		if (Raid.canLeaveEarly()){
			check( !useExit(), "some floors have another way out" );
			waitFor( "window", () -> topWindow() instanceof WndLeaveEarly );
			select( 0 );
		} else {
			check( useExit(), "stairs work" );
		}
		waitFor( "floor " + (floor+1), () -> gameReady() && Raid.floor == floor+1 );
	}

	private static boolean gameReady(){
		return Game.scene() instanceof GameScene && Dungeon.hero != null && Dungeon.level != null && Dungeon.hero.sprite != null;
	}

	private static boolean campReady(){
		return Game.scene() instanceof CampScene && Dungeon.hero != null && Dungeon.level == null;
	}

	private static Item find( ArrayList<Item> list, Class<? extends Item> cls ){
		for (Item i : list) if (cls.isInstance( i )) return i;
		return null;
	}

	private static Window topWindow(){
		Window top = null;
		try {
			java.lang.reflect.Field f = Group.class.getDeclaredField( "members" );
			f.setAccessible( true );
			for (Object g : (ArrayList<?>)f.get( Game.scene() )){
				if (g instanceof Window && ((Gizmo)g).alive) top = (Window)g;
			}
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException( e );
		}
		return top;
	}

	private static <T> T onRender( Callable<T> action ) throws Exception {
		FutureTask<T> task = new FutureTask<>( action );
		Gdx.app.postRunnable( task );
		return task.get();
	}

	private static void waitFor( String what, Callable<Boolean> condition ) throws Exception {
		long end = System.currentTimeMillis() + 30_000;
		while (!onRender( condition )){
			if (System.currentTimeMillis() > end) throw new AssertionError( "timed out waiting for: " + what );
			Thread.sleep( 20 );
		}
	}

	private static void check( boolean ok, String what ){
		if (!ok) throw new AssertionError( what );
	}

	private static void shot( String name ) throws Exception {
		Thread.sleep( 900 );
		onRender( () -> {
			Pixmap p = Pixmap.createFromFrameBuffer( 0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight() );
			PixmapIO.writePNG( new Lwjgl3FileHandle( new File( out, name + ".png" ).getAbsolutePath(), Files.FileType.Absolute ), p, 1, true );
			p.dispose();
			return null;
		} );
	}
}
