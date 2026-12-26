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
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class HellGateSprite extends MobSprite {

	public HellGateSprite(){
		super();

		texture( Assets.Sprites.HELL_GATE );

		perspectiveRaise = 5 / 16f;
		shadowWidth = 1.2f;

		TextureFilm frames = new TextureFilm( texture, 20, 24 );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 1, 2, 3 );

		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();

		play( idle );
	}

	@Override
	public int blood(){
		return 0xFFFF6A00;
	}

	@Override
	public void die(){
		Splash.around( this, blood(), 60 );
		killAndErase();
	}
}
