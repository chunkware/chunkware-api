dependencies {
    api(libs.adventure.api)
    api(libs.minedown)
		api(libs.kotlinx.coroutines)
    compileOnly(libs.papi)

    // Test dependencies
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
    testImplementation("io.mockk:mockk:1.13.9")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
}

// Configure tests to use JUnit Platform
tasks.test {
    useJUnitPlatform()
}
