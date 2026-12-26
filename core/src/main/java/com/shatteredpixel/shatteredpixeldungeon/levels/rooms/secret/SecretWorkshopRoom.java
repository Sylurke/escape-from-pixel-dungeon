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
import com.shatteredpixel.shatteredpixeldungeon.raid.ProtectionScroll;
import com.shatteredpixel.shatteredpixeldungeon.raid.UpgradeKit;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/** Where the best tools of the area are. */
public class SecretWorkshopRoom extends SecretRoom {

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
		Painter.fill( level, this, 1, Terrain.EMPTY );
		for (Point p : getPoints()){
			int cell = level.pointToCell( p );
			if (level.map[cell] == Terrain.EMPTY && Random.Int( 3 ) == 0) level.map[cell] = Terrain.EMPTY_DECO;
		}
		Painter.set( level, center(), Terrain.STATUE );

		drop( level, new UpgradeKit.Glue(), Terrain.EMPTY );
		drop( level, UpgradeKit.any(), Terrain.EMPTY );
		drop( level, Junk.weapon(), Terrain.EMPTY );
		if (Random.Int( 2 ) == 0) drop( level, new ProtectionScroll(), Terrain.EMPTY );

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
