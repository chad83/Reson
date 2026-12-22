plugins {
    id("com.android.application")
    id("androidx.room")
    id("org.jetbrains.kotlin.plugin.compose")
}

room {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.reson.player"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.reson.player"
        minSdk = 29
        targetSdk = 37
        versionCode = 15
        versionName = "0.7.5"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    providers.gradleProperty("resonDebugKeystore").orNull?.let { path ->
        val keystore = file(path)
        require(keystore.isFile) { "Reson debug keystore does not exist: ${keystore.path}" }
        signingConfigs.getByName("debug").storeFile = keystore
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.fragment:fragment:1.8.9")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    annotationProcessor("androidx.room:room-compiler:2.8.5")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-session:1.11.1")
    implementation("androidx.media3:media3-cast:1.11.1")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("com.hierynomus:smbj:0.15.0")
    implementation("com.rapid7.client:dcerpc:0.12.13")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("junit:junit:4.13.2")
}
