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

package com.shatteredpixel.shatteredpixeldungeon.raid.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** The label is gone, so there's only one way to find out what's inside. */
public class MysteryCan extends Food {

	{
		image = ItemSpriteSheet.MYSTERY_CAN;
		energy = Hunger.HUNGRY;
	}

	@Override
	protected void onEatFX( Hero hero ){
		switch (Random.Int( 6 )){
			case 0:
				GLog.p( Messages.get(this, "bless") );
				Buff.prolong( hero, Bless.class, 20f );
				break;
			case 1:
				GLog.p( Messages.get(this, "heal") );
				Buff.affect( hero, Healing.class ).setHeal( hero.HT/4, 0.25f, 0 );
				break;
			case 2:
				GLog.p( Messages.get(this, "haste") );
				Buff.prolong( hero, Haste.class, 10f );
				break;
			case 3:
				GLog.w( Messages.get(this, "poison") );
				Buff.affect( hero, Poison.class ).set( 3 + hero.lvl/3f );
				break;
			case 4:
				GLog.w( Messages.get(this, "vertigo") );
				Buff.prolong( hero, Vertigo.class, 6f );
				break;
			default:
				GLog.i( Messages.get(this, "beans") );
		}
	}

	@Override
	public int value(){
		return 12 * quantity;
	}
}
