plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.android.legacy.kapt)
}

description = "VRRangeSlider views: XML / Android View implementation of the range slider"

android {
    namespace = "com.vr.rangeslider.views"
    resourcePrefix = "vrs_"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }

    buildFeatures {
        dataBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

apply(from = rootProject.file("gradle/vrs-publish.gradle.kts"))

dependencies {
    api(project(":vrrangeslider-core"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.customview)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
