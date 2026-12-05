dependencies {
    // Provided by the host runtime
    compileOnly(libs.edc.spi.core)

    testImplementation(libs.edc.spi.core)
    testImplementation(libs.assertj)
    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter.params)
    testRuntimeOnly(libs.junit.jupiter.engine)

    testFixturesApi(libs.edc.spi.core)
    testFixturesApi(libs.junit.jupiter.api)
    testFixturesApi(libs.assertj)
}
