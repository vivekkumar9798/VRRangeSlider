apply(plugin = "maven-publish")

group = providers.gradleProperty("vrsGroup").getOrElse("com.vr")
version = providers.gradleProperty("vrsVersion").getOrElse("1.2.0")

val moduleDescription = providers.gradleProperty("vrsDescription")
    .orElse(provider { project.description ?: "VRRangeSlider" })

afterEvaluate {
    configure<PublishingExtension> {
        publications {
            register<MavenPublication>("release") {
                from(components["release"])
                artifactId = project.name
                pom {
                    name.set(project.name)
                    description.set(moduleDescription)
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                }
            }
        }
    }
}
