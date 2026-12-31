package com.sunsigne.reversedrebecca.object.puzzle.attack;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.characteristics.MouseObject;
import com.sunsigne.reversedrebecca.object.puzzle.PuzzleObject;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.ressources.images.SheetableImage;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseController;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MousePos;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseUserEvent;

public class AttackCardObject extends PuzzleObject implements SheetableImage, MouseObject, MouseUserEvent {

	public AttackCardObject(Puzzle puzzle, boolean critical, int x, int y, ATTACK_CARD_TYPE type) {
		super(puzzle, critical, x, y, 4 * Size.M, 5 * Size.M);
		this.type = type;
		this.initX = x;
		this.initY = y;
	}

	////////// NAME ////////////

	@Override
	public String toString() {
		return "PUZZLE : " + "CARD : " + getType().getName().toUpperCase();
	}

	////////// CARD ////////////

	private ATTACK_CARD_TYPE type;

	public ATTACK_CARD_TYPE getType() {
		return type;
	}

	private boolean holding;

	public boolean isHeld() {
		return holding;
	}

	public void setHolding(boolean holding) {
		this.holding = holding;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.PUZZLE_MOVER;
	}

	////////// TICK ////////////

	private int initX;
	private int initY;

	@Override
	public void tick() {
		if (isHeld()) {
			MousePos mousePos = new MousePos();
			followMouse(mousePos.getX() - getWidth() / 2, mousePos.getY() - getHeight() / 2);
		}
	}

	////////// TEXTURE ////////////

	@Override
	public int getSheetColCriterion() {
		return getType().ordinal() + 1;
	}

	@Override
	public int getSheetRowCriterion() {
		return 1;
	}

	@Override
	public int getSheetWidth() {
		return 512;
	}

	@Override
	public int getSheetHeight() {
		return 640;
	}

	private BufferedImage[] card_image;

	private BufferedImage getImage(int index) {
		if (card_image != null)
			return card_image[index];

		card_image = new BufferedImage[3];
		String path = "textures/techtree/card";
		BufferedImage sheet = new ImageTask().loadImage(path);
		card_image[0] = getSheetSubImage(sheet, 2);
		card_image[1] = getSheetSubImage(sheet, 4);
		
		path = "textures/puzzle/attack";
		sheet = new ImageTask().loadImage(path);
		card_image[2] = getSheetSubImage(sheet, getSheetColCriterion(), getSheetRowCriterion(), 48, 48);

		return getImage(index);
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		g.drawImage(getImage(0), getX(), getY(), getWidth(), getHeight(), null);

		Graphics2D g2d = (Graphics2D) g;
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
		g2d.drawImage(getImage(1), getX(), getY(), getWidth(), getHeight(), null);
		g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
		
		int w = getWidth();
		int h = getHeight();		
		g.drawImage(getImage(2), getX(), getY(), w, h, null);
	}

	////////// MOUSE ////////////

	@Override
	public boolean replaceMouse() {
		return false;
	}

	private MouseController mouseController = new MouseController(this);

	@Override
	public MouseController getMouseController() {
		return mouseController;
	}

	@Override
	public void mousePressed(MouseEvent e) {
		if (isInPauseMenu())
			return;

		if (isSelected() == false)
			return;

		setHolding(true);
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (isHeld()) {
			setHolding(false);
			setX(initX);
			setY(initY);
		}
	}

}
