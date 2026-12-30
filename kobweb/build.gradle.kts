import com.varabyte.kobweb.gradle.library.util.configAsKobwebLibrary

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
    alias(libs.plugins.kobweb.library)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.dokka)
}

group = g
version = v

kotlin {
    // Required: the Kobweb library plugin records this module's `CssStyle`s and `@InitSilk` functions in its
    // `META-INF/kobweb` metadata, which is how a consuming Kobweb app discovers and registers them.
    configAsKobwebLibrary()

    sourceSets {
        jsMain.dependencies {
            api(project(":library"))
            api(libs.kobweb.core)
            api(libs.kobweb.silk)
        }
        jsTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

mavenPublishing {
    publishToMavenCentral()

    signAllPublications()

    coordinates(g, "$artifact-kobweb", v)

    pom {
        name = "$repo-kobweb"
        description = "Kobweb and Silk integration for Kutint: global palette CSS variables, Silk palette sync, and ready-made CssStyles"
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
