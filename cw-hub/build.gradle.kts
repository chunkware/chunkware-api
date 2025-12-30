import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(project(":cw-bootstrap"))
    implementation(project(":cw-core"))
    compileOnly(rootProject.libs.authme)
    implementation("org.xerial:sqlite-jdbc:3.42.0.0")
}

tasks {
    withType<ShadowJar> {
        archiveClassifier.set("")
        relocate("com.chunkware.api", "com.chunkware.hub.lib")
    }
}
