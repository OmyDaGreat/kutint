import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

val user = project.property("user") as String
val dev = project.property("dev") as String
val mail = project.property("mail") as String
val devURL = project.property("devURL") as String
val repo = project.property("repo") as String
val g = project.property("g") as String
val artifact = project.property("artifact") as String
val v = project.property("v") as String
val inception = project.property("inception") as String

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.dokka)
}

group = g
version = v

kotlin {
    jvm()
    android {
        namespace = "xyz.malefic.kutint.material3"
        // Compose 1.13's Android artifacts require compiling against API 37.1.
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 23
        withHostTest {}
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(project(":library"))
            api(libs.compose.material3)
            implementation(libs.compose.animation)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.core)
        }
    }
}

composeCompiler {
    targetKotlinPlatforms.set(setOf(KotlinPlatformType.jvm, KotlinPlatformType.androidJvm, KotlinPlatformType.native))
}

mavenPublishing {
    publishToMavenCentral()

    signAllPublications()

    coordinates(g, "$artifact-material3", v)

    pom {
        name = "$repo-material3"
        description = "Material 3 integration for Kutint on Compose Multiplatform: ColorScheme sync, dynamic color, animated schemes, and Android system bars"
        inceptionYear = inception
        url = "https://github.com/$user/$repo"
        licenses {
            license {
                name = "MIT License"
                url = "https://mit.malefic.xyz"
            }
        }
        developers {
            developer {
                name = dev
                email = mail
                url = devURL
            }
        }
        scm {
            url = "https://github.com/$user/$repo"
            connection = "scm:git:git://github.com/$user/$repo.git"
            developerConnection = "scm:git:ssh://github.com/$user/$repo.git"
        }
    }
}

dokka {
    pluginsConfiguration.html {
        footerMessage.set("&copy; 2026 $dev <$mail>")
    }
}
