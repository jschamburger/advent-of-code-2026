plugins {
    kotlin("jvm") version "2.5.0"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}

dependencies {
    implementation("tools.aqua:z3-turnkey:5.3.3")
}