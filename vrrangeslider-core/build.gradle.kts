plugins {
    alias(libs.plugins.android.library)
}

description = "VRRangeSlider core: UI-independent slider engine (values, steps, snapping, thumb rules, formatting)"

android {
    namespace = "com.vr.rangeslider.core"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

apply(from = rootProject.file("gradle/vrs-publish.gradle.kts"))

dependencies {
    testImplementation(libs.junit)
}
