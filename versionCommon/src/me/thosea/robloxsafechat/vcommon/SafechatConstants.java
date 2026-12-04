package me.thosea.robloxsafechat.vcommon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.nio.file.Path;

public final class SafechatConstants {
	private SafechatConstants() {}

	public static final String MOD_ID = "robloxsafechat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Path DATA_FOLDER = PlatformMethods.INSTANCE.getConfigFolder().resolve("robloxsafechat");
	public static final Path CONFIG_FILE = DATA_FOLDER.resolve("config.json");
	public static final Path PRESETS_FOLDER = DATA_FOLDER.resolve("presets");

	public static final String ONLINE_URL = "https://tinygames.teamcelestial.org/projects/mc-safechat/home";
	public static final URI ONLINE_URI = URI.create(ONLINE_URL);
}