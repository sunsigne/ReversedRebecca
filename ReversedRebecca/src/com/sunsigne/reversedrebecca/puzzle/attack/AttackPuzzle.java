package com.sunsigne.reversedrebecca.puzzle.attack;

import java.awt.Color;
import java.awt.Graphics;

import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.object.hud.HUD;
import com.sunsigne.reversedrebecca.object.hud.HUDHealth;
import com.sunsigne.reversedrebecca.object.hud.HUDList;
import com.sunsigne.reversedrebecca.object.puzzle.attack.ATTACK_CARD_TYPE;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackCardObject;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackLivingObject;
import com.sunsigne.reversedrebecca.pattern.RandomGenerator;
import com.sunsigne.reversedrebecca.pattern.list.ListCloner;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListenerBoolean;
import com.sunsigne.reversedrebecca.pattern.render.TransluantLayer;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.puzzle.PuzzleFactory;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.system.Size;

public abstract class AttackPuzzle extends Puzzle {

	public AttackPuzzle(ToolPlayer toolPlayer, GenericListenerBoolean actionOnWinning, GenericListener actionOnLosing) {
		super(toolPlayer, actionOnWinning, actionOnLosing);
		fighter_name = "error";
	}

	private String fighter_name;

	public void setFigherName(String name) {
		this.fighter_name = name;
	}

	////////// NAME ////////////

	@Override
	public String getName() {
		return "attack";
	}

	////////// FACTORY ////////////

	@Override
	public PuzzleFactory getFactory() {
		return new AttackPuzzleFactory();
	}

	////////// PUZZLE ////////////

	private AttackCardObject[] card = new AttackCardObject[getCardAmount()];

	public abstract AttackCardObject getCard(Puzzle puzzle, boolean critical, int x, int y, ATTACK_CARD_TYPE type);

	public abstract int getCardAmount(); // (amount) or (amount)

	protected void createCards() {
		int radCrit = isCritical ? new RandomGenerator().getIntBetween(0, getCardAmount() - 1) : -1;
		int row = getRow(5);
		int col;
		int sureAttack = new RandomGenerator().getIntBetween(0, getCardAmount() - 1);

		for (int index = 0; index < getCardAmount(); index++) {
			col = 23 * Size.XS / 2 + index * 400;
			ATTACK_CARD_TYPE type = ATTACK_CARD_TYPE.getRandom();
			if (sureAttack == index)
				type = ATTACK_CARD_TYPE.SHOVEL;

			card[index] = getCard(this, index == radCrit, col, row, type);
			LAYER.PUZZLE.addObject(card[index]);
		}
	}

	public abstract AttackLivingObject getPlayer();

	protected void createPlayer() {
		AttackLivingObject player = getPlayer();
		player.setX(getCol(2));
		player.setY(getRow(2) + 1 * Size.XS);
		player.setFacing(DIRECTION.RIGHT);

		LAYER.PUZZLE.addObject(player);
	}

	public abstract AttackLivingObject getFighter(String name);

	protected void createFighter() {
		AttackLivingObject fighter = getFighter(fighter_name);
		fighter.setX(getCol(9) + 3 * Size.XS);
		fighter.setY(getRow(2) + 1 * Size.XS);
		fighter.setFacing(DIRECTION.LEFT);

		LAYER.PUZZLE.addObject(fighter);
	}

	////////// TOOL ////////////

	@Override
	public boolean hasCritToken() {
		return true;
	}

	////////// TICK ////////////

	@Override
	public void tick() {
		// prevent puzzle to close before card creation
		if (card[0] == null)
			return;

		var list = new ListCloner().deepCloneByClass(LAYER.PUZZLE.getHandler(), AttackCardObject.class);
		if (list.getList().isEmpty() == false)
			return;

		// happens when all card has been used
		closePuzzle(true);
	}

	////////// TEXTURE ////////////

	@Override
	public int getSheetColCriterion() {
		return 8;
	}

	////////// RENDER ////////////

	private HUD hud;

	private HUD getHUDHealth() {
		if (hud == null) {
			for (HUD tempHUD : HUDList.getList().getList()) {
				if (tempHUD instanceof HUDHealth)
					hud = tempHUD;
			}
		}
		return hud;
	}

	@Override
	public void render(Graphics g) {
		Color yellow = new Color(210, 190, 90, 240);
		new TransluantLayer().drawPuzzle(g, yellow);

		drawHealth(g);
	}

	private void drawHealth(Graphics g) {
		int x = getHUDHealth().getX();
		int y = getHUDHealth().getY();
		getHUDHealth().setX(getCol(1));
		getHUDHealth().setY(getRow(1));
		getHUDHealth().render(g);
		getHUDHealth().setX(x);
		getHUDHealth().setY(y);
	}

}
