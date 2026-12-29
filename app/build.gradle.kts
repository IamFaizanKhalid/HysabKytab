import java.util.Properties
import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("com.android.application")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}
val normalizedKeystoreProperties = keystoreProperties.entries.associate { (key, value) ->
    key.toString().lowercase().replace(Regex("[^a-z0-9]"), "") to value.toString().trim()
}
fun keystoreProperty(vararg names: String): String? =
    names.firstNotNullOfOrNull { name -> normalizedKeystoreProperties[name]?.takeIf { it.isNotBlank() } }

android {
    namespace = "com.iamfaizankhalid.hysabkytab"
    compileSdk = 33
    buildToolsVersion = "34.0.0"

    defaultConfig {
        applicationId = "com.iamfaizankhalid.hysabkytab"
        minSdk = 19
        targetSdk = 33
        versionCode = 3
        versionName = "1.0.2"
        multiDexEnabled = true
        vectorDrawables.useSupportLibrary = true
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                val storeFilePath = keystoreProperty("storefile", "keystorefile", "keystore", "store")
                val storePasswordValue = keystoreProperty("storepassword", "keystorepassword")
                val keyAliasValue = keystoreProperty("keyalias", "alias")
                val keyPasswordValue = keystoreProperty("keypassword", "keyaliaspassword", "aliaspassword") ?: storePasswordValue
                require(!storeFilePath.isNullOrBlank()) { "keystore.properties is missing storeFile" }
                require(!storePasswordValue.isNullOrBlank()) { "keystore.properties is missing storePassword" }
                require(!keyAliasValue.isNullOrBlank()) { "keystore.properties is missing keyAlias" }
                require(!keyPasswordValue.isNullOrBlank()) { "keystore.properties is missing keyPassword" }
                storeFile = rootProject.file(storeFilePath)
                storePassword = storePasswordValue
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            signingConfig = if (keystorePropertiesFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/*.kotlin_module"
            )
        }
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("src/main/AndroidManifest.xml")
            java.setSrcDirs(listOf("src/main/java"))
            res.setSrcDirs(listOf("src/main/res"))
            assets.setSrcDirs(listOf("src/main/assets"))
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.core:core:1.10.1")
    implementation("androidx.fragment:fragment:1.6.1")
    implementation("androidx.recyclerview:recyclerview:1.3.1")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.viewpager:viewpager:1.0.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.6.1")
    implementation("androidx.lifecycle:lifecycle-process:2.6.1")
    implementation("androidx.work:work-runtime:2.7.1")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("com.google.android.material:material:1.9.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.github.satyan:sugar:1.5")
    implementation("de.hdodenhof:circleimageview:3.1.0")
    implementation("com.github.clans:fab:1.6.4")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    implementation("net.sourceforge.jexcelapi:jxl:2.6.12")
    implementation("io.github.chaosleung:pinview:1.4.4")
    implementation("com.github.sundeepk:compact-calendar-view:3.0.0")
    implementation("io.reactivex.rxjava2:rxjava:2.2.21")
    implementation("io.reactivex.rxjava2:rxandroid:2.1.1")
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.20"))
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "10000", "-Xmaxwarns", "100"))
}
