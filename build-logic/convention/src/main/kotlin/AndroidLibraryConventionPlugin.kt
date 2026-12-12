import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.getByType

@Suppress("Unused")
class AndroidLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            apply(plugin = versionCatalog.findPluginIdByAlias("android-library"))
            apply(plugin = versionCatalog.findPluginIdByAlias("fibelatti-android-base"))
            apply(plugin = versionCatalog.findPluginIdByAlias("fibelatti-kotlin-library"))

            configureBuildTypes()
        }
    }

    /**
     * Disables the debug build type, building only the release variant.
     *
     * The app's debug variant falls back to the release variant of its library dependencies.
     */
    private fun Project.configureBuildTypes() {
        extensions.getByType<LibraryExtension>().apply {
            testBuildType = "release"
        }

        extensions.getByType<LibraryAndroidComponentsExtension>().apply {
            beforeVariants(selector().withBuildType("debug")) { builder ->
                builder.enable = false
            }
        }
    }
}
