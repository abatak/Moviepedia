import com.android.build.gradle.internal.dsl.NdkOptions
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

hilt {
    enableAggregatingTask = true
}

composeCompiler {
    includeComposeMappingFile = false
}



android {
    namespace = "com.batakantonio.moviepedia"
    compileSdk = 36
    ndkVersion = "29.0.14206865"

    defaultConfig {

        applicationId = "com.batakantonio.moviepedia"
        minSdk = 24
        targetSdk = 36
        versionCode = 28
        versionName = "3.6"

        testInstrumentationRunner = "com.batakantonio.moviepedia.CustomTestRunner"
    }

    val localProperties = Properties()
    val localPropertiesFile = File(rootDir, "secret.properties")
        if (localPropertiesFile.exists() && localPropertiesFile.isFile) {
            localPropertiesFile.inputStream().use {
                localProperties.load(it)
            }
        }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true

            ndk {
                debugSymbolLevel = "FULL"
            }

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            buildConfigField("String", "TMDB_API_KEY", localProperties.getProperty("TMDB_API_KEY"))

        }
        debug {
            buildConfigField("String", "TMDB_API_KEY", localProperties.getProperty("TMDB_API_KEY"))
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true // Add this
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlin {
        compilerOptions {
            languageVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_3
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    tasks.withType<JavaCompile>().configureEach {
        options.isDeprecation = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.slf4j.api)


    // Ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation.jvm)
    implementation(libs.ktor.client.logging)
    implementation(libs.androidx.multidex)
    implementation(libs.androidx.navigation.common.ktx)
    implementation(libs.androidx.databinding.adapters)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.ktor.server.test.host)


    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)


    // Navigation 3
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.material3.adaptive.navigation3)


    // Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    //  Kotlin Extensions and Coroutines support for Room
    implementation(libs.androidx.room.ktx)

    // Test helpers
    testImplementation(libs.androidx.room.testing)
    androidTestImplementation (libs.kotlinx.coroutines.test)
    androidTestImplementation (libs.androidx.core.testing)

    // API desugaring
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // Dagger-Hilt
    implementation(libs.hilt.android)
    implementation(libs.androidx.material3)
    ksp(libs.hilt.android.compiler)
    ksp(libs.kotlin.metadata.jvm)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    // For instrumentation tests
    androidTestImplementation  (libs.hilt.android.testing)
    kspAndroidTest (libs.hilt.android.compiler)

    // For local unit tests
    testImplementation (libs.hilt.android.testing)

    // Coroutine Flow
    implementation(libs.kotlinx.coroutines.android)

    // Serialization
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.ktor.serialization.kotlinx.json.jvm)

    //Mockito
    implementation(libs.mockito.core)
    testImplementation(libs.mockito.inline)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

tasks.withType<Test>().configureEach {
    // Allow Byte Buddy / Mockito agent
    jvmArgs("-XX:+EnableDynamicAgentLoading", "-Xshare:off")

    // Optional: better test output
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}