package com.peakmain.analytics.plugin

import com.android.build.api.instrumentation.FramesComputationMode
import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.AndroidComponentsExtension
import com.peakmain.analytics.plugin.ext.MonitorConfig
import com.peakmain.analytics.plugin.transform.PrivacyClassVisitorFactory
import com.peakmain.analytics.plugin.transform.PrivacyTransformParameters
import com.peakmain.analytics.plugin.utils.log.Logger
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * AGP 8+ entry point.
 *
 * The old AGP Transform API (AppExtension.registerTransform) was removed in
 * AGP 8. The plugin now registers an AsmClassVisitorFactory through the
 * Android Components variant API, while keeping the existing monitorPlugin
 * DSL and configurable replacement class.
 */
class PeakmainPlugin implements Plugin<Project> {
    @Override
    void apply(Project project) {
        MonitorConfig extension = project.extensions.create('monitorPlugin', MonitorConfig)

        boolean disablePlugin = false
        Properties properties = new Properties()
        if (project.rootProject.file('gradle.properties').exists()) {
            properties.load(project.rootProject.file('gradle.properties').newDataInputStream())
            disablePlugin = Boolean.parseBoolean(
                    properties.getProperty('monitorPlugin.disableAppPlugin', 'false'))
        }

        if (disablePlugin) {
            println('------------您已关闭了埋点插件-------------')
            return
        }

        Logger.printPluginStart()

        def androidComponents = project.extensions.findByType(AndroidComponentsExtension)
        if (androidComponents == null) {
            println('PeakmainPlugin: AndroidComponentsExtension not found, privacy ASM is skipped.')
            return
        }

        boolean isApplication = project.plugins.hasPlugin('com.android.application')
        InstrumentationScope scope = isApplication
                ? InstrumentationScope.ALL
                : InstrumentationScope.PROJECT

        androidComponents.onVariants(androidComponents.selector().all()) { variant ->
            extension.convertConfig()

            variant.instrumentation.transformClassesWith(
                    PrivacyClassVisitorFactory.class,
                    scope
            ) { PrivacyTransformParameters params ->
                params.replaceClass.set(extension.replaceClass)
                params.methodStatus.set(extension.methodStatus)
                params.whiteList.set(extension.whiteList)
                params.interceptPackageName.set(extension.interceptPackageName ?: '')
                params.enableLog.set(extension.enableLog)
                params.disableStackMapFrame.set(extension.disableStackMapFrame)
            }

            // The instrumentation rewrites invoke instructions. Recompute frames for
            // instrumented classes and let AGP resolve the class hierarchy instead of
            // the old custom ClassWriter/ClasspathClassIndex stack.
            variant.instrumentation.setAsmFramesComputationMode(
                    FramesComputationMode.COMPUTE_FRAMES_FOR_INSTRUMENTED_CLASSES
            )
        }
    }
}
