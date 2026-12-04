package me.thosea.robloxsafechat.vcommon.config.updater;

import com.google.gson.JsonObject;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import me.thosea.robloxsafechat.vcommon.config.updater.ConfigUpdater.UpdateHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * From config version 1 (v1.1.0) to config version 2 (v2.2.0),
 * where messages are now stored in the "Presets" folder instead of one file
 */
public final class Update1To2 implements UpdateHandler {
	@Override
	public void transform(JsonObject root) throws IOException {
		root.addProperty("selected_preset", "Default");

		// copy old messages file as "default"
		Path messagesFile = SafechatConstants.DATA_FOLDER.resolve("messages.json");
		if(Files.exists(messagesFile)) {
			Path target = SafechatConstants.DATA_FOLDER.resolve("Messages/Default.json");
			Files.createDirectories(target.getParent());
			Files.move(messagesFile, target, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}