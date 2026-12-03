import java.util.*

plugins {
	java
	val obfuscated = branch.versions.isObfuscated.get().toBooleanStrict()
	if(!obfuscated) {
		alias(libs.plugins.loom)
	} else {
		alias(libs.plugins.loom.legacy)
	}
}

repositories {
	mavenCentral()
	maven(url = "https://maven.terraformersmc.com/") {
		content {
			includeGroup("com.terraformersmc")
		}
	}
}

val obfuscated = branch.versions.isObfuscated.get().toBooleanStrict()

dependencies {
	minecraft(branch.fabric.minecraft)
	implementation(project(":versionCommon"))

	@Suppress("AvoidDuplicateDependencies")
	if(obfuscated) {
		configurations.named("mappings")(loom.officialMojangMappings())
		configurations.named("modImplementation")(branch.fabric.loader)
	} else {
		implementation(project(":common"))
		implementation(branch.fabric.loader)
	}
}

loom {
	accessWidenerPath = file("../branch/robloxsafechat.accesswidener")
}

sourceSets.main {
	java.setSrcDirs(if(obfuscated) {
		listOf("../branch/fabricSrc", "../branch/commonSrc")
	} else {
		listOf("../branch/fabricSrc")
	})
	resources.setSrcDirs(Collections.EMPTY_LIST)
}
tasks.processResources {
	val version = version
	val mcRange = branch.versions.fabricMinecraftRange.get()
	val fabricLoaderVer = branch.versions.fabricLoader.get()
	from("fabric.mod.json") {
		expand(
			"version" to version,
			"fabric_minecraft_range" to mcRange,
			"fabric_loader_ver" to fabricLoaderVer,
			"fabric_mixin_file" to if(obfuscated) {
				"robloxsafechat-fabric.mixins.json"
			} else {
				"robloxsafechat.mixins.json"
			},
		)
	}
	from("../branch/robloxsafechat.accesswidener")

	if(obfuscated) {
		from("../branch/robloxsafechat.mixins.json") {
			rename { "robloxsafechat-fabric.mixins.json" }
		}
	}

	inputs.property("version", version)
	inputs.file("../branch/branch.versions.toml")
}

java.toolchain {
	languageVersion.set(JavaLanguageVersion.of(branch.versions.java.get()))
}