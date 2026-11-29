import com.arkivanov.gradle.bundle
import com.arkivanov.gradle.dependsOn
import com.arkivanov.gradle.setupBinaryCompatibilityValidator
import com.arkivanov.gradle.setupMultiplatform
import com.arkivanov.gradle.setupPublication
import com.arkivanov.gradle.setupSourceSets

plugins {
    id("kotlin-multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("com.arkivanov.gradle.setup")
    id("io.github.tjokinen.android-bcv-bridge") // See the root build.gradle.kts
}

setupMultiplatform()
setupPublication()
setupBinaryCompatibilityValidator()

kotlin {
    android {
        namespace = "com.arkivanov.essenty.lifecycle"
    }

    linuxArm64()

    setupSourceSets {
        val android by bundle()
        val itvos by bundle()

        (iosSet + tvosSet) dependsOn itvos
        itvos dependsOn common

        common.main.dependencies {
            implementation(project(":utils-internal"))
        }

        android.main.dependencies {
            implementation(deps.androidx.lifecycle.lifecycleCommonJava8)
            implementation(deps.androidx.lifecycle.lifecycleRuntime)
        }
    }
}
