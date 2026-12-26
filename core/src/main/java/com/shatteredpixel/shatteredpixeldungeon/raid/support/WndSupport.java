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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.Camp;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IdleHero;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

import java.util.EnumMap;

/** Everything that supporters get can be seen here before paying, on a small stage. Those who have paid choose what they use. */
public class WndSupport extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 230;
	private static final int STAGE = 48;
	private static final int ROW = 14;
	private static final int GAP = 2;

	private final Runnable onChange;
	private final EnumMap<Support.Extra, String> shown;
	private final EnumMap<Support.Extra, RenderedTextBlock> labels = new EnumMap<>( Support.Extra.class );
	private Stage stage;

	/** Runs onChange after something is paid for or picked, as the scene behind may show it. */
	public WndSupport( Runnable onChange ){
		this( onChange, picked() );
	}

	private static EnumMap<Support.Extra, String> picked(){
		EnumMap<Support.Extra, String> all = new EnumMap<>( Support.Extra.class );
		for (Support.Extra e : Support.Extra.values()) all.put( e, e.picked() );
		return all;
	}

	private WndSupport( Runnable onChange, EnumMap<Support.Extra, String> shown ){
		super();
		this.onChange = onChange;
		this.shown = shown;
		boolean wide = PixelScene.landscape(), owned = Support.owned();
		int column = wide ? (WIDTH_L - 2*GAP)/2 : WIDTH_P;
		width = wide ? WIDTH_L : WIDTH_P;

		Image icon = Support.icon();
		add( icon );
		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( icon.width() + GAP, (icon.height() - title.height())/2f );
		PixelScene.align( title );
		add( title );

		float y = icon.height() + GAP;
		stage = new Stage( 0, y, column, STAGE );
		add( stage );
		y += STAGE + GAP;

		RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get(this, owned ? "thanks" : "text"), 6 );
		text.maxWidth( column );
		text.setPos( 0, y );
		add( text );
		y = text.bottom() + GAP + 1;

		if (!owned){
			float bw = (column - 2*GAP)/3f;
			for (int i = 0; i < Support.PRODUCTS.length; i++){
				int product = i;
				String price = Support.price( i );
				RedButton btn = new RedButton( price == null ? "-" : price, 8 ){
					@Override
					protected void onClick() { buy( product ); }
				};
				btn.textColor( TITLE_COLOR );
				btn.setRect( i*(bw+GAP), y, bw, 18 );
				btn.enable( price != null );
				add( btn );
			}
			y += 18 + GAP;
		} else if (!Support.shop.real()){
			RedButton btn = new RedButton( Messages.get(this, "end_trial"), 6 ){
				@Override
				protected void onClick() {
					Support.endTrial();
					reopen();
				}
			};
			btn.setRect( 0, y, column, ROW );
			add( btn );
			y += ROW + GAP;
		}

		float left = wide ? column + 2*GAP : 0;
		float rowY = wide ? icon.height() + GAP : y;
		for (Support.Extra extra : Support.Extra.values()){
			row( extra, left, rowY, column );
			rowY += ROW + 1;
		}
		resize( width, (int)Math.ceil( Math.max( y, rowY ) ) - 1 );
	}

	private void row( Support.Extra extra, float x, float y, float w ){
		//named so that they aren't mistaken for the buttons' own fields of the same kind
		float rowX = x, rowY = y;
		RenderedTextBlock label = PixelScene.renderTextBlock( 6 );
		label.maxWidth( (int)w - 2*ROW - 4 );
		RedButton back = new RedButton( "<", 8 ){
			@Override
			protected void onClick() { change( extra, -1, label, rowX, rowY, w ); }
		};
		back.setRect( x, y, ROW, ROW );
		add( back );
		RedButton next = new RedButton( ">", 8 ){
			@Override
			protected void onClick() { change( extra, 1, label, rowX, rowY, w ); }
		};
		next.setRect( x + w - ROW, y, ROW, ROW );
		add( next );
		add( label );
		labels.put( extra, label );
		describe( extra, label, x, y, w );
	}

	/** What a row says, for tests. */
	public String label( Support.Extra extra ){
		return labels.get( extra ).text();
	}

	private void describe( Support.Extra extra, RenderedTextBlock text, float x, float y, float w ){
		text.text( extra.title() + ": _" + extra.title( shown.get( extra ) ) + "_" );
		text.setPos( x + (w - text.width())/2f, y + (ROW - text.height())/2f );
		PixelScene.align( text );
	}

	private void change( Support.Extra extra, int by, RenderedTextBlock text, float x, float y, float w ){
		int now = 0;
		for (int i = 0; i < extra.options.length; i++) if (extra.options[i].equals( shown.get( extra ) )) now = i;
		String option = extra.options[Math.floorMod( now + by, extra.options.length )];
		shown.put( extra, option );
		describe( extra, text, x, y, w );
		stage.show( extra );
		if (Support.owned()){
			extra.pick( option );
			if (onChange != null) onChange.run();
		}
	}

	private void buy( int product ){
		if (Support.shop.real()){
			Support.shop.buy( product, () -> Game.runOnRenderThread( this::paid ) );
			return;
		}
		ShatteredPixelDungeon.scene().addToFront( new WndOptions( Support.icon(), Messages.get(this, "trial_title"),
				Messages.get(this, "trial_text"), Messages.get(this, "trial_yes"), Messages.get(this, "trial_no") ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0) Support.shop.buy( product, WndSupport.this::paid );
			}
		} );
	}

	private void paid(){
		if (parent == null) return;
		for (Support.Extra e : Support.Extra.values()) e.pick( shown.get( e ) );
		reopen();
	}

	private void reopen(){
		Group scene = parent;
		if (onChange != null) onChange.run();
		hide();
		scene.addToFront( new WndSupport( onChange, shown ) );
	}

	/** The hero walks back and forth, and an unlucky visitor meets the chosen end again and again. */
	private class Stage extends Group {

		private static final float WALK = 26;

		private final float x, y, floor;
		private final int w;
		private final IdleHero hero;
		private final Companion pet;
		private final Group trails = new Group(), corner = new Group(), front = new Group();
		private Image visitor;
		private Finisher finisher;
		private float time, step, wait;

		Stage( float x, float y, int w, int h ){
			this.x = x;
			this.y = y;
			this.w = w;
			floor = y + h - 6;
			add( block( x, y, w, h, 0xFF17131C ) );
			add( block( x, floor - 9, w, 15, 0xFF2C3428 ) );
			add( block( x, floor - 9, w, 1, 0xFF48543C ) );
			add( corner );
			add( trails );
			pet = new Companion( shown.get( Support.Extra.PET ) );
			pet.stand( x + 14, floor );
			add( pet );
			HeroClass cls = Camp.heroClass == null ? HeroClass.WARRIOR : Camp.heroClass;
			hero = new IdleHero( cls, 1 );
			hero.y = floor - 15;
			add( hero );
			add( front );
			show( null );
			arrive();
		}

		private ColorBlock block( float x, float y, float w, float h, int color ){
			ColorBlock block = new ColorBlock( w, h, color );
			block.x = x;
			block.y = y;
			return block;
		}

		private void arrive(){
			boolean rat = Random.Int( 2 ) == 0;
			visitor = new Image( rat ? Assets.Sprites.RAT : Assets.Sprites.GNOLL );
			TextureFilm film = new TextureFilm( visitor.texture, rat ? 16 : 12, 15 );
			visitor.frame( film.get( 0 ) );
			visitor.flipHorizontal = true;
			visitor.frame( visitor.frame() );
			visitor.x = x + w - 34 - visitor.width/2f;
			visitor.y = floor - 15;
			front.add( visitor );
			wait = 0.9f;
		}

		/** Something else was picked. */
		void show( Support.Extra changed ){
			hero.look().wear( shown.get( Support.Extra.HAT ), shown.get( Support.Extra.AURA ) );
			pet.kind( shown.get( Support.Extra.PET ) );
			if (changed == null || changed == Support.Extra.CAMP){
				corner.clear();
				SupporterCorner.decorate( corner, x + w/2f, floor - 4, shown.get( Support.Extra.CAMP ), Support.NONE );
			}
			if (changed == Support.Extra.FINISHER) wait = Math.min( wait, 0.15f );
		}

		@Override
		public synchronized void update() {
			super.update();
			time += Game.elapsed;
			float angle = time*0.9f;
			float before = hero.x;
			hero.x = x + 14 + WALK*(0.5f - 0.5f*(float)Math.cos( angle ));
			float moved = hero.x - before;
			hero.flipHorizontal = moved < 0;
			hero.frame( hero.frame() );
			hero.y = floor - 15 - Math.abs( (float)Math.sin( time*9 ) );
			pet.lead( hero.x + 6 - (moved < 0 ? -13 : 13), floor );
			step += Math.abs( moved );
			if (step > 7){
				step = 0;
				Trail.leave( trails, shown.get( Support.Extra.TRAIL ), hero.x + 6, floor );
			}

			wait -= Game.elapsed;
			if (visitor != null && wait <= 0){
				String kind = shown.get( Support.Extra.FINISHER );
				visitor.visible = kind.equals( Support.NONE );
				if (kind.equals( Support.NONE )){
					wait = 1f;
					return;
				}
				front.add( finisher = new Finisher( kind, visitor, false ) );
				front.remove( visitor );
				visitor.destroy();
				visitor = null;
			} else if (visitor == null && (finisher == null || !finisher.alive)) arrive();
		}
	}
}
