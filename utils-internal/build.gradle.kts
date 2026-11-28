import com.arkivanov.gradle.setupMultiplatform
import com.arkivanov.gradle.setupPublication

plugins {
    id("kotlin-multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("com.arkivanov.gradle.setup")
}

setupMultiplatform()
setupPublication()

kotlin {
    android {
        namespace = "com.arkivanov.essenty.utils.internal"
    }

    linuxArm64()
}
