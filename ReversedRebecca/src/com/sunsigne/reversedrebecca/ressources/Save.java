package com.sunsigne.reversedrebecca.ressources;

import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import com.sunsigne.reversedrebecca.characteristics.HealthPlayer;
import com.sunsigne.reversedrebecca.characteristics.tools.ToolList;
import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.characteristics.upgrade.UpgradeList;
import com.sunsigne.reversedrebecca.characteristics.upgrade.UpgradePlayer;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.pattern.ArrayCombiner;
import com.sunsigne.reversedrebecca.pattern.list.GameList;
import com.sunsigne.reversedrebecca.pattern.list.LISTTYPE;
import com.sunsigne.reversedrebecca.pattern.player.PlayerFinder;
import com.sunsigne.reversedrebecca.piranha.condition.global.PriorSavedCondition;
import com.sunsigne.reversedrebecca.piranha.condition.global.SavedCondition;
import com.sunsigne.reversedrebecca.piranha.request.Request;
import com.sunsigne.reversedrebecca.piranha.request.memory.data.SaveEraserList;
import com.sunsigne.reversedrebecca.piranha.request.memory.data.SaveList;
import com.sunsigne.reversedrebecca.piranha.request.ressources.DrawingRequest;
import com.sunsigne.reversedrebecca.ressources.menu.achievement.AchievementTask;
import com.sunsigne.reversedrebecca.ressources.menu.comic.ComicTask;
import com.sunsigne.reversedrebecca.ressources.menu.drawing.DrawingTask;
import com.sunsigne.reversedrebecca.ressources.menu.pixelart.PixelArtTask;
import com.sunsigne.reversedrebecca.world.World;
import com.sunsigne.reversedrebecca.world.lvlstats.Karma;
import com.sunsigne.reversedrebecca.world.lvlstats.LevelStats;

public class Save {

	private String file = "save.csv";
	private String dave_file = "dave.csv";
	private String char_file = "characteristics.csv";
	private boolean userData = true;

	////////// LEVEL ////////////

	private void createSaveFile() {
		var line = getSaveTemplate();
		String text = "";

		for (String tempLine : line.getList()) {
			text = text.concat(tempLine + System.getProperty("line.separator"));
		}

		new FileTask().write(file, text);
	}

	private GameList<String> getSaveTemplate() {
		var line = new GameList<String>(LISTTYPE.ARRAY);
		String surname = "surname";

		line.addObject("currentlvlmenu=" + FilePath.LVL000);
		line.addObject("currentlvl=" + FilePath.LVL000);
		line.addObject("surname_dougly=" + surname);
		line.addObject("surname_custom1=" + surname);
		line.addObject("surname_custom2=" + surname);
		line.addObject("surname_custom3=" + surname);

		return line;
	}

	public String getLevel(boolean menu) {
		if (new FileTask().doesExist(userData, file) == false)
			createSaveFile();

		if (menu)
			return new FileTask().read(userData, "currentlvlmenu", file);
		else
			return new FileTask().read(userData, "currentlvl", file);
	}

	public void registerNextLevel(String lvlmenu, String lvl) {
		new FileTask().write("currentlvlmenu", file, lvlmenu);
		new FileTask().write("currentlvl", file, lvl);
	}

	////////// READ ////////////

	public void loadSave(boolean prior) {

		String[] saved_data = new FileTask().read(userData, file).split(System.getProperty("line.separator"));
		String[] dave_data = new FileTask().read(userData, dave_file).split(System.getProperty("line.separator"));
		String[] data = new ArrayCombiner<String>().combine(String.class, saved_data, dave_data);

		for (String tempDatum : data) {
			if (tempDatum.toLowerCase().contains("currentlvl"))
				continue;
			if (prior)
				new PriorSavedCondition().registerValue(tempDatum);
			else
				new SavedCondition().registerValue(tempDatum);
		}
	}

	////////// WRITE ////////////

	public void registerSave() {

		updateCharacteristics();

		// if nothing to save
		var list = SaveList.getList();
		if (list.getList().isEmpty())
			return;

		String[] oldData = new FileTask().read(userData, file).split(System.getProperty("line.separator"));

		// regroupd all data into a non-duplicated sorted alphabetically structure (set)
		Set<String> set = new TreeSet<>();

		// adding oldData into set
		for (String tempString : oldData) {
			set.add(tempString);
		}

		// adding newData into set
		for (String tempString : list.getList()) {
			set.add(tempString);
		}

		// registering the result
		String[] mergedData = new String[set.size()];
		mergedData = set.toArray(mergedData);
		String fileContent = String.join(System.getProperty("line.separator"), mergedData);
		new FileTask().write(file, fileContent);
	}

	public void registerDave(String data) {

		String[] oldData = new FileTask().read(userData, dave_file).split(System.getProperty("line.separator"));

		// regroupd all data into a non-duplicated sorted alphabetically structure (set)
		Set<String> set = new TreeSet<>();

		// adding oldData into set
		for (String tempString : oldData) {
			set.add(tempString);
		}

		// adding newData into set
		set.add(data);

		// registering the result
		String[] mergedData = new String[set.size()];
		mergedData = set.toArray(mergedData);
		String fileContent = String.join(System.getProperty("line.separator"), mergedData);
		new FileTask().write(dave_file, fileContent);
	}

	public void updateCharacteristics() {

		FileTask task = new FileTask();

		// karma
		LevelStats stats = World.get().getLevelStats();
		Karma karma = stats.getKarma();
		int value = karma.getValue() + getKarmaValueBasedOnYouAre(stats);
		if (karma.getValue() == -999 || getKarmaValueBasedOnYouAre(stats) == -999)
			value = -999;
		karma.setValue(value);
		karma.registerKarma();

		// hp
		Player player = new PlayerFinder().getPlayer();
		if (player != null)
			new HealthPlayer(player).registerHealth();

		// upgrades
		var upgradeList = UpgradeList.getList();
		for (UpgradePlayer tempUpgrade : upgradeList.getList())
			// update upgrade
			task.write(tempUpgrade.getName(), char_file, String.valueOf(tempUpgrade.getValue()).toUpperCase());

		// tools
		var toolList = ToolList.getList();
		for (ToolPlayer tempTool : toolList.getList()) {
			// update the max lvl
			task.write(tempTool.getName() + "MaxLvl", char_file, tempTool.getMaxDifficulty().getName().toUpperCase());
			// update the start lvl
			task.write(tempTool.getName() + "StartLvl", char_file,
					tempTool.getStartDifficulty().getName().toUpperCase());
			// update critical chance
			task.write(tempTool.getName() + "CriticalChance", char_file,
					String.valueOf(tempTool.getCriticalChance() + "%"));
		}
	}

	private int getKarmaValueBasedOnYouAre(LevelStats stats) {
		Request drawing = new DrawingRequest();

		switch (stats.getYouAre()) {
		case ANGELIC:
			return 2;
		case NICE:
			return 1;
		case NEUTRAL:
			return 0;
		case MEAN:
			drawing.doAction(null, "sadistic_nerd");
			return -1;
		case SADISTIC:
			drawing.doAction(null, "sadistic_nerd");
			return -2;
		case PSYCHOPATH:
			return -999;
		}

		return 0;
	}

	////////// DELETE ////////////

	public void resetProgression() {
		new FileTask().write(char_file, "");
		new FileTask().write(file, "");
		createSaveFile();
	}

	public void hardResetProgression() {
		new Save().resetProgression();
		new DrawingTask().reset();
		new AchievementTask().reset();
		new ComicTask().reset();
		new PixelArtTask().reset();
	}

	// the name is alarming but it just erase some specific intended data
	public void eraseSave() {

		// if nothing to erase
		var list = SaveEraserList.getList();
		if (list.getList().isEmpty())
			return;

		String lineSeparator = System.lineSeparator();
		String data = new FileTask().read(userData, file);

		// removing targeted data
		Set<String> toErase = new HashSet<>(list.getList());
		StringBuilder result = new StringBuilder();

		for (String line : data.split(Pattern.quote(lineSeparator), -1)) {

			if (toErase.contains(line))
				continue;

			if (result.length() > 0)
				result.append(lineSeparator);

			result.append(line);
		}

		// registering the result
		new FileTask().write(file, result.toString());
	}

}
