buildscript {
    dependencies {
        constraints {
            // Build-tooling only (pulled in by the Android Gradle Plugin, not shipped in the APK).
            // Raise these to the first versions without known advisories; drop each pin once
            // AGP requires that version or newer itself.
            classpath("com.google.guava:guava:33.7.2-jre") {
                because("GHSA-xxph-c9ww-hj94")
            }
            classpath("org.apache.commons:commons-lang3:3.18.0") {
                because("GHSA-j288-q9x7-2f5v")
            }
            classpath("org.bitbucket.b_c:jose4j:0.9.6") {
                because("GHSA-3677-xxcr-wjqv")
            }
            classpath("org.bouncycastle:bcprov-jdk18on:1.85") {
                because("GHSA-9pwp-9qqc-pr26, GHSA-qp49-qgx5-5m26")
            }
            classpath("org.bouncycastle:bcpkix-jdk18on:1.85") {
                because("GHSA-wg6q-6289-32hp")
            }
            classpath("org.bouncycastle:bcutil-jdk18on:1.85") {
                because("must match bcprov/bcpkix")
            }
            classpath("org.jdom:jdom2:2.0.6.1") {
                because("GHSA-2363-cqg2-863c")
            }
        }
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
}
