import com.varabyte.kobweb.gradle.library.util.configAsKobwebLibrary
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

val user = project.property("user") as String
val dev = project.property("dev") as String
val mail = project.property("mail") as String
val devURL = project.property("devURL") as String
val repo = project.property("repo") as String
val g = project.property("g") as String
val artifact = project.property("artifact") as String
val v = project.property("v") as String
val desc = project.property("desc") as String
val inception = project.property("inception") as String

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kobweb.library)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.dokka)
}

group = g
version = v

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    configAsKobwebLibrary()
    jvm()
    android {
        namespace = "xyz.malefic.kutint"
        // Compose 1.13's Android artifacts require compiling against API 37.1.
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 23
        withHostTest {}
    }
    iosArm64()
    iosSimulatorArm64()

    // Default hierarchy plus a `compose` source set shared by every Compose Multiplatform target.
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("compose") {
                withJvm()
                // withAndroidTarget() only matches the legacy androidTarget(), not the AGP KMP library target.
                withCompilations { it.platformType == KotlinPlatformType.androidJvm }
                withIos()
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jsMain.dependencies {
            api(libs.compose.html.core)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk)
            implementation(libs.kermit)
        }
        getByName("composeMain").dependencies {
            api(libs.compose.ui.graphics)
            implementation(libs.compose.foundation)
        }
    }
}

composeCompiler {
    // The Kobweb plugin limits the Compose compiler to JS; Kutint's composables are shared across all targets.
    targetKotlinPlatforms.set(
        setOf(KotlinPlatformType.js, KotlinPlatformType.jvm, KotlinPlatformType.androidJvm, KotlinPlatformType.native),
    )
}

mavenPublishing {
    publishToMavenCentral()

    signAllPublications()

    coordinates(g, artifact, v)

    pom {
        name = repo
        description = desc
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

tasks.named("jsBrowserTest") {
    onlyIf { false }
}
