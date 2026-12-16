package top.apricityx.workshop

import kotlin.math.roundToInt
import top.apricityx.workshop.ui.i18n.localizedAppText
import top.apricityx.workshop.workshop.DownloadState

data class DownloadForegroundNotificationSnapshot(
    val isActive: Boolean,
    val title: String = "",
    val text: String = "",
    val subText: String? = null,
    val lines: List<String> = emptyList(),
    val progress: Int = 0,
    val progressMax: Int = 100,
    val progressIndeterminate: Boolean = true,
)

fun DownloadCenterUiState.toForegroundNotificationSnapshot(
    language: AppLanguage = AppLanguage.SimplifiedChinese,
): DownloadForegroundNotificationSnapshot {
    val foregroundTasks = displayTasks.filter {
        it.status == DownloadCenterTaskStatus.Running || it.status == DownloadCenterTaskStatus.Queued
    }
    if (foregroundTasks.isEmpty()) {
        return DownloadForegroundNotificationSnapshot(isActive = false)
    }

    val primaryTask = foregroundTasks.firstOrNull { it.status == DownloadCenterTaskStatus.Running } ?: foregroundTasks.first()
    val indeterminate = primaryTask.status == DownloadCenterTaskStatus.Queued || !primaryTask.hasDeterminateProgress()
    val progress = if (indeterminate) {
        0
    } else {
        (primaryTask.progressFraction() * 100f).roundToInt().coerceIn(0, 100)
    }
    val lines = buildList {
        foregroundTasks.take(MAX_EXPANDED_LINES).forEach { task ->
            add("${task.itemTitle} · ${task.localizedNotificationSummary(language)}")
        }
        val remaining = foregroundTasks.size - MAX_EXPANDED_LINES
        if (remaining > 0) {
            add(localizedAppText(language, "$remaining more tasks waiting", "还有 $remaining 个任务等待处理", "هناك $remaining مهام أخرى بانتظار المعالجة"))
        }
    }

    return DownloadForegroundNotificationSnapshot(
        isActive = true,
        title = if (foregroundTasks.size == 1) {
            localizedAppText(language, "Downloading in background", "后台下载中", "التنزيل في الخلفية")
        } else {
            localizedAppText(language, "Downloading in background (${foregroundTasks.size} tasks)", "后台下载中（${foregroundTasks.size} 个任务）", "التنزيل في الخلفية (${foregroundTasks.size} مهام)")
        },
        text = primaryTask.title,
        subText = buildForegroundCountSummary(
            runningCount = foregroundTasks.count { it.status == DownloadCenterTaskStatus.Running },
            queuedCount = foregroundTasks.count { it.status == DownloadCenterTaskStatus.Queued },
            language = language,
        ),
        lines = lines,
        progress = progress,
        progressIndeterminate = indeterminate,
    )
}

private fun buildForegroundCountSummary(
    runningCount: Int,
    queuedCount: Int,
    language: AppLanguage,
): String =
    listOfNotNull(
        runningCount.takeIf { it > 0 }?.let { localizedAppText(language, "Running $it", "运行中 $it 个", "قيد التشغيل $it") },
        queuedCount.takeIf { it > 0 }?.let { localizedAppText(language, "Queued $it", "排队 $it 个", "في الانتظار $it") },
    ).joinToString(" · ").ifBlank { localizedAppText(language, "Preparing downloads", "准备开始下载", "جارٍ التحضير للتنزيل") }

private const val MAX_EXPANDED_LINES = 4


private fun DownloadCenterTaskUiState.localizedNotificationSummary(language: AppLanguage): String {
    val localizedAccountName = if (boundAccountName == "匿名") localizedAppText(language, "Anonymous", "匿名", "مجهول") else boundAccountName
    val account = localizedAppText(language, "Account $localizedAccountName", "账号 $localizedAccountName", "الحساب $localizedAccountName")
    val details = progressDetails().map { detail ->
        when {
            detail.startsWith("总进度 ") -> localizedAppText(language, "Progress ${detail.removePrefix("总进度 ")}", detail, "التقدم ${detail.removePrefix("总进度 ")}")
            detail.startsWith("数据 ") -> localizedAppText(language, "Data ${detail.removePrefix("数据 ")}", detail, "البيانات ${detail.removePrefix("数据 ")}")
            detail.startsWith("分块 ") -> localizedAppText(language, "Chunks ${detail.removePrefix("分块 ")}", detail, "الأجزاء ${detail.removePrefix("分块 ")}")
            detail.startsWith("文件 ") -> localizedAppText(language, "Files ${detail.removePrefix("文件 ")}", detail, "الملفات ${detail.removePrefix("文件 ")}")
            detail.startsWith("速度 ") -> localizedAppText(language, "Speed ${detail.removePrefix("速度 ")}", detail, "السرعة ${detail.removePrefix("速度 ")}")
            else -> detail
        }
    }
    return when (status) {
        DownloadCenterTaskStatus.Queued -> localizedAppText(language, "Queued, waiting to start · $account", "排队中，等待开始下载 · $account", "في قائمة الانتظار، بانتظار البدء · $account")
        DownloadCenterTaskStatus.Running -> listOfNotNull(
            when (phase) {
                DownloadState.Idle -> localizedAppText(language, "Waiting", "等待中", "قيد الانتظار")
                DownloadState.Resolving -> localizedAppText(language, "Resolving metadata", "解析元数据", "تحليل البيانات الوصفية")
                DownloadState.Connecting -> localizedAppText(language, "Connecting", "连接内容服务器", "جارٍ الاتصال")
                DownloadState.Downloading -> localizedAppText(language, "Downloading", "下载中", "جارٍ التنزيل")
                DownloadState.Paused -> localizedAppText(language, "Paused", "已暂停", "متوقف مؤقتاً")
                DownloadState.Success -> localizedAppText(language, "Completed", "已完成", "مكتمل")
                DownloadState.Failed -> localizedAppText(language, "Failed", "失败", "فشل")
            },
            details.firstOrNull { it.startsWith("Progress ") || it.startsWith("总进度 ") || it.startsWith("التقدم ") },
            details.firstOrNull { it.startsWith("Data ") || it.startsWith("数据 ") || it.startsWith("البيانات ") },
            account,
        ).joinToString(" · ")
        DownloadCenterTaskStatus.Paused -> listOfNotNull(
            localizedAppText(language, "Paused", "已暂停", "متوقف مؤقتاً"),
            details.firstOrNull { it.startsWith("Progress ") || it.startsWith("总进度 ") || it.startsWith("التقدم ") },
            details.firstOrNull { it.startsWith("Data ") || it.startsWith("数据 ") || it.startsWith("البيانات ") },
            account,
        ).joinToString(" · ")
        DownloadCenterTaskStatus.Success -> localizedAppText(language, "Completed · View files in the mod library · $account", "已完成，可到模组库查看文件 · $account", "مكتمل · اعرض الملفات في مكتبة المودات · $account")
        DownloadCenterTaskStatus.Failed -> listOfNotNull(
            errorMessage ?: localizedAppText(language, "Download failed; retry is available", "下载失败，可重试下载", "فشل التنزيل؛ يمكنك إعادة المحاولة"),
            account,
        ).joinToString(" · ")
    }
}
