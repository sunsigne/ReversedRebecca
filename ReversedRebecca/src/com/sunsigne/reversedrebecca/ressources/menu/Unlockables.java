package com.sunsigne.reversedrebecca.ressources.menu;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;

import com.sunsigne.reversedrebecca.menu.submenu.bonus.ComicsScreen;
import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.ressources.FileTask;
import com.sunsigne.reversedrebecca.ressources.menu.achievement.AchievementTask;
import com.sunsigne.reversedrebecca.ressources.menu.comic.ComicTask;
import com.sunsigne.reversedrebecca.ressources.menu.drawing.DrawingTask;
import com.sunsigne.reversedrebecca.ressources.menu.pixelart.PixelArtTask;

public class Unlockables {

	public void loadRessources() {
		AchievementTask achievement = new AchievementTask();
		load(achievement.ACHIEVEMENTS, achievement, true);

		DrawingTask drawing = new DrawingTask();
		load(drawing.DRAWINGS, drawing, false);

		ComicTask comic = new ComicTask();
		load(comic.COMICS, comic, false);

		PixelArtTask pixel = new PixelArtTask();
		load(pixel.PIXELARTS, pixel, true);
		new DrawingTask().unlock("dave_chair");

		ComicsScreen.loadRessources();
	}

	public void load(String unlockable, UnlockableTask task, boolean folderBased) {
		String bonus = unlockable.contentEquals(new AchievementTask().ACHIEVEMENTS) ? "" : "bonus/";

		File file = new File(FilePath.RESSOURCES_PATH + bonus + unlockable);
		var file_list = new ArrayList<String>(Arrays.asList(file.list()));

		file_list.forEach(tempfile -> {
			if (tempfile.contains(".") == !folderBased) // check if folder or file
			{
				tempfile = tempfile.replace(".png", "");
				updateUserData(tempfile, unlockable);
				task.create(tempfile);
			}
		});

	}

	private void updateUserData(String name, String file) {
		String formatted_name = name;
		if (file.equalsIgnoreCase(new ComicTask().COMICS))
			formatted_name = formatted_name.replace("_1", "").replace("_2", "");

		file = file.concat(".csv");
		String value = new FileTask().read(true, formatted_name, file);
		if (value.isEmpty() == false)
			return;

		formatted_name = formatted_name.replace(".png", "");
		String content = new FileTask().read(true, file);
		String new_content = content + System.getProperty("line.separator") + formatted_name + "=false";
		new FileTask().write(file, new_content);
	}

}
