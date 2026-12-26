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
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;

import java.util.ArrayList;

/** Short progress of the tasks from the camp, shown during raids. Opens the details when tapped. */
public class TaskTracker extends Button {

	private static final int DONE = 0x66CC66;
	private static final float INTERVAL = 0.5f;

	private ColorBlock bg;
	private ArrayList<RenderedTextBlock> lines;
	private String shown = "";
	private float wait = 0;

	@Override
	protected void createChildren() {
		super.createChildren();
		bg = new ColorBlock( 1, 1, 0x66000000 );
		add( bg );
		lines = new ArrayList<>();
	}

	@Override
	public void update() {
		super.update();
		wait -= Game.elapsed;
		//while turns pass, items and enemies change on another thread
		if (wait > 0 || Dungeon.hero == null || !Dungeon.hero.ready) return;
		wait = INTERVAL;
		refresh();
	}

	/** Looks at the tasks again, and changes the lines if something is different. */
	public void refresh(){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		Raid.Result now = Raid.soFar();
		ArrayList<CampTask> tasks = new ArrayList<>();
		for (CampTask task : Camp.tasks) if (task.possibleHere()) tasks.add( task );

		String text = "";
		for (CampTask task : tasks) text += task.brief( now ) + "\n";
		if (text.equals( shown )) return;
		shown = text;

		for (RenderedTextBlock line : lines) line.killAndErase();
		for (RenderedTextBlock line : lines) remove( line );
		lines.clear();
		float widest = 0;
		for (CampTask task : tasks){
			RenderedTextBlock line = PixelScene.renderTextBlock( task.brief( now ), 5 );
			if (task.progress( now ) >= task.target) line.hardlight( DONE );
			line.camera = camera;
			add( line );
			lines.add( line );
			widest = Math.max( widest, line.width() );
		}
		setSize( lines.isEmpty() ? 0 : widest + 4, lines.isEmpty() ? 0 : lines.size() * (lines.get( 0 ).height() + 2) + 2 );
	}

	@Override
	protected void layout() {
		super.layout();
		bg.x = x;
		bg.y = y;
		bg.size( width, height );
		bg.visible = width > 0;
		float top = y + 2;
		for (RenderedTextBlock line : lines){
			line.setPos( x + 2, top );
			PixelScene.align( line );
			top = line.bottom() + 2;
		}
	}

	@Override
	protected void onClick() {
		if (!lines.isEmpty()) GameScene.show( new WndTasks() );
	}
}
