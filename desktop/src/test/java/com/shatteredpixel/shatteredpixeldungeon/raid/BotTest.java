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

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3FileHandle;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopPlatformSupport;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PathFinder;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Plays raid after raid on its own with nothing made easier, to look for crashes, dead ends and missing texts,
 * and to see roughly how hard raids are. It plays worse than a person would.
 * Arguments: output folder, minutes, class or ANY, seed, unlocked biome, camp level,
 * and "sturdy" for a hero who heals whenever they are about to die, to see all of a raid,
 * and "geared" for the weapon and armor that a camp could have by then
 */
public class BotTest {

	private static File out;
	private static long end;
	private static Random rng;
	private static HeroClass cls;
	private static int unlocked, campLevel;
	private static boolean sturdy, geared;

	//progress of the current raid
	private static long lastChange = System.currentTimeMillis();
	private static float lastTime;
	private static String lastState = "";
	private static int actionsHere, searches, floorSeen, rests, raids, shots, turnsHere;
	private static HashSet<Integer> given = new HashSet<>();
	private static HashSet<String> reported = new HashSet<>();
	private static final ArrayDeque<String> log = new ArrayDeque<>();
	private static String doing = "";

	public static void main( String[] args ) throws Exception {
		out = new File( args[0] );
		out.mkdirs();
		end = System.currentTimeMillis() + (long)(Float.parseFloat( args[1] ) * 60000);
		long seed = Long.parseLong( args[3] );
		rng = new Random( seed );
		cls = args[2].equals( "ANY" ) ? null : HeroClass.valueOf( args[2] );
		unlocked = Integer.parseInt( args[4] );
		campLevel = Integer.parseInt( args[5] );
		sturdy = args.length > 6 && args[6].contains( "sturdy" );
		geared = args.length > 6 && args[6].contains( "geared" );

		String base = java.nio.file.Files.createTempDirectory( "bot" ).toString() + "/";
		Game.version = "test";
		Game.versionCode = 947;
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setWindowedMode( 270, 480 );
		config.disableAudio( true );
		config.useVsync( false );
		config.setForegroundFPS( 0 );
		SPDSettings.set( new Lwjgl3Preferences( new Lwjgl3FileHandle( base + "settings.xml", Files.FileType.Absolute ) ) );
		FileUtils.setDefaultFileProperties( Files.FileType.Absolute, base );
		Thread.setDefaultUncaughtExceptionHandler( (t, e) -> fail( "crash in " + t.getName(), e ) );

		GLog.update.add( text -> {
			synchronized (log) {
				log.add( text );
				if (log.size() > 40) log.poll();
			}
			text( text );
			return false;
		} );

		new Lwjgl3Application( new ShatteredPixelDungeon( new DesktopPlatformSupport(){
			@Override
			public void updateSystemUI() {}
		} ){
			private boolean started;

			@Override
			public void render() {
				if (!started){
					super.render();
					started = true;
					SPDSettings.language( Languages.POLISH );
					Messages.setup( Languages.POLISH );
					SPDSettings.intro( false );
					//with finishers and the rest of the things for supporters, in random kinds
					if (args.length > 6 && args[6].contains( "supporter" )){
						com.shatteredpixel.shatteredpixeldungeon.raid.support.Support.shop.buy( 0, () -> {} );
						for (com.shatteredpixel.shatteredpixeldungeon.raid.support.Support.Extra e : com.shatteredpixel.shatteredpixeldungeon.raid.support.Support.Extra.values())
							e.pick( e.options[e.options.length-1] );
					}
					SPDSettings.interfaceSize( 0 );
					for (int i = 1; i <= 5; i++) Document.INTROS.readPage( i );
					SPDSettings.version( Game.versionCode );
					Camp.founded = true;
					switchNoFade( CampScene.class );
					return;
				}
				Game.timeScale = Game.scene() instanceof GameScene ? 40f : 5f;
				super.render();
				try {
					BotTest.step();
				} catch (Throwable e){
					fail( "bot step", e );
				}
			}
		}, config );
	}

	private static void fail( String what, Throwable e ){
		System.out.println( "FAILURE " + what + " " + state() );
		e.printStackTrace( System.out );
		synchronized (log) { System.out.println( String.join( "\n  ", log ) ); }
		System.out.flush();
		Runtime.getRuntime().halt( 1 );
	}

	private static String state(){
		if (Dungeon.hero == null) return "no hero";
		return Game.scene().getClass().getSimpleName() + " " + Dungeon.hero.heroClass + " " + Raid.biome + " floor " + Raid.floor + "/" + Raid.floors + " depth " + Dungeon.depth
				+ " lvl " + Dungeon.hero.lvl + " HP " + Dungeon.hero.HP + "/" + Dungeon.hero.HT + " traits " + Raid.activeTraits() + " doing " + doing + " seed " + Dungeon.seed;
	}

	private static String about = "";

	private static void text( Object source, String text ){
		about = source.getClass().getSimpleName();
		text( text );
		about = "";
	}

	private static void text( String text ){
		if (text != null && (text.contains( "!!!" ) || text.contains( "%1$" ) || text.contains( "%s" ) || text.contains( "%d" ))) report( "bad text: " + about + " " + text );
	}

	private static void report( String what ){
		if (reported.add( what )) System.out.println( "REPORT " + what + " | " + state() );
	}

	private static void shot( String name ){
		if (shots++ > 40) return;
		Pixmap p = Pixmap.createFromFrameBuffer( 0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight() );
		PixmapIO.writePNG( new Lwjgl3FileHandle( new File( out, name + ".png" ).getAbsolutePath(), Files.FileType.Absolute ), p, 1, true );
		p.dispose();
	}

	private static long beat;
	private static int frames;

	private static int lastHP;

	private static void step() throws Exception {
		if (sturdy && Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.hero.HP < Dungeon.hero.HT*0.9f && Dungeon.level != null) Dungeon.hero.HP = Dungeon.hero.HT;
		if (Dungeon.hero != null && Dungeon.level != null && Dungeon.hero.HP != lastHP){
			StringBuilder near = new StringBuilder();
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (Dungeon.level.distance( m.pos, Dungeon.hero.pos ) <= 2) near.append( m.getClass().getSimpleName() ).append( m.HP ).append( ' ' );
			synchronized (log) { log.add( (int)Actor.now() + ":HP" + Dungeon.hero.HP + "[" + near.toString().trim() + "]" + doing.split( " " )[0] ); if (log.size() > 40) log.poll(); }
			lastHP = Dungeon.hero.HP;
		}
		frames++;
		if (System.currentTimeMillis() - beat > 15000){
			beat = System.currentTimeMillis();
			System.out.println( "beat frames " + frames + " " + Game.scene().getClass().getSimpleName() + " " + state() + " actions " + actionsHere );
			System.out.flush();
		}
		if (Game.scene() instanceof CampScene && Dungeon.level == null) {
			if (System.currentTimeMillis() > end){
				System.out.println( "BOT DONE raids " + raids );
				System.out.flush();
				Runtime.getRuntime().halt( 0 );
			}
			camp();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.hero == null || Dungeon.level == null || Game.switchingScene()){
			watch( "loading" );
			return;
		}
		Hero hero = Dungeon.hero;
		if (!Raid.active){
			if (!hero.isAlive()){
				finished( "died" );
				ShatteredPixelDungeon.switchNoFade( CampScene.class );
			}
			return;
		}
		if (floorSeen != Raid.floor) newFloor();

		Window w = topWindow();
		if (w != null){
			window( w );
			watch( "window " + w.getClass().getSimpleName() );
			return;
		}
		watch( "game " + hero.pos + " " + hero.HP + " " + Actor.now() );
		if (!hero.ready || !hero.isAlive() || hero.curAction != null) return;
		if (Dungeon.hero.sprite == null || Dungeon.hero.sprite.isMoving) return;
		play( hero );
	}

	//reports when nothing changes for too long
	private static void watch( String state ){
		if (!state.equals( lastState )){
			lastState = state;
			lastChange = System.currentTimeMillis();
		} else if (System.currentTimeMillis() - lastChange > 25000){
			for (Map.Entry<Thread, StackTraceElement[]> t : Thread.getAllStackTraces().entrySet()){
				if (t.getKey().getName().contains( "Actor" )) for (StackTraceElement e : t.getValue()) System.out.println( "    " + e );
			}
			shot( "frozen-" + raids );
			//who holds up the clock, a few times over
			try {
				java.lang.reflect.Field all = Actor.class.getDeclaredField( "all" );
				all.setAccessible( true );
				java.lang.reflect.Field time = Actor.class.getDeclaredField( "time" );
				time.setAccessible( true );
				for (int i = 0; i < 3; i++){
					ArrayList<Object> actors = new ArrayList<>();
					synchronized (Actor.class){ actors.addAll( (java.util.Collection<?>)all.get( null ) ); }
					for (Object a : actors){
						float t = time.getFloat( a );
						if (t <= Actor.now() + 0.01f) System.out.println( "    due " + i + " " + a.getClass().getName() + " time " + t + " now " + Actor.now()
								+ (a instanceof com.shatteredpixel.shatteredpixeldungeon.actors.Char ? " pos " + ((com.shatteredpixel.shatteredpixeldungeon.actors.Char)a).pos + " hp " + ((com.shatteredpixel.shatteredpixeldungeon.actors.Char)a).HP : "") );
					}
					Thread.sleep( 200 );
				}
			} catch (Exception e){
				System.out.println( "    " + e );
			}
			try {
				java.lang.reflect.Field current = Actor.class.getDeclaredField( "current" );
				current.setAccessible( true );
				Object acting = current.get( null );
				System.out.println( "    acting " + acting );
				if (acting instanceof com.shatteredpixel.shatteredpixeldungeon.actors.Char){
					com.shatteredpixel.shatteredpixeldungeon.actors.Char c = (com.shatteredpixel.shatteredpixeldungeon.actors.Char)acting;
					System.out.println( "    pos " + c.pos + " sprite " + c.sprite + " moving " + (c.sprite != null && c.sprite.isMoving) + " parent " + (c.sprite == null ? null : c.sprite.parent) );
					for (Object b : c.buffs()) System.out.println( "    buff " + b.getClass().getSimpleName() );
				}
			} catch (Exception e){
				System.out.println( "    " + e );
			}
			fail( "frozen in " + state + " ready " + (Dungeon.hero != null && Dungeon.hero.ready), new Exception( "frozen" ) );
		}
	}

	private static void newFloor(){
		floorSeen = Raid.floor;
		actionsHere = searches = rests = turnsHere = 0;
		given.clear();
		//every description has to be complete
		for (Mob m : Dungeon.level.mobs){
			text( m, m.name() );
			text( m, m.info() );
			for (Buff b : m.buffs()) { text( b, b.name() ); text( b, b.desc() ); }
		}
		for (Heap h : Dungeon.level.heaps.valueList()) for (Item i : h.items) { text( i, i.name() ); text( i, i.info() ); }
		for (Item i : Dungeon.hero.belongings) { text( i, i.name() ); text( i, i.info() ); }
		for (Buff b : Dungeon.hero.buffs()) if (b.icon() != com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.NONE) { text( b, b.name() ); text( b, b.desc() ); }

		int exit = Dungeon.level.exit();
		if (Dungeon.level.entrance() <= 0 || (exit <= 0 && !Dungeon.bossLevel())) report( "no exit or entrance" );
	}

	private static String title( Item item ){
		return item == null ? "-" : item.title();
	}

	private static void finished( String how ){
		raids++;
		String killer = "";
		synchronized (log) { if (how.equals( "died" )) killer = String.join( " / ", new ArrayList<>( log ).subList( Math.max( 0, log.size()-12 ), log.size() ) ); }
		System.out.println( String.format( "RAID %s %s %s floors %d/%d boss %b lvl %d kills %d gold %d turns %d threat %d traits %s curses %s gear %s | %s", how, Dungeon.hero.heroClass, Raid.biome,
				Statistics.deepestFloor, Raid.floors, Raid.hasBoss, Dungeon.hero.lvl, Statistics.enemiesSlain, Dungeon.gold, (int)Statistics.duration + (int)Actor.now(),
				Raid.threat.steps, Raid.traits, Raid.curses, title( Dungeon.hero.belongings.weapon ) + "/" + title( Dungeon.hero.belongings.armor ), killer ) );
		System.out.flush();
	}

	// *** Camp ***

	private static void camp() throws Exception {
		Window w = topWindow();
		if (w != null) { w.hide(); return; }
		if (Raid.inProgress()){
			Raid.active = false;
			InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
			com.shatteredpixel.shatteredpixeldungeon.GamesInProgress.curSlot = Raid.SLOT;
			Dungeon.hero = null;
			Game.switchScene( InterlevelScene.class );
			return;
		}
		Camp.founded = true;
		Camp.unlocked = Math.max( Camp.unlocked, unlocked );
		Camp.extractions = Math.max( Camp.extractions, RaidOffer.ALL_UNLOCKED );
		Camp.xp = Math.max( Camp.xp, Camp.xpForLevel( campLevel ) );
		while (Camp.skillPoints() > 0){
			CampSkill s = CampSkill.values()[rng.nextInt( CampSkill.values().length )];
			Camp.buySkill( s );
		}
		for (CampBuilding b : CampBuilding.values()) Camp.build( b );
		if (geared){
			Item weapon = com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomWeapon( unlocked );
			Item armor = com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomArmor( unlocked );
			for (Item i : new Item[]{ weapon, armor }){
				i.cursed = false;
				i.level( (2 + unlocked) * (sturdy ? 2 : 1) );
				Camp.stash.add( i );
			}
		}
		//the best of everything goes along
		for (Item i : new ArrayList<>( Camp.stash )) if (Camp.pack.size() < Camp.packSize()) Camp.toPack( i );
		for (Item i : new ArrayList<>( Camp.pack )){
			int slot = Camp.slotFor( i );
			if (slot != -1 && (Camp.worn[slot] == null || better( i, Camp.worn[slot] ))) Camp.equip( i );
		}
		for (Item i : new ArrayList<>( Camp.pack )) if (Camp.packOverfull()) { if (!Camp.toStash( i )) Camp.discard( i ); }
		while (Camp.packOverfull()) Camp.discard( Camp.pack.get( 0 ) );
		Camp.restockIfNeeded();
		for (CampBuilding shop : CampBuilding.values()){
			for (Item i : new ArrayList<>( Camp.stock( shop ) )) if (i instanceof PotionOfHealing) Camp.buy( shop, i );
		}
		for (Item i : Camp.worn) if (i != null && Camp.gold > 1000) Camp.forge( i );
		for (Item i : Camp.stash) { text( i, i.info() ); text( i, i.title() ); }

		HeroClass[] all = HeroClass.values();
		Camp.heroClass = cls != null ? cls : all[rng.nextInt( all.length )];
		if (Camp.offers.isEmpty()) Camp.makeOffers();
		floorSeen = 0;
		Camp.meal = Meal.values()[rng.nextInt( Meal.values().length )];
		//a new camp still has the recon waiting
		if (Camp.offers.size() < RaidOffer.AMOUNT){ Camp.offers.clear(); Camp.makeOffers(); }
		Raid.depart( Camp.offers.get( unlockedOnly() ) );
	}

	//the furthest biome for sturdy heroes, as they would mostly repeat the first ones
	private static int unlockedOnly(){
		if (sturdy || geared) for (int i = 0; i < Camp.offers.size(); i++) if (Camp.offers.get( i ).biome.ordinal() == Camp.unlocked) return i;
		return rng.nextInt( 3 );
	}

	private static boolean better( Item a, Item b ){
		int ta = tier( a ), tb = tier( b );
		return ta*2 + a.level() > tb*2 + b.level();
	}

	private static int tier( Item i ){
		return i instanceof MeleeWeapon ? ((MeleeWeapon)i).tier : i instanceof Armor ? ((Armor)i).tier : 0;
	}

	// *** Windows ***

	private static void window( Window w ) throws Exception {
		if (w instanceof WndExtract){
			finished( "returned" );
			Raid.extract();
			w.hide();
			ShatteredPixelDungeon.switchNoFade( CampScene.class );
			return;
		}
		if (w instanceof WndBag && ((WndBag)w).getSelector() != null){
			WndBag.ItemSelector selector = ((WndBag)w).getSelector();
			ArrayList<Item> options = new ArrayList<>();
			for (Item i : Dungeon.hero.belongings) if (selector.itemSelectable( i )) options.add( i );
			w.hide();
			Item choice = null;
			for (Item i : options) if (i.isEquipped( Dungeon.hero ) && (choice == null || i instanceof Armor)) choice = i;
			if (choice == null && !options.isEmpty()) choice = options.get( rng.nextInt( options.size() ) );
			selector.onSelect( choice );
			return;
		}
		if (w instanceof com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade){
			Field f = w.getClass().getDeclaredField( "btnUpgrade" );
			f.setAccessible( true );
			Object button = f.get( w );
			Method m = button.getClass().getDeclaredMethod( "onClick" );
			m.setAccessible( true );
			m.invoke( button );
			return;
		}
		if (w instanceof WndOptions && rng.nextInt( 4 ) != 0){
			w.hide();
			Method m = WndOptions.class.getDeclaredMethod( "onSelect", int.class );
			m.setAccessible( true );
			m.invoke( w, 0 );
			return;
		}
		w.onBackPressed();
		if (topWindow() == w) w.hide();
	}

	// *** Playing ***

	private static int hpBefore, moveAway;

	private static void play( Hero hero ) throws Exception {
		actionsHere++;
		trace.add( String.format( "%.1f %d %s", Actor.now(), hero.pos, doing ) );
		if (trace.size() > 12) trace.poll();
		if (actionsHere > 4000){
			report( "floor takes too long" );
			System.out.println( "last actions " + trace );
			shot( "long-" + raids + "-" + Raid.floor );
			leave( hero );
			return;
		}
		talents( hero );
		if (GameSceneSelector()) { GameScene.cancelCellSelector(); }

		Level level = Dungeon.level;
		ArrayList<Mob> enemies = new ArrayList<>();
		for (Mob m : level.mobs){
			if (level.heroFOV[m.pos] && m.alignment == Char.Alignment.ENEMY && m.isAlive() && m.invisible <= 0
					&& !given.contains( m.pos ) && !(m instanceof Piranha && level.distance( m.pos, hero.pos ) > 1)
					&& !(m instanceof HellGate) && m.state != m.PASSIVE) enemies.add( m );
		}
		boolean[] walk = walkable( hero );

		//things that keep hurting on the spot
		if (enemies.isEmpty() && hero.HP < hpBefore && doing.equals( "rest" )) moveAway = 8;
		hpBefore = hero.HP;
		if (moveAway > 0 && enemies.isEmpty()){
			moveAway--;
			doing = "move away";
			go( hero, randomCell( walk ) );
			return;
		}

		if (hero.HP < hero.HT*0.4f && (!enemies.isEmpty() || hero.HP < hero.HT*0.2f)){
			Item potion = hero.belongings.getItem( PotionOfHealing.class );
			if (potion != null && ((Potion)potion).isKnown()){ use( hero, potion, Potion.AC_DRINK, "heal" ); return; }
			if (hero.HP < hero.HT*0.25f && !enemies.isEmpty()){
				for (Item i : hero.belongings) if (i instanceof Potion && !((Potion)i).isKnown()){ use( hero, i, Potion.AC_DRINK, "gamble" ); return; }
				for (Item i : hero.belongings) if (i instanceof Scroll && !((Scroll)i).isKnown()){ use( hero, i, Scroll.AC_READ, "gamble" ); return; }
			}
		}

		if (!enemies.isEmpty()){
			PathFinder.buildDistanceMap( hero.pos, walk );
			Mob target = null;
			for (Mob m : enemies) if (target == null || level.distance( hero.pos, m.pos ) < level.distance( hero.pos, target.pos )) target = m;
			if (target != null){ fight( hero, target ); return; }
		}

		Hunger hunger = hero.buff( Hunger.class );
		if (hunger != null && hunger.isStarving() || hunger != null && hunger.hunger() >= Hunger.HUNGRY){
			Item food = null;
			//raw blandfruit can't be eaten
			for (Item i : hero.belongings) if (i instanceof Food && !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit)) food = i;
			if (food != null){ use( hero, food, Food.AC_EAT, "eat" ); return; }
		}

		if (upkeep( hero )) return;

		if (hero.HP < hero.HT*0.7f && !(hunger != null && hunger.isStarving()) && rests < 400 && !level.locked){
			rests++;
			doing = "rest";
			hero.rest( true );
			return;
		}

		if (level.locked){
			//a boss that isn't visible yet
			int cell = randomCell( walk );
			doing = "look for boss";
			go( hero, cell );
			return;
		}

		//things to pick up
		int best = -1, dist = Integer.MAX_VALUE;
		PathFinder.buildDistanceMap( hero.pos, walk );
		int[] distance = PathFinder.distance.clone();
		for (Heap h : level.heaps.valueList()){
			if (!h.seen || given.contains( h.pos ) || h.type == Heap.Type.FOR_SALE) continue;
			if ((h.type == Heap.Type.LOCKED_CHEST || h.type == Heap.Type.CRYSTAL_CHEST)) continue;
			//piranhas and sentries guard these
			if (Dungeon.level.water[h.pos] && !sturdy) continue;
			int d = near( distance, h.pos );
			if (d < dist){ dist = d; best = h.pos; }
		}
		if (best != -1){
			if (attempts( best ) > 6) given.add( best );
			doing = "take " + level.heaps.get( best ).type + " " + level.heaps.get( best ).peek();
			hero.handle( best );
			hero.next();
			return;
		}

		//the altar and gates
		for (Mob m : level.mobs){
			if (!level.visited[m.pos] || given.contains( m.pos ) || near( distance, m.pos ) == Integer.MAX_VALUE) continue;
			if (m instanceof CursedAltar || (m instanceof HellGate && hero.HP > hero.HT*0.85f && (raids % 2 == 0 || ((HellGate)m).waves() > 0))){
				if (attempts( m.pos ) > (m instanceof HellGate ? 300 : 5)) given.add( m.pos );
				doing = m.getClass().getSimpleName();
				if (m instanceof HellGate) fight( hero, m );
				else { hero.handle( m.pos ); hero.next(); }
				return;
			}
		}

		//unlock
		if (Notes.keyCount( new IronKey( Raid.floor ) ) > 0){
			for (int i = 0; i < level.length(); i++){
				if (level.map[i] == Terrain.LOCKED_DOOR && (level.visited[i] || level.mapped[i]) && !given.contains( i ) && near( distance, i ) != Integer.MAX_VALUE){
					if (attempts( i ) > 5) given.add( i );
					doing = "unlock";
					hero.handle( i );
					hero.next();
					return;
				}
			}
		}

		//unexplored parts
		best = -1; dist = Integer.MAX_VALUE;
		for (int i = 0; i < level.length(); i++){
			if (distance[i] >= dist || given.contains( i ) || i == hero.pos) continue;
			boolean frontier = !level.visited[i];
			for (int n : PathFinder.NEIGHBOURS8){
				int c = i + n;
				if (c >= 0 && c < level.length() && !level.visited[c] && level.discoverable[c]) frontier = true;
			}
			if (frontier){ dist = distance[i]; best = i; }
		}
		if (best != -1){
			if (attempts( best ) > 3) given.add( best );
			doing = "explore";
			go( hero, best );
			return;
		}

		int exit = level.exit();
		if (Raid.floor > 1 && rng.nextInt( 40 ) == 0){ saveAndLoad(); return; }
		if (exit > 0 && near( distance, exit ) != Integer.MAX_VALUE){
			//allies in the way have to be swapped with
			if (hero.rooted){ doing = "rooted"; hero.rest( false ); return; }
			int tried = attempts( exit );
			if (tried > 10 && tried % 2 == 0){
				doing = "get past";
				go( hero, hero.pos + PathFinder.NEIGHBOURS8[rng.nextInt( 8 )] );
				return;
			}
			if (tried > 300){
				report( "can't use the exit" );
				shot( "exit-" + raids + "-" + Raid.floor );
				PathFinder.buildDistanceMap( hero.pos, walk );
				System.out.println( "hero " + hero.pos + " exit " + exit + " width " + level.width() + " distance " + PathFinder.distance[exit] + " visited " + level.visited[exit] + " rooted " + hero.rooted + " buffs " + hero.buffs() + " log " + log );
				leave( hero );
				return;
			}
			doing = "exit";
			hero.handle( exit );
			hero.next();
			return;
		}

		//there must be a secret door
		if (searches++ > 400){
			//only wrong if there's no way even through secret doors and what can be opened or burned
			boolean[] open = new boolean[level.length()];
			for (int i = 0; i < open.length; i++) open[i] = level.passable[i] || level.avoid[i] || level.map[i] == Terrain.SECRET_DOOR
					|| level.map[i] == Terrain.LOCKED_DOOR || level.map[i] == Terrain.BARRICADE;
			PathFinder.buildDistanceMap( hero.pos, open );
			if (exit <= 0 || near( PathFinder.distance, exit ) == Integer.MAX_VALUE){
				report( "no way to the exit" );
				shot( "noexit-" + raids + "-" + Raid.floor );
			}
			leave( hero );
			return;
		}
		doing = "search";
		if (searches % 2 == 0) hero.search( true );
		else go( hero, randomCell( walk ) );
	}

	private static LinkedHashMap<Integer, Integer> tries = new LinkedHashMap<>();
	private static int triesFloor;

	private static int attempts( int cell ){
		int key = Raid.floor*100000 + cell;
		if (triesFloor != Raid.floor + raids*100){ tries.clear(); triesFloor = Raid.floor + raids*100; }
		tries.merge( key, 1, Integer::sum );
		return tries.get( key );
	}

	private static boolean GameSceneSelector(){
		return false;
	}

	private static final ArrayDeque<String> trace = new ArrayDeque<>();

	private static void go( Hero hero, int cell ){
		//rooted feet only get free with time
		if (cell == -1 || cell == hero.pos || (hero.rooted && !Dungeon.level.adjacent( hero.pos, cell ))){ hero.rest( false ); return; }
		if (hero.rooted && Actor.findChar( cell ) == null){ hero.rest( false ); return; }
		hero.handle( cell );
		hero.next();
	}

	private static void leave( Hero hero ){
		if (Dungeon.level.locked) Dungeon.level.unseal();
		LevelTransition t = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT );
		if (t == null){ report( "no exit at all" ); Dungeon.hero.die( null ); return; }
		hero.pos = t.cell();
		Dungeon.level.activateTransition( hero, t );
	}

	private static boolean[] walkable( Hero hero ){
		Level level = Dungeon.level;
		boolean[] walk = new boolean[level.length()];
		for (int i = 0; i < walk.length; i++){
			walk[i] = level.passable[i] && (level.visited[i] || level.mapped[i]);
			if (level.traps.get( i ) != null && level.traps.get( i ).visible && level.traps.get( i ).active) walk[i] = false;
		}
		for (Mob m : level.mobs) if (m instanceof HellGate || m instanceof CursedAltar) walk[m.pos] = false;
		walk[hero.pos] = true;
		return walk;
	}

	private static int near( int[] distance, int cell ){
		int d = distance[cell];
		for (int n : PathFinder.NEIGHBOURS8) if (cell+n >= 0 && cell+n < distance.length) d = Math.min( d, distance[cell+n] == Integer.MAX_VALUE ? Integer.MAX_VALUE : distance[cell+n]+1 );
		return d;
	}

	private static int randomCell( boolean[] walk ){
		PathFinder.buildDistanceMap( Dungeon.hero.pos, walk );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < walk.length; i++) if (PathFinder.distance[i] != Integer.MAX_VALUE && PathFinder.distance[i] > 0) cells.add( i );
		return cells.isEmpty() ? -1 : cells.get( rng.nextInt( cells.size() ) );
	}

	private static void talents( Hero hero ){
		for (int tier = 1; tier <= 3; tier++){
			while (hero.talentPointsAvailable( tier ) > 0){
				ArrayList<Talent> options = new ArrayList<>();
				for (Map.Entry<Talent, Integer> e : hero.talents.get( tier-1 ).entrySet()) if (e.getValue() < e.getKey().maxPoints()) options.add( e.getKey() );
				if (options.isEmpty()) break;
				Talent t = options.get( rng.nextInt( options.size() ) );
				hero.upgradeTalent( t );
			}
		}
	}

	private static void use( Hero hero, Item item, String action, String what ){
		doing = what + " " + item;
		item.execute( hero, action );
	}

	private static boolean upkeep( Hero hero ){
		for (Item i : hero.belongings.backpack.items.toArray( new Item[0] )){
			if (i instanceof PotionOfStrength && ((Potion)i).isKnown()){ use( hero, i, Potion.AC_DRINK, "strength" ); return true; }
		}
		boolean blind = hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness.class ) != null;
		for (Item i : hero.belongings){
			if (blind && i instanceof Scroll) continue;
			if (i instanceof ScrollOfUpgrade && ((Scroll)i).isKnown()){ use( hero, i, Scroll.AC_READ, "upgrade" ); return true; }
			if (i instanceof Scroll && !((Scroll)i).isKnown()){ use( hero, i, Scroll.AC_READ, "read" ); return true; }
			if (i instanceof Potion && !((Potion)i).isKnown() && hero.HP > hero.HT*0.8f && i.quantity() > 1){ use( hero, i, Potion.AC_DRINK, "try" ); return true; }
		}
		for (Item i : hero.belongings.backpack.items.toArray( new Item[0] )){
			if (i.cursed && i.cursedKnown || given.contains( -i.hashCode() )) continue;
			boolean equip = false;
			if (i instanceof MeleeWeapon && !(i instanceof MagesStaff)){
				KindOfWeapon old = hero.belongings.weapon;
				equip = ((MeleeWeapon)i).STRReq() <= hero.STR()+1 && !(old instanceof MagesStaff) && (old == null || !old.cursed && better( i, old ));
			} else if (i instanceof Armor){
				Armor old = hero.belongings.armor;
				equip = ((Armor)i).STRReq() <= hero.STR()+1 && (old == null || !old.cursed && better( i, old ));
			} else if (i instanceof Ring){
				equip = hero.belongings.ring == null;
			}
			if (equip){
				given.add( -i.hashCode() );
				use( hero, i, "EQUIP", "equip" );
				return true;
			}
		}
		return false;
	}

	private static void fight( Hero hero, Mob target ) throws Exception {
		if (hero.isCharmedBy( target )){ hero.rest( false ); return; }
		doing = "fight " + target.getClass().getSimpleName() + " " + target.pos + " " + target.HP;
		int distance = Dungeon.level.distance( hero.pos, target.pos );
		boolean clear = new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica( hero.pos, target.pos,
				com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE ).collisionPos == target.pos;
		if (clear && !(target instanceof HellGate)){
			SpiritBow bow = hero.belongings.getItem( SpiritBow.class );
			if (bow != null && bow.canShoot() && distance > 1){ bow.execute( hero, SpiritBow.AC_SHOOT ); GameScene.handleCell( target.pos ); return; }
			MagesStaff staff = hero.belongings.getItem( MagesStaff.class );
			if (staff != null && charges( staff ) > 0){ staff.execute( hero, MagesStaff.AC_ZAP ); GameScene.handleCell( target.pos ); return; }
			for (Item i : hero.belongings) if (i instanceof Wand && ((Wand)i).curCharges > 0 && rng.nextInt( 3 ) > 0){
				i.execute( hero, Wand.AC_ZAP );
				GameScene.handleCell( target.pos );
				return;
			}
			for (Item i : hero.belongings) if (i instanceof MissileWeapon && (i.quantity() > 1 || i.level() <= 0) && distance > 1){ i.execute( hero, Item.AC_THROW ); GameScene.handleCell( target.pos ); return; }
			if (hero.heroClass == HeroClass.CLERIC && rng.nextInt( 2 ) == 0){
				HolyTome tome = hero.belongings.getItem( HolyTome.class );
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell spell = distance > 1 ?
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight.INSTANCE : com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWard.INSTANCE;
				if (tome != null && tome.canCast( hero, spell )){
					spell.onCast( tome, hero );
					if (distance > 1) GameScene.handleCell( target.pos );
					return;
				}
			}
			if (hero.heroClass == HeroClass.DUELIST && hero.belongings.weapon instanceof MeleeWeapon && rng.nextInt( 3 ) == 0 && distance == 2){
				hero.belongings.weapon.execute( hero, MeleeWeapon.AC_ABILITY );
				GameScene.handleCell( target.pos );
				if (!hero.ready) return;
				GameScene.cancelCellSelector();
			}
		}
		//some can't be reached
		if (attempts( 100000 + target.id() ) > 250) given.add( target.pos );
		//let them come closer
		if (distance > 1 && !(target instanceof HellGate) && rng.nextInt( 3 ) == 0){ hero.rest( false ); return; }
		int before = hero.pos;
		hero.handle( target.pos );
		hero.next();
		if (attempts( 90000 ) > 3000 && before == hero.pos){ report( "fight goes nowhere: " + target.getClass().getSimpleName() ); leave( hero ); }
	}

	private static int charges( MagesStaff staff ) throws Exception {
		Field f = MagesStaff.class.getDeclaredField( "wand" );
		f.setAccessible( true );
		Wand wand = (Wand)f.get( staff );
		return wand == null ? 0 : wand.curCharges;
	}

	private static void saveAndLoad() throws Exception {
		doing = "save and load";
		String before = Dungeon.hero.HP + " " + Dungeon.hero.lvl + " " + Dungeon.gold + " " + Raid.floor + " " + Raid.traits + Raid.curses + " " + Dungeon.level.mobs.size();
		Dungeon.saveAll();
		ShatteredPixelDungeon.switchNoFade( CampScene.class );
	}

	private static Window topWindow() throws Exception {
		Window top = null;
		Field f = Group.class.getDeclaredField( "members" );
		f.setAccessible( true );
		for (Object g : new ArrayList<Object>( (ArrayList<?>)f.get( Game.scene() ) )){
			if (g instanceof Window && ((Gizmo)g).alive) top = (Window)g;
		}
		return top;
	}
}
