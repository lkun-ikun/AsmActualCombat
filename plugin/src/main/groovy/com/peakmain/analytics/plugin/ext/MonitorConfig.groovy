package com.peakmain.analytics.plugin.ext

import com.peakmain.analytics.plugin.utils.MethodFieldUtils

/**
 * author: Peakmain
 * createTime: 2022/3/29
 */
class MonitorConfig {

    /**
     * The replacement class used when no other class is configured. It is also
     * kept as the default for the worker-side MonitorConfig.
     */
    public static final String DEFAULT_REPLACE_CLASS =
            "com/xhl/basecomponent/util/PrivacyReplaceMethodUtils"

    /**
     * The replacement class configured through monitorPlugin.replaceClass.
     * The plugin passes this value to the ASM factory through instrumentation
     * parameters, so it no longer relies on a static field being shared between
     * the Gradle daemon and instrumentation workers.
     */
    public String replaceClass = DEFAULT_REPLACE_CLASS

    public boolean disableMultiThreadBuild = false
    public boolean isIncremental = false
    public ArrayList<String> whiteList = []
    public boolean isInterceptNetworks = true

    /**
     * 1 means method body/call replacement is enabled, other values are normal.
     */
    public int methodStatus = 0
    public boolean enableLog

    private MethodFieldUtils.StatusEnum statusEnum = MethodFieldUtils.StatusEnum.METHOD_STATE_NORMAL

    private final HashSet<String> special = [
            'com.peakmain.sdk.utils.SensorsDataUtils',
            'androidx.core.app.NotificationManagerCompat',
            'android.support.v4.app.NotificationManagerCompat'
    ]
    HashSet<String> exceptSet = new HashSet<>()

    public boolean disableStackMapFrame = true
    public String interceptPackageName = ""

    void convertConfig() {
        for (String value : special) {
            value = value.replace(".", "/")
            exceptSet.add(value)
        }
        for (int i = 0; i < whiteList.size(); i++) {
            whiteList.set(i, whiteList.get(i).replace(".", "/"))
        }
        if (methodStatus == MethodFieldUtils.StatusEnum.METHOD_STATE_REPLACE.value) {
            statusEnum = MethodFieldUtils.StatusEnum.METHOD_STATE_REPLACE
        } else {
            statusEnum = MethodFieldUtils.StatusEnum.METHOD_STATE_NORMAL
        }
        if (interceptPackageName != null && !interceptPackageName.isEmpty()) {
            interceptPackageName = interceptPackageName.replace(".", ",")
        }
    }

    MethodFieldUtils.StatusEnum getStatusEnum() {
        return statusEnum
    }

    void reset() {
        whiteList.clear()
    }

    @Override
    String toString() {
        return "MonitorPlugin:\n[\n\t是否开启多线程编译:${!disableMultiThreadBuild},\n" +
                "\t是否开启增量更新:${!isIncremental},\n\t白名单是:${listToString(whiteList)}\n]"
    }

    static String listToString(ArrayList<String> value) {
        Iterator<String> it = value.iterator()
        if (!it.hasNext()) {
            return "[]"
        }

        StringBuilder sb = new StringBuilder()
        sb.append('\n\t[\n')
        for (; ;) {
            String e = it.next()
            sb.append("\t\t").append(e)
            if (!it.hasNext()) {
                return sb.append('\n\t]').toString()
            }
            sb.append(',\n').append(' ')
        }
    }
}
