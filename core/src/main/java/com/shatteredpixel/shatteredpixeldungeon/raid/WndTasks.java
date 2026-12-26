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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/** Tasks from the camp and what they pay, with what was done on this raid already counted. */
public class WndTasks extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 200;
	private static final int GAP = 4;

	private static final int DONE  = 0x66CC66;
	private static final int FADED = 0x999999;

	private float pos = 1;

	public WndTasks(){
		super();
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		text( Messages.get(this, "title"), 9, TITLE_COLOR );
		Raid.Result now = Raid.soFar();
		for (CampTask task : Camp.tasks){
			int progress = task.progress( now );
			boolean here = task.possibleHere();
			text( task.desc(), 6, progress >= task.target ? DONE : here ? TITLE_COLOR : FADED );
			pos -= GAP - 2;
			String reward = Messages.get(WndCampPlace.class, "progress", progress, task.target, task.xp, task.gold);
			if (task.prize != null) reward += Messages.get(WndCampPlace.class, "prize", task.prize.name());
			if (!here) reward += "\n" + Messages.get(this, "elsewhere");
			text( reward, 6, here ? 0xFFFFFF : FADED );
		}
		text( Messages.get(this, "note"), 6, FADED );
		resize( width, (int)Math.ceil( pos - GAP ) );
	}

	private void text( String text, int size, int color ){
		RenderedTextBlock block = PixelScene.renderTextBlock( text, size );
		block.maxWidth( width );
		if (color != 0xFFFFFF) block.hardlight( color );
		block.setPos( 0, pos );
		add( block );
		pos = block.bottom() + GAP;
	}
}
