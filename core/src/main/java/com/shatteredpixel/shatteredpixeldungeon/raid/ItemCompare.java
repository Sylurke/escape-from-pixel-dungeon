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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Says how gear would do against what the hero wears now, in terms of what this hero can get out of it. */
public class ItemCompare {

	private static final float SAME = 0.02f;

	/** What the hero wears in place of it, or null if there's nothing or the two can't be compared. */
	public static Item worn( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null) return null;
		if (item instanceof MeleeWeapon) return hero.belongings.weapon instanceof MeleeWeapon ? (Item)hero.belongings.weapon : null;
		if (item instanceof Armor)       return hero.belongings.armor;
		if (item instanceof Ring){
			for (KindofMisc misc : new KindofMisc[]{ hero.belongings.ring, hero.belongings.misc }){
				if (misc != null && misc.getClass() == item.getClass()) return misc;
			}
		}
		return null;
	}

	//gear that isn't identified mustn't give itself away
	private static boolean possible( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null || !(item instanceof EquipableItem) || !item.levelKnown) return false;
		//the staff is for its magic, not for hitting
		if (item instanceof MagesStaff || item instanceof MeleeWeapon && hero.belongings.weapon instanceof MagesStaff) return false;
		Item worn = worn( item );
		if (worn != null) return worn != item && worn.levelKnown;
		return item instanceof MeleeWeapon && hero.belongings.weapon == null || item instanceof Armor;
	}

	/** 1 if it's better than what the hero wears, -1 if it's worse, and 0 if it's the same or there's no telling. */
	public static int verdict( Item item ){
		if (!possible( item )) return 0;
		Item worn = worn( item );
		if (worn == null) return 1;
		float now = power( worn ), then = power( item );
		if (Math.abs( then - now ) <= SAME * Math.max( 1f, Math.abs( now ) )) return 0;
		return then > now ? 1 : -1;
	}

	/** A line for the item's description, or an empty text. */
	public static String text( Item item ){
		if (!possible( item )) return "";
		Item worn = worn( item );
		if (worn == null) return Messages.get( ItemCompare.class, "nothing" );
		String kind = item instanceof Armor ? "armor" : item instanceof Ring ? "ring" : "weapon";
		String result = Messages.get( ItemCompare.class, verdict( item ) > 0 ? "better" : verdict( item ) < 0 ? "worse" : "same" );
		return Messages.get( ItemCompare.class, kind, worn.title(), number( power( worn ) ), number( power( item ) ), result );
	}

	private static String number( float value ){
		return Messages.decimalFormat( "#.#", value );
	}

	/** Damage per turn, damage blocked, or the level. Enchantments and special abilities don't count. */
	static float power( Item item ){
		Hero hero = Dungeon.hero;
		if (item instanceof MeleeWeapon){
			Weapon weapon = (Weapon)item;
			int spare = hero.STR() - weapon.STRReq();
			float damage = weapon.augment.damageFactor( (weapon.min() + weapon.max()) / 2f ) + Math.max( 0, spare ) / 2f;
			return damage * weapon.accuracyFactor( hero, hero ) / weapon.delayFactor( hero );
		}
		if (item instanceof Armor){
			Armor armor = (Armor)item;
			int missing = Math.max( 0, armor.STRReq() - hero.STR() );
			return Math.max( 0, (armor.DRMin() + armor.DRMax()) / 2f - 2*missing );
		}
		return item.buffedLvl();
	}
}
