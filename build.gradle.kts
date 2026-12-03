import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.commons.ClassRemapper
import org.objectweb.asm.commons.Remapper

buildscript {
	dependencies {
		classpath(libs.build.asm)
	}
}

plugins {
	idea
	alias(libs.plugins.publish.plugin)
	alias(libs.plugins.loom) apply false
	alias(libs.plugins.loom.legacy) apply false
	alias(libs.plugins.moddevgradle) apply false
	alias(libs.plugins.moddevgradle.legacy) apply false
}

idea {
	module {
		excludeDirs.addAll(listOf(
			"versions",
			"fabric/run", "forge/run",
		).map(::file))
		isDownloadSources = true
		isDownloadJavadoc = true
		name = branch.versions.minecraft.get()
	}
}

// taken from https://github.com/imthosea/BadOptimizations/

val common = configurations.register("common")
val versionCommon = configurations.register("versionCommon")
val fabric = configurations.register("fabric")
val forge = configurations.register("forge")
dependencies {
	common(project(":common")) { isTransitive = false }
	versionCommon(project(":versionCommon")) { isTransitive = false }
	fabric(project(":fabric")) { isTransitive = false }
	forge(project(":forge", configuration = "forgejar")) { isTransitive = false }
}

val setupMonoJar = tasks.register<Sync>("setupMonoJar") {
	description = "fabric+forge=???"

	dependsOn(common, versionCommon, fabric, forge)
	into(layout.buildDirectory.dir("monojar"))
	includeEmptyDirs = false
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE

	val commonJar = common.map { zipTree(it.singleFile) }
	val versionCommonJar = versionCommon.map { zipTree(it.singleFile) }
	val fabricJar = fabric.map { zipTree(it.singleFile) }
	val forgeJar = forge.map { zipTree(it.singleFile) }
	val obfuscated = branch.versions.isObfuscated.get().toBooleanStrict()

	fun remap(name: String, project: String): String {
		return if(name.startsWith("me/thosea/robloxsafechat/vcommon")
				|| name.startsWith("me/thosea/robloxsafechat/$project")) {
			name
		} else {
			name.replaceFirst("me/thosea/robloxsafechat/", "me/thosea/robloxsafechat/${project}/")
		}
	}

	if(obfuscated) {
		from(versionCommonJar) {
			exclude("META-INF/MANIFEST.MF")
		}
		from(fabricJar) {
			exclude("META-INF/MANIFEST.MF")
			filesMatching("**/*.class") {
				path = remap(path, "fabric")
			}
			filesMatching("robloxsafechat-fabric.mixins.json") {
				filter {
					it.replace("me.thosea.robloxsafechat.mixin", "me.thosea.robloxsafechat.fabric.mixin")
				}
			}
		}
		from(forgeJar) {
			exclude("META-INF/MANIFEST.MF")
			filesMatching("**/*.class") {
				path = remap(path, "forge")
			}
			filesMatching("robloxsafechat-forge.mixins.json") {
				filter {
					it.replace("me.thosea.robloxsafechat.mixin", "me.thosea.robloxsafechat.forge.mixin")
				}
			}
			filesMatching("robloxsafechat-forge.mixins.refmap.json") {
				// (only in 1.20.1)
				filter {
					it.replace(
						"me/thosea/robloxsafechat/mixin/",
						"me/thosea/robloxsafechat/forge/mixin/"
					)
				}
			}
		}
	} else {
		from(commonJar)
		from(versionCommonJar)
		from(fabricJar)
		from(forgeJar)
	}

	doLast {
		if(!obfuscated) return@doLast
		println("doing remapping")
		fun remapClass(file: File, platform: String) {
			val writer = ClassWriter(0)
			val reader = ClassReader(file.readBytes())
			val remapper = ClassRemapper(writer, object: Remapper(Opcodes.ASM9) {
				override fun map(name: String) = remap(name, platform)
			})
			reader.accept(remapper, ClassReader.EXPAND_FRAMES)
			file.writeBytes(writer.toByteArray())
		}
		destinationDir.resolve("me/thosea/robloxsafechat/fabric")
			.walk()
			.filter { it.isFile }
			.forEach { remapClass(it, "fabric") }
		destinationDir.resolve("me/thosea/robloxsafechat/forge")
			.walk()
			.filter { it.isFile }
			.forEach { remapClass(it, "forge") }
	}
}
val assembleMonoJar = tasks.register<Jar>("assembleMonoJar") {
	// basename-appendix-version-classifier.jar
	archiveBaseName = "RobloxSafechat"
	archiveAppendix = version.toString()
	archiveVersion = branch.versions.jarTitle
	destinationDirectory = layout.buildDirectory
	dependsOn(setupMonoJar)
	from(setupMonoJar.map { it.destinationDir })

	if(branch.versions.minecraft.get() == "1.20.1") {
		manifest.attributes("MixinConfigs" to "robloxsafechat-forge.mixins.json")
	}
}

tasks.register<Delete>("clean") {
	delete(layout.buildDirectory)
}

publishMods {
	/*
	displayName = "${project.version} ${branch.versions.publishTitle.get()}"
	type = if(providers.gradleProperty("isReleaseStable").get().toBooleanStrict()) {
		this.STABLE
	} else {
		this.BETA
	}

	file.set(assembleMonoJar.flatMap { it.archiveFile })
	changelog = file("changelog.md").let { provider { it.readText() } }

	val versions = branch.versions.publishVersions.map { it.split(",") }
	val loaders = branch.versions.publishLoaders.map { it.split(",") }

	modLoaders.set(loaders)

	curseforge {
		accessToken = providers.gradleProperty("bo.cfToken")
		projectId = "949555"
		minecraftVersions.set(versions)
		client = true
		server = false
	}
	modrinth {
		accessToken = providers.gradleProperty("bo.mrToken")
		projectId = "g96Z4WVZ"
		environment = CLIENT_ONLY
		minecraftVersions.set(versions)
	}
	*/
}