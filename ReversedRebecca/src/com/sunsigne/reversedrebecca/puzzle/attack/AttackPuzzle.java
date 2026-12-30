package com.sunsigne.reversedrebecca.puzzle.attack;

import java.awt.Color;
import java.awt.Graphics;

import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackLivingObject;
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

	public abstract AttackLivingObject getPlayer();

	protected void createPlayer() {
		AttackLivingObject player = getPlayer();
		player.setX(getCol(2));
		player.setY(getRow(2) + 1 * Size.XS);
		player.setFacing(DIRECTION.RIGHT);

		LAYER.PUZZLE.addObject(player);
	}

	public abstract AttackLivingObject getFighter();

	protected void createFighter() {
		AttackLivingObject fighter = getFighter();
		fighter.setX(getCol(9)+ 3 * Size.XS);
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

	private int time = 240;
	
	@Override
	public void tick() {
		time--;
		if(time <= 0)
			closePuzzle(false);
	}

	////////// TEXTURE ////////////

	@Override
	public int getSheetColCriterion() {
		return 8;
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		Color yellow = new Color(210, 190, 90, 240);
		new TransluantLayer().drawPuzzle(g, yellow);
	}

}
