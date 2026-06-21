import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
    id("com.google.gms.google-services") version "4.4.2" apply false
}

kotlin {
    jvmToolchain(21)
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    
    jvm {
    }
    
    js {
        browser()
    }
    
    /*@OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }*/
    
    androidLibrary {
       namespace = "org.wellnessbox.project.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
    
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation("com.google.firebase:firebase-auth-ktx")
            implementation("com.google.firebase:firebase-firestore-ktx")
            implementation(libs.compose.uiToolingPreview)
            implementation("io.coil-kt.coil3:coil-network-okhttp:3.2.0")
            implementation(libs.sqldelight.android)
            // Google Sign-In vía Credential Manager
            implementation("androidx.credentials:credentials:1.3.0")
            implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
            implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
            // Recordatorios de pausas
            implementation("androidx.work:work-runtime-ktx:2.9.1")
            implementation("androidx.core:core-ktx:1.13.1")
        }
        commonMain.dependencies {
            implementation("dev.gitlive:firebase-auth:2.4.0")
            implementation("dev.gitlive:firebase-firestore:2.4.0")
            implementation("dev.gitlive:firebase-common:2.4.0")
            implementation("io.coil-kt.coil3:coil-compose:3.2.0")
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.sqlite)
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
        }
    }
}

sqldelight {
    databases {
        create("WellnessDatabase") {
            packageName.set("org.wellnessbox.project.data.local")
        }
    }
}

dependencies {
    "androidMainImplementation"(platform("com.google.firebase:firebase-bom:33.0.0"))
    androidRuntimeClasspath(libs.compose.uiTooling)
}