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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.Moonshine;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.MysteryCan;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.ToiletPaper;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

/** Something or somebody to meet on a raid, with a choice to make. */
public class Oddity extends NPC {

	public enum Kind { VENDING, TOILET, LOCKER, FRIDGE, RADIO, GNOME, TRAVELER;

		/** Raids saved before 1.0 had something else in place of the locker. */
		static Kind of( String name ){
			return name.equals( "SLOTS" ) ? LOCKER : valueOf( name );
		}
	}

	private static final int VENDING_USES = 3;
	private static final int LOCKER_USES  = 2;

	{
		spriteClass = OdditySprite.class;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.OBJECT);
	}

	public Kind kind = Kind.VENDING;
	//how often it was used
	private int uses;

	//needed for loading
	public Oddity(){}

	public Oddity( Kind kind ){
		this.kind = kind;
	}

	//this one is for windows, and has to know what to show too
	@Override
	public CharSprite sprite(){
		return new OdditySprite( kind );
	}

	private String text( String key, Object... args ){
		return Messages.get(this, kind.name() + "_" + key, args);
	}

	@Override
	public String name(){
		return text( "name" );
	}

	@Override
	public String description(){
		return text( "desc" );
	}

	@Override
	public int defenseSkill( Char enemy ){
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ){
		//can't be harmed
	}

	@Override
	public boolean add( Buff buff ){
		return false;
	}

	@Override
	public boolean reset(){
		return true;
	}

	/** What one drink or one parcel costs. */
	public int cost(){
		return (15 + 5*Dungeon.depth) * (kind == Kind.LOCKER ? 2 : 1);
	}

	private boolean spent(){
		switch (kind){
			case VENDING:   return uses >= VENDING_USES;
			case LOCKER:    return uses >= LOCKER_USES;
			default:        return uses > 0;
		}
	}

	@Override
	public boolean interact( Char c ){
		if (c != Dungeon.hero) return true;
		if (spent()){
			GLog.i( text( "spent" ) );
			return true;
		}
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ),
				text( "offer", cost(), Dungeon.gold ), text( "first" ), text( "second" ), Messages.get(this, "leave") ){

			@Override
			protected boolean enabled( int index ){
				return index != 0 || possible();
			}

			@Override
			protected void onSelect( int index ){
				if (index < 2) choose( index );
			}
		} ) );
		return true;
	}

	//whether the hero has what the first option takes
	private boolean possible(){
		switch (kind){
			case VENDING: case LOCKER:  return Dungeon.gold >= cost();
			case TRAVELER:              return gift() != null;
			default:                    return true;
		}
	}

	private static Item gift(){
		Item gift = Dungeon.hero.belongings.getItem( Food.class );
		return gift != null ? gift : Dungeon.hero.belongings.getItem( PotionOfHealing.class );
	}

	/** Public so that tests can go through all of them. */
	public void choose( int option ){
		//the window could have been left open while something else happened
		if (!Dungeon.hero.isAlive() || !Dungeon.level.mobs.contains( this ) || spent()) return;
		if (option == 0 && !possible()) return;

		if (kind == Kind.GNOME && option == 0){
			swap();
			return;
		}
		used();
		switch (kind){
			case VENDING:   if (option == 0) drink();   else kick();    break;
			case TOILET:    if (option == 0) enter();   else search();  break;
			case LOCKER:    if (option == 0) collect(); else force();   break;
			case FRIDGE:    if (option == 0) open();    else carry();   break;
			case RADIO:     if (option == 0) supplies(); else listen(); break;
			case GNOME:     bless();                                    break;
			case TRAVELER:  if (option == 0) help();    else rob();     break;
		}
		Dungeon.hero.spendAndNext( 1f );
	}

	private void used(){
		if (uses++ == 0) Raid.did( Raid.Feat.MEETING );
	}

	private void breakDown(){
		uses = 99;
	}

	private void good( String key, Object... args ){ GLog.p( text( key, args ) ); }
	private void bad( String key, Object... args ){ GLog.w( text( key, args ) ); }

	private void give( Item item ){
		item.identify( false );
		GLog.p( Messages.get(this, "given", item.title()) );
		if (!item.collect()) Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
	}

	private void ambush( int amount ){
		ArrayList<Class<? extends Mob>> rotation = MobSpawner.getMobRotation( Math.max( 2, Dungeon.depth ) );
		Mob[] mobs = new Mob[amount];
		for (int i = 0; i < amount; i++) mobs[i] = Reflection.newInstance( rotation.get( i % rotation.size() ) );
		Miniboss.summon( this, mobs );
	}

	// *** Vending machine ***

	private void drink(){
		Dungeon.gold -= cost();
		Hero hero = Dungeon.hero;
		Sample.INSTANCE.play( Assets.Sounds.DRINK );
		switch (Random.Int( 5 )){
			case 0: case 1:
				good( "heal" );
				Buff.affect( hero, Healing.class ).setHeal( Math.round( hero.HT * 0.35f ), 0.25f, 0 );
				break;
			case 2:
				good( "haste" );
				Buff.prolong( hero, Haste.class, 15f );
				break;
			case 3:
				good( "sight" );
				Buff.prolong( hero, MindVision.class, 25f );
				Dungeon.observe();
				break;
			default:
				good( "shield" );
				Buff.affect( hero, Barrier.class ).setShield( 6 + hero.lvl );
		}
	}

	private void kick(){
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		breakDown();
		if (Random.Int( 2 ) == 0){
			good( "kicked" );
			give( Random.Int( 3 ) == 0 ? new PotionOfHealing() : Junk.gadget() );
		} else {
			bad( "shock" );
			hurt( 0.12f );
		}
	}

	//never kills
	private void hurt( float share ){
		Hero hero = Dungeon.hero;
		int damage = Math.min( Math.round( hero.HT * share ), hero.HP-1 );
		if (damage <= 0) return;
		hero.HP -= damage;
		hero.sprite.showStatus( CharSprite.NEGATIVE, Integer.toString( damage ) );
		hero.sprite.flash();
	}

	// *** Portable toilet ***

	private void enter(){
		Hero hero = Dungeon.hero;
		if (Random.Int( 4 ) == 0){
			bad( "occupied" );
			ambush( 1 );
			return;
		}
		good( "relief" );
		PotionOfCleansing.cleanse( hero, 3f );
		Buff.affect( hero, Healing.class ).setHeal( Math.round( hero.HT * 0.3f ), 0.25f, 0 );
	}

	private void search(){
		if (Random.Int( 3 ) == 0){
			bad( "smell" );
			Buff.affect( Dungeon.hero, Poison.class ).set( 4f + Dungeon.depth/3f );
		}
		give( Random.Int( 4 ) == 0 ? UpgradeKit.any() : new ToiletPaper() );
	}

	// *** Parcel locker ***

	//there's always something inside, so it's a purchase and not a game of chance
	private void collect(){
		Dungeon.gold -= cost();
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		good( "parcel" );
		switch (Random.chances( new float[]{ 55, 20, 15, 10 } )){
			case 0: default:    give( Junk.gadget() );                          break;
			case 1:             give( Junk.food() );                            break;
			case 2:             give( UpgradeKit.any() );                       break;
			case 3:             give( Raid.goodItem( Random.Int( 2 ) ) );
		}
	}

	private void pay( int gold ){
		Dungeon.gold += gold;
		good( "won", gold );
		Sample.INSTANCE.play( Assets.Sounds.GOLD );
	}

	private void force(){
		breakDown();
		if (Random.Int( 3 ) == 0){
			pay( 3*cost()/2 );
		} else {
			bad( "alarm" );
			ambush( 2 );
		}
	}

	// *** Fridge ***

	private void open(){
		if (Random.Int( 4 ) == 0){
			bad( "rats" );
			Miniboss.summon( this, new Rat(), new Rat(), new Rat() );
		}
		give( Junk.food() );
		give( Junk.food() );
		if (Random.Int( 4 ) == 0) give( new Moonshine() );
	}

	//without looking inside
	private void carry(){
		give( new MysteryCan() );
	}

	// *** Radio ***

	private void supplies(){
		good( "supplies" );
		Item item = Random.Int( 3 ) == 0 ? UpgradeKit.any() : Raid.goodItem( Random.Int( 2 ) );
		int cell = Dungeon.level.randomRespawnCell( null );
		if (cell == -1) cell = Dungeon.hero.pos;
		Dungeon.level.drop( item, cell ).seen = true;
		Dungeon.level.mapped[cell] = true;
		GameScene.updateFog();
		Sample.INSTANCE.play( Assets.Sounds.ALERT );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob.alignment == Alignment.ENEMY) mob.beckon( Dungeon.hero.pos );
		}
	}

	private void listen(){
		good( "listen" );
		for (int i = 0; i < Dungeon.level.length(); i++){
			//secrets stay hidden
			if (Dungeon.level.discoverable[i]) Dungeon.level.mapped[i] = true;
		}
		GameScene.updateFog();
	}

	// *** Garden gnome ***

	private void swap(){
		GameScene.selectItem( new WndBag.ItemSelector(){
			@Override
			public String textPrompt(){
				return text( "prompt" );
			}

			@Override
			public boolean itemSelectable( Item item ){
				return swappable( item );
			}

			@Override
			public void onSelect( Item item ){
				if (item != null && !spent()) swap( item );
			}
		} );
	}

	private static boolean swappable( Item item ){
		return !item.isEquipped( Dungeon.hero ) && !Raid.isClassItem( item ) && Raid.canKeep( item )
				&& (item instanceof MeleeWeapon || item instanceof Armor || item instanceof Ring || item instanceof Wand);
	}

	/** Something else of the same kind, one level better. */
	public void swap( Item item ){
		used();
		Item other;
		if (item instanceof MeleeWeapon)    other = Generator.randomWeapon( Math.max( 0, ((MeleeWeapon)item).tier-2 ), true );
		else if (item instanceof Armor)     other = Generator.randomArmor( Math.max( 0, ((Armor)item).tier-2 ) );
		else if (item instanceof Ring)      other = Generator.randomUsingDefaults( Generator.Category.RING );
		else                                other = Generator.randomUsingDefaults( Generator.Category.WAND );
		Raid.uncurse( other );
		other.level( Math.max( 0, item.trueLevel() ) + 1 );
		item.detachAll( Dungeon.hero.belongings.backpack );
		good( "swapped" );
		give( other );
		Dungeon.hero.spendAndNext( 1f );
	}

	private void bless(){
		good( "bless" );
		Buff.prolong( Dungeon.hero, Bless.class, 60f );
	}

	// *** Wounded traveler ***

	private void help(){
		gift().detach( Dungeon.hero.belongings.backpack );
		good( "thanks" );
		give( Random.Int( 2 ) == 0 ? UpgradeKit.any() : Raid.goodItem( Random.IntRange( 1, 2 ) ) );
		vanish();
	}

	private void rob(){
		pay( 4*cost() );
		if (Random.Int( 2 ) == 0){
			bad( "friends" );
			ambush( 2 );
		}
		vanish();
	}

	private void vanish(){
		CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		destroy();
		sprite.killAndErase();
	}

	private static final String KIND = "kind";
	private static final String USES = "uses";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( USES, uses );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		kind = Kind.of( bundle.getString( KIND ) );
		uses = bundle.getInt( USES );
	}
}
