package com.hyperredial

import android.content.Context

/**
 * 所有"从 APK 逆向出来"的常量集中在这里。
 *
 * 全部数值来自对设备上 com.android.contacts 18.30.00.55 (HyperOS OS4.0 / Android 17)
 * 的 MIUIContactsT.apk 反编译结果，详见 docs/FINDINGS.md。
 * App 升级后这些 class/method 名可能变化——每一处使用都有空值保护，不会导致崩溃。
 */
object Targets {

    const val TAG = "HyperRedial"

    /** Xposed 模块自身包名 */
    const val MODULE_PACKAGE = "com.hyperredial"

    /** 目标：小米/红米电话 App */
    const val HOST_PACKAGE = "com.android.contacts"

    // ---------------------------------------------------------------- 类名

    const val CLS_DIALER_CALL_VH =
        "com.android.contacts.dialer.list.VH.DialerCallVH"

    const val CLS_BASE_VH =
        "com.android.contacts.widget.recyclerView.BaseVH"

    const val CLS_DIALER_RECYCLER_ADAPTER =
        "com.android.contacts.dialer.list.DialerRecyclerAdapter"

    /**
     * 内部类。Kotlin 里字符串的 "$" 不能用反斜杠转义（那会得到字面反斜杠，
     * 导致类名变成 "A\$B" 而永远找不到），用 \u0024 最稳妥。
     */
    const val CLS_ON_ITEM_VIEW_CLICKED_LISTENER =
        "com.android.contacts.dialer.list.DialerRecyclerAdapter\u0024OnItemViewClickedListener"

    const val CLS_DIALER_ITEM_VM =
        "com.android.contacts.dialer.list.DialerItemVM"

    /** s0 的第三个参数类型，用于精确匹配绑定方法签名。 */
    const val CLS_DIALER_UI_SETTINGS =
        "com.android.contacts.dialer.list.DialerUISettings"

    const val CLS_DIALER_VH_UTIL =
        "com.android.contacts.dialer.list.DialerVHUtil"

    const val CLS_DIALER_LIST_ITEM_SECONDARY_ACTION =
        "com.android.contacts.calllog.DialerListItemSecondaryAction"

    // ------------------------------------------------------- 资源 id（视图）

    /**
     * 通话记录行右侧"详情"按钮的容器。
     *
     * ⚠️ 真机实测（Xiaomi 17 / HyperOS 4.0）修正了最初的判断：
     *   点【整行】      -> 直接拨号        （这是要改掉的行为）
     *   点【右侧按钮】  -> 打开详情页（SubActivity，desc="通话记录详情"）
     *
     * 也就是说这个按钮**原本就是详情按钮**，不是回拨按钮。方案因此改为：
     *   - 整行点击  -> 改成打开详情
     *   - 右侧按钮  -> 保持原样（继续打开详情）
     *
     * 这个 id 仍然有用：用它把按钮 View 实例**在运行时捕获**下来，
     * 从而不依赖任何资源名（本 APK 的资源名被混淆，arsc 解析不可靠）。
     */
    const val ID_DETAIL_BUTTON = 0x7f0a04e0

    /**
     * 按钮图标。同一个控件在通话记录页是"详情"图标。
     * 保留常量以备需要替换图标时使用。
     */
    const val ID_DETAIL_BUTTON_ICON = 0x7f0a04df

    /**
     * 整行容器 id（DialerCallVH.<init> 里 findViewbyId(0x7f0a016d) -> 字段 D）。
     * 仅作为识别"这是通话记录行"的辅助信号。
     */
    const val ID_ROW_CONTAINER = 0x7f0a016d

    // ---------------------------------------------- 运行时识别（不依赖资源名）

    /**
     * 按钮的 contentDescription。uiautomator dump 实测值。
     * 作为 findViewById 捕获失败时的兜底识别手段。
     */
    const val DESC_DETAIL_BUTTON = "通话记录详情"

    // ------------------------------------------------------------ 方法名

    /** DialerCallVH.onClick(Landroid/view/View;)V —— 整行点击入口 */
    const val M_ON_CLICK = "onClick"

    /** DialerCallVH.s0(DialerItemVM, DialerUISettings, ZZ)V —— 绑定数据 */
    const val M_BIND = "s0"

    /** DialerRecyclerAdapter.K0(I)DialerItemVM; —— 按 position 取数据 */
    const val M_GET_ITEM_BY_POS = "K0"

    /** OnItemViewClickedListener.a(I)V —— 整行点击回调（带 position） */
    const val M_ON_ITEM_CLICKED = "a"

    /**
     * 打开联系人详情。
     *
     * ⚠️ 版本差异（App 更新后改过，实测确证）：
     *   18.30.00.55: e(Context, DialerItemVM)
     *   18.30.00.60: g(Context, DialerItemVM)   —— 含 ACTION_VIEW +
     *                "vnd.android.cursor.item/contact" + "key_click_calllog_detail"
     *
     * 本模块目前**不直接调用**它（走"模拟点详情按钮"的路径更稳），保留常量备用。
     */
    const val M_OPEN_DETAIL = "e"
    const val M_OPEN_DETAIL_NEW = "g"

    /**
     * 发起回拨（真正的拨号）。
     *
     * ⚠️ 版本差异（App 更新后方法被重命名/加重载，实测确证）：
     *   18.30.00.55: b(Context, DialerItemVM, String)   <- 旧
     *   18.30.00.60: e(Context, DialerItemVM, String)   <- 新（原来的 e 变成了详情）
     *
     * 新版 e 的实测特征：构造 ICallsUtilInterface$CallIntentBuilder
     * -> ContactsModuelUtil.c(builder, ctx)，并埋点 "key_click_calllog_redial"。
     */
    const val M_DIAL = "b"
    const val M_DIAL_NEW = "e"

    /** DialerListItemSecondaryAction.getDetailActionView()ImageView; */
    const val M_GET_DETAIL_ACTION_VIEW = "getDetailActionView"
}

/**
 * 运行时解析宿主资源 id。
 *
 * ⚠️ 资源 id 是编译期分配的，宿主每次更新都会整体重排 —— 这是 1.1.6 修「系统更新后失效」
 * 的直接原因：18.30.00.60 → 18.30.00.77 里
 *   secondary_action_view  0x7f0a04e0 → 0x7f0a04e7
 *   secondary_action_iv    0x7f0a04df → 0x7f0a04e6
 *   content_layout         0x7f0a016d → 0x7f0a0174
 * 之前写死旧 id 的 1.1.5 在更新后 findById 找不到按钮就静默 return 了：
 * hook 注册全绿、s0 也照常被调用，但图标不换、热区不收敛、按钮被当成整行，
 * 表面看就是"模块完全失效"。
 *
 * 这里改成按资源名向宿主查 id（这些 id 名称在 arsc 里是明文），
 * 只把旧常量当兜底。宿主再重排 id 也能自动跟上。
 */
object HostIds {

    /** 是否已经成功解析过一次（解析成功后不再重复查）。 */
    @Volatile var resolved = false
        private set

    /** 右侧"详情"按钮容器。 */
    @Volatile var detailButton: Int = Targets.ID_DETAIL_BUTTON
        private set

    /** 按钮里的图标 ImageView。 */
    @Volatile var detailButtonIcon: Int = Targets.ID_DETAIL_BUTTON_ICON
        private set

    /** 整行容器（HyperCellLayout）。 */
    @Volatile var rowContainer: Int = Targets.ID_ROW_CONTAINER
        private set

    /**
     * 用任意宿主 Context 解析一次。拿不到（非宿主资源）时保持旧值，下次再试。
     */
    @Synchronized
    fun resolve(ctx: Context?) {
        if (resolved || ctx == null) return
        runCatching {
            val res = ctx.resources
            fun idOf(name: String, fallback: Int): Int =
                res.getIdentifier(name, "id", Targets.HOST_PACKAGE)
                    .takeIf { it != 0 } ?: fallback
            detailButton = idOf("secondary_action_view", Targets.ID_DETAIL_BUTTON)
            detailButtonIcon = idOf("secondary_action_iv", Targets.ID_DETAIL_BUTTON_ICON)
            rowContainer = idOf("content_layout", Targets.ID_ROW_CONTAINER)
            resolved = true
            Log.i(
                "HostIds resolved: button=0x${Integer.toHexString(detailButton)}" +
                        " icon=0x${Integer.toHexString(detailButtonIcon)}" +
                        " row=0x${Integer.toHexString(rowContainer)}"
            )
        }.onFailure { Log.e("HostIds.resolve failed", it) }
    }
}
