package com.sunsigne.reversedrebecca.object.puzzler;

import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.characteristics.upgrade.UpgradePlayer;
import com.sunsigne.reversedrebecca.object.animation.SuperAnimationObject;
import com.sunsigne.reversedrebecca.object.characteristics.Difficulty.LVL;
import com.sunsigne.reversedrebecca.object.characteristics.interactive.Action;
import com.sunsigne.reversedrebecca.object.piranha.PiranhaObject;
import com.sunsigne.reversedrebecca.object.puzzler.PuzzlerObject.DEV_LVL;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListenerBoolean;
import com.sunsigne.reversedrebecca.piranha.condition.global.LostPuzzleCondition;
import com.sunsigne.reversedrebecca.piranha.condition.global.WonPuzzleCondition;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.ressources.lang.Translatable;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.system.controllers.keyboard.keys.Key;
import com.sunsigne.reversedrebecca.system.mainloop.Game;
import com.sunsigne.reversedrebecca.system.mainloop.Handler;

public abstract class OpenPuzzleAction extends Action {

	public OpenPuzzleAction(PuzzlerObject puzzlerObject) {
		super(puzzlerObject, null, null, null, null, null, 0);

		setName(new Translatable().getTranslatedText(getName(), FilePath.PUZZLER));
		setToolPlayer(getToolPlayer());
		setUpgradePlayer(getUpgradePlayer());
		setListener(() -> {
			Puzzle puzzle = getPuzzle(puzzlerObject.getDevDifficulty(), puzzlerObject.getDifficulty(), getToolPlayer(),
					actionOnWinning(puzzlerObject), actionOnLosing());
			if (puzzle != null)
				puzzle.openPuzzle();
		});
		setKeyEvent(getKey(), getKeyEvent());
	}

	////////// NAME ////////////

	public abstract String getName();

	////////// TOOL & UPGRADE ////////////
	
	protected PiranhaObject piranhaObject;

	public void setPiranhaObject(PiranhaObject piranhaObject) {
	    this.piranhaObject = piranhaObject;
	}
	
	public abstract ToolPlayer getToolPlayer();

	public abstract UpgradePlayer getUpgradePlayer();

	////////// PUZZLE ////////////

	public abstract Puzzle getPuzzle(DEV_LVL devDifficulty, LVL difficulty, ToolPlayer toolPlayer,
			GenericListenerBoolean actionOnWinning, GenericListener actionOnLosing);

	public abstract PuzzlerObject getNullObject(PuzzlerObject puzzlerObject, int x, int y);

	public abstract SuperAnimationObject getAnimationObject(PuzzlerObject puzzlerObject, int x, int y,
			boolean isCritical);

	public SuperAnimationObject getAnimationObject(Handler handler, PuzzlerObject puzzlerObject, int x, int y,
			boolean isCritical) {
		return getAnimationObject(puzzlerObject, x, y, isCritical);
	}

	protected GenericListenerBoolean actionOnWinning(PuzzlerObject puzzlerObject) {

		GenericListenerBoolean actionOnWinning = (isCritical) -> {
			PuzzlerObject nullObject = getNullObject(puzzlerObject, puzzlerObject.getX(), puzzlerObject.getY());
			Handler handler = puzzlerObject.getHandler();

			if (handler != null) {
				if (nullObject != null)
					handler.addObject(nullObject);
				handler.removeObject(puzzlerObject);
				Game.getInstance().forceLoop();
			}

			SuperAnimationObject animation = getAnimationObject(handler, puzzlerObject, puzzlerObject.getX(),
					puzzlerObject.getY(), isCritical);
			LAYER.WORLD_TEXT.addObject(animation);

			new WonPuzzleCondition().registerValue(puzzlerObject);
		};
		return actionOnWinning;
	}

	public GenericListener actionOnLosing() {
		GenericListener actionOnLosing = () -> {
			PuzzlerObject puzzlerObject = (PuzzlerObject) getInteractive();
			new LostPuzzleCondition().registerValue(puzzlerObject);
		};
		return actionOnLosing;
	}

	////////// KEYBOARD ////////////

	public abstract Key getKey();

	public abstract int getKeyEvent();

}
