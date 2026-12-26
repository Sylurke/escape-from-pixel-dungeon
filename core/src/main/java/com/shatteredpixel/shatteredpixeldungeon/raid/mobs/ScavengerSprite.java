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

package com.shatteredpixel.shatteredpixeldungeon.raid.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class ScavengerSprite extends MobSprite {

	public ScavengerSprite(){
		super();

		texture( Assets.Sprites.SCAVENGER );

		TextureFilm frames = new TextureFilm( texture, 12, 13 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0, 0, 0, 1, 0, 0, 0, 0, 1 );

		run = new Animation( 15, true );
		run.frames( frames, 0, 2, 3, 3, 4 );

		attack = new Animation( 12, false );
		attack.frames( frames, 10, 11, 12, 0 );

		die = new Animation( 10, false );
		die.frames( frames, 5, 6, 7, 8, 9 );

		zap = attack.clone();

		play( idle );
	}

	private int target;

	@Override
	public void attack( int cell ){
		if (Dungeon.level.adjacent( cell, ch.pos )){
			super.attack( cell );
		} else {
			target = cell;
			zap( cell );
		}
	}

	@Override
	public void onComplete( Animation anim ){
		if (anim != zap){
			super.onComplete( anim );
			return;
		}
		idle();
		((MissileSprite)parent.recycle( MissileSprite.class )).reset( this, target, new Bottle(), new Callback(){
			@Override
			public void call(){ ch.onAttackComplete(); }
		} );
	}

	public static class Bottle extends Item {
		{ image = ItemSpriteSheet.MOONSHINE; }
	}
}
