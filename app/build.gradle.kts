plugins {
    alias(libs.plugins.android.application)
    // google-services.json을 읽어 Firebase 설정을 앱에 넣는다 (온라인 랭킹)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.sejin.watermelon"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.sejin.watermelon"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.jbox2d)
    // 온라인 랭킹 (Firestore). 버전은 BoM이 맞춰 준다.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
}
