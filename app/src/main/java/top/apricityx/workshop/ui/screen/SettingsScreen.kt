package top.apricityx.workshop.ui.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.apricityx.workshop.AppFrontendMode
import top.apricityx.workshop.AppLanguage
import top.apricityx.workshop.AppThemeMode
import top.apricityx.workshop.DownloadSettingsRepository
import top.apricityx.workshop.SettingsUiState
import top.apricityx.workshop.SteamLoginDialogMode
import top.apricityx.workshop.SteamLoginInputMode
import top.apricityx.workshop.SteamLanguagePreference
import top.apricityx.workshop.accountListItems
import top.apricityx.workshop.canSwitchSteamLoginInputMode
import top.apricityx.workshop.displayName
import top.apricityx.workshop.isSteamConfirmationChallenge
import top.apricityx.workshop.steam.protocol.SteamGuardChallengeType
import top.apricityx.workshop.update.UpdateSource
import top.apricityx.workshop.ui.i18n.appText
import top.apricityx.workshop.ui.component.MessageTone
import top.apricityx.workshop.ui.component.WorkshopButton
import top.apricityx.workshop.ui.component.WorkshopMessageBanner
import top.apricityx.workshop.ui.component.WorkshopOutlinedButton
import top.apricityx.workshop.ui.component.WorkshopOutlinedTextField
import top.apricityx.workshop.ui.component.WorkshopPopupMenu
import top.apricityx.workshop.ui.component.WorkshopPopupMenuItem
import top.apricityx.workshop.ui.component.WorkshopSlider
import top.apricityx.workshop.ui.component.WorkshopSwitch
import top.apricityx.workshop.ui.component.WorkshopTextButton
import top.apricityx.workshop.ui.component.WorkshopTransparentGlassDialog
import top.apricityx.workshop.ui.theme.isLiquidGlassFrontendEnabled
import top.apricityx.workshop.ui.theme.workshopChromePadding
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onOpenSteamLoginDialog: () -> Unit,
    onDismissSteamLoginDialog: () -> Unit,
    onUpdateSteamLoginUsername: (String) -> Unit,
    onUpdateSteamLoginPassword: (String) -> Unit,
    onUpdateSteamLoginRefreshToken: (String) -> Unit,
    onUpdateSteamGuardCode: (String) -> Unit,
    onSwitchSteamLoginInputMode: (SteamLoginInputMode) -> Unit,
    onSubmitSteamLogin: () -> Unit,
    onOpenRuntimeLog: () -> Unit,
    onShareRuntimeLogBundle: () -> Unit,
    onExportRuntimeLogBundle: () -> Unit,
    onSwitchToAnonymousSteamAccount: () -> Unit,
    onSetActiveSteamAccount: (String) -> Unit,
    onReauthenticateSteamAccount: (String) -> Unit,
    onRemoveSteamAccount: (String) -> Unit,
    onFrontendModeSelected: (AppFrontendMode) -> Unit,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onAppLanguageSelected: (AppLanguage) -> Unit,
    onSteamLanguagePreferenceSelected: (SteamLanguagePreference) -> Unit,
    onOpenBaiduTranslationApiKeyScreen: () -> Unit,
    onAutoCheckUpdatesChanged: (Boolean) -> Unit,
    onPreferredUpdateSourceSelected: (UpdateSource) -> Unit,
    onManualCheckUpdates: () -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    onThreadCountChange: (String) -> Unit,
    onConcurrentTaskCountChange: (String) -> Unit,
    onModUpdateConcurrentCheckCountChange: (String) -> Unit,
    onAllowSteamAuthenticatedCleartextHttpChanged: (Boolean) -> Unit,
    onExperimentalWorkshopDirectAccessChanged: (Boolean) -> Unit,
    onAutoRenameModFilesToModNameChanged: (Boolean) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isSliderInteracting by remember { mutableStateOf(false) }
    val useLightSettingsText =
        MaterialTheme.colorScheme.background.luminance() < 0.35f &&
            MaterialTheme.colorScheme.onSurface.luminance() < 0.45f
    val settingsColorScheme = if (useLightSettingsText) {
        MaterialTheme.colorScheme.copy(
            primary = Color(0xFFAED6FF),
            secondary = Color(0xFFFFCCB3),
            tertiary = Color(0xFF9EE6D7),
            onBackground = Color(0xFFF1F7FF),
            onSurface = Color(0xFFF1F7FF),
            onSurfaceVariant = Color(0xFFBED1E2),
            onPrimary = Color(0xFFF1F7FF),
            onSecondary = Color(0xFFF1F7FF),
            onTertiary = Color(0xFFF1F7FF),
        )
    } else {
        MaterialTheme.colorScheme
    }

    MaterialTheme(colorScheme = settingsColorScheme) {
        Column(
            modifier = modifier
                .verticalScroll(
                    state = rememberScrollState(),
                    enabled = !isSliderInteracting,
                )
                .padding(horizontal = 16.dp)
                .workshopChromePadding(topExtra = 16.dp, bottomExtra = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val steamAccountItems = state.steamAuthState.accountListItems(state.selectedAppLanguage)
            val selectedSteamAccount = steamAccountItems.firstOrNull { it.isActive } ?: steamAccountItems.first()
            SettingsSectionCard {
                Text(appText("Steam accounts", "Steam 账号", "حسابات Steam"), style = MaterialTheme.typography.titleLarge)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WorkshopButton(
                        onClick = onOpenSteamLoginDialog,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(appText("Add account", "添加账号", "إضافة حساب"))
                    }
                    if (selectedSteamAccount.accountId != null) {
                        SteamAccountActionsButton(
                            modifier = Modifier.weight(1f),
                            onReauthenticate = { onReauthenticateSteamAccount(selectedSteamAccount.accountId) },
                            onRemove = { onRemoveSteamAccount(selectedSteamAccount.accountId) },
                        )
                    }
                }
//            Text(
//                "Steam 登录过程摘要会直接写入运行日志；需要排查时，请在下方“日志”区域查看、分享或导出。",
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//            )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = appText("Current account", "当前账号", "الحساب الحالي"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    SettingsChoiceDropdown(
                        selectedOption = selectedSteamAccount,
                        options = steamAccountItems,
                        optionLabel = { it.accountName },
                        onOptionSelected = { account ->
                            account.accountId?.let(onSetActiveSteamAccount)
                                ?: onSwitchToAnonymousSteamAccount()
                        },
                    )

                    if (state.steamAuthState.accounts.isEmpty()) {
                        Text(
                            appText("No Steam accounts have been saved.", "当前没有已保存的 Steam 账号。", "لا توجد حسابات Steam محفوظة。"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (selectedSteamAccount.accountId == null) {
                        WorkshopMessageBanner(
                            message = appText("You are browsing anonymously. Some content may require sign-in, age confirmation, or account access.", "当前处于匿名浏览状态，部分需要登录、年龄确认或受可见性限制的内容可能不会显示。", "أنت تتصفح دون تسجيل الدخول. قد يتطلب بعض المحتوى تسجيل الدخول أو تأكيد العمر أو صلاحية الحساب。"),
                            tone = MessageTone.Info,
                        )
                    } else {
                        Text(
                            text = selectedSteamAccount.statusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            SettingsSectionCard {
            Text(appText("Logs", "日志", "السجلات"), style = MaterialTheme.typography.titleLarge)
            Text(
                appText("If the downloader has a problem, export the log bundle and email it to Apricityx@qq.com.", "如果下载器工作时出现问题，建议导出日志包并发送到邮箱：Apricityx@qq.com", "إذا واجهت مشكلة في أداة التنزيل، صدّر حزمة السجلات وأرسلها إلى Apricityx@qq.com."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
//            Text(
//                text = "日志目录：${state.runtimeLogDirectoryPath.ifBlank { "未初始化" }}",
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//            )
//            Text(
//                text = "最近一份运行日志：${state.latestRuntimeLogPath ?: "还没有生成"}",
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                maxLines = 3,
//                overflow = TextOverflow.Ellipsis,
//            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WorkshopOutlinedButton(
                    onClick = onOpenRuntimeLog,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(appText("View latest log", "查看最新日志", "عرض أحدث سجل"))
                }
                WorkshopOutlinedButton(
                    onClick = onShareRuntimeLogBundle,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(appText("Share log bundle", "分享日志包", "مشاركة حزمة السجلات"))
                }
            }
            WorkshopButton(
                onClick = onExportRuntimeLogBundle,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(appText("Export log bundle", "导出日志包", "تصدير حزمة السجلات"))
            }
            }

            SettingsSectionCard {
            Text(appText("Translation settings", "翻译设置", "إعدادات الترجمة"), style = MaterialTheme.typography.titleLarge)
            Text(
                appText("Description translation uses Baidu AI text translation. Configure an App ID and API key to use it.", "描述翻译现在只走百度大模型文本翻译；需要配置 AppID 和 API Key。", "تعتمد ترجمة الأوصاف على خدمة Baidu AI. أضف App ID ومفتاح API لاستخدامها。"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (state.baiduTranslationApiKeyConfigured) {
                    appText("An App ID and API key are configured. Description translation is ready to use.", "当前已配置 AppID 和 API Key，描述翻译会直接调用百度大模型文本翻译。", "تم إعداد App ID ومفتاح API. ترجمة الأوصاف جاهزة للاستخدام。")
                } else {
                    appText("No App ID or API key is configured yet. Follow the setup guide if you want to enable translation.", "当前尚未配置 AppID 和 API Key。如有需要，请按照教程配置。", "لم تتم إضافة App ID أو مفتاح API بعد. اتبع دليل الإعداد إذا أردت تفعيل الترجمة。")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            WorkshopOutlinedButton(
                onClick = onOpenBaiduTranslationApiKeyScreen,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (state.baiduTranslationApiKeyConfigured) {
                        appText("Configure Baidu AI translation", "配置百度大模型文本翻译凭据", "إعداد خدمة ترجمة Baidu AI")
                    } else {
                        appText("Add Baidu AI translation credentials", "添加百度大模型文本翻译凭据", "إضافة بيانات اعتماد ترجمة Baidu AI")
                    },
                )
            }
            }

            SettingsSectionCard {
            Text(appText("Appearance", "外观设置", "المظهر"), style = MaterialTheme.typography.titleLarge)
            Text(
                appText("The new frontend uses AndroidLiquidGlass surfaces and navigation. The classic frontend keeps the current interface. Theme changes apply immediately.", "新版前端使用 AndroidLiquidGlass 的液态玻璃容器与导航，旧版保留当前经典界面；主题模式切换后会立即生效。", "تستخدم الواجهة الجديدة حاويات وتنقلاً بتأثير الزجاج السائل AndroidLiquidGlass. وتحافظ الواجهة الكلاسيكية على التصميم الحالي. تُطبّق تغييرات السمة فوراً。"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(appText("Frontend style", "前端样式", "نمط الواجهة"), style = MaterialTheme.typography.titleMedium)

            SettingsChoiceDropdown(
                selectedOption = state.selectedFrontendMode,
                options = AppFrontendMode.entries,
                optionLabel = { it.displayName(state.selectedAppLanguage) },
                onOptionSelected = onFrontendModeSelected,
            )

            Text(appText("Color theme", "颜色主题", "سمة الألوان"), style = MaterialTheme.typography.titleMedium)

            SettingsChoiceDropdown(
                selectedOption = state.selectedThemeMode,
                options = AppThemeMode.entries,
                optionLabel = { it.displayName(state.selectedAppLanguage) },
                onOptionSelected = onThemeModeSelected,
            )

            Text(appText("App language", "应用语言", "لغة التطبيق"), style = MaterialTheme.typography.titleMedium)

            SettingsChoiceDropdown(
                selectedOption = state.selectedAppLanguage,
                options = AppLanguage.entries,
                optionLabel = AppLanguage::displayName,
                onOptionSelected = onAppLanguageSelected,
            )
            }

            SettingsSectionCard {
            Text(appText("Steam content language", "Steam 语言偏好", "لغة محتوى Steam"), style = MaterialTheme.typography.titleLarge)
            Text(
                appText("Controls the language used for Steam store searches and Workshop listings. This does not change the app interface language.", "影响添加游戏时的 Steam 商店搜索，以及浏览模组时的工坊列表语言偏好。默认使用简体中文。", "تحدد اللغة المستخدمة في بحث متجر Steam وقوائم Workshop. هذا الخيار لا يغيّر لغة واجهة التطبيق。"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SettingsChoiceDropdown(
                selectedOption = state.selectedSteamLanguagePreference,
                options = SteamLanguagePreference.entries,
                optionLabel = { it.displayName(state.selectedAppLanguage) },
                onOptionSelected = onSteamLanguagePreferenceSelected,
            )
            }

            SettingsSectionCard {
            Text(appText("App updates", "应用更新", "تحديثات التطبيق"), style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(appText("Check for updates on startup", "启动时自动检查更新", "التحقق من التحديثات عند بدء التشغيل"), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        appText("Check for the latest release in the background on startup. Stay quiet when no update is available.", "冷启动时后台检查最新 Release；如果没有更新则保持静默。", "يتحقق من أحدث إصدار في الخلفية عند بدء التشغيل، دون إظهار إشعار إذا لم يتوفر تحديث。"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WorkshopSwitch(
                    checked = state.autoCheckUpdatesEnabled,
                    onCheckedChange = onAutoCheckUpdatesChanged,
                )
            }

            Text(appText("Preferred update source", "首选更新源", "مصدر التحديث المفضل"), style = MaterialTheme.typography.titleMedium)
            Text(
                appText("The selected source is preferred for APK downloads. Metadata checks can fall back to mirrors and finally the official GitHub link.", "下载 APK 时优先使用所选源；元数据检查会自动回退到其他镜像，最后使用官方 GitHub 直链。", "يُفضّل المصدر المحدد لتنزيل APK. ويمكن لفحص البيانات الوصفية الانتقال تلقائياً إلى مرايا أخرى ثم رابط GitHub الرسمي."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsChoiceDropdown(
                    selectedOption = state.preferredUpdateSource,
                    options = state.availableUpdateSources,
                    optionLabel = { it.displayName },
                    onOptionSelected = onPreferredUpdateSourceSelected,
                    modifier = Modifier.weight(1f),
                )
                WorkshopButton(
                    onClick = onManualCheckUpdates,
                    enabled = !state.updateCheckInProgress,
                ) {
                    if (state.updateCheckInProgress) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text(
                        text = if (state.updateCheckInProgress) {
                            appText("Checking for updates…", "正在检查更新…", "جارٍ التحقق من التحديثات…")
                        } else {
                            appText("Check now", "立即检查更新", "تحقق الآن")
                        },
                    )
                }
            }

            Text(appText("Current version: ${state.currentVersionText}", "当前版本：${state.currentVersionText}", "الإصدار الحالي: ${state.currentVersionText}"), style = MaterialTheme.typography.bodyMedium)

            Text(appText("Latest check result", "最近检查结果", "نتيجة آخر تحقق"), style = MaterialTheme.typography.titleMedium)
            Text(
                text = state.updateStatusSummary.ifBlank { appText("No update check has been performed yet.", "尚未执行过更新检查。", "لم يتم التحقق من التحديثات بعد。") },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            }

            SettingsSectionCard {
            Text(appText("Download and check settings", "下载与检查设置", "إعدادات التنزيل والتحقق"), style = MaterialTheme.typography.titleLarge)
            Text(
                appText("More threads may improve download speed but use more phone resources.", "线程数越大，下载速度越快，但对手机性能影响越大。", "زيادة عدد الخيوط قد ترفع سرعة التنزيل لكنها تستهلك موارد أكبر من الهاتف。"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(appText("Allow HTTP requests with a Steam session", "允许带 Steam 登录态的 HTTP 请求", "السماح بطلبات HTTP مع جلسة Steam"), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        appText("Cleartext HTTP is enabled for compatibility with some Workshop CDNs. When disabled, HTTP requests using a Steam account are blocked. Enabling it may expose session data over an unencrypted connection.", "应用已全局放开明文 HTTP 以兼容部分工坊 CDN。关闭时会拦截绑定 Steam 账号的 HTTP 请求；开启存在登录态经明文链路泄露的风险。", "تم السماح بـ HTTP غير المشفر للتوافق مع بعض خوادم Workshop. عند تعطيله تُحظر الطلبات المرتبطة بحساب Steam. قد يؤدي تفعيله إلى كشف بيانات الجلسة عبر اتصال غير مشفر."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WorkshopSwitch(
                    checked = state.allowSteamAuthenticatedCleartextHttp,
                    onCheckedChange = onAllowSteamAuthenticatedCleartextHttpChanged,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(appText("Experimental direct Workshop access", "实验性创意工坊直连", "اتصال مباشر تجريبي بـ Workshop"), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        appText("Uses selected Steam community routing rules to try accessing Workshop without an accelerator.", "按一些 Steam 社区转发规则访问创意工坊，以实现无需加速器裸连创意工坊的体验。", "يستخدم قواعد توجيه من مجتمع Steam لمحاولة الوصول إلى Workshop دون برنامج تسريع."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WorkshopSwitch(
                    checked = state.experimentalWorkshopDirectAccessEnabled,
                    onCheckedChange = onExperimentalWorkshopDirectAccessChanged,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(appText("Automatically rename mod files", "自动重命名模组文件", "إعادة تسمية ملفات المودات تلقائياً"), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        appText("When enabled, newly downloaded single-file mods are exported using the mod title while keeping the original extension. If the title cannot be detected, the original filename is kept.", "开启后，之后下载的单文件模组会自动将导出的文件名改为模组名，并保留原文件扩展名。若未解析到模组名则使用原文件名。", "عند التفعيل، تُصدّر ملفات المودات الجديدة باسم المود مع الاحتفاظ بالامتداد الأصلي. إذا تعذّر تحديد الاسم، فسيُستخدم اسم الملف الأصلي。"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WorkshopSwitch(
                    checked = state.autoRenameModFilesToModNameEnabled,
                    onCheckedChange = onAutoRenameModFilesToModNameChanged,
                )
            }

            SettingsDiscreteSlider(
                title = appText("Threads per task", "单任务线程数", "الخيوط لكل مهمة"),
                value = sliderSettingValue(
                    input = state.downloadThreadCountInput,
                    savedValue = state.savedDownloadThreadCount,
                    minValue = DownloadSettingsRepository.MIN_DOWNLOAD_THREADS,
                    maxValue = DownloadSettingsRepository.MAX_DOWNLOAD_THREADS,
                ),
                minValue = DownloadSettingsRepository.MIN_DOWNLOAD_THREADS,
                maxValue = DownloadSettingsRepository.MAX_DOWNLOAD_THREADS,
                supportingText = appText("Range: ${DownloadSettingsRepository.MIN_DOWNLOAD_THREADS}–${DownloadSettingsRepository.MAX_DOWNLOAD_THREADS}", "范围 ${DownloadSettingsRepository.MIN_DOWNLOAD_THREADS} - ${DownloadSettingsRepository.MAX_DOWNLOAD_THREADS}", "النطاق: ${DownloadSettingsRepository.MIN_DOWNLOAD_THREADS}–${DownloadSettingsRepository.MAX_DOWNLOAD_THREADS}"),
                onValueChange = { onThreadCountChange(it.toString()) },
                onValueChangeFinished = onSave,
                onInteractionActiveChange = { isSliderInteracting = it },
            )

            SettingsDiscreteSlider(
                title = appText("Concurrent download tasks", "同时下载任务数", "مهام التنزيل المتزامنة"),
                value = sliderSettingValue(
                    input = state.concurrentDownloadTaskCountInput,
                    savedValue = state.savedConcurrentDownloadTaskCount,
                    minValue = DownloadSettingsRepository.MIN_CONCURRENT_DOWNLOAD_TASKS,
                    maxValue = DownloadSettingsRepository.MAX_CONCURRENT_DOWNLOAD_TASKS,
                ),
                minValue = DownloadSettingsRepository.MIN_CONCURRENT_DOWNLOAD_TASKS,
                maxValue = DownloadSettingsRepository.MAX_CONCURRENT_DOWNLOAD_TASKS,
                supportingText = appText("Range: ${DownloadSettingsRepository.MIN_CONCURRENT_DOWNLOAD_TASKS}–${DownloadSettingsRepository.MAX_CONCURRENT_DOWNLOAD_TASKS}", "范围 ${DownloadSettingsRepository.MIN_CONCURRENT_DOWNLOAD_TASKS} - ${DownloadSettingsRepository.MAX_CONCURRENT_DOWNLOAD_TASKS}", "النطاق: ${DownloadSettingsRepository.MIN_CONCURRENT_DOWNLOAD_TASKS}–${DownloadSettingsRepository.MAX_CONCURRENT_DOWNLOAD_TASKS}"),
                onValueChange = { onConcurrentTaskCountChange(it.toString()) },
                onValueChangeFinished = onSave,
                onInteractionActiveChange = { isSliderInteracting = it },
            )

            SettingsDiscreteSlider(
                title = appText("Concurrent mod update checks", "模组更新并发检查数", "عمليات التحقق المتزامنة من تحديثات المودات"),
                value = sliderSettingValue(
                    input = state.modUpdateConcurrentCheckCountInput,
                    savedValue = state.savedModUpdateConcurrentCheckCount,
                    minValue = DownloadSettingsRepository.MIN_MOD_UPDATE_CONCURRENT_CHECKS,
                    maxValue = DownloadSettingsRepository.MAX_MOD_UPDATE_CONCURRENT_CHECKS,
                ),
                minValue = DownloadSettingsRepository.MIN_MOD_UPDATE_CONCURRENT_CHECKS,
                maxValue = DownloadSettingsRepository.MAX_MOD_UPDATE_CONCURRENT_CHECKS,
                supportingText = appText("Range: ${DownloadSettingsRepository.MIN_MOD_UPDATE_CONCURRENT_CHECKS}–${DownloadSettingsRepository.MAX_MOD_UPDATE_CONCURRENT_CHECKS}", "范围 ${DownloadSettingsRepository.MIN_MOD_UPDATE_CONCURRENT_CHECKS} - ${DownloadSettingsRepository.MAX_MOD_UPDATE_CONCURRENT_CHECKS}", "النطاق: ${DownloadSettingsRepository.MIN_MOD_UPDATE_CONCURRENT_CHECKS}–${DownloadSettingsRepository.MAX_MOD_UPDATE_CONCURRENT_CHECKS}"),
                onValueChange = { onModUpdateConcurrentCheckCountChange(it.toString()) },
                onValueChangeFinished = onSave,
                onInteractionActiveChange = { isSliderInteracting = it },
            )
            }

            state.message?.let {
                WorkshopMessageBanner(
                    message = it,
                    tone = MessageTone.Success,
                )
            }

            SettingsSectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(appText("About", "关于", "حول التطبيق"), style = MaterialTheme.typography.titleLarge)
                Text(
                    appText("Developers", "开发者", "المطوّرون"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "apricityx",
                    style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onOpenExternalUrl(primaryDeveloperUrl) },
                )
                Text(
                    text = "ZJustin117",
                    style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onOpenExternalUrl(secondaryDeveloperUrl) },
                )
                Text(
                    appText("Repository:", "仓库地址：", "المستودع:"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = repositoryUrl,
                    style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onOpenExternalUrl(repositoryUrl) },
                )
                Text(
                    appText("This app was originally prepared for a mobile port of the Slay the Spire mod loader. If you're interested in Slay the Spire, check out my other project:", "此软件最开始为《杀戮尖塔》模组加载器手机移植版准备，如果你对《杀戮尖塔》感兴趣，欢迎关注我的另一个项目：", "أُعدّ هذا التطبيق في الأصل لنسخة هاتفية من محمّل مودات Slay the Spire. إذا كنت مهتماً باللعبة، يمكنك الاطلاع على مشروعي الآخر:"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = slayTheAmethystModdedUrl,
                    style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onOpenExternalUrl(slayTheAmethystModdedUrl) },
                )
                Text(
                    appText("If this project helps you, consider starring it on GitHub. It would mean a lot! If you run into issues, feel free to submit an issue.", "如果这个项目对你有帮助，欢迎去 GitHub 给项目点个 Star 支持一下，这对我有很大帮助！如果有问题，欢迎提交 issue!", "إذا كان هذا المشروع مفيداً لك، يمكنك منحه نجمة على GitHub؛ فهذا يعني الكثير! وإذا واجهت مشكلة، فلا تتردد في إرسال بلاغ."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                }
            }
        }
    }

    state.steamAuthState.loginDialogState?.let { dialogState ->
        SteamLoginDialog(
            state = dialogState,
            onDismiss = onDismissSteamLoginDialog,
            onUsernameChange = onUpdateSteamLoginUsername,
            onPasswordChange = onUpdateSteamLoginPassword,
            onRefreshTokenChange = onUpdateSteamLoginRefreshToken,
            onGuardCodeChange = onUpdateSteamGuardCode,
            onSwitchInputMode = onSwitchSteamLoginInputMode,
            onSubmit = onSubmitSteamLogin,
        )
    }
}

@Composable
private fun SettingsSectionCard(
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val isLiquidFrontend = isLiquidGlassFrontendEnabled()
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isLiquidFrontend) {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = if (isLiquidFrontend) {
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
            )
        } else {
            null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun SettingsDiscreteSlider(
    title: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    supportingText: String,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    onInteractionActiveChange: ((Boolean) -> Unit)? = null,
) {
    val clampedValue = value.coerceIn(minValue, maxValue)
    var sliderValue by remember(minValue, maxValue) {
        mutableFloatStateOf(clampedValue.toFloat())
    }
    var committedValue by remember(minValue, maxValue) {
        mutableStateOf(clampedValue)
    }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val displayValue = sliderValue.roundToInt().coerceIn(minValue, maxValue)

    LaunchedEffect(clampedValue) {
        if (clampedValue != committedValue) {
            committedValue = clampedValue
            sliderValue = clampedValue.toFloat()
        }
    }
    LaunchedEffect(displayValue) {
        if (displayValue == committedValue) {
            return@LaunchedEffect
        }
        delay(180)
        if (displayValue != committedValue) {
            committedValue = displayValue
            latestOnValueChange(displayValue)
            latestOnValueChangeFinished?.invoke()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = displayValue.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        WorkshopSlider(
            value = sliderValue,
            onValueChange = {
                val nextValue = it.coerceIn(minValue.toFloat(), maxValue.toFloat())
                sliderValue = nextValue
            },
            modifier = Modifier.fillMaxWidth(),
            valueRange = minValue.toFloat()..maxValue.toFloat(),
            steps = (maxValue - minValue - 1).coerceAtLeast(0),
            onInteractionActiveChange = {
                onInteractionActiveChange?.invoke(it)
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = minValue.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = maxValue.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun sliderSettingValue(
    input: String,
    savedValue: Int,
    minValue: Int,
    maxValue: Int,
): Int =
    input.toIntOrNull()?.coerceIn(minValue, maxValue)
        ?: savedValue.coerceIn(minValue, maxValue)

@Composable
private fun <T> SettingsChoiceDropdown(
    selectedOption: T,
    options: Iterable<T>,
    optionLabel: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        WorkshopOutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = optionLabel(selectedOption),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = appText("Expand options", "展开选项", "توسيع الخيارات"),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        WorkshopPopupMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                WorkshopPopupMenuItem(
                    text = { Text(optionLabel(option)) },
                    reserveLeadingSpace = true,
                    leadingIcon = {
                        if (option == selectedOption) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onOptionSelected(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun SteamAccountActionsButton(
    modifier: Modifier = Modifier,
    onReauthenticate: () -> Unit,
    onRemove: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        WorkshopOutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(appText("Actions", "操作", "الإجراءات"))
        }
        WorkshopPopupMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            WorkshopPopupMenuItem(
                text = { Text(appText("Re-authenticate", "重新认证", "إعادة المصادقة")) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                    )
                },
                onClick = {
                    expanded = false
                    onReauthenticate()
                },
            )
            WorkshopPopupMenuItem(
                text = { Text(appText("Delete", "删除", "حذف")) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                    )
                },
                onClick = {
                    expanded = false
                    onRemove()
                },
            )
        }
    }
}

@Composable
private fun SteamLoginDialog(
    state: top.apricityx.workshop.SteamLoginDialogUiState,
    onDismiss: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRefreshTokenChange: (String) -> Unit,
    onGuardCodeChange: (String) -> Unit,
    onSwitchInputMode: (SteamLoginInputMode) -> Unit,
    onSubmit: () -> Unit,
) {
    val isTokenMode = state.inputMode == SteamLoginInputMode.RefreshToken
    val isConfirmationChallenge = state.challengeType.isSteamConfirmationChallenge()

    WorkshopTransparentGlassDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (state.mode == SteamLoginDialogMode.Reauthenticate) {
                    appText("Re-authenticate with Steam", "重新认证 Steam", "إعادة المصادقة مع Steam")
                } else {
                    appText("Sign in to Steam", "登录 Steam", "تسجيل الدخول إلى Steam")
                },
            )
        },
        dismissOnClickOutside = false,
        buttons = {
            WorkshopOutlinedButton(onClick = onDismiss, enabled = !state.isSubmitting) {
                Text(appText("Close", "关闭", "إغلاق"))
            }
            WorkshopButton(
                onClick = onSubmit,
                enabled = !state.isSubmitting && !state.isPollingConfirmation,
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                }
                Text(
                    when {
                        isTokenMode -> if (state.mode == SteamLoginDialogMode.Reauthenticate) {
                            appText("Import token", "导入令牌", "استيراد الرمز")
                        } else {
                            appText("Sign in with token", "令牌登录", "تسجيل الدخول بالرمز")
                        }

                        state.challengeType == SteamGuardChallengeType.EmailCode ||
                            state.challengeType == SteamGuardChallengeType.DeviceCode ->
                            appText("Submit code", "提交验证码", "إرسال الرمز")

                        isConfirmationChallenge -> appText("Keep waiting", "继续等待", "متابعة الانتظار")

                        else -> if (state.mode == SteamLoginDialogMode.Reauthenticate) {
                            appText("Re-authenticate", "重新认证", "إعادة المصادقة")
                        } else {
                            appText("Sign in", "登录", "تسجيل الدخول")
                        }
                    },
                )
            }
        },
    ) {
        when {
            isTokenMode -> {
                Text(
                    if (state.mode == SteamLoginDialogMode.Reauthenticate) {
                        appText("Paste a new Steam Refresh Token to complete re-authentication.", "可直接粘贴新的 Steam Refresh Token 完成重新认证。", "يمكنك لصق Steam Refresh Token جديد لإكمال إعادة المصادقة.")
                    } else {
                        appText("If you already have a Steam Refresh Token, you can import it directly instead of waiting for mobile confirmation.", "如果你已经拿到 Steam Refresh Token，也可以直接导入，不必继续等待手机确认。", "إذا كان لديك Steam Refresh Token بالفعل، يمكنك استيراده مباشرةً بدلاً من انتظار تأكيد الهاتف.")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                WorkshopOutlinedTextField(
                    value = state.username,
                    onValueChange = onUsernameChange,
                    label = {
                        Text(
                            if (state.mode == SteamLoginDialogMode.Reauthenticate) {
                                appText("Account display name", "账号显示名", "اسم عرض الحساب")
                            } else {
                                appText("Account display name (optional)", "账号显示名（可选）", "اسم عرض الحساب (اختياري)")
                            },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = state.mode != SteamLoginDialogMode.Reauthenticate,
                )
                WorkshopOutlinedTextField(
                    value = state.refreshToken,
                    onValueChange = onRefreshTokenChange,
                    label = { Text("Refresh Token") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                )
            }

            state.challengeType == SteamGuardChallengeType.EmailCode ||
                state.challengeType == SteamGuardChallengeType.DeviceCode -> {
                Text(
                    state.challengeMessage ?: appText("Enter your Steam Guard code.", "请输入 Steam Guard 验证码。", "أدخل رمز Steam Guard."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                WorkshopOutlinedTextField(
                    value = state.guardCode,
                    onValueChange = onGuardCodeChange,
                    label = { Text(appText("Verification code", "验证码", "رمز التحقق")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            isConfirmationChallenge -> {
                Text(
                    state.challengeMessage ?: appText("Approve the request in the Steam mobile app. The app will continue waiting for the result automatically.", "请在 Steam 手机 App 中完成确认，应用会自动继续等待结果。", "وافق على الطلب في تطبيق Steam للهاتف. سيواصل التطبيق انتظار النتيجة تلقائياً."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.isPollingConfirmation) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                        Text(
                            appText("Waiting for Steam confirmation…", "正在等待 Steam 确认…", "بانتظار تأكيد Steam…"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            else -> {
                WorkshopOutlinedTextField(
                    value = state.username,
                    onValueChange = onUsernameChange,
                    label = { Text(appText("Username", "账号名", "اسم المستخدم")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = state.mode != SteamLoginDialogMode.Reauthenticate,
                )
                WorkshopOutlinedTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    label = { Text(appText("Password", "密码", "كلمة المرور")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        }

        if (state.canSwitchSteamLoginInputMode()) {
            WorkshopTextButton(
                onClick = {
                    onSwitchInputMode(
                        if (isTokenMode) {
                            SteamLoginInputMode.Credentials
                        } else {
                            SteamLoginInputMode.RefreshToken
                        },
                    )
                },
            ) {
                Text(
                    if (isTokenMode) {
                        if (state.mode == SteamLoginDialogMode.Reauthenticate) {
                            appText("Re-authenticate with password", "改用密码重新认证", "إعادة المصادقة بكلمة المرور")
                        } else {
                            appText("Sign in with username and password", "改用账号密码登录", "تسجيل الدخول باسم المستخدم وكلمة المرور")
                        }
                    } else {
                        appText("Switch to token sign-in", "改为输入令牌登录", "التبديل إلى تسجيل الدخول بالرمز")
                    },
                )
            }
        }

        state.errorMessage?.takeIf(String::isNotBlank)?.let { message ->
            WorkshopMessageBanner(
                message = message,
                tone = MessageTone.Error,
            )
        }
        Text(
            text = appText("A summary of the sign-in process is saved in runtime logs. You can export the log bundle from the Logs section in Settings.", "登录过程摘要会写入运行日志，可在设置页日志区域导出日志包。", "يُحفظ ملخص عملية تسجيل الدخول في سجلات التشغيل. يمكنك تصدير حزمة السجلات من قسم السجلات في الإعدادات."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun sourceDescription(source: UpdateSource): String =
    when (source) {
        UpdateSource.GH_PROXY_COM -> appText("Default preferred source, suitable for downloading GitHub assets.", "默认优先源，适合下载 GitHub 附件。", "المصدر المفضّل افتراضياً، مناسب لتنزيل مرفقات GitHub.")
        UpdateSource.GH_PROXY_VIP -> appText("Supports metadata and download proxying; suitable as a backup.", "支持元数据和下载代理，适合作为备用源。", "يدعم بيانات التعريف والوساطة في التنزيل؛ مناسب كمصدر احتياطي.")
        UpdateSource.GH_LLKK -> appText("Supports metadata and download proxying as another fallback route.", "支持元数据和下载代理，可作为另一条回退线路。", "يدعم بيانات التعريف والوساطة في التنزيل كمسار احتياطي آخر.")
        UpdateSource.GH_PROXY_NET -> appText("Automatic fallback source; it cannot be selected manually in Settings.", "自动回退源，不在设置里手动选择。", "مصدر احتياطي تلقائي؛ لا يمكن اختياره يدوياً من الإعدادات.")
        UpdateSource.OFFICIAL -> appText("Official direct GitHub address.", "官方 GitHub 直连地址。", "عنوان GitHub الرسمي المباشر.")
    }

@Composable
private fun steamLanguagePreferenceDescription(
    preference: SteamLanguagePreference,
): String =
    when (preference) {
        SteamLanguagePreference.SimplifiedChinese -> appText("Game discovery and Workshop browsing will prefer Chinese interface and content settings.", "添加游戏和工坊浏览会优先按中文界面与中文偏好请求。", "سيُفضّل البحث عن الألعاب وتصفح Workshop استخدام الواجهة وتفضيلات المحتوى الصينية.")
        SteamLanguagePreference.English -> appText("Game discovery and Workshop browsing will prefer English interface and content settings.", "添加游戏和工坊浏览会优先按英文界面与英文偏好请求。", "سيُفضّل البحث عن الألعاب وتصفح Workshop استخدام الواجهة وتفضيلات المحتوى الإنجليزية.")
    }

private const val repositoryUrl = "https://github.com/Apricityx/WorkshopAndroidDownloader"
private const val primaryDeveloperUrl = "https://github.com/Apricityx"
private const val secondaryDeveloperUrl = "https://github.com/ZJustin117"
private const val slayTheAmethystModdedUrl =
    "https://github.com/ModinMobileSTS/SlayTheAmethystModded"
