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

import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/** The collection of trophies. Missing ones are listed too, so that it's clear what can be found. */
public class WndTrophies extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 220;
	private static final int ICON = 18;
	private static final int GAP = 3;

	public WndTrophies( CampScene scene ){
		super();
		int columns = PixelScene.landscape() ? 2 : 1;
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int columnWidth = (width - (columns-1)*GAP) / columns;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( 0, 1 );
		add( title );

		RenderedTextBlock note = PixelScene.renderTextBlock( Messages.get(this, "note"), 6 );
		note.maxWidth( width );
		note.setPos( 0, title.bottom() + GAP );
		add( note );

		float y = note.bottom() + GAP + 1;
		float rowBottom = y;
		for (Trophy t : Trophy.values()){
			int column = t.ordinal() % columns;
			if (column == 0) y = rowBottom;
			float x = column * (columnWidth + GAP);

			ItemSprite icon = new ItemSprite( t.image );
			icon.x = x + (ICON - icon.width()) / 2f;
			icon.y = y;
			PixelScene.align( icon );
			if (!t.owned()) icon.brightness( 0.15f );
			add( icon );

			RenderedTextBlock name = PixelScene.renderTextBlock( t.title(), 7 );
			name.hardlight( t.owned() ? TITLE_COLOR : 0x888888 );
			name.maxWidth( columnWidth - ICON );
			name.setPos( x + ICON, y );
			add( name );

			RenderedTextBlock desc = PixelScene.renderTextBlock( t.desc(), 6 );
			if (!t.owned()) desc.hardlight( 0x888888 );
			desc.maxWidth( columnWidth - ICON );
			desc.setPos( x + ICON, name.bottom() + 1 );
			add( desc );

			rowBottom = Math.max( rowBottom, Math.max( desc.bottom(), icon.y + icon.height() ) + GAP );
		}

		RedButton log = new RedButton( Messages.get(WndRaidLog.class, "title"), 7 ){
			@Override
			protected void onClick() {
				hide();
				scene.addToFront( new WndRaidLog( scene, 0 ) );
			}
		};
		log.setRect( 0, rowBottom, width, 16 );
		add( log );

		resize( width, (int)Math.ceil( log.bottom() ) );
	}
}
