package com.sunsigne.reversedrebecca.object.hostile;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.GameObject;
import com.sunsigne.reversedrebecca.object.animation.AnimationObject;
import com.sunsigne.reversedrebecca.object.animation.ExplosionAnimationObject;
import com.sunsigne.reversedrebecca.object.characteristics.CollisionReactor;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.pattern.player.PlayerFinder;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.ressources.images.SheetableImage;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask.SOUNDTYPE;
import com.sunsigne.reversedrebecca.system.Size;

public abstract class ExplodingBomb extends GameObject implements SheetableImage, CollisionReactor {

	public ExplodingBomb(int x, int y) {
		super(x, y, Size.XL / 2, Size.XL / 2);
		explosionAnimation = new ExplosionAnimationObject(0, 0, false);
	}

	public ExplodingBomb(int x, int y, int w, int h) {
		super(x, y, w, h);
		explosionAnimation = new ExplosionAnimationObject(0, 0, false);
	}

	////////// MOUVEMENT ////////////

	public void movingtoPlayer() {
		Player player = new PlayerFinder().getPlayer();
		if (player == null)
			return;

		float diffX = getX() - player.getX();
		float diffY = getY() - player.getY();
		float distance = (float) Math.sqrt(Math.pow(diffX, 2) + Math.pow(diffY, 2)) / 6;

		setVelX(getSpeed() * Math.round((-1 / distance) * diffX));
		setVelY(getSpeed() * Math.round((-1 / distance) * diffY));
	}

	////////// HP ////////////

	protected void removeHp() {
		Player player = new PlayerFinder().getPlayer();
		if (player != null)
			player.removeHp();
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.PROJECTILE;
	}

	////////// TICK ////////////

	public abstract int getExplodingTime();

	private int time;

	@Override
	public void tick() {
		time++;

		if (time >= getExplodingTime())
			explode();
	}

	private AnimationObject explosionAnimation;
	
	protected void explode() {
		var handler = getHandler();
		if (handler == null)
			return;

		new SoundTask().playSound(SOUNDTYPE.SOUND, "explosion_small");
		handler.removeObject(this);
		explosionAnimation.setX(getX() - getWidth() / 2);
		explosionAnimation.setY(getY() - getHeight() / 2);		
		handler.addObject(explosionAnimation);
	}

	////////// TEXTURE ////////////

	private static BufferedImage image;

	@Override
	public int getSheetColCriterion() {
		return 1;
	}

	@Override
	public int getSheetRowCriterion() {
		return 2;
	}

	public BufferedImage getImage() {
		if (image == null) {
			BufferedImage sheet = new ImageTask().loadImage("textures/tools/" + "tool");
			image = getSheetSubImage(sheet);
		}
		return image;
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		g.drawImage(getImage(), getX(), getY(), getWidth(), getHeight(), null);
	}

	////////// COLLISION ////////////

	@Override
	public boolean isBlockingSight() {
		return false;
	}

	@Override
	public boolean isBlockingPath() {
		return false;
	}

}
