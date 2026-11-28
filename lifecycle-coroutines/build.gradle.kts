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
        namespace = "com.arkivanov.essenty.lifecycle.coroutines"
    }

    linuxArm64()

    setupSourceSets {
        common.main.dependencies {
            implementation(project(":lifecycle"))
            implementation(deps.kotlinx.coroutinesCore)
        }

        common.test.dependencies {
            implementation(deps.kotlinx.coroutinesTest)
        }
    }
}
