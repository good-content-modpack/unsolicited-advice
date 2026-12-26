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
dependencies {
    minecraft("net.minecraftforge:forge:1.20.1-47.4.29")
    compileOnly(files(sources.map { name ->
        val base = providersDir ?: "../${name.substringBeforeLast('-')}/build/libs"
        file("$base/$name.jar").also { require(it.isFile) { "Missing provider: $it" } }
    }))
    compileOnly(fg.deobf("curse.maven:curios-api-309927:6418456"))
    compileOnly(fg.deobf("curse.maven:create-328085:7178761"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
}
tasks.test {
    useJUnitPlatform()
    workingDir(layout.buildDirectory.dir("unit-work"))
    doFirst { workingDir.mkdirs() }
}
tasks.named<Jar>("jar") { finalizedBy("reobfJar") }
val stageRuntimeJar by tasks.registering(Copy::class) {
    dependsOn("reobfJar")
    from(layout.buildDirectory.file("reobfJar/output.jar"))
    into(layout.buildDirectory.dir("libs"))
    rename { "unsolicited-advice-${project.version}.jar" }
}
tasks.assemble { dependsOn(stageRuntimeJar) }
tasks.register("verifyFast") { dependsOn("check") }
