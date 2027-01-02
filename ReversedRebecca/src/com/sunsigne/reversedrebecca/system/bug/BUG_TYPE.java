package com.sunsigne.reversedrebecca.system.bug;

public enum BUG_TYPE {

	BUG("bug"), SUGGESTION("suggestion"), TRANSLATION("translation");

	BUG_TYPE(String name) {
		this.name = name;
	}

	private String name;

	public String getName() {
		return name;
	}

	public BUG_TYPE getPrevious() {
		switch (name) {
		case "bug":
			return BUG_TYPE.TRANSLATION;
		case "suggestion":
			return BUG_TYPE.BUG;
		case "translation":
			return BUG_TYPE.SUGGESTION;
		}
		return BUG_TYPE.BUG;
	}

	public BUG_TYPE getNext() {
		switch (name) {
		case "bug":
			return BUG_TYPE.SUGGESTION;
		case "suggestion":
			return BUG_TYPE.TRANSLATION;
		case "translation":
			return BUG_TYPE.BUG;
		}
		return BUG_TYPE.BUG;
	}

}
