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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.raid.support.HeroLook;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

/** A hero who just stands there, for screens outside of the dungeon. */
public class IdleHero extends MovieClip {

	private HeroLook look;

	/** With everything that supporters have. Others are left as they are. */
	public HeroLook look(){
		if (look == null) look = new HeroLook( this );
		return look;
	}

	@Override
	public void draw() {
		if (look != null) look.before();
		super.draw();
		if (look != null) look.after();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (look != null) look.destroy();
	}

	public IdleHero( HeroClass cls, int armorTier ){
		super( cls.spritesheet() );
		TextureFilm film = new TextureFilm( HeroSprite.tiers(), armorTier, 12, 15 );
		Animation idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
		play( idle );
		//so that heroes next to each other don't move as one
		frameTimer = Random.Float();
		curFrame = Random.Int( idle.frames.length );
		frame( idle.frames[curFrame] );
	}
}
