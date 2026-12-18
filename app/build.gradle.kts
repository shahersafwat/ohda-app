plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.shaher.pettycash"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.shaher.pettycash"
        minSdk = 26
        targetSdk = 34
        versionCode = 7
        versionName = "2.5"
    }

    // Release signing is optional: point PETTYCASH_KEYSTORE at a keystore, or drop a
    // keystore.jks next to settings.gradle.kts. Without one the release build is unsigned.
    signingConfigs {
        create("release") {
            val storePath = System.getenv("PETTYCASH_KEYSTORE") ?: "${rootDir}/keystore.jks"
            val store = file(storePath)
            if (store.exists()) {
                storeFile = store
                storePassword = System.getenv("PETTYCASH_STORE_PASSWORD") ?: "android"
                keyAlias = System.getenv("PETTYCASH_KEY_ALIAS") ?: "androiddebugkey"
                keyPassword = System.getenv("PETTYCASH_KEY_PASSWORD") ?: "android"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            val releaseSigning = signingConfigs.getByName("release")
            signingConfig = if (releaseSigning.storeFile != null) {
                releaseSigning
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.maxHeapSize = "700m" }
        }
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("androidx.test:core-ktx:1.6.1")
    testImplementation(platform("androidx.compose:compose-bom:2024.09.03"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
