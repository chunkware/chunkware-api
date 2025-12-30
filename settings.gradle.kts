plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "chunkware-api"

// Lista wszystkich modułów
include("cw-core")
include("cw-commands")
include("cw-config")
include("cw-gui")
include("cw-bootstrap")
include("cw-hub")
