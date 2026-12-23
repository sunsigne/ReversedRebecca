package com.sunsigne.reversedrebecca.ressources.menu.comic;

import com.sunsigne.reversedrebecca.ressources.FileTask;
import com.sunsigne.reversedrebecca.ressources.menu.UnlockableList;
import com.sunsigne.reversedrebecca.ressources.menu.UnlockableTask;
import com.sunsigne.reversedrebecca.ressources.menu.Unlockables;

public class ComicTask implements UnlockableTask {

	public final String COMICS = "comics";

	@Override
	public void create(String name) {
		Comic comic = new Comic(name);
		var map = UnlockableList.getComicMap();
		map.put(name, comic);
	}

	@Override
	public void unlock(String name) {
		var map = UnlockableList.getComicMap();
		Comic comic = map.get(name.toLowerCase());

		if (comic.isLocked() == false)
			return;

		comic.unlocked();
		System.out.println("COMIC : " + comic.getName().toUpperCase());

	}

	@Override
	public void reset() {
		new FileTask().write(Comic.file, "");
		UnlockableList.getComicMap().clear();
		new Unlockables().load(COMICS, new ComicTask(), false);
	}

}
