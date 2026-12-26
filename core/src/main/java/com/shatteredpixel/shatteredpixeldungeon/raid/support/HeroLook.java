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

package com.shatteredpixel.shatteredpixeldungeon.raid.support;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.util.HashMap;

/** A hat and an aura that are drawn together with a hero, whatever the hero is doing. */
public class HeroLook {

	private final Image hero;
	private final Image hat = new Image( Assets.Sprites.SUPPORT );
	private final Image glow = new Image();
	private String wornHat = Support.NONE, wornAura = Support.NONE;

	public HeroLook( Image hero ){
		this.hero = hero;
		wear( Support.Extra.HAT.active(), Support.Extra.AURA.active() );
	}

	public void wear( String hat, String aura ){
		wornHat = hat;
		wornAura = aura;
	}

	//the highest point of the head for each frame, or nothing if there's no head to put a hat on
	private static final HashMap<SmartTexture, HashMap<Integer, PointF>> heads = new HashMap<>();

	private static PointF head( Image hero ){
		HashMap<Integer, PointF> known = heads.get( hero.texture );
		if (known == null){
			//textures are made anew from time to time
			if (heads.size() > 12) heads.clear();
			heads.put( hero.texture, known = new HashMap<>() );
		}
		RectF frame = hero.frame();
		int left = Math.round( frame.left * hero.texture.width ), top = Math.round( frame.top * hero.texture.height );
		int key = top*4096 + left;
		if (!known.containsKey( key )) known.put( key, findHead( hero, left, top ) );
		return known.get( key );
	}

	private static PointF findHead( Image hero, int left, int top ){
		if (hero.texture.bitmap == null) return null;
		int w = Math.round( hero.width ), h = Math.round( hero.height );
		for (int y = 0; y < h; y++){
			int count = 0;
			for (int x = 0; x < w; x++) if (opaque( hero, left+x, top+y )) count++;
			if (count < 3) continue;
			//the hero is lying down
			if (h - y < 11) return null;
			float sum = 0;
			count = 0;
			for (int row = y; row < y+4; row++) for (int x = 0; x < w; x++){
				if (opaque( hero, left+x, top+row )){ sum += x + 0.5f; count++; }
			}
			return new PointF( sum/count, y );
		}
		return null;
	}

	private static boolean opaque( Image hero, int x, int y ){
		return (hero.texture.getPixel( x, y ) >>> 24) > 100;
	}

	private int auraColor(){
		switch (wornAura){
			case "gold":    return 0xFFD040;
			case "toxic":   return 0x80FF30;
			case "ice":     return 0x70D8FF;
			case "blood":   return 0xFF3030;
			default:
				float t = Game.timeTotal*1.5f;
				return ColorMath.interpolate( t % 6f / 6f, 0xFF4040, 0xFFC040, 0x60FF60, 0x40D0FF, 0xB060FF, 0xFF4040 );
		}
	}

	/** Called before the hero is drawn. */
	public void before(){
		if (wornAura.equals( Support.NONE ) || hero.texture == null) return;
		glow.flipHorizontal = hero.flipHorizontal;
		glow.texture = hero.texture;
		glow.frame( hero.frame() );
		follow( glow );
		glow.scale.set( hero.scale );
		glow.origin.set( hero.origin );
		glow.angle = hero.angle;
		glow.rm = glow.gm = glow.bm = 0;
		int color = auraColor();
		glow.ra = (color >> 16) / 255f;
		glow.ga = (color >> 8 & 0xFF) / 255f;
		glow.ba = (color & 0xFF) / 255f;
		float pulse = 0.8f + 0.2f*(float)Math.sin( Game.timeTotal*4 );
		//a thin bright line around the hero, and a wider pale one
		for (int size = 2; size > 0; size--){
			glow.am = hero.am * pulse * (size == 1 ? 0.7f : 0.22f);
			for (int i = 0; i < 4; i++){
				glow.x = hero.x + (i == 0 ? size : i == 1 ? -size : 0);
				glow.y = hero.y + (i == 2 ? size : i == 3 ? -size : 0);
				glow.draw();
			}
		}
	}

	/** Called after the hero is drawn. */
	public void after(){
		if (wornHat.equals( Support.NONE ) || hero.texture == null || hero.angle != 0 || hero.scale.x != 1 || hero.scale.y != 1) return;
		PointF head = head( hero );
		if (head == null) return;
		hat.flipHorizontal = hero.flipHorizontal;
		SupportArt.hat( hat, wornHat, (int)(Game.timeTotal*12) % 2 );
		follow( hat );
		hat.x = hero.x + (hero.flipHorizontal ? hero.width - head.x : head.x) - 8;
		hat.y = hero.y + head.y - 11;
		hat.am = hero.am;
		hat.draw();
	}

	private void follow( Image image ){
		image.camera = hero.camera();
	}

	public void destroy(){
		hat.destroy();
		glow.destroy();
	}
}
