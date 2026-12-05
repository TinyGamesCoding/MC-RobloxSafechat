import net.neoforged.moddevgradle.dsl.ModDevExtension
import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.LegacyForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.MixinExtension
import java.util.*

plugins {
	java
	if(branch.versions.minecraft.get() != "1.20.1") {
		alias(libs.plugins.moddevgradle)
	} else {
		alias(libs.plugins.moddevgradle.legacy)
	}
}

// https://github.com/neoforged/ModDevGradle/blob/main/LEGACY.md

val legacy = branch.versions.minecraft.get() == "1.20.1"
val obfuscated = branch.versions.isObfuscated.get().toBooleanStrict()

extensions.configure<ModDevExtension> {
	runs {
		register("client") {
			client()
		}
	}
	mods {
		register("robloxsafechat") {
			modSourceSets.add(sourceSets.main)
			if(!obfuscated) {
				// needed so runClient picks up stuff
				modSourceSets.add(project(":common").sourceSets.main)
				modSourceSets.add(project(":versionCommon").sourceSets.main)
			}
		}
	}
	accessTransformers.from("../branch/accesstransformer.cfg")
}
if(legacy) {
	extensions.configure<LegacyForgeExtension> {
		version = branch.versions.neoforge.get()
	}
} else {
	extensions.configure<NeoForgeExtension> {
		version = branch.versions.neoforge.get()
	}
}

dependencies {
	@Suppress("AvoidDuplicateDependencies")
	if(obfuscated) { // 1.21.8-
		"additionalRuntimeClasspath"(implementation(project(":versionCommon"))!!)
	} else {
		implementation(project(":common"))
		implementation(project(":versionCommon"))
	}
	if(legacy) {
		annotationProcessor(libs.mixin)
	}
}

if(legacy) {
	extensions.configure<MixinExtension> {
		config("robloxsafechat-forge.mixins.json")
		add(sourceSets.main.get(), "robloxsafechat-forge.mixins.refmap.json")
	}
	// (manifest entries are set in :assembleMonoJar)
}

// we need :setupMonoJar to get the obfuscated jar on 1.20.1
// or everything crashes!
configurations.register("forgejar")
artifacts {
	add("forgejar", if(legacy) {
		tasks.named("reobfJar")
	} else {
		tasks.named("jar")
	})
}

sourceSets.main {
	java.setSrcDirs(if(obfuscated) {
		listOf("../branch/forgeSrc", "../branch/commonSrc")
	} else {
		listOf("../branch/forgeSrc")
	})
	resources.setSrcDirs(if(obfuscated) {
		listOf("../versionCommon/resources")
	} else {
		Collections.EMPTY_LIST
	})
}
tasks.processResources {
	val version = version
	val legacy = legacy
	val oldToml = legacy // // 1.20.4-
	val range = branch.versions.forgeMinecraftRange.get()

	from("pack.mcmeta")
	from("mods.toml") {
		into("META-INF")
		expand(
			"version" to version,
			"forge_minecraft_range" to range,
			"forge_mixin_file" to if(obfuscated) {
				"robloxsafechat-forge.mixins.json"
			} else {
				"robloxsafechat.mixins.json"
			},
			"maybe_legacy_mandatory_line" to if(oldToml) {
				"mandatory = true"
			} else {
				""
			},
		)
		rename { if(oldToml) "mods.toml" else "neoforge.mods.toml" }
	}
	from("../branch/accesstransformer.cfg") {
		into("META-INF")
	}

	if(obfuscated) {
		from("../branch/robloxsafechat.mixins.json") {
			rename { "robloxsafechat-forge.mixins.json" }
			if(legacy) filter { line ->
				if("\"refmap\"" in line) {
					"\"refmap\": \"robloxsafechat-forge.mixins.refmap.json\""
				} else {
					line
				}
			}
		}
	}

	inputs.property("version", version)
	inputs.file("../branch/branch.versions.toml")
}

java.toolchain {
	languageVersion.set(JavaLanguageVersion.of(branch.versions.java.get()))
}