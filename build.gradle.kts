plugins {
    id("java")
    id("java-library")
}

group = "com.rivet.nodes"
version = "1.0"

repositories {
    mavenCentral()
    maven("https://maven.lenni0451.net/snapshots")
}

dependencies {
    compileOnly("net.raphimc:thingl:0.2.0-20261209.224534-15")

    compileOnly("net.lenni0451.rivet:core:0.0.4-SNAPSHOT")
    compileOnly("net.lenni0451.rivet:backend-thingl-sdl:0.0.4-SNAPSHOT")

    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")

    testImplementation("org.lwjgl:lwjgl:3.4.3")
    testImplementation("org.lwjgl:lwjgl-opengl:3.4.3")
    testImplementation("org.lwjgl:lwjgl-sdl:3.4.3")

    testImplementation("net.lenni0451.rivet:backend-thingl-sdl:0.0.4-SNAPSHOT")

    listOf("natives-windows", "natives-windows-arm64", "natives-linux", "natives-linux-arm64").forEach {
        testImplementation("org.lwjgl:lwjgl:3.4.3:$it")
        testImplementation("org.lwjgl:lwjgl-sdl:3.4.3:$it")
        testImplementation("org.lwjgl:lwjgl-freetype:3.4.3:$it")
    }
}