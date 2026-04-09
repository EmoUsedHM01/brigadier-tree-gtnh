plugins {
    id("com.gtnewhorizons.retrofuturagradle") version "1.4.3"
}

group = "dev.xhyrom.brigo"
version = "1.0.0"

minecraft {
    mcVersion.set("1.7.10")
    username.set("Developer")
    extraRunJvmArguments.addAll("-ea:${project.group}")
}

repositories {
    maven {
        name = "GTNH Maven"
        url = uri("https://nexus.gtnewhorizons.com/repository/public/")
    }
    maven {
        name = "Sponge Maven"
        url = uri("https://repo.spongepowered.org/maven/")
    }
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5") {
        isTransitive = false
    }
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor") {
        isTransitive = false
    }
    compileOnly("org.jetbrains:annotations:24.0.0")
}


tasks.jar {
    manifest {
        attributes(
            "FMLCorePluginContainsFMLMod" to "true",
            "TweakClass" to "org.spongepowered.asm.launch.MixinTweaker",
            "MixinConfigs" to "brigadiertreegtnh.mixins.json",
            "ForceLoadAsMod" to "true"
        )
    }
}

tasks.processResources {
    val props = mapOf("version" to project.version, "mcversion" to "1.7.10")
    inputs.properties(props)
    filesMatching("mcmod.info") {
        expand(props)
    }
}

tasks.injectTags {
    outputClassName.set("dev.xhyrom.brigo.Tags")
    tags.put("VERSION", project.version)
    tags.put("MOD_ID", "brigadiertreegtnh")
    tags.put("MOD_NAME", "Brigadier Tree GTNH")
}

tasks.compileJava {
    sourceCompatibility = "1.8"
    targetCompatibility = "1.8"
}
