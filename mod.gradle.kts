// This mod's own build logic, applied to every target after its build.<toolchain>.gradle.kts. The other build files
// (build.*.gradle.kts, buildSrc/, settings.gradle.kts, stonecutter.gradle.kts) belong to the template and are replaced
// by a template sync (dev/template.json), so anything only this mod needs goes here or in the gradle.properties files.
//
// Most dependencies on other mods need no code: list maven coordinates in versions/<target>/gradle.properties as
// deps.compile_mods (compile against), deps.dev_mods (present in runClient / runServer and the playtests) and
// deps.dev_mods_client (runClient only: client-only mods such as Sodium).
//
// Loader plugins have no typed accessors in this file, so name configurations as strings; `t` knows the right ones.

val t = extra["target"] as ModTarget

// Examples:
//
// repositories {
//     maven("https://maven.sample.org/releases") { name = "Sample" }
// }
//
// dependencies {
//     // a library shipped inside the jar (jar-in-jar) on every target
//     "implementation"("org.sample:library:1.0")
//     t.includeConfiguration("org.sample:library:1.0")
//
//     // only some targets: t.loader ("fabric", "neoforge", "forge"), t.mc, t.matches(">=1.21 <26.1"), t.optional("deps.x")
//     // Fabric API (the template does everything with mixins): add deps.fabric_api to every Fabric target's
//     // versions/<target>/gradle.properties and "fabric-api": "*" to fabric.mod.json "depends"
//     if (t.loader == "fabric") {
//         t.modConfiguration("implementation")("net.fabricmc.fabric-api:fabric-api:${t.prop("deps.fabric_api")}")
//     }
// }

repositories {
    // TxniLib 2.0.0 is not published yet: its jars come from the sibling project's dist/ folder
    // (coordinates local:txnilib:<version>+<target>). Replace with Modrinth coordinates once released.
    flatDir { dirs(rootProject.file("../txnilib/dist")) }
    // Sodium Dynamic Lights 2.0.0, the same way (local:sodium_dynamic_lights:<version>+<target>).
    flatDir { dirs(rootProject.file("../sodium-dynamic-lights/dist")) }
}

repositories {
    // TxniLib and the other ol1v3 mods (group dev.ol1v3)
    maven("https://maven.ol1v3.dev/releases") {
        name = "ol1v3"
        content { includeGroup("dev.ol1v3") }
    }
}
