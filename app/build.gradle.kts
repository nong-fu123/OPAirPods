import java.util.Properties
plugins { id("com.android.application") }
val signingProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}
fun signingValue(key: String): String? = signingProperties.getProperty(key) ?: System.getenv(key)
val releaseKeystore = signingValue("KEYSTORE_PATH")?.let { rootProject.file(it) }?.takeIf { it.isFile }
if (releaseKeystore == null) logger.warn("未找到可用的签名配置（KEYSTORE_PATH），本次构建将回退到 Gradle 默认签名。")
android {
    namespace = "com.tlsu.pods"
    // ColorOS 16 基于 Android 16 / API 36；compileSdk 保留 37，min/target 降至 36。
    compileSdk = 37
    ndkVersion = "29.0.14206865"
    defaultConfig {
        applicationId = "com.tlsu.pods"
        minSdk = 36
        targetSdk = 36
        versionCode = 100
        versionName = "1.0.0-cos16"
        testInstrumentationRunner = "com.tlsu.pods.DeviceSmoke"
        ndk { abiFilters += "arm64-v8a" }
        externalNativeBuild { cmake { cppFlags += "-std=c++20" } }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    val releaseSigning = releaseKeystore?.let { keystore ->
        signingConfigs.create("release") {
            storeFile = keystore
            storePassword = signingValue("KEYSTORE_PASS")
            keyAlias = signingValue("KEY_ALIAS")
            keyPassword = signingValue("KEY_PASSWORD")
            enableV3Signing = true
        }
    }
    buildTypes {
        debug { if (releaseSigning != null) signingConfig = releaseSigning }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (releaseSigning != null) signingConfig = releaseSigning
        }
    }
    packaging {
        jniLibs { useLegacyPackaging = true }
        resources { excludes += setOf("/META-INF/*.kotlin_module", "/META-INF/{AL2.0,LGPL2.1}") }
    }
    externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
}
dependencies {
    compileOnly("io.github.libxposed:api:102.0.0")
    implementation("org.luckypray:dexkit:2.3.0")
    testImplementation("junit:junit:4.13.2")
}
