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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/** A trophy on its way to the camp. It only counts once it gets there. */
public class TrophyItem extends Item {

	private Trophy trophy;

	{
		unique = true;
	}

	//needed for loading
	public TrophyItem(){
		this( Trophy.CANDLE );
	}

	public TrophyItem( Trophy trophy ){
		set( trophy );
	}

	private void set( Trophy trophy ){
		this.trophy = trophy;
		image = trophy.image;
	}

	public Trophy trophy(){
		return trophy;
	}

	@Override
	public String name(){
		return trophy.title();
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", trophy.desc());
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	private static final String TROPHY = "trophy";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( TROPHY, trophy );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		set( bundle.getEnum( TROPHY, Trophy.class ) );
	}
}
