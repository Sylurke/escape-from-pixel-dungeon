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

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/** The latest raids: how far they went, how they ended, and what came of them. */
public class WndRaidLog extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 200;
	private static final int GAP = 4;
	private static final int BTN_HEIGHT = 16;

	private static final int GOOD   = 0x66CC66;
	private static final int BAD    = 0xFF6644;

	public WndRaidLog( CampScene scene, int page ){
		super();
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int perPage = PixelScene.landscape() ? 3 : 5;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( 0, 1 );
		add( title );

		RenderedTextBlock note = PixelScene.renderTextBlock( Camp.journal.isEmpty() ?
				Messages.get(this, "empty") : Messages.get(this, "summary", Camp.extractions, Camp.raids), 6 );
		note.maxWidth( width );
		note.setPos( 0, title.bottom() + GAP );
		add( note );

		float y = note.bottom() + GAP + 1;
		int pages = Math.max( 1, (Camp.journal.size() + perPage - 1) / perPage );
		for (int i = page*perPage; i < Math.min( Camp.journal.size(), (page+1)*perPage ); i++){
			RaidRecord record = Camp.journal.get( i );

			RenderedTextBlock name = PixelScene.renderTextBlock( record.title(), 7 );
			name.hardlight( record.outcome == RaidRecord.Outcome.EXTRACTED ? GOOD :
					record.outcome == RaidRecord.Outcome.DIED ? BAD : TITLE_COLOR );
			name.maxWidth( width );
			name.setPos( 0, y );
			add( name );

			RenderedTextBlock desc = PixelScene.renderTextBlock( record.desc(), 6 );
			desc.maxWidth( width );
			desc.setPos( 0, name.bottom() + 2 );
			add( desc );

			y = desc.bottom() + GAP;
		}

		if (pages > 1){
			RedButton next = new RedButton( Messages.get(this, "page", page+1, pages), 7 ){
				@Override
				protected void onClick() {
					hide();
					scene.addToFront( new WndRaidLog( scene, (page+1) % pages ) );
				}
			};
			next.setRect( 0, y, width, BTN_HEIGHT );
			add( next );
			y = next.bottom() + GAP;
		}

		if (!Camp.journal.isEmpty()){
			RedButton report = new RedButton( Messages.get(this, "report"), 7 ){
				@Override
				protected void onClick() {
					Gdx.app.getClipboard().setContents( TestReport.text() );
					scene.message( Messages.get(WndRaidLog.class, "report_copied") );
				}
			};
			report.setRect( 0, y, width, BTN_HEIGHT );
			add( report );
			y = report.bottom() + GAP;
		}

		resize( width, (int)Math.ceil( y - GAP ) );
	}
}
