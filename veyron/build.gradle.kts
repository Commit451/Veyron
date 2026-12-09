import com.vanniktech.maven.publish.AndroidSingleVariantLibrary
import com.vanniktech.maven.publish.SonatypeHost

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.vanniktech.maven.publish)
}

group = findProperty("GROUP") as String
version = findProperty("VERSION_NAME") as String

android {
    namespace = "com.commit451.veyron"
    compileSdk = 37

    defaultConfig {
        minSdk = 21
        consumerProguardFiles("consumer-shrinker-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/license.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/notice.txt",
                "META-INF/ASL2.0",
            )
        }
    }

    lint {
        disable += "DuplicatePlatformClasses"
    }
}

dependencies {
    // Beware of updating the next 3 deps. Can cause weird
    // build issues due to the Apache HTTP client
    api(libs.google.http.client.gson)
    api(libs.google.api.client.android) {
        exclude(group = "org.apache.httpcomponents")
    }
    api(libs.google.api.services.drive) {
        exclude(group = "org.apache.httpcomponents")
    }

    api(libs.moshi)
    api(libs.okyo)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}

mavenPublishing {
    configure(AndroidSingleVariantLibrary("release", true, true))
    coordinates("com.commit451.veyron", "veyron", version.toString())
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL)
    if (System.getenv("RELEASE_SIGNING_ENABLED") == "true") {
        signAllPublications()
    }
}
