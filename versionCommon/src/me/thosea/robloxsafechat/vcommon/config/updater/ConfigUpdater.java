package me.thosea.robloxsafechat.vcommon.config.updater;

import com.google.gson.JsonObject;

import java.io.IOException;

/**
 * Updates a config from version the source version to one above that.
 */
public final class ConfigUpdater {
	private ConfigUpdater() {}

	public static final UpdateHandler[] UPDATERS = {
			new Update0To1(),
			new Update1To2(),
			new Update2To3()
	};

	@FunctionalInterface
	public interface UpdateHandler {
		void transform(JsonObject root) throws IOException;
	}
}