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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

/** A dungeon corridor, with the way out at its end if there's room to show it, and embers that drift from there. */
public class TitleBackground extends Component {

	//where the end of the corridor is in the image
	private static final int CENTER = 256;
	//from there down to the floor in front of the exit
	public static final int FLOOR = 42;

	private static final int EMBERS = 16;

	public TitleBackground( int width, int height ){
		this( width, height, height/2f, false );
	}

	public TitleBackground( int width, int height, float exitY, boolean exitVisible ){
		super();
		this.width = width;
		this.height = height;

		Image corridor = new Image( exitVisible ? Assets.Splashes.Title.EXIT : Assets.Splashes.Title.CORRIDOR );
		//kept at the size of other pixels, unless the screen is too large for that
		float reach = Math.max( width/2f, Math.max( exitY, height - exitY ) );
		corridor.scale.set( (float)Math.ceil( Math.max( 1f, reach/CENTER ) ) );
		corridor.x = Math.round( width/2f - CENTER*corridor.scale.x );
		corridor.y = Math.round( exitY - CENTER*corridor.scale.y );
		add( corridor );

		for (int i = 0; i < EMBERS; i++) add( new Ember( width/2f, exitY ) );
	}

	private class Ember extends ColorBlock {

		private final float fromX, fromY;
		private float age, life, speedX, speedY;

		private Ember( float fromX, float fromY ){
			super( 1, 1, 0xFFFFB347 );
			this.fromX = fromX;
			this.fromY = fromY;
			start();
			age = Random.Float( life );
			x += speedX*age;
			y += speedY*age;
		}

		private void start(){
			age = 0;
			life = Random.Float( 4f, 9f );
			x = fromX + Random.Float( -12, 12 );
			y = fromY + Random.Float( -10, FLOOR );
			speedX = Random.Float( -9, 9 );
			speedY = Random.Float( -14, -3 );
			scaleTo( Random.Int( 4 ) == 0 ? 2 : 1 );
		}

		private void scaleTo( float size ){
			size( size, size );
		}

		@Override
		public void update(){
			super.update();
			age += Game.elapsed;
			if (age >= life) start();
			x += speedX * Game.elapsed;
			y += speedY * Game.elapsed;
			float part = age / life;
			am = 0.8f * Math.min( 1f, Math.min( part*6f, (1f-part)*2f ) );
		}
	}
}
