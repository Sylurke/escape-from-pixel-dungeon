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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.raid.support.Support;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.raid.support.WndSupport;
import com.shatteredpixel.shatteredpixeldungeon.raid.Biome;
import com.watabou.noosa.ColorBlock;
import com.shatteredpixel.shatteredpixeldungeon.raid.WndRaidLog;
import com.shatteredpixel.shatteredpixeldungeon.raid.WndTrophies;
import com.shatteredpixel.shatteredpixeldungeon.raid.CampBuilding;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.Camp;
import com.shatteredpixel.shatteredpixeldungeon.raid.CampYard;
import com.shatteredpixel.shatteredpixeldungeon.raid.CampSkill;
import com.shatteredpixel.shatteredpixeldungeon.raid.CampTask;
import com.shatteredpixel.shatteredpixeldungeon.raid.Raid;
import com.shatteredpixel.shatteredpixeldungeon.raid.RaidLength;
import com.shatteredpixel.shatteredpixeldungeon.raid.RaidOffer;
import com.shatteredpixel.shatteredpixeldungeon.raid.RaidTrait;
import com.shatteredpixel.shatteredpixeldungeon.raid.Meal;
import com.shatteredpixel.shatteredpixeldungeon.raid.Trophy;
import com.shatteredpixel.shatteredpixeldungeon.raid.WndCampPlace;
import com.shatteredpixel.shatteredpixeldungeon.raid.WndCampItem;
import com.shatteredpixel.shatteredpixeldungeon.raid.WndCampSkills;
import com.shatteredpixel.shatteredpixeldungeon.raid.WndRaidSummary;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/** The place between raids: stash, loadout, camp skills, and the way to the next raid. */
public class CampScene extends PixelScene {

	private static final int SLOT_P = 17;
	private static final int SLOT_L = 20;
	private static final int SLOT_MAX = 24;
	private static final int GAP = 1;
	private static final int BTN_HEIGHT = 18;
	private static final int MARGIN = 3;

	private static final int[] WORN_ICONS = {
			ItemSpriteSheet.WEAPON_HOLDER, ItemSpriteSheet.ARMOR_HOLDER, ItemSpriteSheet.ARTIFACT_HOLDER,
			ItemSpriteSheet.SOMETHING, ItemSpriteSheet.RING_HOLDER };

	/** What is on the screen: the camp itself, or everything that is owned. */
	private enum View { YARD, GEAR }

	private static final int SET_WIDTH = 58;
	private static final int ORDER_WIDTH = 46;

	private View view = View.YARD;
	private Group content;
	private int stashPage = 0;
	private boolean raidInProgress;

	@Override
	public void create() {
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;

		Badges.loadGlobal();
		load();
		raidInProgress = Raid.inProgress();

		Camp.restockIfNeeded();
		Camp.makeOffers();
		Camp.save();

		build();
		if (!Camp.founded)          chooseClass();
		else if (raidInProgress)    showRaidOnHold();
		else                        showResult();

		fadeIn();
	}

	//item descriptions need a hero and item looks to exist, so the camp has stand-ins for both
	private void load(){
		Raid.active = false;
		Dungeon.level = null;
		Dungeon.quickslot.reset();
		Statistics.reset();
		Notes.reset();
		Actor.clear();
		Dungeon.hero = null;
		Scroll.initLabels();
		Potion.initColors();
		Ring.initGems();

		Camp.load();
		updateHero();
		for (Item i : Camp.stash) i.identify( false );
		for (Item i : Camp.pack) i.identify( false );
		for (Item i : Camp.worn) if (i != null) i.identify( false );
		for (CampBuilding b : CampBuilding.values()) for (Item i : Camp.stock( b )) i.identify( false );
	}

	private void updateHero(){
		Hero hero = new Hero();
		hero.heroClass = Camp.heroClass;
		hero.STR += Camp.rank( CampSkill.STRENGTH );
		hero.updateHT( true );
		hero.belongings.weapon = (KindOfWeapon)Camp.worn[Camp.WEAPON];
		hero.belongings.armor = (Armor)Camp.worn[Camp.ARMOR];
		hero.belongings.artifact = (Artifact)Camp.worn[Camp.ARTIFACT];
		hero.belongings.misc = (KindofMisc)Camp.worn[Camp.MISC];
		hero.belongings.ring = (Ring)Camp.worn[Camp.RING];
		Dungeon.hero = hero;
	}

	/** Call after anything in the camp changes. */
	public void changed(){
		Camp.save();
		build();
	}

	public void message( String text ){
		addToFront( new WndMessage( text ) );
	}

	private void build(){
		if (content != null){
			content.killAndErase();
			content.destroy();
			remove( content );
		}
		updateHero();
		Camp.tidy();
		content = new Group();
		add( content );
		//windows stay on top
		sendToBack( content );

		RectF insets = getCommonInsets();
		float left = insets.left + MARGIN;
		float top = insets.top + MARGIN;
		float w = Camera.main.width - insets.left - insets.right - 2*MARGIN;
		float bottom = Camera.main.height - insets.bottom - MARGIN;

		RenderedTextBlock title = renderTextBlock( Messages.get(this, view == View.YARD ? "title" : "gear"), 9 );
		title.hardlight( Window.TITLE_COLOR );
		title.setPos( left, top );
		align( title );

		boolean maxed = Camp.level() >= Camp.maxLevel();
		RenderedTextBlock info = renderTextBlock( maxed ?
				Messages.get(this, "info_max", Camp.level(), Camp.gold) :
				Messages.get(this, "info", Camp.level(), Camp.xp, Camp.xpForLevel(Camp.level()+1), Camp.gold), 6 );
		info.maxWidth( (int)w - 40 );
		info.setPos( left, title.bottom() + 2 );
		align( info );

		ExitButton exit = new ExitButton(){
			@Override
			protected void onClick() { CampScene.this.onBackPressed(); }
		};
		exit.setPos( left + w - exit.width() + MARGIN, top - MARGIN );

		IconButton support = new IconButton( Support.icon() ){
			@Override
			protected void onClick() { addToFront( new WndSupport( CampScene.this::build ) ); }
		};
		support.setRect( exit.left() - 19, top - MARGIN + 1, 18, 18 );

		float y = info.bottom() + MARGIN;
		float btnTop = bottom - buttonsHeight();

		//the first thing to be added is behind everything else
		if (view == View.YARD)  content.add( new CampYard( this, left, y, w, btnTop - 1 ) );
		else                    content.add( new ColorBlock( Camera.main.width, Camera.main.height, 0xFF1C1820 ) );
		content.add( title );
		content.add( info );
		content.add( exit );
		if (Support.offered()) content.add( support );

		buildButtons( left, btnTop, w );
		if (view == View.YARD) return;

		y = Math.max( y, exit.bottom() + 1 );
		if (landscape()){
			float half = (w - 2*MARGIN) / 2f;
			buildLoadout( left, y, half );
			buildStash( left + half + 2*MARGIN, y, half, btnTop - MARGIN );
		} else {
			y = buildLoadout( left, y, w );
			buildStash( left, y + MARGIN, w, btnTop - MARGIN );
		}
	}

	private void show( View view ){
		this.view = view;
		build();
	}

	/** The pot over the fire: one meal can be eaten before each raid. */
	public void showKettle(){
		final Meal[] meals = Meal.values();
		String[] names = new String[meals.length];
		for (int i = 0; i < meals.length; i++){
			names[i] = meals[i] == Camp.meal ? Messages.get(this, "meal_eaten", meals[i].title()) : meals[i].title();
		}
		String body = Messages.get(this, raidInProgress ? "kettle_later" : "kettle_body", Meal.price(), Camp.gold);
		addToFront( new WndOptions( Messages.get(this, "kettle_title"), body, names ){
			@Override
			protected boolean enabled( int index ) {
				return meals[index] != Camp.meal && (Camp.meal != null || Camp.gold >= Meal.price());
			}

			@Override
			protected boolean hasInfo( int index ) {
				return true;
			}

			@Override
			protected void onInfo( int index ) {
				message( meals[index].title() + "\n\n" + meals[index].desc() );
			}

			@Override
			protected void onSelect( int index ) {
				if (Camp.cook( meals[index] )) changed();
			}
		} );
	}

	/** Called when a place in the camp is tapped. */
	public void visit( CampYard.Place place ){
		switch (place){
			case STASH:     show( View.GEAR ); break;
			case TROPHIES:  addToFront( new WndTrophies( this ) ); break;
			case DOOR:      showDoor(); break;
			default:        addToFront( new WndCampPlace( this, CampBuilding.values()[place.ordinal()] ) );
		}
	}

	private interface Action {
		void run();
	}

	private StyledButton button( String text, boolean highlight, Action action ){
		StyledButton btn = new StyledButton( Chrome.Type.GREY_BUTTON_TR, text, 7 ){
			@Override
			protected void onClick() { action.run(); }
		};
		if (highlight) btn.textColor( Window.TITLE_COLOR );
		content.add( btn );
		return btn;
	}

	private static float buttonsHeight(){
		return landscape() ? BTN_HEIGHT : 2*BTN_HEIGHT + 2;
	}

	private void buildButtons( float left, float top, float w ){
		int points = Camp.skillPoints();
		StyledButton depart = raidInProgress ?
				button( Messages.get(this, "raid_on_hold"), true, this::showRaidOnHold ) :
				button( Messages.get(this, "depart"), true, this::chooseRaid );
		StyledButton[] buttons;
		if (view == View.YARD){
			buttons = new StyledButton[]{
					button( Messages.titleCase( Camp.heroClass.title() ), false, this::showClass ),
					button( points > 0 ? Messages.get(this, "skills_points", points) : Messages.get(this, "skills"), points > 0,
							() -> addToFront( new WndCampSkills( this ) ) ),
					button( Messages.get(this, "gear"), Camp.packOverfull(), () -> show( View.GEAR ) ),
					depart };
		} else {
			StyledButton expand = button( Camp.canExpand() ? Messages.get(this, "expand", Camp.expansionCost()) : Messages.get(this, "expand_max"), false, () -> {
				if (Camp.expandStash()) changed();
			} );
			expand.enable( Camp.canExpand() && Camp.gold >= Camp.expansionCost() );
			StyledButton unpack = button( Messages.get(this, "unpack"), false, this::unpack );
			unpack.enable( !Camp.pack.isEmpty() );
			buttons = new StyledButton[]{ unpack, expand, button( Messages.get(this, "back"), false, () -> show( View.YARD ) ), depart };
		}

		int columns = landscape() ? 4 : 2;
		float bw = (w - 2*(columns-1)) / columns;
		for (int i = 0; i < buttons.length; i++){
			buttons[i].setRect( left + (i % columns)*(bw+2), top + (i / columns)*(BTN_HEIGHT+2), bw, BTN_HEIGHT );
		}
	}

	//everything that fits goes from the pack to the stash
	private void unpack(){
		for (Item item : new ArrayList<>( Camp.pack )) Camp.toStash( item );
		boolean full = !Camp.pack.isEmpty();
		changed();
		if (full) message( Messages.get(WndCampItem.class, "stash_full") );
	}

	//what was taken last time, as far as the camp still has it
	private void restoreSet(){
		ArrayList<String> missing = Camp.restoreSet();
		changed();
		if (missing.isEmpty()) return;
		String names = "";
		for (String name : missing) names += (names.isEmpty() ? "" : ", ") + name;
		message( Messages.get(this, "set_missing", names) );
	}

	private float label( String text, float x, float y, boolean warn ){
		RenderedTextBlock label = renderTextBlock( text, 6 );
		if (warn) label.hardlight( 0xFF6644 );
		label.setPos( x, y );
		align( label );
		content.add( label );
		return label.bottom() + 2;
	}

	private static int columns( float w ){
		return (int)((w + GAP) / ((landscape() ? SLOT_L : SLOT_P) + GAP));
	}

	private static float slotSize( float w ){
		int cols = columns( w );
		return Math.min( SLOT_MAX, (int)((w - GAP*(cols-1)) / cols) );
	}

	//returns the bottom of the loadout
	private float buildLoadout( float x, float y, float w ){
		StyledButton set = button( Messages.get(this, "last_set"), false, this::restoreSet );
		set.setRect( x + w - SET_WIDTH, y - 3, SET_WIDTH, 13 );
		set.enable( Camp.hasSet() );
		y = label( Messages.get(this, "worn"), x, y, false ) + 3;
		float size = slotSize( w );
		for (int i = 0; i < Camp.WORN_SLOTS; i++){
			int icon = WORN_ICONS[i];
			//what the class always has is shown where it goes
			if (i == Camp.ARTIFACT && !Camp.hasArtifactSlot()){
				icon = Camp.heroClass == HeroClass.ROGUE ? ItemSpriteSheet.ARTIFACT_CLOAK : ItemSpriteSheet.ARTIFACT_TOME;
			}
			Item item = Camp.worn[i] != null ? Camp.worn[i] : new WndBag.Placeholder( icon );
			slot( item, x + i*(size+GAP), y, size );
		}
		y += size + 3;

		int used = Camp.slotsUsed( Camp.pack );
		int bagged = Camp.pack.size() - used;
		String text = Messages.get(this, "pack", used, Camp.packSize()) + (bagged > 0 ? "  +" + bagged : "");
		float bottom = label( text, x, y, Camp.packOverfull() );
		//what comes after the + is in these
		float iconX = x + PixelScene.renderTextBlock( text, 6 ).width() + 2;
		for (Bag bag : Camp.ownedBags()){
			ItemSprite icon = new ItemSprite( bag );
			icon.scale.set( 0.5f );
			icon.x = iconX;
			icon.y = y - 1;
			align( icon );
			content.add( icon );
			iconX += icon.width() + 1;
		}
		return grid( Camp.pack, 0, Math.max( Camp.pack.size() + Camp.packSize() - used, Camp.pack.size() ), x, bottom, w );
	}

	private void buildStash( float x, float y, float w, float bottom ){
		float size = slotSize( w );
		String text = Messages.get(this, "stash", Camp.stash.size(), Camp.stashSize());
		float gridTop = label( text, x, y, false ) + 5;

		int total = Math.max( Camp.stashSize(), Camp.stash.size() );
		int rows = Math.max( 1, (int)((bottom - gridTop + GAP) / (size + GAP)) );
		int perPage = rows * columns( w );
		int pages = (total + perPage - 1) / perPage;
		stashPage = Math.min( stashPage, pages-1 );

		StyledButton order = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get(this, Camp.byPower ? "by_power" : "by_kind"), 6 ){
			@Override
			protected void onClick() {
				Camp.byPower = !Camp.byPower;
				stashPage = 0;
				changed();
			}
		};
		order.setRect( x + w - ORDER_WIDTH - (pages > 1 ? 28 : 0), y - 2, ORDER_WIDTH, 13 );
		content.add( order );

		if (pages > 1){
			StyledButton page = new StyledButton( Chrome.Type.GREY_BUTTON_TR, (stashPage+1) + "/" + pages + " >", 6 ){
				@Override
				protected void onClick() {
					stashPage = (stashPage+1) % pages;
					build();
				}
			};
			page.setRect( x + w - 26, y - 2, 26, 13 );
			content.add( page );
		}
		int from = stashPage * perPage;
		grid( Camp.stash, from, Math.min( perPage, total - from ), x, gridTop, w );
	}

	private float grid( ArrayList<Item> items, int from, int count, float x, float y, float w ){
		int cols = columns( w );
		float size = slotSize( w );
		for (int i = 0; i < count; i++){
			Item item = from + i < items.size() ? items.get( from + i ) : null;
			slot( item, x + (i % cols)*(size+GAP), y + (i / cols)*(size+GAP), size );
		}
		int rows = (count + cols - 1) / cols;
		return y + rows*(size+GAP);
	}

	private void slot( Item item, float x, float y, float size ){
		InventorySlot slot = new InventorySlot( item ){
			@Override
			protected void onClick() {
				CampScene.this.addToFront( new WndCampItem( CampScene.this, item ) );
			}
		};
		slot.setRect( x, y, size, size );
		content.add( slot );
	}

	// *** Windows ***

	private void showResult(){
		Raid.Result result = Raid.lastResult;
		if (result == null) return;
		Raid.lastResult = null;

		String text = "";
		for (CampTask task : result.tasks){
			text += "\n\n" + Messages.get(this, "result_task", task.desc(), task.xp, task.gold);
			if (task.prize != null) text += " " + Messages.get(this, "result_prize", task.prize.name());
		}
		if (result.cipher != null){
			text += "\n\n" + Messages.get(this, Camp.canOpenDoor() ? "result_cipher_full" : "result_cipher", Camp.cipherText());
		}
		for (Trophy t : result.trophies){
			text += "\n\n" + Messages.get(this, "result_trophy", t.title(), t.desc());
		}
		if (result.unlocked != null) text += "\n\n" + Messages.get(this, "result_biome", result.unlocked.title());
		if (result.levelUp) text += "\n\n" + Messages.get(this, "result_level", Camp.level());
		addToFront( new WndRaidSummary( this, result, text.trim() ) );
	}

	//the way to the surface. Going there is a goal, but not the end of the game
	private void showDoor(){
		String text = Messages.get(this, "door_body", Camp.cipherText());
		if (Camp.surfaced)              text = Messages.get(this, "door_open");
		else if (Camp.canOpenDoor())    text += "\n\n" + Messages.get(this, "door_ready");
		else {
			String missing = "";
			for (Biome b : Biome.values()) if (!Camp.cipher[b.ordinal()]) missing += (missing.isEmpty() ? "" : ", ") + b.title();
			text += "\n\n" + Messages.get(this, "door_missing", missing);
		}
		String[] options = Camp.surfaced || Camp.canOpenDoor() ?
				new String[]{ Messages.get(this, Camp.surfaced ? "door_again" : "door_enter"), Messages.get(this, "cancel") } :
				new String[]{ Messages.get(this, "ok") };
		addToFront( new WndOptions( Messages.get(this, "door_title"), text, options ){
			@Override
			protected void onSelect( int index ) {
				if (index != 0 || !Camp.canOpenDoor()) return;
				Camp.surfaced = true;
				Camp.save();
				ShatteredPixelDungeon.switchScene( SurfaceEndingScene.class );
			}
		} );
	}

	private void chooseRaid(){
		if (Camp.packOverfull()){
			message( Messages.get(this, "pack_overfull", Camp.packSize()) );
			return;
		}
		if (Camp.tooManyTrinkets()){
			message( Messages.get(WndCampItem.class, "one_trinket") );
			return;
		}
		//a raid that was given up takes its offers with it
		Camp.makeOffers();
		Camp.save();
		String[] names = new String[Camp.offers.size()];
		for (int i = 0; i < names.length; i++){
			RaidOffer offer = Camp.offers.get( i );
			names[i] = offer.recon ? Messages.get(this, "offer_recon", offer.biome.title()) :
					Messages.get(this, "offer", offer.biome.title(), RaidLength.of( offer.floors ).title(), offer.traits.get( 0 ).title());
		}
		addToFront( new WndOptions( Icons.get(Icons.ENTER), Messages.get(this, "offers_title"), Messages.get(this, Camp.offers.get( 0 ).recon ? "offers_recon" : "offers_body"), names ){
			@Override
			protected int textSize() { return 7; }

			//what the words on a button stand for
			@Override
			protected boolean hasInfo( int index ) {
				return !Camp.offers.get( index ).recon;
			}

			@Override
			protected void onInfo( int index ) {
				message( offerInfo( Camp.offers.get( index ) ) );
			}

			@Override
			protected void onSelect( int index ) {
				confirmDepart( Camp.offers.get( index ) );
			}
		} );
	}

	private String offerInfo( RaidOffer offer ){
		RaidTrait trait = offer.traits.get( 0 );
		String text = "_" + trait.title() + "_\n" + trait.desc();
		if (offer.contract != null){
			text += "\n\n" + Messages.get(this, "depart_contract", offer.contract.desc( offer.biome ), offer.contract.gold);
		}
		if (RaidLength.of( offer.floors ) != RaidLength.SHORT){
			text += "\n\n" + Messages.get(this, "depart_more_traits", RaidTrait.FLOORS_PER_TRAIT);
		}
		return text;
	}

	private void confirmDepart( RaidOffer offer ){
		if (offer.recon){
			String text = Messages.get(this, "depart_recon");
			if (Camp.meal != null) text += "\n\n" + Messages.get(this, "depart_meal", Camp.meal.title());
			addToFront( new WndOptions( Icons.get(Icons.ENTER), offer.biome.title(), text,
					Messages.get(this, "depart_yes"), Messages.get(this, "cancel") ){
				@Override
				protected void onSelect( int index ) {
					if (index == 0) Raid.depart( offer );
				}
			} );
			return;
		}
		RaidLength length = RaidLength.of( offer.floors );
		RaidTrait trait = offer.traits.get( 0 );

		String text = Messages.get(this, "depart_body", length.title(), offer.biome.heroLevel);
		text += "\n\n" + Messages.get(this, "depart_trait", trait.title(), trait.desc());
		if (length != RaidLength.SHORT) text += " " + Messages.get(this, "depart_more_traits", RaidTrait.FLOORS_PER_TRAIT);

		//dangers that join later add to this
		float danger = trait.kind == RaidTrait.Kind.DANGER ? RaidTrait.DANGER_REWARD : 0f;
		int xp = Math.round( 100*(length.xp-1f + danger) );
		int gold = Math.round( 100*(length.gold + danger) );
		if (xp > 0 || gold > 0)         text += "\n\n" + Messages.get(this, "depart_reward", xp, gold);
		if (length == RaidLength.LONG)  text += " " + Messages.get(this, "depart_prize");

		if (offer.cipherWaits())        text += "\n\n" + Messages.get(this, "depart_cipher");

		if (offer.contract != null){
			text += "\n\n" + Messages.get(this, "depart_contract", offer.contract.desc( offer.biome ), offer.contract.gold);
			if (offer.contract.mayGiveKit()) text += " " + Messages.get(this, "depart_contract_kit");
		}
		if (Camp.streak > 0){
			text += "\n\n" + Messages.get(this, "depart_streak", Camp.streak, Math.round( 100*Camp.streakBonus() ));
		}
		if (Camp.meal != null){
			text += "\n\n" + Messages.get(this, "depart_meal", Camp.meal.title());
		}

		text += "\n\n" + Messages.get(this, "depart_threat");

		addToFront( new WndOptions( Icons.get(Icons.ENTER), offer.biome.title(), text,
				Messages.get(this, "depart_yes"), Messages.get(this, "cancel") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0) Raid.depart( offer );
			}
		} );
	}

	//the first thing in a new camp. The choice is permanent, so it can't be skipped, only left for later
	private void chooseClass(){
		final HeroClass[] classes = HeroClass.values();
		String[] names = new String[classes.length];
		for (int i = 0; i < names.length; i++) names[i] = Messages.titleCase( classes[i].title() );
		addToFront( new WndOptions( Messages.get(this, "class_title"), Messages.get(this, "class_body"), names ){
			@Override
			protected void onSelect( int index ) {
				confirmClass( classes[index] );
			}

			@Override
			protected boolean hasInfo( int index ) {
				return true;
			}

			@Override
			protected void onInfo( int index ) {
				message( classes[index].desc() + "\n\n" + Raid.classRules( classes[index] ) );
			}

			@Override
			public void onBackPressed() {
				CampScene.this.onBackPressed();
			}
		} );
	}

	private void confirmClass( HeroClass cls ){
		addToFront( new WndOptions( Messages.titleCase( cls.title() ),
				Raid.classRules( cls ) + "\n\n" + Messages.get(this, "class_confirm"),
				Messages.get(this, "class_yes"), Messages.get(this, "class_no") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0){
					Camp.heroClass = cls;
					Camp.founded = true;
					changed();
				} else {
					chooseClass();
				}
			}

			@Override
			public void onBackPressed() {
				super.onBackPressed();
				chooseClass();
			}
		} );
	}

	private void showClass(){
		addToFront( new WndOptions( Messages.titleCase( Camp.heroClass.title() ),
				Raid.classRules( Camp.heroClass ) + "\n\n" + Messages.get(this, "class_permanent"),
				Messages.get(this, "new_camp") ){
			@Override
			protected void onSelect( int index ) {
				confirmNewCamp();
			}
		} );
	}

	private void confirmNewCamp(){
		addToFront( new WndOptions( Icons.get(Icons.WARNING), Messages.get(this, "new_camp"),
				Messages.get(this, "new_camp_body"),
				Messages.get(this, "cancel"), Messages.get(this, "new_camp_yes") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 1){
					Camp.startOver();
					ShatteredPixelDungeon.switchNoFade( CampScene.class );
				}
			}
		} );
	}

	private void showRaidOnHold(){
		addToFront( new WndOptions( Icons.get(Icons.ENTER), Messages.get(this, "raid_on_hold"),
				Messages.get(this, "raid_on_hold_body", GamesInProgress.check( Raid.SLOT ).floor),
				Messages.get(this, "resume"), Messages.get(this, "give_up") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0){
					GamesInProgress.curSlot = Raid.SLOT;
					Dungeon.hero = null;
					InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
					Game.switchScene( InterlevelScene.class );
				} else {
					confirmGiveUp();
				}
			}
		} );
	}

	private void confirmGiveUp(){
		addToFront( new WndOptions( Icons.get(Icons.WARNING), Messages.get(this, "give_up"),
				Messages.get(this, "give_up_body"),
				Messages.get(this, "give_up_yes"), Messages.get(this, "cancel") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0){
					Raid.abandon();
					raidInProgress = false;
					changed();
				}
			}
		} );
	}

	@Override
	protected void onBackPressed() {
		if (view == View.GEAR){
			show( View.YARD );
			return;
		}
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}
}
