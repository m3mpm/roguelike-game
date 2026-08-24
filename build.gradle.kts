plugins {
    id("java")
    id("com.diffplug.spotless") version "8.6.0"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.googlecode.lanterna:lanterna:3.1.2")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.diffplug.spotless:com.diffplug.spotless.gradle.plugin:8.5.0")
}

spotless {
    java {
        googleJavaFormat("1.21.0").aosp()
        importOrder()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Copy>("installGitHooks") {
    from("hooks/pre-commit")
    from("hooks/pre-push")
    into(".git/hooks")
    fileMode = 0b111101101.toInt() // 755 в восьмеричной = 0b111101101
}
tasks.compileJava {
    dependsOn("installGitHooks")
}