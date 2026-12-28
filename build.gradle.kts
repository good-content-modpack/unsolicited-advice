import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

plugins { id("net.minecraftforge.gradle") version "6.0.54" }
group = "com.goodcontent"
version = "0.1.0"
java.toolchain.languageVersion.set(JavaLanguageVersion.of(17))
repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net")
    maven("https://www.cursemaven.com") { content { includeGroup("curse.maven") } }
}
minecraft { mappings("official", "1.20.1") }
val providersDir = providers.environmentVariable("BC_CUSTOM_MOD_JAR_DIR").orNull
val sources = listOf("scout-your-spawn-1.0.0", "create-heat-pipes-and-coolant-loops-0.1.0", "lineage-world-succession-and-inheritance-0.1.0",
    "pillager-scouts-and-hunting-parties-0.5.4", "deaths-door-injuries-and-treatment-1.0.0", "diet-nutrition-and-metabolism-0.1.1",
    "tinkers-construct-part-affixes-and-reforging-1.0.0", "depth-scaled-cave-encounters-0.2.1",
    "timed-dimensional-expeditions-1.0.0", "ore-deposits-and-surface-samples-0.3.0")
val providerFiles = providers.provider {
    sources.map { name ->
        val base = providersDir ?: "../${name.substringBeforeLast('-')}/build/libs"
        file("$base/$name.jar")
    }
}
dependencies {
    minecraft("net.minecraftforge:forge:1.20.1-47.4.29")
    compileOnly(files(providerFiles))
    compileOnly(fg.deobf("curse.maven:curios-api-309927:6418456"))
    compileOnly(fg.deobf("curse.maven:create-328085:7178761"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
}
val validateCompileProviders by tasks.registering {
    doLast {
        val missing = providerFiles.get().filterNot { it.isFile }
        require(missing.isEmpty()) { "Missing compile-only providers:\n${missing.joinToString("\n")}" }
    }
}
tasks.named("compileJava") { dependsOn(validateCompileProviders) }
sourceSets.named("test") {
    java.srcDir("authoring") // Editorial proof and its encoding contract are test-only.
}

tasks.test {
    useJUnitPlatform()
    workingDir(layout.buildDirectory.dir("unit-work"))
    doFirst { workingDir.mkdirs() }
}
tasks.named<Jar>("jar") {
    destinationDirectory.set(layout.buildDirectory.dir("plainJar"))
    finalizedBy("reobfJar")
}
val stageRuntimeJar by tasks.registering(DefaultTask::class) {
    val reobfuscation = tasks.named<net.minecraftforge.gradle.userdev.tasks.RenameJarInPlace>("reobfJar")
    dependsOn(reobfuscation)
    // ForgeGradle rewrites its declared input JAR in place. Do not consume an internal temp archive.
    val producer = reobfuscation.flatMap { it.input }
    val staged = layout.buildDirectory.file("libs/unsolicited-advice-${project.version}.jar")
    inputs.file(producer)
    outputs.file(staged)
    doLast {
        val target = staged.get().asFile.toPath()
        Files.createDirectories(target.parent)
        val temporary = Files.createTempFile(target.parent, ".stage-runtime-", ".jar")
        try {
            Files.copy(producer.get().asFile.toPath(), temporary, REPLACE_EXISTING)
            Files.move(temporary, target, ATOMIC_MOVE, REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }
}
tasks.assemble { dependsOn(stageRuntimeJar) }
tasks.register("verifyFast") { dependsOn("check") }
