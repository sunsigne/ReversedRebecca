package com.sunsigne.reversedrebecca.ressources.menu.comic;

import com.sunsigne.reversedrebecca.menu.submenu.bonus.ComicsScreen;
import com.sunsigne.reversedrebecca.ressources.FileTask;
import com.sunsigne.reversedrebecca.ressources.menu.UnlockableList;
import com.sunsigne.reversedrebecca.ressources.menu.UnlockableTask;
import com.sunsigne.reversedrebecca.ressources.menu.Unlockables;

public class ComicTask implements UnlockableTask {

	public final String COMICS = "comics";

	@Override
	public void create(String name) {
		Comic comic = new Comic(name);
		var list = UnlockableList.getComicList();

		for (Comic tempComic : list.getList()) {
			if (tempComic.getName().equalsIgnoreCase(comic.getName()))
				return;
		}

		list.addObject(comic);
	}

	@Override
	public void unlock(String name) {
		var list = UnlockableList.getComicList();

		for (Comic tempComic : list.getList()) {

			String tempName = tempComic.getName().toLowerCase();
			if (tempName.contains(name.toLowerCase()) == false)
				continue;

			if (tempComic.isLocked() == false)
				continue;

			tempComic.unlocked();
			ComicsScreen.loadRessources();
			System.out.println("COMIC : " + tempComic.getName().toUpperCase());
		}
	}

	@Override
	public void reset() {
		new FileTask().write(Comic.file, "");
		UnlockableList.getComicList().clear();
		new Unlockables().load(COMICS, new ComicTask(), false);
		ComicsScreen.loadRessources();
	}

}
