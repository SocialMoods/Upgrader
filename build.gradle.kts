

plugins {
    id("java")
}

group = "ru.socialmoods.sync"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.lanink.cn/repository/maven-public/")
    maven("https://repo.luminiadev.com/releases")
}

dependencies {
    compileOnly("com.mefrreex.formconstructor:formconstructor:3.1.0")
    compileOnly("cn.nukkit:Nukkit:MOT-SNAPSHOT")
    compileOnly("org.jetbrains:annotations:24.1.0")
    compileOnly("org.projectlombok:lombok:1.18.32")
    annotationProcessor("org.projectlombok:lombok:1.18.32")
    compileOnly(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
}