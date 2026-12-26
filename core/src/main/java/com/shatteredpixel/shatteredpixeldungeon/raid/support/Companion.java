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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;

/** Goes wherever the hero has just been. Nobody can touch it, and it doesn't do anything else. */
public class Companion extends Image {

	private static final float SPEED = 90f;

	private String kind;
	private float time;
	//where its feet should be
	private PointF target = new PointF();
	private PointF feet = new PointF();
	private int cell = -1;

	public Companion( String kind ){
		super( Assets.Sprites.SUPPORT );
		kind( kind );
	}

	public void kind( String kind ){
		this.kind = kind;
		visible = !kind.equals( Support.NONE );
		if (visible) SupportArt.pet( this, kind, 0 );
	}

	/** Outside of the dungeon. */
	public void stand( float x, float bottom ){
		target.set( x, bottom );
		feet.set( target );
	}

	/** Follows a point. */
	void lead( float x, float bottom ){
		target.set( x, bottom );
	}

	/** Appears next to the hero. */
	public void appear( int hero ){
		int place = hero;
		for (int i : PathFinder.NEIGHBOURS4){
			if (Dungeon.level.insideMap( hero+i ) && Dungeon.level.passable[hero+i]) place = hero+i;
		}
		follow( place );
		feet.set( target );
	}

	public void follow( int cell ){
		this.cell = cell;
		target.set( (cell % Dungeon.level.width() + 0.5f) * DungeonTilemap.SIZE, (cell / Dungeon.level.width() + 0.9f) * DungeonTilemap.SIZE );
	}

	@Override
	public void update() {
		super.update();
		if (kind.equals( Support.NONE )) return;
		time += Game.elapsed;
		float dx = target.x - feet.x, dy = target.y - feet.y;
		float distance = (float)Math.sqrt( dx*dx + dy*dy ), step = SPEED*Game.elapsed;
		boolean moving = distance > 0.5f;
		//far behind, for example after a teleport
		if (distance <= step || distance > 80) feet.set( target );
		else feet.offset( dx/distance*step, dy/distance*step );
		if (Math.abs( dx ) > 1) flipHorizontal = dx < 0;

		SupportArt.pet( this, kind, (int)(time * (kind.equals( "drone" ) ? 14 : moving ? 8 : 2)) % 2 );
		x = feet.x - 8;
		y = feet.y - 14;
		if (kind.equals( "drone" )) y += -4 + 1.5f*(float)Math.sin( time*3 );
		if (cell != -1) visible = cell < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[cell];
	}
}
