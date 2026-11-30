plugins {
	id("dev.kikugie.loom-back-compat")
	id("dev.kikugie.stonecutter") version "0.10"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = sc.properties["mod.id"]

val requiredJava: JavaVersion = when {
	sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
	sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
	sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
	sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
	else -> JavaVersion.VERSION_1_8
}

repositories {
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
	maven("https://maven.shedaniel.me/")
	maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${sc.current.version}")
	loomx.applyMojangMappings()
	implementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")

	fun fapi(vararg modules: String) {
		for (it in modules) modImplementation(fabricApi.module(it, sc.properties["deps.fabric_api"]))
	}

	// Fabric API. This is technically optional, but you probably want it anyway.
//	modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}+${sc.current.version}")

	// make intellij happy + modmenu runtime dependencies
	fapi("fabric-lifecycle-events-v1", "fabric-resource-loader-v0", "fabric-screen-api-v1")
	if (sc.current.parsed < "26.1") {
		fapi("fabric-key-binding-api-v1")
	}

	modApi("com.terraformersmc:modmenu:${sc.properties["deps.mod_menu"]}")

	modApi ("me.shedaniel.cloth:cloth-config-fabric:${sc.properties["deps.cloth_config"]}") {
		exclude("net.fabricmc.fabric-api")
	}
}

loom {
	fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection

	decompilerOptions.named("vineflower") {
		options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
	}

	/*runConfigs.all {
		preferGradleTask = true
		generateRunConfig = true
		runDirectory = rootProject.file("run") // Shares the run directory between versions
		jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
	}*/
}

java {
	withSourcesJar()
	targetCompatibility = requiredJava
	sourceCompatibility = requiredJava

	toolchain {
		vendor = JvmVendorSpec.ADOPTIUM
		languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
	}
}

tasks {
	processResources {
		fun MutableMap<String, String>.register(key: String, value: String) {
			inputs.property(key, value)
			set(key, value)
		}

		val props = buildMap {
			register("id", sc.properties["mod.id"])
			register("name", sc.properties["mod.name"])
			register("version", sc.properties["mod.version"])
			register("minecraft", sc.properties["mod.mc_compat"])
			register("loader", Regex("\\d+\\.\\d+").find(sc.properties["deps.fabric_loader"])!!.value)
		}

		filesMatching("fabric.mod.json") { expand(props) }

		val mixinJava = "JAVA_${requiredJava.majorVersion}"
		filesMatching("*.mixins.json") { expand("java" to mixinJava) }
	}

	// Includes the license file in the built mod
	withType<Jar> {
		val name = sc.properties["mod.id"]
		inputs.property("mod_id", name)
		from("../../LICENSE") { rename { "$it-$name" } }
	}

	register<Copy>("buildAndCollect") {
		group = "build"
		description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

		inputs.property("version", sc.properties["mod.version"])
		// loomx.mod(Sources)Jar returns the jar task for the applied loom variant
		from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
		into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
	}
}