package me.thosea.robloxsafechat.vcommon.msg;

import me.thosea.robloxsafechat.vcommon.PlatformMethods;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static me.thosea.robloxsafechat.vcommon.SafechatConstants.LOGGER;
import static me.thosea.robloxsafechat.vcommon.SafechatConstants.PRESETS_FOLDER;

public final class MessageHandler {
	private MessageHandler() {}

	private static final DocumentBuilderFactory FACTORY = DocumentBuilderFactory.newInstance();

	private static final Map<String, SafechatGroup> presets = new TreeMap<>(Collections.reverseOrder());
	private static boolean isReadError = false;

	public static boolean isIsReadError() {
		return isReadError;
	}

	public static Collection<SafechatGroup> getAllPresets() {
		return Collections.unmodifiableCollection(presets.values());
	}

	public static SafechatGroup getSelectedPreset() {
		String selected = SafechatConfig.INSTANCE.selectedPreset.get();
		SafechatGroup group = presets.get(selected);
		if(group != null) {
			return group;
		}
		return presets.isEmpty() ? SafechatGroup.EMPTY : presets.values().iterator().next();
	}

	public static void reload() {
		LOGGER.info("Loading messages");
		presets.clear();
		try {
			isReadError = false;
			doLoad();
		} catch(IOException e) {
			isReadError = true;
			LOGGER.error("Failed to read messages from {}", PRESETS_FOLDER.toAbsolutePath());
		}
	}

	private static void doLoad() throws IOException {
		if(!Files.isDirectory(PRESETS_FOLDER)) {
			putDefaultStuff();
		}
		try(Stream<Path> stream = Files.walk(PRESETS_FOLDER)
				.filter(Files::isRegularFile)
				.filter(path -> path.toString().toLowerCase(Locale.ENGLISH).endsWith(".xml"))) {
			stream.forEach(path -> {
				try {
					load(path);
				} catch(Exception e) {
					LOGGER.error("Failed to read messages from {}", path.toAbsolutePath(), e);
					isReadError = true;
				}
			});
		}
		if(!isReadError && presets.isEmpty()) {
			isReadError = true;
			LOGGER.error("No safechat presets found. " +
					"Remember you can delete the presets folder to regenerate it " +
					"with the default presets if needed.");
		}
	}

	private static void load(Path path) throws Exception {
		String name = PRESETS_FOLDER.relativize(path).toString();
		name = name.substring(0, name.lastIndexOf('.'));

		Element document;
		try(InputStream stream = Files.newInputStream(path)) {
			document = FACTORY.newDocumentBuilder().parse(stream).getDocumentElement();
		}

		String tagName = document.getTagName();
		if("mcsafechat".equals(tagName)) {
			SafechatGroup group = SafechatXmlParser.parse(name, document);
			presets.put(group.text(), group);
		} else if("roblox".equals(tagName)) {
			SafechatGroup group = Roblox2007XmlParser.parse(name, document);
			presets.put(group.text(), group);
		} else {
			throw new IllegalStateException("Unknown tag name " + tagName);
		}
	}

	private static void putDefaultStuff() throws IOException {
		LOGGER.info("Saving default messages");
		Files.createDirectories(PRESETS_FOLDER);
		for(String name : List.of(
				"Roblox.xml",
				"Hypixel.xml",
				"Modern Roblox.xml",
				"Rec Room.xml", // (dead)
				"SSBU.xml"
		)) {
			try(
					InputStream input = PlatformMethods.INSTANCE.read("default_preset/" + name);
					OutputStream output = Files.newOutputStream(
							PRESETS_FOLDER.resolve(name), StandardOpenOption.CREATE_NEW
					)
			) {
				input.transferTo(output);
			}
		}
	}
}