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

import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

/** What the hero leaves behind while walking. */
public class Trail {

	/** Adds a few things around the point where the hero stood. */
	public static void leave( Group parent, String kind, float x, float bottom ){
		if (kind.equals( Support.NONE ) || parent == null) return;
		int count = kind.equals( "duck" ) || kind.equals( "glow" ) ? 2 : kind.equals( "money" ) || kind.equals( "notes" ) ? 1 : 3;
		for (int i = 0; i < count; i++){
			float side = count == 2 ? (i == 0 ? -3 : 3) : Random.Float( -6, 6 );
			parent.add( new Bit( kind, x + side, bottom - (count == 2 ? 2 - i*2 : Random.Float( 8 )) ) );
		}
	}

	private static class Bit extends Image {

		private final String kind;
		private float left;
		private final float life, middle;

		Bit( String kind, float x, float y ){
			super( SupportArt.get( art( kind ) ) );
			this.kind = kind;
			this.x = x - width/2f;
			this.y = y - height/2f;
			origin.set( width/2f, height/2f );
			middle = this.x;
			boolean still = kind.equals( "duck" ) || kind.equals( "glow" );
			life = left = still ? 2.2f : Random.Float( 0.7f, 1.2f );
			if (!still) speed.y = kind.equals( "money" ) ? 6 : -Random.Float( 8, 16 );
			if (kind.equals( "money" )) this.y -= 10;
			if (kind.equals( "stars" ) || kind.equals( "bubbles" )) scale.set( Random.Float( 0.4f, 1f ) );
			if (kind.equals( "duck" )) scale.set( 0.7f );
		}

		private static String art( String kind ){
			switch (kind){
				case "bubbles": return "bubble";
				case "duck":    return "foot";
				case "stars":   return "star";
				case "notes":   return "note";
				default:        return kind;
			}
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0){
				killAndErase();
				destroy();
				return;
			}
			am = Math.min( 1f, 2*left/life );
			if (kind.equals( "money" ) || kind.equals( "bubbles" )) x = middle + 2*(float)Math.sin( left*7 );
			if (kind.equals( "money" )) angle = 25*(float)Math.sin( left*7 );
		}
	}
}
