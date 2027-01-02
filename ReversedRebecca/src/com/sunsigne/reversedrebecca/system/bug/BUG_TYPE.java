package com.sunsigne.reversedrebecca.system.bug;

public enum BUG_TYPE {

	BUG("bug", "Bug", "1517094929937993728"), SUGGESTION("suggestion", "idée", "1517094954093248522"),
	TRANSLATION("translation", "traduction", "1588878179928510605");

	BUG_TYPE(String name, String reportName, String reportTag) {
		this.name = name;
		this.reportName = reportName;
		this.reportTag = reportTag;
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

	private String reportName;

	public String getReportName() {
		return reportName;
	}

	public String reportTag;

	public String getReportTag() {
		return reportTag;
	}
}
