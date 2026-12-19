plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    oneconfig()
    fabricApi = false
}

dependencies {
    // Minecraft ships JOrbis on every supported version, JLayer has to be bundled.
    compileOnly("org.jcraft:jorbis:0.0.17")
    include(implementation("javazoom:jlayer:1.0.1")!!)
}
