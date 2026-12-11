import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.4.0"
    id("org.jetbrains.intellij.platform")   // version managed by settings.gradle.kts
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation("junit:junit:4.13.2")

    intellijPlatform {
        // Use locally installed Android Studio — no network download needed
        local(providers.gradleProperty("androidStudioPath").getOrElse("/Applications/Android Studio Preview.app"))

        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.kotlin")
        bundledPlugin("org.jetbrains.plugins.terminal")
        // Android 插件仅作为 plugin.xml 中的运行时依赖，源码未引用其 API。

        testFramework(TestFrameworkType.Platform)
        zipSigner()
    }
}

intellijPlatform {
    pluginConfiguration {
        id = providers.gradleProperty("pluginId").get()
        name = providers.gradleProperty("pluginName").get()
        version = providers.gradleProperty("pluginVersion").get()

        description = providers.fileContents(
            layout.projectDirectory.file("DESCRIPTION.md")
        ).asText

        changeNotes = providers.fileContents(
            layout.projectDirectory.file("CHANGELOG.md")
        ).asText

        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild").get()
            untilBuild = provider { null }
        }

        vendor {
            name = providers.gradleProperty("pluginVendorName").get()
            url  = providers.gradleProperty("pluginVendorUrl").get()
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey        = providers.environmentVariable("PRIVATE_KEY")
        password          = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
        channels = providers.gradleProperty("pluginVersion").map { ver ->
            listOf(ver.substringAfter('-', "").substringBefore('.').ifEmpty { "default" })
        }
    }
}

tasks {
    buildSearchableOptions {
        enabled = false
    }
    wrapper {
        gradleVersion = "9.5.0"
        networkTimeout = 60_000
    }
}
