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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class OdditySprite extends MobSprite {

	private static final int WIDTH  = 16;
	private static final int HEIGHT = 20;

	//sprites are usually created without saying whose they are
	public OdditySprite(){
		this( Oddity.Kind.VENDING );
	}

	public OdditySprite( Oddity.Kind kind ){
		super();
		texture( Assets.Sprites.ODDITIES );
		look( kind );
	}

	@Override
	public void link( Char ch ){
		look( ((Oddity)ch).kind );
		super.link( ch );
	}

	//each of them has a row with two frames
	private void look( Oddity.Kind kind ){
		TextureFilm frames = new TextureFilm( texture, WIDTH, HEIGHT );
		int row = kind.ordinal();
		idle = new Animation( 2, true );
		idle.frames( frames, 2*row, 2*row, 2*row+1, 2*row );
		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();
		play( idle );
	}

	//always faces the same way
	@Override
	public void turnTo( int from, int to ){}
}
