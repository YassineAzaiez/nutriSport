import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import com.example.nutrisport.convention.library
import com.example.nutrisport.convention.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class CmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(pluginId("convention-kmp-library"))
            pluginManager.apply(pluginId("composeMultiplatform"))
            pluginManager.apply(pluginId("composeCompiler"))

            extensions.configure<KotlinMultiplatformExtension> {
                extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
                    androidResources.enable = true
                }
            }

            dependencies {
                // KMP libraries have no debug variant, so previews need tooling on the runtime classpath.
                "androidRuntimeClasspath"(library("compose-ui-tooling"))
            }
        }
    }
}
