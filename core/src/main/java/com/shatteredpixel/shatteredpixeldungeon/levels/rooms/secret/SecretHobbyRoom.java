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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room.Door;
import com.shatteredpixel.shatteredpixeldungeon.raid.Junk;
import com.watabou.utils.Random;

/** A collection that somebody was very proud of. */
public class SecretHobbyRoom extends SecretRoom {

	@Override
	public int minWidth(){
		return 6;
	}

	@Override
	public int minHeight(){
		return 6;
	}

	@Override
	public void paint( Level level ){
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );
		Painter.fill( level, this, 2, Terrain.GRASS );

		for (int i = 0; i < 4; i++) drop( level, Junk.gadget(), Terrain.EMPTY_SP );
		if (Random.Int( 3 ) == 0) drop( level, Junk.weapon(), Terrain.EMPTY_SP );

		entrance().set( Door.Type.HIDDEN );
	}

	private void drop( Level level, Item item, int floor ){
		int cell;
		do {
			cell = level.pointToCell( random() );
		} while (level.map[cell] != floor || level.heaps.get( cell ) != null);
		level.drop( item, cell );
	}
}
