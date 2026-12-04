plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.imagerecognitionapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.imagerecognitionapp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    androidResources {
        noCompress += "tflite"
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.litert)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.ucrop)
    // uCrop needs these at runtime but its JitPack package does not declare them
    implementation(libs.exifinterface)
    implementation(libs.transition)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}