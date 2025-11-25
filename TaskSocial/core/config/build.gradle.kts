plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.tasksocial.core.config"
    compileSdk = 34

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"aitaskassistant-5154f\"")
        buildConfigField("String", "FIREBASE_PROJECT_NUMBER", "\"798445776533\"")
        buildConfigField("String", "FIREBASE_API_KEY", "\"AIzaSyC136lNkvVyJPsYjNjo8svP0Sv-0Pol9Ck\"")
        buildConfigField("String", "FIREBASE_APP_ID", "\"1:798445776533:android:438c5419370ab05625f59c\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.8.0")
    
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
