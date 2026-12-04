package me.thosea.robloxsafechat.vcommon.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonWriter;
import me.thosea.robloxsafechat.vcommon.config.updater.ConfigUpdater;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

import static me.thosea.robloxsafechat.vcommon.SafechatConstants.CONFIG_FILE;
import static me.thosea.robloxsafechat.vcommon.SafechatConstants.LOGGER;
import static me.thosea.robloxsafechat.vcommon.config.SafechatConfig.CONFIG_VERSION;

public final class ConfigHandler {
	private ConfigHandler() {}

	private static boolean isReadError;

	public static boolean isIsReadError() {
		return isReadError;
	}

	public static void reload() {
		try {
			isReadError = false;
			doLoad();
		} catch(Exception e) {
			isReadError = true;
			LOGGER.error("Failed to read config file from {}", CONFIG_FILE, e);
		}
	}

	private static void doLoad() throws IOException {
		SafechatConfig.INSTANCE.allOptions.forEach(ConfigOption::loadDefault);
		if(!Files.exists(CONFIG_FILE)) {
			LOGGER.info("Saving default config");
			write();
			return;
		}

		JsonObject obj;
		boolean didUpgrade = false;
		try(Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
			obj = JsonParser.parseReader(reader).getAsJsonObject();
		}

		int configVer = obj.get("config_version") instanceof JsonPrimitive p ? p.getAsInt() : 0;
		if(configVer > CONFIG_VERSION) {
			LOGGER.warn("Config version {} is above supported version {}", configVer, CONFIG_VERSION);
		} else if(configVer < CONFIG_VERSION) {
			if(configVer < 0) {
				throw new IllegalStateException("Config has negative config version " + configVer);
			}
			LOGGER.info("Updating config from version {} to supported version {}", configVer, CONFIG_VERSION);
			obj.addProperty("config_version", CONFIG_VERSION);
			for(int i = configVer; i < CONFIG_VERSION; i++) {
				LOGGER.info("Updating from {} to {}", configVer, configVer + 1);
				try {
					ConfigUpdater.UPDATERS[i].transform(obj);
				} catch(IOException e) {
					throw new RuntimeException(e);
				}
			}
			didUpgrade = true;
		}

		LOGGER.info("Loading config with version {}", CONFIG_VERSION);
		SafechatConfig.INSTANCE.allOptions.forEach(option -> {
			String id = option.getId();
			JsonElement element = obj.get(id);
			if(element == null) throw new IllegalArgumentException("Missing option " + id);
			try {
				option.loadFrom(element);
			} catch(Exception e) {
				throw new IllegalArgumentException("Invalid option " + id, e);
			}
		});

		if(didUpgrade) write();
	}

	public static void write() {
		try {
			doWrite();
		} catch(IOException e) {
			LOGGER.error("Failed to write config to {}", CONFIG_FILE, e);
		}
	}

	private static void doWrite() throws IOException {
		Files.createDirectories(CONFIG_FILE.getParent());
		try(
				Writer fileWriter = Files.newBufferedWriter(
						CONFIG_FILE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
				);
				JsonWriter writer = new JsonWriter(fileWriter)
		) {
			writer.setIndent("\t");
			writer.beginObject();
			writer.name("config_version").value(CONFIG_VERSION);
			for(ConfigOption<?> option : SafechatConfig.INSTANCE.allOptions) {
				writer.name(option.getId());
				option.write(writer);
			}
			writer.endObject();
			writer.flush();
		}
	}
}