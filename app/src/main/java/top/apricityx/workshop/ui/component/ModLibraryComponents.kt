package top.apricityx.workshop.ui.component

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import top.apricityx.workshop.DownloadedModEntry
import top.apricityx.workshop.LEGACY_MOD_VERSION_ID
import top.apricityx.workshop.ModUpdateCheckResult
import top.apricityx.workshop.ModUpdateCheckStatus
import top.apricityx.workshop.ui.i18n.appText

private val modLibraryTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

@Composable
internal fun buildModEntryMetrics(entry: DownloadedModEntry): List<String> =
    listOf(
        "AppID ${entry.appId}",
        appText("Mod ${entry.publishedFileId}", "模组 ${entry.publishedFileId}", "المود ${entry.publishedFileId}"),
        appText("Files ${entry.files.size}", "文件 ${entry.files.size}", "الملفات ${entry.files.size}"),
        appText("Synced ${formatModLibraryTimestamp(entry.storedAtMillis)}", "同步 ${formatModLibraryTimestamp(entry.storedAtMillis)}", "تمت المزامنة ${formatModLibraryTimestamp(entry.storedAtMillis)}"),
    )

internal fun formatModLibraryTimestamp(timestampMillis: Long): String =
    modLibraryTimeFormatter.format(
        Instant.ofEpochMilli(timestampMillis).atZone(ZoneId.systemDefault()),
    )


@Composable
internal fun DownloadedModEntry.localizedVersionLabel(): String =
    versionUpdatedAtMillis?.let {
        appText(
            "Workshop updated ${formatModLibraryTimestamp(it)}",
            "工坊更新 ${formatModLibraryTimestamp(it)}",
            "تحديث Workshop ${formatModLibraryTimestamp(it)}",
        )
    } ?: if (versionId == LEGACY_MOD_VERSION_ID) {
        appText("Legacy import", "旧版导入", "استيراد قديم")
    } else {
        versionId
    }

@Composable
internal fun ModUpdateStatusText(
    result: ModUpdateCheckResult?,
    modifier: Modifier = Modifier,
) {
    val message = result?.displayText()?.takeIf(String::isNotBlank) ?: return
    Text(
        text = message,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = when (result.status) {
            ModUpdateCheckStatus.UpdateAvailable -> MaterialTheme.colorScheme.primary
            ModUpdateCheckStatus.Failed -> MaterialTheme.colorScheme.error
            ModUpdateCheckStatus.Checking -> MaterialTheme.colorScheme.secondary
            ModUpdateCheckStatus.UpToDate,
            ModUpdateCheckStatus.Unknown,
            -> MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}

@Composable
internal fun ModPreviewImage(
    previewImagePath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fillMaxWidth: Boolean = true,
) {
    if (previewImagePath.isNullOrBlank()) {
        return
    }

    AsyncImage(
        model = previewImagePath,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = if (fillMaxWidth) {
            modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        } else {
            modifier.aspectRatio(16f / 9f)
        },
    )
}

@Composable
private fun ModUpdateCheckResult.displayText(): String =
    when (status) {
        ModUpdateCheckStatus.Unknown -> ""
        ModUpdateCheckStatus.Checking -> appText("Checking for Workshop updates", "正在检查创意工坊更新", "جارٍ التحقق من تحديثات Workshop")
        ModUpdateCheckStatus.UpToDate -> remoteUpdatedAtMillis
            ?.let { appText("Up to date; Workshop updated ${formatModLibraryTimestamp(it)}", "已是最新，工坊更新于 ${formatModLibraryTimestamp(it)}", "محدّث؛ آخر تحديث في Workshop ${formatModLibraryTimestamp(it)}") }
            ?: appText("Up to date", "已是最新", "محدّث")
        ModUpdateCheckStatus.UpdateAvailable -> remoteUpdatedAtMillis
            ?.let { appText("Update found; Workshop updated ${formatModLibraryTimestamp(it)}", "发现更新，工坊更新于 ${formatModLibraryTimestamp(it)}", "تم العثور على تحديث؛ آخر تحديث في Workshop ${formatModLibraryTimestamp(it)}") }
            ?: appText("Update available", "发现更新", "يتوفر تحديث")
        ModUpdateCheckStatus.Failed -> message ?: appText("Update check failed", "检查更新失败", "فشل التحقق من التحديثات")
    }
