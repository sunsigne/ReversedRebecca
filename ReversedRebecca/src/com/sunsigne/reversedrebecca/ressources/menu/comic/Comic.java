package com.sunsigne.reversedrebecca.ressources.menu.comic;

import com.sunsigne.reversedrebecca.ressources.FileTask;

public class Comic {

	public static String file = "comics.csv";

	public Comic(String name) {
		this.name = name;
	}

	public boolean isLocked() {
		return Boolean.parseBoolean(new FileTask().read(true, name, file)) == false;
	}

	public void unlocked() {
		new FileTask().write(name, file, "true");
	}

	////////// NAME ////////////

	private String name;

	public String getName() {
		return name;
	}

}
