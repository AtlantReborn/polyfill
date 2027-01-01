plugins {
    id("dev.kikugie.loom-back-compat")
}

val modId: String = sc.properties["mod.id"]
val modName: String = sc.properties["mod.name"]
val modVersion: String = sc.properties["mod.version"]
val mcCompat: String = sc.properties["mod.mc_compat"]

version = "$modVersion+${sc.current.version}"
base.archivesName = modId

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

val legacyLightNode = sc.current.parsed < "1.21.2" || sc.current.version == "1.21.4"
val lightNode = legacyLightNode || sc.current.parsed >= "1.21.11"

val versionMixins = buildList {
    if (sc.current.parsed < "1.21.9") add("LevelRendererInvoker")
    else addAll(listOf("DisplayRendererMixin", "DisplayStateMixin"))
    if (lightNode) {
        addAll(listOf("DisplayInvoker", "ItemDisplayInvoker"))
        addAll(listOf("GameRendererLightMixin", "LevelRendererLightMixin", "MinecraftGlowMixin"))
    }
}.joinToString("") { "\n    \"$it\"," }

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    val loaderVersion: String = sc.properties["deps.fabric_loader"]

    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")

    val clothConfig: String = sc.properties["deps.cloth_config"]
    val modMenu: String = sc.properties["deps.modmenu"]
    modCompileOnly("maven.modrinth:cloth-config:$clothConfig")
    modCompileOnly("maven.modrinth:modmenu:$modMenu")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run/${sc.current.project}")
    }
}

java {
    withSourcesJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    listOf("jar", "sourcesJar").forEach { name ->
        named<Jar>(name) { from(rootProject.files("LICENSE", "NOTICE")) }
    }

    processResources {
        val modProps = mapOf(
            "id" to modId,
            "name" to modName,
            "version" to modVersion,
            "minecraft" to mcCompat,
            "java" to requiredJava.majorVersion,
        )
        modProps.forEach { (key, value) -> inputs.property(key, value) }

        filesMatching("fabric.mod.json") { expand(modProps) }
        inputs.property("versionMixins", versionMixins)
        filesMatching("*.mixins.json") {
            expand("java" to "JAVA_${requiredJava.majorVersion}", "versionMixins" to versionMixins)
        }

        inputs.property("vehicleLightsShader", if (legacyLightNode) "glsl150-lf" else if (lightNode) "as-is" else "none")
        if (!lightNode) {
            exclude("assets/polyfill/shaders/core/vehicle_lights.fsh")
        }
        if (!legacyLightNode) {
            exclude("assets/polyfill/shaders/core/vehicle_lights.vsh")
        } else {
            filesMatching("assets/polyfill/shaders/core/vehicle_lights.fsh") {
                filter { line -> if (line.trimStart().startsWith("#version")) "#version 150" else line }
                filter(
                    mapOf("eol" to org.apache.tools.ant.filters.FixCrLfFilter.CrLf.newInstance("lf")),
                    org.apache.tools.ant.filters.FixCrLfFilter::class.java,
                )
            }
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Собирает jar узла в build/libs/{версия мода}/"

        inputs.property("version", modVersion)
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/$modVersion"))
    }
}
