package com.sunsigne.reversedrebecca.system;

import java.lang.management.ManagementFactory;

import com.sun.management.OperatingSystemMXBean;

public class SystemAnalyzer {

	private final long BYTE_TO_MB_CONVERSION_VALUE = 1024 * 1024;

	public SystemAnalyzer() {
		OperatingSystemMXBean os = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
		totalRAM = os.getTotalMemorySize() / BYTE_TO_MB_CONVERSION_VALUE;
		freeRAM = os.getFreeMemorySize() / BYTE_TO_MB_CONVERSION_VALUE;
	}

	private long totalRAM, freeRAM;

	public long getTotalRAM() {
		return totalRAM;
	}

	public long getFreeRAM() {
		return freeRAM;
	}

	////////// STATIC ////////////

	private static boolean isSystemUnderPerformant;
	private static boolean systemMesured;;

	public static boolean isSystemUnderPerformant() {
		if (systemMesured)
			return isSystemUnderPerformant;

		systemMesured = true;
		isSystemUnderPerformant = new SystemAnalyzer().getTotalRAM() > 8000; // under 8 Go RAM
		return isSystemUnderPerformant;
	}

}
