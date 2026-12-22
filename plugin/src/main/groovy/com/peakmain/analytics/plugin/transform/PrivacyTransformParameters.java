package com.peakmain.analytics.plugin.transform;

import com.android.build.api.instrumentation.InstrumentationParameters;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;

/**
 * Inputs of the privacy ASM class visitor. Every value is declared as a Gradle
 * input so instrumentation tasks stay cacheable and correct.
 */
public abstract class PrivacyTransformParameters implements InstrumentationParameters {
    @Input
    public abstract Property<String> getReplaceClass();

    @Input
    public abstract Property<Integer> getMethodStatus();

    @Input
    public abstract ListProperty<String> getWhiteList();

    @Input
    public abstract Property<String> getInterceptPackageName();

    @Input
    public abstract Property<Boolean> getEnableLog();

    @Input
    public abstract Property<Boolean> getDisableStackMapFrame();
}
