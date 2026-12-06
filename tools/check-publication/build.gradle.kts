import com.arkivanov.gradle.setupMultiplatform
import com.arkivanov.gradle.setupSourceSets
import java.util.Base64

plugins {
    id("kotlin-multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("com.arkivanov.gradle.setup")
}

setupMultiplatform()

val sonatypeUserName =
    System.getenv("SONATYPE_USER_NAME")?.takeUnless(String::isBlank) ?: error("SONATYPE_USER_NAME is not set")

val sonatypePassword =
    System.getenv("SONATYPE_PASSWORD")?.takeUnless(String::isBlank) ?: error("SONATYPE_PASSWORD is not set")

val sonatypeToken: String =
    Base64.getEncoder().encodeToString("$sonatypeUserName:$sonatypePassword".toByteArray(Charsets.UTF_8))

val deploymentId = System.getenv("CENTRAL_DEPLOYMENT_ID")?.takeUnless(String::isBlank)

// Prefer the deployment-specific download URL when the ID is known. The generic
// /deployments/download/ endpoint can time out when several validated deployments
// exist for the same coordinates.
val deploymentsUrl =
    if (deploymentId != null) {
        "https://central.sonatype.com/api/v1/publisher/deployment/$deploymentId/download/"
    } else {
        "https://central.sonatype.com/api/v1/publisher/deployments/download/"
    }

if (deploymentId != null) {
    logger.lifecycle("Resolving publications from Central Portal deployment $deploymentId")
}

repositories {
    maven(deploymentsUrl) {
        name = "deployments"
        credentials(HttpHeaderCredentials::class) {
            name = "Authorization"
            value = "Bearer $sonatypeToken"
        }
        authentication {
            create<HttpHeaderAuthentication>("header")
        }
    }
}

kotlin {
    android {
        namespace = "com.arkivanov.essenty.tools.checkpublication"
    }

    setupSourceSets {
        common.main.dependencies {
            val version = deps.versions.essenty.get()
            implementation("com.arkivanov.essenty:lifecycle:$version")
            implementation("com.arkivanov.essenty:lifecycle-reaktive:$version")
            implementation("com.arkivanov.essenty:navigation-event:$version")
            implementation("com.arkivanov.essenty:state-keeper:$version")
            implementation("com.arkivanov.essenty:view-model:$version")
        }
    }
}
