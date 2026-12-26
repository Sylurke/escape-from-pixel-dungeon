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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/** The last moments of an enemy, in a way that can be paid for. It only plays with a picture of the enemy, who is long gone. */
public class Finisher extends Group {

	private static final int[] COLORS = { 0xFFFF5050, 0xFFFFD040, 0xFF60E060, 0xFF50B0FF, 0xFFE070FF, 0xFFFFFFFF };
	private static final int LIMIT = 5;
	private static int running;

	private final String kind;
	private final boolean loud;
	private final Image body = new Image();
	//what the body stands on
	private final float x, floor;
	private final float bodyX, bodyY;
	private float time, length = 1.2f;
	private boolean done, counted;

	private Image prop, second;
	private final Image[] extras = new Image[6];
	private boolean moment;

	/** Called as an enemy dies. */
	public static void slain( Mob mob, Object cause ){
		String kind = Support.Extra.FINISHER.active();
		if (kind.equals( Support.NONE ) || cause == Chasm.class || mob.alignment != Char.Alignment.ENEMY) return;
		if (!(mob.sprite instanceof MobSprite) || !mob.sprite.visible || mob.sprite.parent == null || running >= LIMIT) return;
		if (mob.invisible > 0 || !Dungeon.level.heroFOV[mob.pos]) return;
		Finisher finisher = new Finisher( kind, mob.sprite, true );
		finisher.counted = true;
		running++;
		((MobSprite)mob.sprite).vanish();
		GameScene.effect( finisher );
	}

	/** Finishers of the last floor don't count anymore. */
	public static void reset(){
		running = 0;
	}

	private static String anyKind(){
		String[] all = Support.Extra.FINISHER.options;
		//without none and random
		return all[Random.IntRange( 1, all.length-2 )];
	}

	public Finisher( String kind, Image victim, boolean loud ){
		super();
		this.kind = kind.equals( Support.RANDOM ) ? anyKind() : kind;
		this.loud = loud;
		body.flipHorizontal = victim.flipHorizontal;
		body.copy( victim );
		//otherwise it's shared
		body.scale = new PointF( victim.scale.x, victim.scale.y );
		body.resetColor();
		body.origin.set( body.width/2f, body.height/2f );
		body.x = bodyX = victim.x;
		body.y = bodyY = victim.y;
		x = bodyX + body.width/2f;
		floor = bodyY + body.height;
		create();
	}

	private Image image( String name, float cx, float cy ){
		Image image = SupportArt.get( name );
		image.origin.set( image.width/2f, image.height/2f );
		add( image );
		center( image, cx, cy );
		return image;
	}

	private static void center( Image image, float cx, float cy ){
		image.x = cx - image.width/2f;
		image.y = cy - image.height/2f;
	}

	private void sound( String asset, float volume, float pitch ){
		if (loud) Sample.INSTANCE.play( asset, volume, pitch );
	}

	private void create(){
		float middle = floor - body.height/2f;
		switch (kind){
			case "confetti":
				add( body );
				sound( Assets.Sounds.PUFF, 1f, 1.5f );
				break;
			case "ducks":
				add( body );
				sound( Assets.Sounds.CHARMS, 0.7f, 1.8f );
				break;
			case "receipt":
				prop = image( "receipt", x, floor );
				add( body );
				length = 1.7f;
				sound( Assets.Sounds.READ, 1f, 1.3f );
				break;
			case "ufo":
				prop = image( "beam", x, floor - 14 );
				add( body );
				second = image( "ufo", x - 60, floor - 34 );
				length = 1.6f;
				sound( Assets.Sounds.TELEPORT, 0.8f, 1.4f );
				break;
			case "disco":
				for (int i = 0; i < extras.length; i++){
					extras[i] = new ColorBlock( loud ? 40 : 22, 2, COLORS[i % 5] );
					extras[i].x = x;
					add( extras[i] );
				}
				add( body );
				prop = image( "ball", x, floor - 60 );
				length = 1.7f;
				sound( Assets.Sounds.CHARMS, 1f, 1.2f );
				break;
			case "piano":
				add( body );
				prop = image( "piano", x, floor - 110 );
				length = 1.5f;
				sound( Assets.Sounds.FALLING, 0.6f, 2f );
				break;
			case "sale":
				add( body );
				prop = image( "sale", x, middle );
				prop.angle = -14;
				length = 1.3f;
				break;
			case "flush":
				prop = image( "swirl", x, floor - 5 );
				add( body );
				length = 1.4f;
				sound( Assets.Sounds.WATER, 1f, 0.8f );
				break;
			case "angel":
				add( body );
				prop = new Image( Assets.Sprites.SUPPORT );
				SupportArt.hat( prop, "halo", 0 );
				add( prop );
				length = 1.7f;
				sound( Assets.Sounds.LULLABY, 0.5f, 1.5f );
				break;
			case "hen":
				add( body );
				prop = new Image( Assets.Sprites.SUPPORT );
				SupportArt.hat( prop, "hen", 0 );
				prop.visible = false;
				add( prop );
				length = 1.7f;
				sound( Assets.Sounds.PUFF, 1f, 1f );
				break;
			default: throw new IllegalArgumentException( kind );
		}
		step();
	}

	@Override
	public synchronized void update() {
		super.update();
		time += Game.elapsed;
		if (time >= length){
			end();
			return;
		}
		step();
	}

	private void end(){
		if (done) return;
		done = true;
		if (counted) running = Math.max( 0, running-1 );
		killAndErase();
		destroy();
	}

	/** How far it is between two moments, from 0 to 1. */
	private float part( float from, float to ){
		return Math.max( 0f, Math.min( 1f, (time-from)/(to-from) ) );
	}

	private boolean at( float when ){
		if (moment || time < when) return false;
		return moment = true;
	}

	private void bits( String art, int count, float cy, float power, float gravity ){
		for (int i = 0; i < count; i++) add( new Bit( art, x, cy, power, gravity ) );
	}

	private void step(){
		float middle = floor - body.height/2f;
		switch (kind){

			//swells, and there's a party
			case "confetti":
				body.scale.set( 1f + 0.5f*part( 0, 0.25f ) );
				if (at( 0.25f )){
					body.visible = false;
					bits( null, 34, middle, 80, 130 );
					bits( "star", 4, middle, 50, 60 );
					sound( Assets.Sounds.BLAST, 0.4f, 1.8f );
				}
				break;

			//shrinks into a flock of ducks
			case "ducks":
				body.scale.set( 1f - part( 0, 0.3f ) );
				body.angle = 360*part( 0, 0.3f );
				if (at( 0.25f )){
					bits( "duck", 6, middle, 60, 170 );
					sound( Assets.Sounds.SHEEP, 0.4f, 2f );
				}
				break;

			//is settled, line by line
			case "receipt":
				float printed = part( 0.1f, 0.7f );
				body.scale.set( 1f, 1f - printed );
				body.y = bodyY + body.height/2f*printed;
				prop.scale.set( 1f, Math.max( 0.05f, printed ) );
				center( prop, x, floor - 13*printed - 14*part( 0.9f, 1.7f ) );
				prop.angle = 12*(float)Math.sin( time*6 )*part( 0.8f, 1f );
				prop.am = 1f - part( 1.3f, 1.7f );
				if (at( 0.7f )) sound( Assets.Sounds.GOLD, 1f, 1.1f );
				break;

			//they came in peace
			case "ufo":
				float in = part( 0, 0.35f ), out = part( 1.15f, 1.6f ), lift = part( 0.4f, 1.05f );
				center( second, x - 60*(1-in)*(1-in) + 90*out*out, floor - 34 - 20*out + (float)Math.sin( time*12 ) );
				prop.am = time > 0.35f && time < 1.1f ? 0.8f + 0.2f*(float)Math.sin( time*30 ) : 0;
				center( prop, x, floor - 14 );
				body.scale.set( 1f - 0.9f*lift );
				body.y = bodyY - 22*lift;
				body.angle = 200*lift;
				body.visible = lift < 1;
				break;

			//one last dance
			case "disco":
				float down = part( 0, 0.3f ), up = part( 1.4f, 1.7f );
				center( prop, x, floor - 60 + 28*down - 30*up );
				prop.angle = time*90;
				for (int i = 0; i < extras.length; i++){
					extras[i].y = prop.y + 7;
					extras[i].angle = i*60 + time*160;
					extras[i].am = 0.4f*down*(1-up);
				}
				body.scale.x = (float)Math.cos( time*14 ) * (1 - part( 1.1f, 1.4f ));
				body.scale.y = 1 - part( 1.1f, 1.4f );
				body.y = bodyY - 3*Math.abs( (float)Math.sin( time*10 ) );
				int color = COLORS[(int)(time*8) % 5];
				body.tint( color & 0xFFFFFF, 0.45f );
				if (at( 1.3f )) bits( "note", 4, middle, 45, 20 );
				break;

			//a classic
			case "piano":
				float fall = part( 0, 0.4f );
				float height = body.height;
				center( prop, x, floor - 11 - 100*(1 - fall*fall) );
				if (time >= 0.4f){
					body.scale.set( 1.4f, 0.15f );
					body.y = bodyY + height*0.42f;
					prop.y -= 5*(float)Math.sin( Math.PI*part( 0.4f, 0.6f ) );
					prop.angle = 6*(float)Math.sin( Math.PI*3*part( 0.4f, 0.7f ) );
				}
				prop.am = body.am = 1f - part( 1.1f, 1.5f );
				if (at( 0.4f )){
					bits( "note", 6, floor - 14, 55, 40 );
					sound( Assets.Sounds.HIT_CRUSH, 1f, 0.7f );
					sound( Assets.Sounds.ROCKS, 0.6f, 1.4f );
				}
				break;

			//everything must go
			case "sale":
				float stamp = part( 0.1f, 0.28f );
				prop.visible = time > 0.1f;
				prop.scale.set( 3f - 2f*stamp );
				prop.am = stamp * (1f - part( 1f, 1.3f ));
				if (time > 0.28f) body.brightness( 0.7f );
				body.am = 1f - part( 0.7f, 1.1f );
				if (at( 0.28f )){
					bits( "money", 5, middle, 45, 60 );
					sound( Assets.Sounds.GOLD, 1f, 0.9f );
				}
				break;

			//down the drain
			case "flush":
				float drain = part( 0.2f, 1f );
				prop.scale.set( 1.1f*part( 0, 0.2f )*(1 - part( 1.05f, 1.4f )), 0.6f*part( 0, 0.2f )*(1 - part( 1.05f, 1.4f )) );
				prop.angle = 0;
				float round = drain*drain*18, wide = 9*(1-drain)*part( 0.1f, 0.4f );
				body.scale.set( 1f - drain );
				center( body, x + wide*(float)Math.cos( round ), middle + (floor - 5 - middle)*drain + wide*0.5f*(float)Math.sin( round ) );
				body.angle = round*57;
				if (at( 0.9f )) bits( "bubble", 7, floor - 5, 25, -20 );
				break;

			//it wasn't that bad after all
			case "angel":
				float rise = part( 0.1f, 1.7f );
				body.y = bodyY - 34*rise;
				body.x = bodyX + 4*(float)Math.sin( time*5 );
				body.am = 0.85f*(1f - part( 0.9f, 1.7f ));
				body.lightness( 0.75f );
				prop.am = body.am;
				prop.x = body.x + body.width/2f - 8;
				prop.y = body.y - 10;
				break;

			//every enemy has a chicken inside
			case "hen":
				body.scale.set( 1f + 0.2f*(float)Math.sin( time*50 ) );
				if (at( 0.35f )){
					body.visible = false;
					prop.visible = true;
					bits( "glow", 5, middle, 35, 0 );
					sound( Assets.Sounds.SHEEP, 0.5f, 2.2f );
				}
				float run = part( 0.6f, 1.7f );
				prop.x = x - 8 + 44*run;
				prop.y = floor - 15 - 4*Math.abs( (float)Math.sin( time*14 ) );
				prop.am = 1f - part( 1.4f, 1.7f );
				break;
		}
	}

	/** Flies away from the middle. */
	private static class Bit extends Image {

		private float left = Random.Float( 0.6f, 0.95f );

		Bit( String art, float cx, float cy, float power, float gravity ){
			super();
			if (art == null){
				copy( new ColorBlock( 1, 1, Random.element( new Integer[]{ COLORS[0], COLORS[1], COLORS[2], COLORS[3], COLORS[4], COLORS[5] } ) ) );
				scale = new PointF( Random.Float( 1, 2.2f ), Random.Float( 1, 3f ) );
			} else {
				copy( SupportArt.get( art ) );
				scale = new PointF( 1, 1 );
				if (!art.equals( "note" ) && !art.equals( "money" )) scale.set( Random.Float( 0.5f, 0.9f ) );
			}
			origin.set( width/2f, height/2f );
			Finisher.center( this, cx, cy );
			float direction = Random.Float( (float)Math.PI*2 ), force = power*Random.Float( 0.4f, 1f );
			speed.set( (float)Math.cos( direction )*force, (float)Math.sin( direction )*force - gravity*0.35f );
			acc.y = gravity;
			angularSpeed = art == null || art.equals( "duck" ) ? Random.Float( -360, 360 ) : 0;
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			am = Math.max( 0f, Math.min( 1f, left*4 ) );
			visible = left > 0;
		}
	}
}
