package me.thosea.robloxsafechat.vcommon;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public interface PlatformMethods {
	Path getConfigFolder();
	Path getGameFolder();
	boolean isOnServer();
	boolean isDevEnv();

	InputStream readFromJar(String name) throws IOException;

	default InputStream read(String name) throws IOException {
		if(isDevEnv()) {
			// the resources are not in the mods source set, it's from versionCommon
			return Thread.currentThread().getContextClassLoader().getResourceAsStream(name);
		} else {
			return readFromJar(name);
		}
	}

	PlatformMethods INSTANCE = find();

	static PlatformMethods find() {
		// say these names 10 times fast i dare you
		final String fabricMethods = "me.thosea.robloxsafechat.fabric.platform.FabricPlatformMethods";
		final String forgeMethods = "me.thosea.robloxsafechat.forge.platform.ForgePlatformMethods";

		// String serviceName = MixinService.getService().getName();
		// ...but this to avoid depending on mixin here:
		String serviceName;
		try {
			var serviceObj = Class.forName("org.spongepowered.asm.service.MixinService")
					.getMethod("getService")
					.invoke(null);
			serviceName = (String) serviceObj.getClass()
					.getMethod("getName")
					.invoke(serviceObj);
		} catch(Exception e) {
			throw new RuntimeException(e);
		}

		String clazz;
		if(serviceName.contains("Fabric")) {
			clazz = fabricMethods;
		} else if(serviceName.contains("ModLauncher") || serviceName.contains("FML")) {
			clazz = forgeMethods;
		} else {
			throw new IllegalStateException("Unknown mixin service: " + serviceName);
		}

		try {
			// you need to do this or it crashes on neoforge
			// custom class loaders were a mistake!
			return (PlatformMethods) Thread
					.currentThread()
					.getContextClassLoader()
					.loadClass(clazz)
					.getConstructor().newInstance();
		} catch(Exception e) {
			throw new RuntimeException(e);
		}
	}
}