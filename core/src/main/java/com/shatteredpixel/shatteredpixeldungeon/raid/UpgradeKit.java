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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/**
 * Beyond a certain level, scrolls of upgrade only work together with one of these, and not always.
 * A failure takes a level away, unless a protective scroll is used as well, and makes the next attempt more likely to work.
 */
public abstract class UpgradeKit extends Item {

	//items at this level and above need a kit
	public static final int NEEDED_FROM = 5;
	public static final int LUCK_STEP   = 10;

	{
		stackable = true;
	}

	//in percents
	protected abstract int baseChance();

	public int chance(){
		return Math.min( 100, baseChance() + Raid.kitLuck + Perks.kitChance() );
	}

	public static boolean needed( Item item ){
		//class items start over on each raid anyway
		return item.trueLevel() >= NEEDED_FROM && !Raid.isClassItem( item );
	}

	/** Whether it worked. Uses up the kit, but doesn't touch the item. */
	public boolean attempt( Hero hero ){
		int chance = chance();
		detach( hero.belongings.backpack );
		if (Random.Int( 100 ) < chance){
			Raid.kitLuck = 0;
			return true;
		}
		Raid.kitLuck += LUCK_STEP;
		return false;
	}

	/** Better ones are more common in later biomes. */
	public static UpgradeKit any(){
		int region = Raid.active ? Raid.biome.ordinal() : Camp.unlocked;
		switch (Random.chances( new float[]{ 8, 2+region, 0.25f + 0.25f*region } )){
			case 0: default:    return new Tape();
			case 1:             return new Glue();
			case 2:             return new GoldenWrench();
		}
	}

	@Override
	public String desc(){
		return super.desc() + "\n\n" + Messages.get(UpgradeKit.class, "rules", NEEDED_FROM, chance());
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return baseChance() * quantity;
	}

	public static class Tape extends UpgradeKit {
		{ image = ItemSpriteSheet.TAPE; }

		@Override
		protected int baseChance(){ return 50; }
	}

	public static class Glue extends UpgradeKit {
		{ image = ItemSpriteSheet.GLUE; }

		@Override
		protected int baseChance(){ return 65; }
	}

	public static class GoldenWrench extends UpgradeKit {
		{ image = ItemSpriteSheet.GOLDEN_WRENCH; }

		@Override
		protected int baseChance(){ return 85; }
	}
}
