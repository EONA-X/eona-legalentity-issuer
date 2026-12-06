plugins {
    `java-library`
}

val edcLine = providers.gradleProperty("edcLine").getOrElse("0.18")
val baseVersion = providers.gradleProperty("baseVersion").get()

allprojects {
    group = "org.eona-x.edc"
    version = "$baseVersion-edc$edcLine-SNAPSHOT"
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "java-test-fixtures")
    apply(plugin = "maven-publish")

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(17)
        options.encoding = "UTF-8"
    }

    // Line-specific sources (what cannot be common): src/edc018/{java,resources} or src/edc10/{java,resources}
    extensions.configure<SourceSetContainer> {
        named("main") {
            val lineDir = if (edcLine == "1.0") "src/edc10" else "src/edc018"
            java.srcDir("$lineDir/java")
            resources.srcDir("$lineDir/resources")
        }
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
        systemProperty("expectedCredentialFormats", if (edcLine == "1.0") "" else "VC1_0_JWT,VC2_0_JOSE")
        systemProperty("expectedApiVersion", if (edcLine == "1.0") "/v1" else "/v1beta")
        testLogging { events("failed", "skipped") }
    }

    if (project.name == "integration-tests") {
        tasks.withType<AbstractPublishToMaven>().configureEach { enabled = false }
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
