package me.thosea.robloxsafechat.vcommon.config.updater;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.config.updater.ConfigUpdater.UpdateHandler;

/**
 * From config version 0 (v1.0.0, used when the JSON specifies no config option
 * because 1.0.0 didn't have one) to config version 1 (v1.1.0)
 */
public final class Update0To1 implements UpdateHandler {
	@Override
	public void transform(JsonObject root) {
		JsonElement textScaleThreshold = root.get("min_text_scale_for_scrolling");
		root.remove("min_text_scale_for_scrolling");
		// Text scrolling? Whoops. Lets forget I ever tried that.
		if(textScaleThreshold != null) {
			root.add("text_scale_threshold", textScaleThreshold);
		} else {
			root.addProperty("text_scale_threshold", SafechatConfig.INSTANCE.textScaleThreshold.getDefault());
		}

		// New options
		root.addProperty("opacity_multiplier", 1f);
		root.addProperty("chat_field_fill_affects_opacity", true);
		root.addProperty("mouse_affects_opacity", true);
	}
}