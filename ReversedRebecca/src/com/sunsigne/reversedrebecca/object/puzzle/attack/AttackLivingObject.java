package com.sunsigne.reversedrebecca.object.puzzle.attack;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.characteristics.Facing;
import com.sunsigne.reversedrebecca.object.piranha.living.LivingObject;
import com.sunsigne.reversedrebecca.object.piranha.living.NPC;
import com.sunsigne.reversedrebecca.object.piranha.living.animation.LivingAnimation;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.object.puzzle.PuzzleObject;
import com.sunsigne.reversedrebecca.pattern.FormattedString;
import com.sunsigne.reversedrebecca.pattern.GameTimer;
import com.sunsigne.reversedrebecca.pattern.player.PlayerFinder;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask.SOUNDTYPE;
import com.sunsigne.reversedrebecca.system.Size;

public class AttackLivingObject extends PuzzleObject implements Facing {

	public AttackLivingObject(Puzzle puzzle, String name, boolean critical, ATTACK_CARD_TYPE type) {
		super(puzzle, critical, 0, 0, 5 * Size.S, 5 * Size.S);
		this.name = name;
		this.type = type;
		loadLiving();
		loadAnimations();
	}

	////////// NAME ////////////

	private String name;

	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		return "PUZZLE : " + name.toUpperCase();
	}

	////////// POSITION ////////////

	private int initX, initY;

	@Override
	public void setX(int x) {
		if (initX == 0)
			initX = x;

		super.setX(x);
		if (living != null)
			living.setX(x);
	}

	@Override
	public void setY(int y) {
		if (initY == 0)
			initY = y;

		super.setY(y);
		if (living != null)
			living.setY(y);
	}

	private int jumpY = getPuzzle().getRow(5) / 2;

	////////// VELOCICY ////////////

	@Override
	public void setVelX(int velX) {
		super.setVelX(velX);
		if (living != null)
			living.setVelX(velX);
	}

	@Override
	public void setVelY(int velY) {
		super.setVelY(velY);
		if (living != null)
			living.setVelY(velY);
	}

	////////// FACING ////////////

	@Override
	public DIRECTION getFacing() {
		if (living != null)
			return living.getFacing();
		return DIRECTION.DOWN;
	}

	@Override
	public void setFacing(DIRECTION facing) {
		if (living != null)
			living.setFacing(facing);
	}

	////////// LIVING ////////////

	private boolean chargeing;
	private boolean shouldBlink;

	private boolean isDead() {
		if (living == null)
			return false;
		return living.isDead();
	}

	public boolean isChargeing() {
		return chargeing;
	}

	public void setChargeing(boolean chargeing) {
		if (isDead())
			return;

		if (chargeing == false) {
			hit = false;
			setX(initX);
			setY(initY);
			setVelX(0);
		}

		this.chargeing = chargeing;
	}

	private boolean dodging;

	public void setDodging(boolean dodging) {
		this.dodging = dodging;
		setChargeing(dodging);
	}

	public void recovering(int delay) {
		Player player = new PlayerFinder().getPlayer();
		if(living != null && player != null && living.getName().toLowerCase().contains(player.getName().toLowerCase()) && player.getHp() == 1)
			living.removeHp(999);
		
		new GameTimer(delay, true, () -> {
			shouldBlink = true;
			recovering = 25;
		});
	}

	////////// CARD ////////////

	private ATTACK_CARD_TYPE type;

	public ATTACK_CARD_TYPE getType() {
		return type;
	}

	private AttackCardScannerObject scanner;

	public AttackCardScannerObject getScanner() {
		if (scanner == null)
			createAttackCardScannerObject();

		return scanner;
	}

	private void createAttackCardScannerObject() {
		flag = true;
		scanner = new AttackCardScannerObject(getPuzzle(), isCritical(), getX() + getWidth() / 3,
				getY() + getHeight() / 3, getType());
		LAYER.PUZZLE.addObject(scanner);
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.PUZZLE_MOVER;
	}

	////////// TICK ////////////

	private int recovering;
	private int speed = 8;
	private boolean hit;
	private boolean flag;

	private int time;
	private int JUMPING_TIME = 30;

	@Override
	public void tick() {
		if (flag == false)
			createAttackCardScannerObject();

		getAnimation().run();

		recovering--;

		if (recovering <= 0)
			shouldBlink = false;

		if (chargeing == false)
			return;

		if (dodging) {
			time++;
			if (time == JUMPING_TIME / 3) {
				setY(getY() - jumpY);
			}

			if (time == JUMPING_TIME) {
				time = 0;
				setDodging(false);
			}
			return;
		}

		int speed = getType() == ATTACK_CARD_TYPE.SHIELD ? this.speed : -this.speed;
		int maxX = getType() == ATTACK_CARD_TYPE.SHIELD ? getPuzzle().getCol(8) : getPuzzle().getCol(3);

		if (speed > 0) {
			// approching
			if (getX() < maxX && hit == false)
				setVelX(getVelX() + speed);
			// hitting
			if (getX() >= maxX && hit == false) {
				hit = true;
				setVelX(-getVelX() - speed);
				new SoundTask().playSound(SOUNDTYPE.SOUND, "hit_medium");
			}
			// receding
			if (getX() > initX && hit == true)
				setVelX(getVelX() + speed);
			// stopping
			if (getX() <= initX && hit == true)
				setChargeing(false);

		}

		if (speed < 0) {
			// approching
			if (getX() > maxX && hit == false)
				setVelX(getVelX() + speed);
			// hitting
			if (getX() <= maxX && hit == false) {
				hit = true;
				setVelX(-getVelX() - speed);
				new SoundTask().playSound(SOUNDTYPE.SOUND, "button_back");
			}
			// receding
			if (getX() < initX && hit == true)
				setVelX(getVelX() + speed);
			// stopping
			if (getX() >= initX && hit == true)
				setChargeing(false);
		}
	}

	////////// TEXTURE ////////////

	private LivingObject living;

	private void loadLiving() {
		String texture = new FormattedString().getName(null, name, true);
		living = new NPC(name, 0, 0);
		living.setTextureName(texture);
		living.setBlockingPath(false);
	}

	private LivingAnimation standingAnimation;
	private LivingAnimation koAnimation;

	private void loadAnimations() {
		standingAnimation = new LivingAnimation(living, -1, true, 1);
		koAnimation = new LivingAnimation(living, -1, false, 5);
	}

	////////// RENDER ////////////

	private LivingAnimation getAnimation() {
		if (isDead() == false)
			return standingAnimation;
		else
			return koAnimation;
	}

	public BufferedImage getImage() {
		return getAnimation().getImage();
	}

	@Override
	public void render(Graphics g) {
		if (recovering > 0 && recovering % 4 == 0 && shouldBlink)
			return;

		g.drawImage(getImage(), getX(), getY(), getWidth(), getHeight(), null);
	}

}
