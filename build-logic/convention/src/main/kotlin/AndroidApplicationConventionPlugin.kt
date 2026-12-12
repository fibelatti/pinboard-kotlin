import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.getByType

@Suppress("Unused")
class AndroidApplicationConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            apply(plugin = versionCatalog.findPluginIdByAlias("android-application"))
            apply(plugin = versionCatalog.findPluginIdByAlias("fibelatti-android-base"))
            apply(plugin = versionCatalog.findPluginIdByAlias("fibelatti-android-compose"))
            apply(plugin = versionCatalog.findPluginIdByAlias("fibelatti-spotless"))

            configureKotlinCompilerOptions()
            configureBuildTypes()
        }
    }

    /**
     * Makes the debug build type consume the release variant of library modules, which don't build a debug variant.
     */
    private fun Project.configureBuildTypes() {
        extensions.getByType<ApplicationExtension>().apply {
            buildTypes.getByName("debug") {
                matchingFallbacks += "release"
            }
        }
    }
}
