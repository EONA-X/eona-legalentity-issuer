rootProject.name = "eona-legalentity-issuer"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

// EDC line: 0.18 (default) or 1.0, selected with -PedcLine=1.0
val edcLine = providers.gradleProperty("edcLine").getOrElse("0.18")
require(edcLine in listOf("0.18", "1.0")) { "edcLine must be 0.18 or 1.0, got $edcLine" }

dependencyResolutionManagement {
    // The implicit catalog gradle/libs.versions.toml must not claim the name "libs": it is defined below.
    defaultLibrariesExtensionName.set("defaultLibs")
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files(if (edcLine == "1.0") "gradle/libs-edc10.versions.toml" else "gradle/libs.versions.toml"))
        }
    }
}

include(":legal-entity-attestation-spi")
include(":legal-entity-attestation-api")
include(":legal-entity-attestation-store-sql")

include(":integration-tests")
