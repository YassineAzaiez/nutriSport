import com.example.nutrisport.convention.library
import com.example.nutrisport.convention.libs
import com.example.nutrisport.convention.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jlleitschuh.gradle.ktlint.KtlintExtension

/**
 * Code style checks. Works on any kind of module. Rules are configured in the root .editorconfig.
 * Tasks: ktlintCheck reports, ktlintFormat fixes what it can.
 */
class KtlintConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(pluginId("ktlint"))

            extensions.configure<KtlintExtension> {
                version.set(libs.findVersion("ktlint").get().requiredVersion)
                filter {
                    // Generated sources (resources, BuildConfig) are not ours to format.
                    exclude { it.file.invariantSeparatorsPath.contains("/build/") }
                }
            }

            dependencies {
                // Extra rules for Compose code, on top of the standard ktlint rules.
                "ktlintRuleset"(library("compose-rules-ktlint"))
            }
        }
    }
}
