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
import com.watabou.noosa.Image;

/** Pictures drawn by tools/art/support.py. */
class SupportArt {

	static Image get( String name ){
		switch (name){
			case "duck":        return cut( 0, 16, 14, 12 );
			case "note":        return cut( 16, 16, 9, 11 );
			case "star":        return cut( 26, 16, 9, 9 );
			case "ball":        return cut( 36, 16, 14, 14 );
			case "receipt":     return cut( 0, 32, 16, 26 );
			case "ufo":         return cut( 18, 32, 28, 15 );
			case "beam":        return cut( 48, 32, 16, 24 );
			case "piano":       return cut( 66, 32, 28, 23 );
			case "sale":        return cut( 96, 32, 26, 13 );
			case "swirl":       return cut( 0, 60, 24, 24 );
			case "bubble":      return cut( 0, 88, 7, 7 );
			case "foot":        return cut( 8, 88, 7, 7 );
			case "money":       return cut( 16, 88, 10, 7 );
			case "glow":        return cut( 27, 88, 10, 10 );
			case "heart":       return cut( 42, 88, 15, 14 );
			case "flamingo":    return cut( 90, 60, 14, 22 );
			default:            throw new IllegalArgumentException( name );
		}
	}

	private static Image cut( int x, int y, int w, int h ){
		return new Image( Assets.Sprites.SUPPORT, x, y, w, h );
	}

	/** Shows one of two frames, or the only one. */
	static void hat( Image image, String name, int frame ){
		int x, y = 0;
		switch (name){
			case "cone":        x = 0; break;
			case "colander":    x = 16; break;
			case "propeller":   x = 32 + 16*frame; break;
			case "hen":         x = 64; break;
			case "shade":       x = 80; break;
			case "halo":        x = 96; break;
			case "tophat":      x = 0; y = 104; break;
			case "fireman":     x = 16; y = 104; break;
			case "pot":         x = 32; y = 104; break;
			case "octopus":     x = 48; y = 104; break;
			default:            throw new IllegalArgumentException( name );
		}
		image.frame( x, y, 16, 16 );
	}

	static void pet( Image image, String name, int frame ){
		switch (name){
			case "vacuum":  image.frame( 26 + 16*frame, 60, 16, 16 ); break;
			case "drone":   image.frame( 58 + 16*frame, 60, 16, 16 ); break;
			case "cactus":  image.frame( 64 + 16*frame, 104, 16, 16 ); break;
			case "washer":  image.frame( 96 + 16*frame, 104, 16, 16 ); break;
			default:        throw new IllegalArgumentException( name );
		}
	}

	static void dancer( Image image, int frame ){
		image.frame( 104 + 12*frame, 60, 12, 28 );
	}
}
