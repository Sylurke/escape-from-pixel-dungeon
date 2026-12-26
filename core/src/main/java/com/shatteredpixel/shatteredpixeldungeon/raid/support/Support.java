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

package com.shatteredpixel.shatteredpixeldungeon.raid.support;

import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.GameSettings;

/**
 * Those who pay for the game get things to look at, and never anything that helps in a raid.
 * There are three prices, and all of them give the same.
 */
public class Support {

	/** Products of the shop, from the cheapest one. The prices are those of the trial, as a real shop tells its own. */
	public static final String[] PRODUCTS = { "support_5", "support_10", "support_15" };
	private static final String[] PRICES = { "5 zł", "10 zł", "15 zł" };

	/** Where payments are made. In the version for Google Play the launcher puts a real shop here. */
	public interface Shop {
		/** Whether money can be paid at all. */
		boolean real();
		/** With the currency, or null if it isn't known (yet). Nothing can be paid then. */
		String price( int product );
		/** Runs done once it's paid for, on any thread. Nothing happens if the player changes their mind. */
		void buy( int product, Runnable done );
		/** Whether any of the products was bought. */
		boolean owned();
	}

	/** There's no payment in test versions: everything can be turned on to try it out. */
	private static class Trial implements Shop {
		private static final String KEY = "support_trial";

		@Override
		public boolean real() { return false; }

		@Override
		public String price( int product ) { return null; }

		@Override
		public void buy( int product, Runnable done ) {
			GameSettings.put( KEY, true );
			done.run();
		}

		@Override
		public boolean owned() { return GameSettings.getBoolean( KEY, false ); }
	}

	public static Shop shop = new Trial();

	public static void endTrial(){
		GameSettings.put( Trial.KEY, false );
	}

	public static boolean owned(){
		return shop.owned();
	}

	/** Null if this can't be bought now. */
	public static String price( int product ){
		return shop.real() ? shop.price( product ) : PRICES[product];
	}

	/** Without a connection, or when the shop has nothing to sell, there's no use in showing any of this. */
	public static boolean offered(){
		if (owned()) return true;
		for (int i = 0; i < PRODUCTS.length; i++) if (price( i ) != null) return true;
		return false;
	}

	/** For the shop to say how a payment went, from any thread. */
	public static void tell( String message ){
		Game.runOnRenderThread( () -> {
			if (Game.scene() instanceof PixelScene){
				Game.scene().addToFront( new WndTitledMessage( icon(), Messages.get(WndSupport.class, "title"), Messages.get(Support.class, message) ) );
			}
		} );
	}

	/** The heart that stands for all this. */
	public static Image icon(){
		return SupportArt.get( "heart" );
	}

	public static final String NONE = "none";
	public static final String RANDOM = "random";

	/** Things to choose from. The first one is always to have none. */
	public enum Extra {
		FINISHER( RANDOM, NONE, "confetti", "ducks", "receipt", "ufo", "disco", "piano", "sale", "flush", "angel", "hen", RANDOM ),
		HAT     ( "cone", NONE, "cone", "colander", "propeller", "hen", "shade", "halo", "tophat", "fireman", "pot", "octopus" ),
		AURA    ( NONE, NONE, "gold", "toxic", "ice", "blood", "rainbow" ),
		TRAIL   ( NONE, NONE, "bubbles", "duck", "money", "glow", "stars", "notes" ),
		PET     ( "vacuum", NONE, "vacuum", "drone", "cactus", "washer" ),
		CAMP    ( "all", NONE, "lights", "flamingo", "dancer", "all" );

		//what those who have just paid get at once
		private final String first;
		public final String[] options;
		private String chosen;

		Extra( String first, String... options ){
			this.first = first;
			this.options = options;
		}

		private String key(){
			return "support_" + name().toLowerCase( java.util.Locale.ROOT );
		}

		/** What was picked, even if it isn't paid for. */
		public String picked(){
			if (chosen == null){
				String saved = GameSettings.getString( key(), first );
				chosen = first;
				for (String o : options) if (o.equals( saved )) chosen = o;
			}
			return chosen;
		}

		/** What the game shows now. */
		public String active(){
			return owned() ? picked() : NONE;
		}

		public void pick( String option ){
			chosen = option;
			GameSettings.put( key(), option );
		}

		public String title(){
			return Messages.get( Support.class, name() );
		}

		public String title( String option ){
			return Messages.get( Support.class, option.equals( NONE ) || option.equals( RANDOM ) ? option : name().toLowerCase( java.util.Locale.ROOT ) + "_" + option );
		}
	}
}
