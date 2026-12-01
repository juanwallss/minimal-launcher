// Watch face (Watch Face Format): no code, just resources — res/raw/watchface.xml draws everything.
plugins { id("com.android.application") }

android {
    namespace = "com.jparedes.minimallauncher.watchface"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.jparedes.minimallauncher.watchface"
        minSdk = 33 // Wear OS 4: Watch Face Format v1
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }
    buildTypes { release { isMinifyEnabled = false } }
}
