rootProject.name = "eona-legalperson-issuer"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

include(":legal-person-attestation-spi")
include(":legal-person-attestation-api")
include(":legal-person-attestation-store-sql")
