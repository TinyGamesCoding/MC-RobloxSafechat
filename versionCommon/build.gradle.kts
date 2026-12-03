plugins {
	java
}

// this project is for stuff that doesn't change across versions

repositories {
	mavenCentral()
}

dependencies {
	compileOnly(libs.slf4j)
	compileOnly(libs.annotations)
	compileOnly("com.google.code.gson:gson:2.10.1")
}

sourceSets.main {
	java.setSrcDirs(listOf("src"))
	resources.setSrcDirs(listOf("resources"))
}

java.toolchain {
	languageVersion.set(JavaLanguageVersion.of(17))
}