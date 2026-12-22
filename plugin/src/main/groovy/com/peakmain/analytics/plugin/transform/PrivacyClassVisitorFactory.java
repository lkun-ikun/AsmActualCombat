package com.peakmain.analytics.plugin.transform;

import com.android.build.api.instrumentation.AsmClassVisitorFactory;
import com.android.build.api.instrumentation.ClassContext;
import com.android.build.api.instrumentation.ClassData;
import com.peakmain.analytics.plugin.ext.MonitorConfig;
import com.peakmain.analytics.plugin.utils.MethodFieldUtils;
import com.peakmain.analytics.plugin.visitor.PeakmainVisitor;
import org.objectweb.asm.ClassVisitor;

import java.util.ArrayList;

/**
 * AGP 8 AsmClassVisitorFactory replacement for the removed Transform API.
 *
 * <p>This class is intentionally written in Java. A Groovy implementation of
 * the factory carrying Gradle-managed Properties failed Gradle's worker input
 * isolation with NotSerializableException: DefaultProperty. A plain Java
 * factory is handled correctly by the Android Components instrumentation
 * pipeline, while the bytecode rewriting itself remains in the existing
 * Groovy visitors.</p>
 *
 * <p>AGP computes stack frames for instrumented classes (configured by
 * PeakmainPlugin), so the old Transform-specific ClassWriter and
 * ClasspathClassIndex are no longer needed.</p>
 */
public abstract class PrivacyClassVisitorFactory
        implements AsmClassVisitorFactory<PrivacyTransformParameters> {

    @Override
    public boolean isInstrumentable(ClassData classData) {
        return MonitorAnalyticsTransform.isShouldModify(classData.getClassName());
    }

    @Override
    public ClassVisitor createClassVisitor(ClassContext classContext,
                                           ClassVisitor nextClassVisitor) {
        PrivacyTransformParameters params = getParameters().get();

        String replaceClass = params.getReplaceClass().get();
        MethodFieldUtils.NEW_METHOD_OWNER = replaceClass;

        MonitorConfig config = new MonitorConfig();
        config.replaceClass = replaceClass;
        config.whiteList = new ArrayList<>(params.getWhiteList().get());
        config.methodStatus = params.getMethodStatus().get();
        config.interceptPackageName = params.getInterceptPackageName().get();
        config.enableLog = params.getEnableLog().get();
        config.disableStackMapFrame = params.getDisableStackMapFrame().get();
        config.convertConfig();

        return new PeakmainVisitor(nextClassVisitor, config);
    }
}
