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

import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** The duelist's own weapon. Weaker than a real rapier, but always there, so her abilities work from the start. */
public class TrainingRapier extends Rapier {

	{
		image = ItemSpriteSheet.TRAINING_RAPIER;

		unique = true;
		bones = false;
	}

	@Override
	public int max( int lvl ){
		return  3*(tier+1) +    //6 base, down from 8
				lvl*(tier+1);
	}

	@Override
	public int value(){
		return 0;
	}
}
