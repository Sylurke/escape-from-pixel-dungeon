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
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/** Decorations of the camp. */
public class SupporterCorner {

	private static final int[] BULBS = { 0xFFFF5050, 0xFFFFD040, 0xFF60E060, 0xFF50B0FF, 0xFFE070FF };

	/** Around the hero, who stands behind the barrel with a fire. */
	public static void decorate( Group parent, float x, float base ){
		decorate( parent, x, base, Support.Extra.CAMP.active(), Support.Extra.PET.active() );
	}

	static void decorate( Group parent, float x, float base, String what, String pet ){
		boolean all = what.equals( "all" );
		if (all || what.equals( "flamingo" )){
			Image flamingo = SupportArt.get( "flamingo" );
			flamingo.x = x - 25;
			flamingo.y = base - 24;
			parent.add( flamingo );
		}
		if (all || what.equals( "dancer" )) parent.add( new Dancer( x + 9, base - 33 ) );
		if (all || what.equals( "lights" )) lights( parent, x, base );
		if (!pet.equals( Support.NONE )){
			Companion companion = new Companion( pet );
			companion.stand( x + 16, base + 3 );
			parent.add( companion );
		}
	}

	//a chain of bulbs between two poles
	private static void lights( Group parent, float x, float base ){
		int half = 28;
		for (int side = -1; side <= 1; side += 2){
			ColorBlock pole = new ColorBlock( 1, 38, 0xFF5C606C );
			pole.x = x + side*half;
			pole.y = base - 38;
			parent.add( pole );
		}
		for (int i = -half; i <= half; i++){
			float y = base - 38 + 7*(1f - i*i/(float)(half*half));
			ColorBlock wire = new ColorBlock( 1, 1, 0xFF30343C );
			wire.x = x + i;
			wire.y = Math.round( y );
			parent.add( wire );
			if (Math.abs( i ) % 7 == 3) parent.add( new Bulb( x + i - 0.5f, Math.round( y ) + 1, Math.floorMod( i, BULBS.length ) ) );
		}
	}

	private static class Bulb extends ColorBlock {
		private final int number;

		Bulb( float x, float y, int number ){
			super( 2, 3, BULBS[number] );
			this.x = x;
			this.y = y;
			this.number = number;
		}

		@Override
		public void update() {
			super.update();
			am = 0.65f + 0.35f*(float)Math.sin( Game.timeTotal*3 + number*1.7f );
		}
	}

	private static class Dancer extends Image {
		Dancer( float x, float y ){
			super( Assets.Sprites.SUPPORT );
			this.x = x;
			this.y = y;
			SupportArt.dancer( this, 0 );
		}

		@Override
		public void update() {
			super.update();
			SupportArt.dancer( this, (int)(Game.timeTotal*3) % 2 );
		}
	}
}
