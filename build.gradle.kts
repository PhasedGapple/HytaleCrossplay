plugins {
    id("java-library")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.opencollab.dev/main/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    implementation("org.geysermc.mcprotocollib:protocol:1.21.11-1")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

tasks {
}
