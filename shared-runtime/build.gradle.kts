plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.ngntd.sharedruntime"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

dependencies {
    api(project(":liveactivity-core"))
    api(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
}
