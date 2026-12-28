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

import com.watabou.noosa.Group;
import com.shatteredpixel.shatteredpixeldungeon.raid.support.SupporterCorner;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IdleHero;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Halo;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;

/** The camp as it looks right now. Everything that stands in it can be tapped, and grows as it's improved. */
public class CampYard extends Component {

	//in the image of the surroundings
	private static final int CENTER = 256;
	private static final int GROUND = 90;
	private static final int SKY    = 0xFF17131C;

	//of each picture in the sheet of places: rows are places, columns are levels
	public static final int CELL_WIDTH  = 60;
	public static final int CELL_HEIGHT = 44;
	//the lowest line of the pictures is where things touch the ground
	private static final int LABEL = 7;

	/** In the order of the rows in the sheet. The first ones match the buildings. */
	public enum Place {
		BOARD, TRADER, ARMORER, CHEMIST, FORGE, STASH, TROPHIES, DOOR;

		CampBuilding building(){
			return ordinal() < CampBuilding.values().length ? CampBuilding.values()[ordinal()] : null;
		}

		/** Which of the pictures shows what it looks like now. */
		int look(){
			switch (this){
				case STASH:     return Camp.expansions == 0 ? 0 : Camp.expansions < 3 ? 1 : Camp.expansions < 6 ? 2 : 3;
				case TROPHIES:  return Camp.trophiesOwned() == 0 ? 0 : Camp.trophiesOwned() < 4 ? 1 : 2;
				case DOOR:      return Camp.surfaced ? 1 : 0;
				default:        return building().level();
			}
		}
	}

	private static final Place[][] PORTRAIT = {
			{ Place.DOOR,       Place.BOARD },
			{ Place.TRADER,     Place.ARMORER },
			{ Place.CHEMIST,    Place.FORGE },
			{ Place.STASH,      Place.TROPHIES } };

	private static final Place[][] LANDSCAPE = {
			{ Place.DOOR,       Place.BOARD,    Place.TRADER,   Place.ARMORER },
			{ Place.STASH,      Place.CHEMIST,  Place.FORGE,    Place.TROPHIES } };

	private final CampScene scene;
	//above every building, as they stand close together on short screens
	private final Group labels = new Group();

	/** The camp fills the whole screen, and what can be tapped is between top and bottom. */
	public CampYard( CampScene scene, float left, float top, float w, float bottom ){
		super();
		this.scene = scene;
		width = Camera.main.width;
		height = Camera.main.height;

		Place[][] rows = PixelScene.landscape() ? LANDSCAPE : PORTRAIT;
		float rowHeight = (bottom - top) / rows.length;
		float centerX = Math.round( left + w/2f );
		//the first row stands just below the horizon
		float horizon = Math.round( top + rowHeight - LABEL - 6 );

		add( new ColorBlock( width, height, SKY ) );
		Image land = new Image( Assets.Splashes.Title.CAMP );
		land.x = centerX - CENTER;
		land.y = horizon - GROUND;
		add( land );
		//in case of very tall screens
		if (land.y + land.height < height){
			ColorBlock rest = new ColorBlock( width, height - land.y - land.height, 0xFF141118 );
			rest.y = land.y + land.height;
			add( rest );
		}

		for (int r = 0; r < rows.length; r++){
			float base = Math.round( top + (r+1)*rowHeight - LABEL - 1 );
			if (r == rows.length-1) fire( centerX, base - 2 );
			for (int c = 0; c < rows[r].length; c++){
				place( rows[r][c], left + w*(c + 0.5f)/rows[r].length, base, w/rows[r].length, rowHeight );
			}
		}
		add( labels );
	}

	private void place( Place place, float x, float base, float space, float rowHeight ){
		Image image = new Image( Assets.Interfaces.CAMP_PLACES,
				place.look()*CELL_WIDTH, place.ordinal()*CELL_HEIGHT, CELL_WIDTH, CELL_HEIGHT );
		image.x = Math.round( x - CELL_WIDTH/2f );
		image.y = base - CELL_HEIGHT;
		add( image );

		//a lamp for each piece of the cipher
		if (place == Place.DOOR) for (int i = 0; i < Camp.cipher.length; i++){
			if (!Camp.cipher[i]) continue;
			ColorBlock lamp = new ColorBlock( 2, 2, 0xFF99FF55 );
			lamp.x = image.x + 17 + 6*i;
			lamp.y = image.y + 5;
			add( lamp );
		}

		CampBuilding building = place.building();
		String text = Messages.get(this, place.name());
		boolean missing = building != null && !building.built();
		if (missing)                    text = Messages.get(this, "missing", text, building.cost());
		else if (building != null)      text = Messages.get(this, "level", text, building.level());

		RenderedTextBlock label = PixelScene.renderTextBlock( text, 5 );
		if (missing)                                                    label.hardlight( Camp.gold >= building.cost() ? 0x99DD77 : 0x998877 );
		//there's something to do here
		else if (building == CampBuilding.FORGE && !Camp.forgeUsed || place == Place.DOOR && Camp.canOpenDoor())   label.hardlight( Window.TITLE_COLOR );
		label.setPos( x - label.width()/2f, base + 1 );
		PixelScene.align( label );

		ColorBlock shade = new ColorBlock( label.width() + 4, label.height() + 2, 0x99000000 );
		shade.x = label.left() - 2;
		shade.y = label.top() - 1;
		labels.add( shade );
		labels.add( label );

		float touch = Math.min( space, CELL_WIDTH );
		float reach = Math.min( CELL_HEIGHT + LABEL, rowHeight );
		PointerArea area = new PointerArea( x - touch/2f, base + LABEL - reach, touch, reach ){
			@Override
			protected void onPointerDown( PointerEvent event ){
				image.brightness( 1.3f );
			}

			@Override
			protected void onPointerUp( PointerEvent event ){
				image.resetColor();
			}

			@Override
			protected void onClick( PointerEvent event ){
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				scene.visit( place );
			}
		};
		add( area );
	}

	private void fire( float x, float base ){
		Halo glow = new Halo( 34, 0xFF9944, 0.18f ){
			private float time;
			@Override
			public void update(){
				super.update();
				time += Game.elapsed;
				am = brightness * (0.85f + 0.1f*(float)Math.sin( time*7 ) + 0.05f*(float)Math.sin( time*17 ));
			}
		};
		glow.point( x, base - 6 );
		add( glow );

		if (Camp.founded){
			int tier = Camp.worn[Camp.ARMOR] == null ? 1 : ((Armor)Camp.worn[Camp.ARMOR]).tier;
			IdleHero hero = new IdleHero( Camp.heroClass, tier );
			hero.x = x - hero.width()/2f;
			hero.y = base - 25;
			hero.look();
			add( hero );
		}
		SupporterCorner.decorate( this, x, base );

		Image barrel = new Image( Assets.Interfaces.CAMP_PLACES, 4*CELL_WIDTH, 5*CELL_HEIGHT, 14, 14 );
		barrel.x = x - 7;
		barrel.y = base - 12;
		add( barrel );

		Emitter fire = new Emitter();
		fire.pos( x - 4, base - 13, 8, 2 );
		fire.pour( FlameParticle.FACTORY, 0.06f );
		add( fire );

		//the pot that hangs over it
		RenderedTextBlock label = PixelScene.renderTextBlock( Messages.get(this, "kettle"), 5 );
		//something is waiting to be eaten on the way
		if (Camp.meal != null) label.hardlight( 0x99DD77 );
		label.setPos( x - label.width()/2f, base + 3 );
		PixelScene.align( label );
		ColorBlock shade = new ColorBlock( label.width() + 4, label.height() + 2, 0x99000000 );
		shade.x = label.left() - 2;
		shade.y = label.top() - 1;
		labels.add( shade );
		labels.add( label );

		PointerArea area = new PointerArea( x - 12, base - 20, 24, 30 ){
			@Override
			protected void onClick( PointerEvent event ){
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				scene.showKettle();
			}
		};
		add( area );
	}
}
