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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CampScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;

/** The skill tree. Each column is a branch that grows downwards. */
public class WndCampSkills extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 200;
	private static final int NODE_HEIGHT = 30;
	private static final int GAP = 4;
	private static final int LINK = 7;

	private static final int LINK_ON  = 0xFFFFFF44;
	private static final int LINK_OFF = 0xFF555555;

	public WndCampSkills( CampScene scene ){
		super();

		int w = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		float nodeWidth = (w - GAP*(CampSkill.BRANCHES-1)) / (float)CampSkill.BRANCHES;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title", Camp.skillPoints()), 9 );
		title.hardlight( TITLE_COLOR );
		title.maxWidth( w );
		title.setPos( 0, 1 );
		add( title );

		float top = title.bottom() + GAP;
		float bottom = top;

		for (int branch = 0; branch < CampSkill.BRANCHES; branch++){
			float x = branch * (nodeWidth + GAP);

			RenderedTextBlock name = PixelScene.renderTextBlock( Messages.get(this, "branch_" + branch), 7 );
			name.setPos( x + (nodeWidth - name.width())/2f, top );
			PixelScene.align( name );
			add( name );

			float y = name.bottom() + 3;
			for (int tier = 0; tier < CampSkill.TIERS; tier++){
				final CampSkill skill = CampSkill.at( branch, tier );
				if (tier > 0){
					ColorBlock link = new ColorBlock( 2, LINK, skill.available() ? LINK_ON : LINK_OFF );
					link.x = x + nodeWidth/2f - 1;
					link.y = y;
					PixelScene.align( link );
					add( link );
					y += LINK;
				}

				StyledButton node = new StyledButton( Chrome.Type.GREY_BUTTON_TR,
						skill.title() + "\n" + Camp.rank(skill) + "/" + skill.maxRank, 6 ){
					@Override
					protected void onClick() { showSkill( scene, skill ); }
				};
				node.multiline = true;
				if (Camp.rank(skill) > 0)       node.textColor( TITLE_COLOR );
				else if (!skill.available())    node.textColor( 0x888888 );
				node.setRect( x, y, nodeWidth, NODE_HEIGHT );
				add( node );
				y = node.bottom();
			}
			bottom = Math.max( bottom, y );
		}

		resize( w, (int)Math.ceil( bottom ) );
	}

	private void showSkill( CampScene scene, CampSkill skill ){
		final boolean canBuy = Camp.canBuySkill( skill );
		scene.addToFront( new WndOptions( Messages.get(this, "rank", skill.title(), Camp.rank(skill), skill.maxRank),
				skill.desc(), Messages.get(this, "buy") ){
			@Override
			protected boolean enabled( int index ) { return canBuy; }

			@Override
			protected void onSelect( int index ) {
				if (!Camp.buySkill( skill )) return;
				WndCampSkills.this.hide();
				scene.changed();
				scene.addToFront( new WndCampSkills( scene ) );
			}
		} );
	}
}
