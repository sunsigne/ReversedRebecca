package com.sunsigne.reversedrebecca.object.puzzle.attack;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.characteristics.CollisionDetector;
import com.sunsigne.reversedrebecca.object.characteristics.CollisionReactor;
import com.sunsigne.reversedrebecca.object.characteristics.MouseObject;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.object.puzzle.PuzzleObject;
import com.sunsigne.reversedrebecca.pattern.player.PlayerFinder;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.physic.natural.independant.LifeAndDeathLaw;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.puzzle.attack.AttackPuzzle;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.ressources.images.SheetableImage;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask.SOUNDTYPE;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.Window;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseController;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MousePos;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseUserEvent;

public class AttackCardObject extends PuzzleObject
		implements SheetableImage, MouseObject, MouseUserEvent, CollisionReactor {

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

	////////// SIZE ////////////

	@Override
	public int[] getRect() {
		int[] rect = new int[4];
		rect[0] = getX() + Size.M / 2;
		rect[1] = getY() + Size.M / 2;
		rect[2] = getWidth() - Size.M;
		rect[3] = getHeight() - Size.M;
		return rect;
	}

	@Override
	public Rectangle getBounds() {
		int x = getX() + Size.M / 2;
		int y = getY() + Size.M / 2;
		int w = getWidth() - Size.M;
		int h = getHeight() - Size.M;
		return new Rectangle(x, y, w, h);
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

	private boolean aboveScanner, aboveGoodScanner;

	private void useCard() {
		AttackPuzzle puzzle = (AttackPuzzle) getPuzzle();

		if (getType() == ATTACK_CARD_TYPE.SHOVEL) {
			puzzle.getPlayer().setChargeing(true);
			puzzle.getFighter(null).recovering(10);
		}

		else {
			puzzle.getFighter(null).setChargeing(true);
			puzzle.getPlayer().setDodging(true);
		}

		new SoundTask().playSound(SOUNDTYPE.SOUND, "select_tool");
		removeObject();
	}

	private void hurtPlayer() {
		((AttackPuzzle) getPuzzle()).getPlayer().recovering(0);
		new SoundTask().playSound(SOUNDTYPE.SOUND, "fail");

		Player player = new PlayerFinder().getPlayer();
		if (player == null)
			return;

		player.removeHp();
		if (player.isDead()) {
			LifeAndDeathLaw.kill(player);
			initY = 2 * Window.HEIGHT; // make the card disappear
			return;
		}

		player.setRecovering(false);
		removeObject();
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.PUZZLE_COLLISION;
	}

	////////// TICK ////////////

	private int initX;
	private int initY;

	@Override
	public void tick() {
		refreshCard(true);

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

		int size = 5 * Size.S;
		g.drawImage(getImage(2), getX() + size / 10, getY() + size / 4, size, size, null);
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
		if (isHeld() == false)
			return;

		if (aboveGoodScanner) {
			useCard();
			return;
		}

		if (aboveScanner)
			hurtPlayer();

		refreshCard(false);
	}

	private boolean flag;

	private void refreshCard(boolean softRefresh) {
		if (flag && softRefresh) {
			flag = false;
			return;
		}

		aboveScanner = false;
		aboveGoodScanner = false;

		if (softRefresh)
			return;

		setHolding(false);
		setX(initX);
		setY(initY);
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

	@Override
	public void collidingReaction(CollisionDetector detectorObject) {
		if (detectorObject instanceof AttackCardScannerObject == false)
			return;

		AttackCardScannerObject scanner = (AttackCardScannerObject) detectorObject;
		flag = true;
		aboveScanner = true;
		if (scanner.getType() == getType())
			aboveGoodScanner = true;
	}

}
