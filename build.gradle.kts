plugins {
    java
    application
}

tasks.compileJava {
    options.release.set(21)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

// tag::repositories[]
repositories {
    maven { url = uri("https://maven.macrofocus.com/releases") }
    mavenCentral()

    maven("https://packages.jetbrains.team/maven/p/cmp/dev")

    google()
}
// end::repositories[]

// tag::attribute[]
// Picks the swing variants of the libraries of Macrofocus, which also have those of Compose, Android and the browser
val frameworkAttribute = Attribute.of("mkui", String::class.java)
configurations.all {
    attributes.attribute(frameworkAttribute, "swing")
}
// end::attribute[]

dependencies {
    val localDependencies = project.findProperty("localDependencies") as String?
    if(localDependencies != null && localDependencies.toBoolean()) {
        implementation(project(":macrofocus-common"))
        implementation(project(":molap"))
        implementation(project(":mkui"))
        implementation(project(":treemap"))
    } else {
        // tag::dependencies[]
        val macrofocusVersion = project.property("macrofocusVersion") as String
        implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
        implementation("org.molap:molap:$macrofocusVersion")
        implementation("org.mkui:mkui-swing:$macrofocusVersion")
        implementation("com.treemap:treemap-swing:$macrofocusVersion")
        // end::dependencies[]
    }
}

application {
    mainClass.set("Demo")
}

distributions {
    main {
//        distributionBaseName.set("someName")
        contents {
            from(".") {
                exclude(".gradle/**")
                exclude("build/**")
                // The application of an unzipped distribution, made again by the build
                exclude("bin/**", "lib/**")
            }
            // Gradle 9 normalizes the permissions in archives (0644): ./gradlew must stay executable
            filesMatching("**/gradlew") { permissions { unix("755") } }

//            from("TreeMap API for Java-Swing Developer Guide.pdf")

//            from("../treemap/build/dokka/html/") {
//                into("dokka")
//            }
        }
    }
}