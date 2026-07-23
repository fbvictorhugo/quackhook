import java.util.Properties

plugins {
    id("java-library")
    id("maven-publish")
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

val localProperties = loadLocalProperties()

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
    withSourcesJar()
}
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

fun getVersionName(): String {
    return System.getenv("PUBLISH_VERSION")
        ?: System.getProperty("PUBLISH_VERSION")
        ?: "0.1.0"
}

fun getArtifactId(): String {
    return "quackhook"
}

fun loadLocalProperties(): Properties {
    val properties = Properties()
    val localPropertiesFile = file("..\\local.properties")

    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { properties.load(it) }
    }
    return properties
}


afterEvaluate {
    publishing {
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/fbvictorhugo/quackhook")
                credentials {
                    username = localProperties.getProperty("gpr.usr")
                        ?: System.getenv("GPR_USR")
                                ?: System.getenv("GITHUB_ACTOR")
                                ?: error("\nGPR_USR/GITHUB_ACTOR not found !!!\n")
                    password = localProperties.getProperty("gpr.key")
                        ?: System.getenv("GPR_KEY")
                                ?: System.getenv("GITHUB_TOKEN")
                                ?: error("\nGPR_KEY/GITHUB_TOKEN not found !!!\n")
                }
            }
        }
        publications {
            create<MavenPublication>("release") {
                from(components["java"])

                groupId = "dev.fbvictorhugo"
                artifactId = getArtifactId()
                version = getVersionName()

                    pom {
                        name.set("QuackHook")
                        description.set("A simple library for hooking into Quack events")
                        url.set("https://github.com/fbvictorhugo/quackhook")

                        developers {
                            developer {
                                id.set("fbvictorhugo")
                                name.set("Victor Hugo")
                            }
                        }

                        scm {
                            url.set("https://github.com/fbvictorhugo/quackhook")
                        }
                    }
            }
        }
    }
}

dependencies {
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}