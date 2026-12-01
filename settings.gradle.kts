pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "MinimalLauncher"
include(":app")
// the watch face (Watch Face Format) lives only on the owner's Mac, outside the repo
if (file("watchface").exists()) include(":watchface")
