package com.sunsigne.reversedrebecca.object.puzzle.attack;

import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.characteristics.Facing;
import com.sunsigne.reversedrebecca.object.characteristics.MouseObject;
import com.sunsigne.reversedrebecca.object.piranha.living.LivingObject;
import com.sunsigne.reversedrebecca.object.piranha.living.NPC;
import com.sunsigne.reversedrebecca.object.piranha.living.animation.LivingAnimation;
import com.sunsigne.reversedrebecca.object.puzzle.PuzzleObject;
import com.sunsigne.reversedrebecca.pattern.FormattedString;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.controllers.gamepad.ButtonEvent;
import com.sunsigne.reversedrebecca.system.controllers.gamepad.GamepadController;
import com.sunsigne.reversedrebecca.system.controllers.gamepad.GamepadEvent;
import com.sunsigne.reversedrebecca.system.controllers.keyboard.KeyboardController;
import com.sunsigne.reversedrebecca.system.controllers.keyboard.KeyboardEvent;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseController;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseUserEvent;

public class AttackLivingObject extends PuzzleObject
		implements Facing, KeyboardEvent, MouseObject, MouseUserEvent, GamepadEvent {

	public AttackLivingObject(Puzzle puzzle, String name, boolean critical) {
		super(puzzle, critical, 0, 0, 5 * Size.S, 5 * Size.S);
		this.name = name;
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

	@Override
	public void setX(int x) {
		super.setX(x);
		if (living != null)
			living.setX(x);
	}

	@Override
	public void setY(int y) {
		super.setY(y);
		if (living != null)
			living.setY(y);
	}

	public void setGapX(int gapX) {
		this.gapX = gapX;
	}

	private int chargeX = getPuzzle().getCol(6);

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
	private boolean isDead;

	public boolean isChargeing() {
		return chargeing;
	}

	protected void setChargeing(boolean chargeing) {
		if (chargeing == false)
			setGapX(0);
		else
			setGapX(chargeX);

		this.chargeing = chargeing;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.PUZZLE_MOVER;
	}

	////////// TICK ////////////

	private int time;
	private int recovering;
	private int CHARGEING_TIME = 30;

	@Override
	public void tick() {
		getAnimation().run();

		recovering--;

		if (recovering <= 0)
			shouldBlink = false;

		if (chargeing == false)
			return;

		time++;
		if (time == CHARGEING_TIME) {
			time = 0;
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
		if (isDead == false)
			return standingAnimation;
		else
			return koAnimation;
	}

	public BufferedImage getImage() {
		return getAnimation().getImage();
	}

	private int gapX;

	@Override
	public void render(Graphics g) {
		if (recovering > 0 && recovering % 4 == 0 && shouldBlink)
			return;

		g.drawImage(getImage(), getX() + gapX, getY(), getWidth(), getHeight(), null);
	}

	////////// KEYBOARD ////////////

	private KeyboardController keyboardController = new KeyboardController(this);

	@Override
	public KeyboardController getKeyBoardController() {
		return keyboardController;
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (isDead == false)
			setChargeing(true);
	}

	@Override
	public void keyReleased(KeyEvent e) {

	}

	////////// MOUSE ////////////

	private MouseController mouseController = new MouseController(this);

	@Override
	public MouseController getMouseController() {
		return mouseController;
	}

	@Override
	public void mousePressed(MouseEvent e) {
		if (isDead == false)
			setChargeing(true);
	}

	@Override
	public void mouseReleased(MouseEvent e) {

	}

	////////// GAMEPAD ////////////

	private GamepadController gamepadController = new GamepadController(this);

	@Override
	public GamepadController getGamepadController() {
		return gamepadController;
	}

	@Override
	public void buttonPressed(ButtonEvent e) {
		mousePressed(null);
	}

	@Override
	public void buttonReleased(ButtonEvent e) {

	}

}
