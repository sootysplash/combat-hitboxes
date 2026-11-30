pluginManagement {
	repositories {
		maven("https://maven.fabricmc.net/")
		maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
		maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
		mavenCentral()
		gradlePluginPortal()
	}
}

plugins {
	id("dev.kikugie.stonecutter") version "0.10"
	id("dev.kikugie.loom-back-compat") version "0.4.3"
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}



stonecutter {
	create(rootProject) {
		// starting with 1.20, and every following version is the upper range target for a jar
		versions(
				"1.20", // compile
//				"1.20.4", // runtime
				"1.20.5", /// compile
//				"1.20.6", // runtime
				"1.21", // compile
//				"1.21.1", // runtime
				"1.21.2", // compile
//				"1.21.4", // runtime
				"1.21.5", // compile
//				"1.21.8", // runtime
				"1.21.9", // compile
//				"1.21.10", // runtime
				"1.21.11", // compile
				"26.1", // compile
//				"26.3", // runtime
//				"26.4-pre-2", // runtime
		)
	}
}