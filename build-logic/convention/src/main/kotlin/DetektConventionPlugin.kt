import com.example.nutrisport.convention.pluginId
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Code smell analysis. Rules are configured in config/detekt/detekt.yml, on top of the defaults.
 * Task: detekt. Formatting is left to ktlint.
 */
class DetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(pluginId("detekt"))

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig.set(true)
                config.setFrom(rootProject.file("config/detekt/detekt.yml"))
                // The default folders miss multiplatform source sets such as commonMain.
                source.setFrom("src")
            }
        }
    }
}
