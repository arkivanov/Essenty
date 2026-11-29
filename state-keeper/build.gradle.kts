import com.arkivanov.gradle.bundle
import com.arkivanov.gradle.dependsOn
import com.arkivanov.gradle.setupBinaryCompatibilityValidator
import com.arkivanov.gradle.setupMultiplatform
import com.arkivanov.gradle.setupPublication
import com.arkivanov.gradle.setupSourceSets

plugins {
    id("kotlin-multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("kotlinx-serialization")
    id("com.arkivanov.gradle.setup")
    id("io.github.tjokinen.android-bcv-bridge") // See the root build.gradle.kts
}

setupMultiplatform()
setupPublication()
setupBinaryCompatibilityValidator()

kotlin {
    android {
        namespace = "com.arkivanov.essenty.statekeeper"
    }

    linuxArm64()

    setupSourceSets {
        val java by bundle()
        val nonJava by bundle()
        val android by bundle()
        val nonAndroid by bundle()

        java dependsOn common
        javaSet dependsOn java
        nonJava dependsOn common
        (allSet - javaSet) dependsOn nonJava
        nonAndroid dependsOn common
        (allSet - android) dependsOn nonAndroid

        common.main.dependencies {
            implementation(project(":utils-internal"))
            api(deps.jetbrains.kotlinx.kotlinxSerializationCore)
            implementation(deps.androidx.lifecycle.lifecycleRuntime)
            implementation(deps.androidx.savedstate.savedstateKtx)
            implementation(deps.jetbrains.kotlinx.kotlinxSerializationJson)
        }

        android.test.dependencies {
            implementation(deps.robolectric.robolectric)
        }
    }
}
