import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.Component
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaBasePlugin
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.dsl.ReturnValueCheckerMode
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

@Suppress("Unused")
class KotlinLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            apply(plugin = versionCatalog.findPluginIdByAlias("fibelatti-spotless"))

            configureKotlinCompilerOptions()
            configureKotlinExplicitApi()
            configureTestOptions()
        }
    }

    private fun Project.configureKotlinExplicitApi() {
        extensions.getByType<KotlinProjectExtension>().apply {
            explicitApi()
        }
    }

    private fun Project.configureTestOptions() {
        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }

        if (plugins.hasPlugin(versionCatalog.findPluginIdByAlias("kotlin.multiplatform"))) {
            tasks.register("test") {
                group = JavaBasePlugin.VERIFICATION_GROUP
                dependsOn("jvmTest")
            }
        }
    }
}

@OptIn(ExperimentalKotlinGradlePluginApi::class)
internal fun Project.configureKotlinCompilerOptions() {
    val optIn = "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi"

    val extension = extensions.getByType<KotlinProjectExtension>()

    extension.returnValueCheckerMode.set(ReturnValueCheckerMode.Full)
    extension.returnValueCheckerModeForTests.set(ReturnValueCheckerMode.Disabled)

    when (extension) {
        is KotlinMultiplatformExtension -> extension.compilerOptions { freeCompilerArgs.add(optIn) }
        is KotlinAndroidProjectExtension -> {
            extension.compilerOptions { freeCompilerArgs.add(optIn) }
            configureAndroidReturnValueCheckerMode(extension)
        }

        else -> error("Unsupported Kotlin extension: ${extension::class.qualifiedName}")
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(javaVersion.toString()))
            allWarningsAsErrors.set(true)
        }
    }
}

/**
 * Applies the Kotlin extension's return value checker modes to the compile tasks of Android components.
 *
 * The Kotlin Gradle Plugin only applies these modes to the compilations it creates, which excludes the ones
 * registered by AGP's built-in Kotlin support. Every component nested in a variant (unit tests, instrumented
 * tests and test fixtures) is considered test code.
 */
@OptIn(ExperimentalKotlinGradlePluginApi::class)
@Suppress("UnstableApiUsage")
private fun Project.configureAndroidReturnValueCheckerMode(extension: KotlinProjectExtension) {
    val mainMode = extension.returnValueCheckerMode
    val testMode = extension.returnValueCheckerModeForTests.orElse(mainMode)

    extensions.getByType(AndroidComponentsExtension::class.java).onVariants { variant ->
        val componentModes = listOf(variant to mainMode) + variant.nestedComponents.map { it to testMode }

        for ((component: Component, mode: Provider<ReturnValueCheckerMode>) in componentModes) {
            val taskName: String = component.computeTaskName("compile", "Kotlin")

            tasks.withType<KotlinCompile>()
                .named { it == taskName }
                .configureEach { returnValueCheckerMode.set(mode) }
        }
    }
}
