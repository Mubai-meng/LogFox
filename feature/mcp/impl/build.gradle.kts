plugins {
    alias(libs.plugins.logfox.android.feature)
}

android.namespace = "com.f0x1d.logfox.feature.mcp.impl"

dependencies {
    api(projects.feature.mcp.api)

    implementation(projects.core.context)
    implementation(projects.core.di)
    implementation(projects.feature.crashes.api)
    implementation(projects.feature.filters.api)
    implementation(projects.feature.logging.api)
    implementation(projects.feature.preferences.api)
    implementation(projects.feature.recordings.api)
    implementation(projects.feature.terminals.api)
    implementation(projects.strings)

    implementation(libs.gson)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.timber)
}