plugins {
    `java-library`
}

allprojects {
    group = "org.eona-x.edc"
    version = "0.1.0-SNAPSHOT"
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "java-test-fixtures")
    apply(plugin = "maven-publish")

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(17)
        options.encoding = "UTF-8"
    }

    extensions.configure<JavaPluginExtension> {
        withSourcesJar()
        withJavadocJar()
    }

    // Postgres tests need Docker (Testcontainers): excluded unless -DincludeTags=PostgresqlIntegrationTest.
    tasks.withType<Test>().configureEach {
        val include = System.getProperty("includeTags")
        useJUnitPlatform {
            if (include != null) includeTags(include) else excludeTags("PostgresqlIntegrationTest")
        }
        testLogging { events("failed", "skipped") }
    }

    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])
                pom {
                    name.set(project.name)
                    description.set("Issuer-service attestation for the Gaia-X-shaped LegalPersonCredential (Eclipse EDC IdentityHub)")
                    licenses {
                        license {
                            name.set("Apache-2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                }
            }
        }
        val registry = System.getenv("CI_API_V4_URL")
        if (registry != null) {
            repositories {
                maven {
                    url = uri("$registry/projects/${System.getenv("CI_PROJECT_ID")}/packages/maven")
                    credentials(HttpHeaderCredentials::class) {
                        name = "Job-Token"
                        value = System.getenv("CI_JOB_TOKEN")
                    }
                    authentication { create<HttpHeaderAuthentication>("header") }
                }
            }
        }
    }
}
