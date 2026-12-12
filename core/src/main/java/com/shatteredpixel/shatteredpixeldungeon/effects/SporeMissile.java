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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class SporeMissile extends Emitter {

	private static float speed() {
		return 200f * SPDSettings.frameSpeed();
	}
	private Callback callback;

	private PointF to;

	private float sx;
	private float sy;
	private float time;

	private int color;

	private SporeParticle p;


	public void reset(int color, int from, int to, Callback callback ) {
		reset( color,
				DungeonTilemap.raisedTileCenterToWorld( from ),
				DungeonTilemap.raisedTileCenterToWorld( to ),
				callback );
	}

	public void reset(int color, Visual from, Visual to, Callback callback ) {
		reset( color,
				from.center(),
				to.center(),
				callback);
	}

	public void reset(int color, Visual from, int to, Callback callback ) {
		reset( color,
				from.center(),
				DungeonTilemap.raisedTileCenterToWorld( to ),
				callback);
	}

	public void reset(int color, PointF from, PointF to, Callback callback ) {
		this.callback = callback;

		this.to = to;
		this.color = color;

		x = from.x;
		y = from.y;
		width = 0;
		height = 0;

		PointF d = PointF.diff( to, from );
		PointF speed = new PointF( d ).normalize().scale( speed() );
		sx = speed.x;
		sy = speed.y;
		time = d.length() / speed();


		size( 4 );

		p = new SporeParticle();
		p.color = color;
		pour( p.SPORE, 0.01f );
		revive();
	}

	public void size( float size ) {
		x -= size / 2;
		y -= size / 2;
		width = height = size;
	}

	public void setSpeed( float newSpeed ){
		PointF d = PointF.diff( to, new PointF(x, y) );
		PointF speed = new PointF( d ).normalize().scale( newSpeed );
		sx = speed.x;
		sy = speed.y;
		time = d.length() / newSpeed;
	}

	public static SporeMissile bolt(Group group, int color, int from, int to, Callback callback){
		SporeMissile missile = ((SporeMissile)group.recycle( SporeMissile.class ));
		if (Actor.findChar(to) != null){
			missile.reset(color, DungeonTilemap.raisedTileCenterToWorld(from), Actor.findChar(to).sprite.destinationCenter(), callback);
		} else {
			missile.reset(color, from, to, callback);
		}
		return missile;
	}

	@Override
	protected boolean isFrozen() {
		return false; //cannot be frozen
	}

	@Override
	public void update() {
		super.update();
		if (on) {
			float d = Game.elapsed;
			x += sx * d;
			y += sy * d;
			if ((time -= d) <= 0) {
				on = false;
				if (callback != null ) callback.call();
			}
		}
	}


	public static class EarthParticle extends PixelParticle.Shrinking {

		public static final Factory FACTORY = new Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle)emitter.recycle( EarthParticle.class )).reset( x, y );
			}
		};

		public static final Factory BURST = new Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle)emitter.recycle( EarthParticle.class )).resetBurst( x, y );
			}
		};

		public static final Factory ATTRACT = new Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle)emitter.recycle( EarthParticle.class )).resetAttract( x, y );
			}
		};

		public EarthParticle() {
			super();

			lifespan = 0.5f;

			acc.set( 0, +40 );
		}

		public void reset( float x, float y ) {
			revive();

			this.x = x;
			this.y = y;

			left = lifespan;
			size = 4;

			if (Random.Int(10) == 0){
				color(ColorMath.random(0xFFF266, 0x80771A));
			} else {
				color(ColorMath.random(0x805500, 0x332500));
			}

			speed.set( Random.Float( -10, +10 ), Random.Float( -10, +10 ) );
		}

		public void resetBurst( float x, float y ){
			reset(x, y);

			speed.polar( Random.Float( PointF.PI2 ), Random.Float( 40, 60 ) );
		}

		public void resetAttract( float x, float y ){
			reset(x, y);

			speed.polar( Random.Float( PointF.PI2 ), Random.Float( 24, 32 ) );

			this.x = x - speed.x * lifespan;
			this.y = y - speed.y * lifespan;

			acc.set( 0, 0 );
		}
	}

	public static class SporeParticle extends EarthParticle{

		public final Factory SPORE = new Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((SporeParticle)emitter.recycle( SporeParticle.class ))
						.reset( x, y, color ^ (Random.Int(0x1000000) & 0x3F3F3F) );
			}
		};


		private int color;

		public SporeParticle() {
			super();

			lifespan = 0.6f;
			acc.set( 0, 0 );
		}
		
		public void reset( float x, float y, int color ){
			super.reset( x, y );
			
			size( 1 );
			
			this.color = color;

			speed.set( Random.Float( -10, +10 ), Random.Float( -10, +10 ) );
		}
		
		@Override
		public void update() {
			super.update();
			color( color );
		}
	}
	





}
