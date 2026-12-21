plugins {
    id("routeready.android.library")
    alias(libs.plugins.ktlint)
}

android {
    namespace = "io.routeready.composition"
}

dependencies {
    implementation(project(":feature:onboarding"))
    implementation(project(":core:data"))
    implementation(project(":core:domain"))
    implementation(project(":core:navigation"))

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
