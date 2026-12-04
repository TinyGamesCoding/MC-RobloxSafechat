package me.thosea.robloxsafechat.vcommon.config.updater;

import com.google.gson.JsonObject;
import me.thosea.robloxsafechat.vcommon.config.updater.ConfigUpdater.UpdateHandler;

/**
 * From config version 2 (v2.2.0) to config version 3,
 * where all the opacity stuff was removed
 */
public class Update2To3 implements UpdateHandler {
	@Override
	public void transform(JsonObject root) {
		root.remove("opacity_multiplier");
		root.remove("chat_field_fill_affects_opacity");
		root.remove("mouse_affects_opacity");
	}
}