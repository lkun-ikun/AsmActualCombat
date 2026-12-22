package com.peakmain.analytics.plugin.transform

/**
 * Decides which classes are visited by the privacy ASM instrumentation.
 *
 * Class names passed by the Android Components instrumentation API are fully
 * qualified dotted names (for example com.xhl.app.MainActivity), without the
 * .class suffix. Keep the old package filters and the explicit special-case
 * allow list, but match the generated R/BuildConfig classes against that
 * dotted form.
 */
class MonitorAnalyticsTransform {

    private static final Set<String> exclude = new HashSet<>(['com.peakmain.sdk',
                                                             'android.support',
                                                             'androidx',
                                                             'com.google.android',
                                                             'com.bumptech.glide',
                                                             'com.tencent.tinker'])

    private static final Set<String> special = [
            'android.support.design.widget.TabLayout$ViewPagerOnTabSelectedListener',
            'com.google.android.material.tabs.TabLayout$ViewPagerOnTabSelectedListener',
            'android.support.v7.app.ActionBarDrawerToggle',
            'androidx.appcompat.app.ActionBarDrawerToggle',
            'androidx.fragment.app.FragmentActivity',
            'androidx.core.app.NotificationManagerCompat',
            'androidx.core.app.ComponentActivity',
            'android.support.v4.app.NotificationManagerCompat',
            'android.support.v4.app.SupportActivity',
            'cn.jpush.android.service.PluginMeizuPlatformsReceiver',
            'androidx.appcompat.widget.ActionMenuPresenter$OverflowMenuButton',
            'android.widget.ActionMenuPresenter$OverflowMenuButton',
            'android.support.v7.widget.ActionMenuPresenter$OverflowMenuButton'
    ]

    static boolean isShouldModify(String className) {
        if (className == null || className.isEmpty()) {
            return false
        }
        // The caller should pass a dotted class name. Also tolerate a .class
        // suffix so the filter remains usable from older tooling/tests.
        String name = className.endsWith('.class')
                ? className.substring(0, className.length() - '.class'.length())
                : className
        if (isAndroidGenerated(name)) {
            return false
        }
        for (String prefix : special) {
            if (name.startsWith(prefix)) {
                return true
            }
        }
        if (isLeanback(name)) {
            return true
        }
        for (String prefix : exclude) {
            if (name.startsWith(prefix)) {
                return false
            }
        }
        return true
    }

    private static boolean isLeanback(String className) {
        return className.startsWith('android.support.v17.leanback') ||
                className.startsWith('androidx.leanback')
    }

    private static boolean isAndroidGenerated(String className) {
        return className.endsWith('.R') ||
                className.endsWith('.R2') ||
                className.endsWith('.BuildConfig') ||
                className.contains('.R$') ||
                className.contains('.R2$')
    }
}
