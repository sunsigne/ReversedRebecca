package com.sunsigne.reversedrebecca.system.bug;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.sunsigne.reversedrebecca.Infos;
import com.sunsigne.reversedrebecca.characteristics.drunk.DrunkTask;
import com.sunsigne.reversedrebecca.menu.TitleScreen;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.piranha.request.IndexRequest;
import com.sunsigne.reversedrebecca.ressources.lang.Language;
import com.sunsigne.reversedrebecca.system.SystemAnalyzer;
import com.sunsigne.reversedrebecca.system.mainloop.Game;

public class WebTask {

	public static final String DATUM = "A7XR3Uudv";

	////////// USEFUL ////////////

	public String getValidUrl(String text) {
		return text.replace(" ", "%20").replace("=", "%3D").replace("\"", "%22")
				.replace(System.getProperty("line.separator"), "%0D%0A");
	}

	////////// HTML ////////////

	public static final String STEAM_LINK_HTTP = "https://store.steampowered.com/app/2297990/Reversed_Rebecca/";
	public static final String STEAM_LINK = "steam://store/2297990/";

	public static final String PATREON_LINK = "https://www.patreon.com/c/ReversedRebecca";

	public void openSteam(String steamLink, String httpLink) {
		String app = "C://Program Files (x86)//Steam";
		File file = new File(app);

		if (file.exists())
			openHtml(steamLink);
		else
			openHtml(httpLink);
	}

	public void openHtml(String link) {
		if (Desktop.isDesktopSupported()) {
			try {
				Desktop.getDesktop().browse(new URI(link));
			} catch (IOException | URISyntaxException e) {
				e.printStackTrace();
			}
		}

		else {
			try {
				Runtime.getRuntime().exec("xdg-open " + link);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	////////// BUG REPPORT ////////////

	private final String EXPECTED_HASH = "5bcde4c5c9c7a680e938229e91811943501902a5f86cfabc140f2b71ceacec65";

	private String rebuildWebHookUrl() throws Exception {
		String url = "https://discord.com/api/webhooks/1586937729462173848/";

		String[] data = { IndexRequest.DATUM, BugFinder.DATUM, DrunkTask.DATUM, Player.DATUM, TitleScreen.DATUM,
				Game.DATUM, WebTask.DATUM, Infos.DATUM, };

		List<String> shuffled = new ArrayList<>();
		Collections.addAll(shuffled, data);
		String candidateHash;
		String candidate;

		do {
			Collections.shuffle(shuffled);
			StringBuilder result = new StringBuilder();

			for (String fragment : shuffled) {
				result.append(fragment);
			}

			candidate = url + result.toString();
			candidateHash = sha256(candidate);
		} while (candidateHash.equals(EXPECTED_HASH) == false);

		url = candidate;
		return url;
	}

	private String sha256(String input) throws Exception {
		MessageDigest digest = MessageDigest.getInstance("SHA-256");

		byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

		StringBuilder result = new StringBuilder();
		for (byte b : hash)
			result.append(String.format("%02x", b & 0xff));

		return result.toString();
	}

	private String frenchTag = "1588879047918878752";
	private String notFrenchTag = "1588879079887601705";

	public void sendReport(BUG_TYPE bug_type, String title, String description) {
		String header = bug_type.getReportName() + " - " + title;
		String version = "**Version :** " + Infos.VERSION;
		String system = "**Système :** " + System.getProperty("os.name") + " - "
				+ (new SystemAnalyzer().getTotalRAM() / 1000) + " Go RAM";

		String content = description + "\n" + "\n" + version + "\n" + system;
		String languageTag = Language.getInstance().getLang().equalsIgnoreCase("french") ? frenchTag : notFrenchTag;

		String json = "{" + "\"thread_name\":\"" + escapeJson(header) + "\"," + "\"content\":\"" + escapeJson(content)
				+ "\"," + "\"applied_tags\":[" + "\"" + bug_type.getReportTag() + "\"," + "\"" + languageTag + "\""
				+ "]" + "}";

		try {
			String WEBHOOK_URL = rebuildWebHookUrl();
			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(WEBHOOK_URL))
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();

			HttpResponse<String> response = HttpClient.newHttpClient().send(request,
					HttpResponse.BodyHandlers.ofString());

			if (response.statusCode() >= 200 && response.statusCode() < 300) {
				System.out.println("Rapport de bug envoyé");
				System.out.println(response.body());

			} else {
				System.err.println("Erreur : HTTP " + response.statusCode());
				System.err.println(response.body());
			}

		} catch (Exception e) {
			System.err.println("Impossible de publier le Rapport de bug.");
			e.printStackTrace();
		}
	}

	private String escapeJson(String value) {
		StringBuilder result = new StringBuilder();

		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);

			switch (c) {
			case '"':
				result.append("\\\"");
				break;

			case '\\':
				result.append("\\\\");
				break;

			case '\b':
				result.append("\\b");
				break;

			case '\f':
				result.append("\\f");
				break;

			case '\n':
				result.append("\\n");
				break;

			case '\r':
				result.append("\\r");
				break;

			case '\t':
				result.append("\\t");
				break;

			default:
				if (c < 0x20) {
					result.append(String.format("\\u%04x", (int) c));
				} else {
					result.append(c);
				}
				break;
			}
		}

		return result.toString();
	}

}
