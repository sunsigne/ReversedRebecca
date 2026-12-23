package com.sunsigne.reversedrebecca.piranha.request.ressources;

import com.sunsigne.reversedrebecca.object.piranha.PiranhaObject;
import com.sunsigne.reversedrebecca.piranha.request.Request;
import com.sunsigne.reversedrebecca.piranha.request.RequestList;
import com.sunsigne.reversedrebecca.ressources.menu.comic.ComicTask;

public class ComicRequest implements Request {

	////////// REQUEST ////////////

	public ComicRequest() {
		new RequestList().addRequest(this, getType());
	}

	private static Request action = new ComicRequest();

	@Override
	public Request getRequest() {
		return action;
	}

	@Override
	public String getType() {
		return "COMIC";
	}

	@Override
	public boolean hasCompactWriting() {
		return true;
	}

	@Override
	public void doAction(PiranhaObject object, String target) {
		new ComicTask().unlock(target);
	}

}
