plugins {
    alias(libs.plugins.logfox.android.library)
}

android.namespace = "com.f0x1d.logfox.feature.mcp.api"

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}