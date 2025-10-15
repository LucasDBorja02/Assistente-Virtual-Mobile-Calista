plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt") // 👈 necessário para o room-compiler
}

android {
    namespace = "com.radium.calista"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.radium.calista"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // Retrofit para chamadas HTTP
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // OkHttp (cliente HTTP)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Coroutines (para chamadas assíncronas)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Fontes Google para Compose
    implementation("androidx.compose.ui:ui-text-google-fonts:1.7.5")

    // Accompanist para status/navigation bar
    implementation("com.google.accompanist:accompanist-systemuicontroller:0.34.0")

    // Material Components
    implementation("com.google.android.material:material:1.12.0")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Ícones extras para Compose
    implementation("androidx.compose.material:material-icons-extended:1.6.8")

    // WorkManager (notificações agendadas)
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // ThreeTenABP (datas compatíveis com API < 26)
    implementation("com.jakewharton.threetenabp:threetenabp:1.4.6")

    // 📌 Room (persistência local)
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // Compose + LiveData integration
    implementation("androidx.compose.runtime:runtime-livedata:1.6.8")

    implementation("io.github.boguszpawlowski.composecalendar:composecalendar:1.2.0")
    // 👇 obrigatório para suportar java.time em minSdk < 26
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    implementation("io.coil-kt:coil-compose:2.6.0")

    implementation("com.jakewharton.threetenabp:threetenabp:1.4.7")

    implementation("io.coil-kt:coil-compose:2.6.0")

    // MPAndroidChart para gráficos
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    // iText para gerar PDF
    implementation("com.itextpdf:itextg:5.5.10")

    implementation("androidx.work:work-runtime-ktx:2.9.0")



    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
