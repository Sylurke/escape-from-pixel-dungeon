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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.CarDoor;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.Chainsaw;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.FryingPan;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.InstantNoodles;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.Moonshine;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.MysteryCan;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.Plunger;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.PoopStick;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.RubberDuck;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.ScratchCard;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.SmellySock;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.StaleBar;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.StopSign;
import com.shatteredpixel.shatteredpixeldungeon.raid.items.ToiletPaper;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

/** Picks from the odd things that people of this world call useful. */
public class Junk {

	private static final Class<?>[] FOOD    = { MysteryCan.class, InstantNoodles.class, StaleBar.class };
	private static final Class<?>[] GADGETS = { Moonshine.class, ToiletPaper.class, ScratchCard.class, RubberDuck.class, SmellySock.class };
	//by tier, starting from the second
	private static final Class<?>[] WEAPONS = { PoopStick.class, FryingPan.class, Plunger.class, CarDoor.class, StopSign.class, Chainsaw.class };

	public static Item food(){
		return create( Random.element( FOOD ) );
	}

	public static Item gadget(){
		return create( Random.element( GADGETS ) );
	}

	/** Suits the current biome, or the furthest one if there's no raid. */
	public static Item weapon(){
		int region = Raid.active ? Raid.biome.ordinal() : Camp.unlocked;
		int tier = Math.max( 2, Math.min( 5, Random.IntRange( region+1, region+2 ) ) );
		ArrayList<Item> fitting = new ArrayList<>();
		for (Class<?> cls : WEAPONS){
			MeleeWeapon wep = (MeleeWeapon)create( cls );
			if (wep.tier == tier) fitting.add( wep );
		}
		Item item = Random.element( fitting );
		if (Random.Int( 3 ) == 0) item.upgrade();
		return item;
	}

	public static Item random(){
		switch (Random.Int( 4 )){
			case 0:             return weapon();
			case 1:             return food();
			default:            return gadget();
		}
	}

	private static Item create( Class<?> cls ){
		return (Item)Reflection.newInstance( cls );
	}
}
