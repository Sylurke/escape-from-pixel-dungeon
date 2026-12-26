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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** Offers an upgraded item for a curse that lasts until the end of the raid. Both are known before choosing. */
public class CursedAltar extends NPC {

	{
		spriteClass = CursedAltarSprite.class;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.OBJECT);
	}

	public Item item;
	public RaidCurse curse;

	//needed for loading
	public CursedAltar(){}

	public CursedAltar( Item item, RaidCurse curse ){
		this.item = item;
		this.curse = curse;
	}

	@Override
	public int defenseSkill( Char enemy ){
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ){
		//can't be harmed
	}

	@Override
	public boolean add( Buff buff ){
		return false;
	}

	@Override
	public boolean reset(){
		return true;
	}

	@Override
	public boolean interact( Char c ){
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( new ItemSprite( item ),
				Messages.titleCase( name() ),
				Messages.get(this, "offer", item.title(), curse.title(), curse.desc()),
				Messages.get(this, "accept"), Messages.get(this, "refuse") ){

			@Override
			protected boolean hasInfo( int index ){
				return index == 0;
			}

			@Override
			protected void onInfo( int index ){
				GameScene.show( new WndInfoItem( item ) );
			}

			@Override
			protected void onSelect( int index ){
				if (index == 0) accept();
			}
		} ) );
		return true;
	}

	private void accept(){
		//the window could have been left open while something else happened
		if (!Dungeon.hero.isAlive() || !Dungeon.level.mobs.contains( this )) return;

		Raid.accept( curse );
		if (!item.collect()) Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
		GLog.p( Messages.get(this, "given", item.title()) );
		GLog.n( Messages.get(this, "cursed", curse.title()) );

		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		CellEmitter.get( pos ).burst( ShadowParticle.UP, 10 );
		destroy();
		sprite.killAndErase();
		Dungeon.hero.spendAndNext( 1f );
	}

	private static final String ITEM    = "item";
	private static final String CURSE   = "curse";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( ITEM, item );
		bundle.put( CURSE, curse );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		item = (Item)bundle.get( ITEM );
		curse = bundle.getEnum( CURSE, RaidCurse.class );
	}
}
