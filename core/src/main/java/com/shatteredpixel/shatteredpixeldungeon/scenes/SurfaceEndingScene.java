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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.raid.Camp;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IdleHero;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;

/** What is behind the door next to the camp. */
public class SurfaceEndingScene extends PixelScene {

	//in the image
	private static final int CENTER = 256;
	private static final int GROUND = 90;

	private static final int MARGIN     = 6;
	private static final int MAX_WIDTH  = 200;
	private static final int BTN_HEIGHT = 20;

	@Override
	public void create(){
		super.create();
		uiCamera.visible = false;
		Music.INSTANCE.playTracks( new String[]{ Assets.Music.THEME_2, Assets.Music.THEME_1 }, new float[]{ 1, 1 }, false );

		int w = Camera.main.width;
		int h = Camera.main.height;
		float horizon = landscape() ? h*0.42f : h*0.32f;

		add( new ColorBlock( w, h, 0xFF17131C ) );
		Image land = new Image( Assets.Splashes.Title.SURFACE );
		land.x = Math.round( w/2f ) - CENTER;
		land.y = Math.round( horizon ) - GROUND;
		add( land );

		Camp.load();
		IdleHero hero = new IdleHero( Camp.heroClass, 1 );
		hero.x = Math.round( w/2f - hero.width() );
		hero.y = Math.round( horizon + 14 - hero.height() );
		add( hero );

		float width = Math.min( w - 2*MARGIN, MAX_WIDTH );
		float left = (w - width) / 2f;

		RenderedTextBlock title = renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( Window.TITLE_COLOR );
		title.maxWidth( (int)width );
		RenderedTextBlock text = renderTextBlock( Messages.get(this, "body", Camp.raids, Camp.extractions, Camp.level()), 6 );
		text.maxWidth( (int)width );

		float top = horizon + 24;
		ColorBlock shade = new ColorBlock( width + 6, title.height() + text.height() + 10, 0xAA000000 );
		shade.x = left - 3;
		shade.y = top - 3;
		add( shade );
		title.setPos( left, top );
		align( title );
		add( title );
		text.setPos( left, title.bottom() + 4 );
		align( text );
		add( text );

		StyledButton back = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "back"), 8 ){
			@Override
			protected void onClick(){ onBackPressed(); }
		};
		back.setRect( left, h - BTN_HEIGHT - MARGIN, width, BTN_HEIGHT );
		add( back );

		fadeIn();
	}

	@Override
	protected void onBackPressed(){
		ShatteredPixelDungeon.switchScene( CampScene.class );
	}
}
