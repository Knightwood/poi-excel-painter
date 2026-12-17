import com.vanniktech.maven.publish.*

plugins {
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.vanniktech.mavenPublish) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.jvm) apply false

}

fun org.gradle.api.Project.publishing(configure: Action<org.gradle.api.publish.PublishingExtension>): Unit =
    (this as org.gradle.api.plugins.ExtensionAware).extensions.configure("publishing", configure)

subprojects {
    afterEvaluate {
        if (project.plugins.hasPlugin("com.vanniktech.maven.publish")
            || project.plugins.hasPlugin("org.gradle.maven-publish")
        ) {
            val myMavenName = project.findProperty("my.maven.name") as String? ?: "MyLocalMaven"
            val myMavenUrl = project.findProperty("my.maven.url") as String? ?: "D:\\maven"
            publishing {
                repositories {
                    maven {
                        name = myMavenName
                        url = uri(myMavenUrl)
                    }
                }
            }
        } else {
            print("${project.name} no plugin com.vanniktech.maven.publish\n")
        }
    }
}


