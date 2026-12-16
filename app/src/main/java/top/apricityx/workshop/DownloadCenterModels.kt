package top.apricityx.workshop

import androidx.compose.runtime.Composable
import top.apricityx.workshop.ui.i18n.appText

import java.text.DecimalFormat
import kotlinx.serialization.Serializable
import top.apricityx.workshop.workshop.DownloadState

@Serializable
enum class DownloadCenterTaskStatus {
    Queued,
    Running,
    Paused,
    Success,
    Failed,
}

@Serializable
data class DownloadCenterProgressSnapshot(
    val writtenBytes: Long = 0L,
    val totalBytes: Long? = null,
    val completedChunks: Int = 0,
    val totalChunks: Int? = null,
    val completedFiles: Int = 0,
    val totalFiles: Int? = null,
    val speedBytesPerSecond: Long? = null,
)

@Serializable
data class DownloadCenterTaskUiState(
    val id: String,
    val appId: UInt,
    val publishedFileId: ULong,
    val gameTitle: String,
    val itemTitle: String,
    val boundAccountId: String? = null,
    val boundAccountName: String = "匿名",
    val status: DownloadCenterTaskStatus = DownloadCenterTaskStatus.Queued,
    val phase: DownloadState = DownloadState.Idle,
    val logs: List<String> = emptyList(),
    val files: List<ExportedDownloadFile> = emptyList(),
    val progress: DownloadCenterProgressSnapshot = DownloadCenterProgressSnapshot(),
    val errorMessage: String? = null,
    val enqueuedAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = enqueuedAtMillis,
) {
    val title: String
        get() = "$gameTitle / $itemTitle"
}

data class DownloadCenterUiState(
    val tasks: List<DownloadCenterTaskUiState> = emptyList(),
) {
    val displayTasks: List<DownloadCenterTaskUiState>
        get() = tasks.sortedWith(
            compareBy<DownloadCenterTaskUiState> { it.status.sortOrder() }
                .thenByDescending(DownloadCenterTaskUiState::displayOrderTimestamp)
                .thenByDescending(DownloadCenterTaskUiState::enqueuedAtMillis)
                .thenByDescending(DownloadCenterTaskUiState::updatedAtMillis),
        )

    val queuedCount: Int
        get() = tasks.count { it.status == DownloadCenterTaskStatus.Queued }

    val runningCount: Int
        get() = tasks.count { it.status == DownloadCenterTaskStatus.Running }

    val pausedCount: Int
        get() = tasks.count { it.status == DownloadCenterTaskStatus.Paused }

    val finishedCount: Int
        get() = tasks.count { it.status == DownloadCenterTaskStatus.Success || it.status == DownloadCenterTaskStatus.Failed }

    val activeCount: Int
        get() = queuedCount + runningCount

    val activeTasks: List<DownloadCenterTaskUiState>
        get() = displayTasks.filter {
            it.status == DownloadCenterTaskStatus.Running ||
                it.status == DownloadCenterTaskStatus.Queued ||
                it.status == DownloadCenterTaskStatus.Paused
        }

    val historyTasks: List<DownloadCenterTaskUiState>
        get() = displayTasks.filter {
            it.status == DownloadCenterTaskStatus.Success ||
                it.status == DownloadCenterTaskStatus.Failed
        }
}

fun DownloadCenterTaskUiState.canPause(): Boolean =
    status == DownloadCenterTaskStatus.Queued || status == DownloadCenterTaskStatus.Running

fun DownloadCenterTaskUiState.canResume(): Boolean =
    status == DownloadCenterTaskStatus.Paused || status == DownloadCenterTaskStatus.Failed

fun DownloadCenterTaskUiState.resumeActionLabel(): String =
    when (status) {
        DownloadCenterTaskStatus.Failed -> "重试下载"
        DownloadCenterTaskStatus.Paused -> "继续下载"
        else -> "继续下载"
    }

fun DownloadCenterTaskUiState.removeActionLabel(): String =
    when (status) {
        DownloadCenterTaskStatus.Queued,
        DownloadCenterTaskStatus.Running,
        DownloadCenterTaskStatus.Paused,
        -> "取消任务"

        DownloadCenterTaskStatus.Success,
        DownloadCenterTaskStatus.Failed,
        -> "删除任务"
    }

fun DownloadCenterTaskUiState.hasDeterminateProgress(): Boolean =
    status == DownloadCenterTaskStatus.Success ||
        progress.totalBytes != null ||
        progress.totalChunks != null ||
        progress.totalFiles != null

fun DownloadCenterTaskUiState.shouldAnimateProgress(): Boolean =
    status == DownloadCenterTaskStatus.Running && !hasDeterminateProgress()

fun DownloadCenterTaskUiState.progressFraction(): Float =
    when (status) {
        DownloadCenterTaskStatus.Queued -> 0f
        DownloadCenterTaskStatus.Success -> 1f
        DownloadCenterTaskStatus.Running,
        DownloadCenterTaskStatus.Paused,
        DownloadCenterTaskStatus.Failed,
        -> progress.fraction ?: 0f
    }

fun DownloadCenterTaskUiState.summaryText(): String =
    when (status) {
        DownloadCenterTaskStatus.Queued -> "排队中，等待开始下载 · 账号 $boundAccountName"
        DownloadCenterTaskStatus.Running -> listOfNotNull(
            phase.displayName(),
            progress.percentText(),
            progress.bytesText(),
            "账号 $boundAccountName",
        ).joinToString(" · ").ifBlank { "正在下载" }

        DownloadCenterTaskStatus.Paused -> listOfNotNull(
            "已暂停",
            progress.percentText(),
            progress.bytesText(),
            "账号 $boundAccountName",
        ).joinToString(" · ").ifBlank { "已暂停，可继续下载" }

        DownloadCenterTaskStatus.Success -> "已完成，可到模组库查看文件 · 账号 $boundAccountName"
        DownloadCenterTaskStatus.Failed -> listOfNotNull(errorMessage ?: "下载失败，可重试下载", "账号 $boundAccountName").joinToString(" · ")
    }

fun DownloadCenterTaskUiState.statusLabel(): String =
    status.displayName()

fun DownloadCenterTaskUiState.phaseLabel(): String =
    phase.displayName()

fun DownloadCenterTaskUiState.progressDetails(): List<String> =
    buildList {
        progress.percentText()?.let { add("总进度 $it") }
        progress.bytesText()?.let { add("数据 $it") }
        progress.chunkText()?.let { add("分块 $it") }
        progress.fileText()?.let { add("文件 $it") }
        progress.speedText()?.let { add("速度 $it") }
    }

private val DownloadCenterProgressSnapshot.fraction: Float?
    get() = when {
        totalBytes != null && totalBytes > 0L -> (writtenBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        totalChunks != null && totalChunks > 0 -> (completedChunks.toFloat() / totalChunks.toFloat()).coerceIn(0f, 1f)
        totalFiles != null && totalFiles > 0 -> (completedFiles.toFloat() / totalFiles.toFloat()).coerceIn(0f, 1f)
        else -> null
    }

private fun DownloadCenterProgressSnapshot.percentText(): String? =
    fraction?.let { value ->
        "${DecimalFormat("0.0").format(value * 100f)}%"
    }

private fun DownloadCenterProgressSnapshot.bytesText(): String? =
    when {
        writtenBytes > 0L && totalBytes != null && totalBytes > 0L ->
            "${formatBinaryFileSize(writtenBytes)} / ${formatBinaryFileSize(totalBytes)}"

        writtenBytes > 0L -> formatBinaryFileSize(writtenBytes)
        totalBytes != null && totalBytes > 0L -> "0 B / ${formatBinaryFileSize(totalBytes)}"
        else -> null
    }

private fun DownloadCenterProgressSnapshot.chunkText(): String? =
    totalChunks?.let { total -> "${completedChunks.coerceAtMost(total)} / $total" }

private fun DownloadCenterProgressSnapshot.fileText(): String? =
    totalFiles?.let { total -> "${completedFiles.coerceAtMost(total)} / $total" }

private fun DownloadCenterProgressSnapshot.speedText(): String? =
    speedBytesPerSecond?.takeIf { it > 0L }?.let { speed ->
        "${formatBinaryFileSize(speed)}/s"
    }

private fun DownloadState.displayName(): String =
    when (this) {
        DownloadState.Idle -> "等待中"
        DownloadState.Resolving -> "解析元数据"
        DownloadState.Connecting -> "连接内容服务器"
        DownloadState.Downloading -> "下载中"
        DownloadState.Paused -> "已暂停"
        DownloadState.Success -> "已完成"
        DownloadState.Failed -> "失败"
    }

fun DownloadCenterTaskStatus.displayName(): String =
    when (this) {
        DownloadCenterTaskStatus.Queued -> "排队中"
        DownloadCenterTaskStatus.Running -> "下载中"
        DownloadCenterTaskStatus.Paused -> "已暂停"
        DownloadCenterTaskStatus.Success -> "已完成"
        DownloadCenterTaskStatus.Failed -> "失败"
    }

private fun DownloadCenterTaskStatus.sortOrder(): Int =
    when (this) {
        DownloadCenterTaskStatus.Running -> 0
        DownloadCenterTaskStatus.Queued -> 1
        DownloadCenterTaskStatus.Paused -> 2
        DownloadCenterTaskStatus.Failed -> 3
        DownloadCenterTaskStatus.Success -> 4
    }

private fun DownloadCenterTaskUiState.displayOrderTimestamp(): Long =
    when (status) {
        DownloadCenterTaskStatus.Running,
        DownloadCenterTaskStatus.Queued,
        DownloadCenterTaskStatus.Paused,
        -> enqueuedAtMillis

        DownloadCenterTaskStatus.Success,
        DownloadCenterTaskStatus.Failed,
        -> updatedAtMillis
    }


@Composable
fun DownloadCenterTaskUiState.localizedResumeActionLabel(): String =
    when (status) {
        DownloadCenterTaskStatus.Failed -> appText("Retry download", "重试下载", "إعادة التنزيل")
        else -> appText("Resume download", "继续下载", "استئناف التنزيل")
    }

@Composable
fun DownloadCenterTaskUiState.localizedRemoveActionLabel(): String =
    when (status) {
        DownloadCenterTaskStatus.Queued,
        DownloadCenterTaskStatus.Running,
        DownloadCenterTaskStatus.Paused,
        -> appText("Cancel task", "取消任务", "إلغاء المهمة")
        DownloadCenterTaskStatus.Success,
        DownloadCenterTaskStatus.Failed,
        -> appText("Delete task", "删除任务", "حذف المهمة")
    }

@Composable
fun DownloadCenterTaskUiState.localizedSummaryText(): String {
    val localizedAccountName = if (boundAccountName == "匿名") appText("Anonymous", "匿名", "مجهول") else boundAccountName
    val accountLabel = appText("Account $localizedAccountName", "账号 $localizedAccountName", "الحساب $localizedAccountName")
    return when (status) {
        DownloadCenterTaskStatus.Queued ->
            appText("Queued, waiting to start · Account $localizedAccountName", "排队中，等待开始下载 · 账号 $localizedAccountName", "في قائمة الانتظار، بانتظار البدء · الحساب $localizedAccountName")
        DownloadCenterTaskStatus.Running -> listOfNotNull(
            phase.localizedDisplayName(),
            progress.percentText(),
            progress.bytesText(),
            accountLabel,
        ).joinToString(" · ").ifBlank {
            appText("Downloading", "正在下载", "جارٍ التنزيل")
        }
        DownloadCenterTaskStatus.Paused -> listOfNotNull(
            appText("Paused", "已暂停", "متوقف مؤقتاً"),
            progress.percentText(),
            progress.bytesText(),
            appText("Account $boundAccountName", "账号 $boundAccountName", "الحساب $boundAccountName"),
        ).joinToString(" · ").ifBlank {
            appText("Paused · can be resumed", "已暂停，可继续下载", "متوقف مؤقتاً · يمكن استئنافه")
        }
        DownloadCenterTaskStatus.Success ->
            appText("Completed · View files in the mod library · Account $localizedAccountName", "已完成，可到模组库查看文件 · 账号 $localizedAccountName", "مكتمل · اعرض الملفات في مكتبة المودات · الحساب $localizedAccountName")
        DownloadCenterTaskStatus.Failed -> listOfNotNull(
            errorMessage ?: appText("Download failed; you can retry", "下载失败，可重试下载", "فشل التنزيل؛ يمكنك إعادة المحاولة"),
            appText("Account $boundAccountName", "账号 $boundAccountName", "الحساب $boundAccountName"),
        ).joinToString(" · ")
    }
}

@Composable
fun DownloadCenterTaskUiState.localizedStatusLabel(): String =
    status.localizedDisplayName()

@Composable
fun DownloadCenterTaskUiState.localizedPhaseLabel(): String =
    phase.localizedDisplayName()

@Composable
fun DownloadCenterTaskUiState.localizedProgressDetails(): List<String> =
    buildList {
        progress.percentText()?.let { add(appText("Overall progress $it", "总进度 $it", "التقدم الكلي $it")) }
        progress.bytesText()?.let { add(appText("Data $it", "数据 $it", "البيانات $it")) }
        progress.chunkText()?.let { add(appText("Chunks $it", "分块 $it", "الأجزاء $it")) }
        progress.fileText()?.let { add(appText("Files $it", "文件 $it", "الملفات $it")) }
        progress.speedText()?.let { add(appText("Speed $it", "速度 $it", "السرعة $it")) }
    }

@Composable
private fun DownloadState.localizedDisplayName(): String =
    when (this) {
        DownloadState.Idle -> appText("Waiting", "等待中", "قيد الانتظار")
        DownloadState.Resolving -> appText("Resolving metadata", "解析元数据", "تحليل البيانات الوصفية")
        DownloadState.Connecting -> appText("Connecting to content server", "连接内容服务器", "الاتصال بخادم المحتوى")
        DownloadState.Downloading -> appText("Downloading", "下载中", "جارٍ التنزيل")
        DownloadState.Paused -> appText("Paused", "已暂停", "متوقف مؤقتاً")
        DownloadState.Success -> appText("Completed", "已完成", "مكتمل")
        DownloadState.Failed -> appText("Failed", "失败", "فشل")
    }

@Composable
private fun DownloadCenterTaskStatus.localizedDisplayName(): String =
    when (this) {
        DownloadCenterTaskStatus.Queued -> appText("Queued", "排队中", "في قائمة الانتظار")
        DownloadCenterTaskStatus.Running -> appText("Downloading", "下载中", "جارٍ التنزيل")
        DownloadCenterTaskStatus.Paused -> appText("Paused", "已暂停", "متوقف مؤقتاً")
        DownloadCenterTaskStatus.Success -> appText("Completed", "已完成", "مكتمل")
        DownloadCenterTaskStatus.Failed -> appText("Failed", "失败", "فشل")
    }
