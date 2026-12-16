package top.apricityx.workshop.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.apricityx.workshop.DownloadCenterTaskStatus
import top.apricityx.workshop.DownloadCenterTaskUiState
import top.apricityx.workshop.DownloadCenterUiState
import top.apricityx.workshop.hasDeterminateProgress
import top.apricityx.workshop.localizedProgressDetails
import top.apricityx.workshop.progressFraction
import top.apricityx.workshop.localizedRemoveActionLabel
import top.apricityx.workshop.shouldAnimateProgress
import top.apricityx.workshop.localizedStatusLabel
import top.apricityx.workshop.localizedSummaryText
import top.apricityx.workshop.ui.component.MetricFlow
import top.apricityx.workshop.ui.component.ScreenSummaryCard
import top.apricityx.workshop.ui.component.SectionHeading
import top.apricityx.workshop.ui.component.WorkshopCenteredState
import top.apricityx.workshop.ui.component.WorkshopPanelCard
import top.apricityx.workshop.ui.component.WorkshopTextButton
import top.apricityx.workshop.ui.theme.workshopListContentPadding
import top.apricityx.workshop.ui.i18n.appText

@Composable
fun DownloadCenterScreen(
    state: DownloadCenterUiState,
    onClearFinished: () -> Unit,
    onOpenTask: (String) -> Unit,
    onRemoveTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = workshopListContentPadding(topExtra = 20.dp, bottomExtra = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenSummaryCard(
                title = appText("Download center", "下载中心", "مركز التنزيلات"),
                subtitle = appText("Download task status, progress, and logs are kept here. Exported files are managed in the mod library.", "这里保留下载任务的状态、进度和日志；已导出的文件统一到模组库管理。", "تُعرض هنا حالات مهام التنزيل وتقدمها وسجلاتها. تُدار الملفات المُصدّرة من مكتبة المودات."),
                metrics = listOf(
                    appText("Running ${state.runningCount}", "运行中 ${state.runningCount}", "قيد التشغيل ${state.runningCount}"),
                    appText("Queued ${state.queuedCount}", "排队 ${state.queuedCount}", "في قائمة الانتظار ${state.queuedCount}"),
                    appText("Paused ${state.pausedCount}", "暂停 ${state.pausedCount}", "متوقفة مؤقتاً ${state.pausedCount}"),
                    appText("History ${state.finishedCount}", "历史 ${state.finishedCount}", "السجل ${state.finishedCount}"),
                ),
            )
        }

        if (state.tasks.isEmpty()) {
            item {
                WorkshopCenteredState(
                    title = appText("Download center is empty", "下载中心还是空的", "مركز التنزيلات فارغ"),
                    message = appText("Choose a mod in Workshop and its download task will appear here.", "去创意工坊里选择模组后，任务会出现在这里。", "اختر موداً من Workshop وستظهر مهمة تنزيله هنا."),
                )
            }
        } else {
            if (state.activeTasks.isNotEmpty()) {
                item {
                    SectionHeading(
                        title = appText("Active", "正在进行", "النشطة"),
                        subtitle = appText("Includes running, queued, and paused tasks.", "包含运行中、排队中和已暂停的任务。", "تتضمن المهام قيد التشغيل والمنتظرة والمتوقفة مؤقتاً."),
                    )
                }

                items(state.activeTasks, key = { "active-${it.id}" }) { task ->
                    DownloadTaskCard(
                        task = task,
                        onOpenTask = { onOpenTask(task.id) },
                        onRemoveTask = { onRemoveTask(task.id) },
                    )
                }
            }

            if (state.historyTasks.isNotEmpty()) {
                item {
                    SectionHeading(
                        title = appText("History", "历史记录", "السجل"),
                        subtitle = appText("Completed and failed tasks are kept here so you can review their status and logs.", "已完成或失败的任务会保留在这里，方便查看状态和日志。", "تُحفظ المهام المكتملة والفاشلة هنا لمراجعة حالتها وسجلاتها."),
                    )
                }

                items(state.historyTasks, key = { "history-${it.id}" }) { task ->
                    DownloadTaskCard(
                        task = task,
                        onOpenTask = { onOpenTask(task.id) },
                        onRemoveTask = { onRemoveTask(task.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadTaskCard(
    task: DownloadCenterTaskUiState,
    onOpenTask: () -> Unit,
    onRemoveTask: () -> Unit,
) {
    WorkshopPanelCard(
        modifier = Modifier.clickable(onClick = onOpenTask),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = task.status.icon(),
                    contentDescription = null,
                    tint = task.status.tint(),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = task.itemTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = task.gameTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = task.localizedSummaryText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (task.status == DownloadCenterTaskStatus.Failed) 3 else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            MetricFlow(
                metrics = listOf(task.localizedStatusLabel()) + task.localizedProgressDetails().take(2),
            )

            if (task.hasDeterminateProgress()) {
                LinearProgressIndicator(
                    progress = { task.progressFraction() },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (task.shouldAnimateProgress()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                LinearProgressIndicator(
                    progress = { task.progressFraction() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WorkshopTextButton(onClick = onRemoveTask) {
                    Text(task.localizedRemoveActionLabel())
                }
            }
        }
    }
}

@Composable
private fun DownloadCenterTaskStatus.tint() =
    when (this) {
        DownloadCenterTaskStatus.Queued -> MaterialTheme.colorScheme.primary
        DownloadCenterTaskStatus.Running -> MaterialTheme.colorScheme.tertiary
        DownloadCenterTaskStatus.Paused -> MaterialTheme.colorScheme.secondary
        DownloadCenterTaskStatus.Success -> MaterialTheme.colorScheme.primary
        DownloadCenterTaskStatus.Failed -> MaterialTheme.colorScheme.error
    }

private fun DownloadCenterTaskStatus.icon(): ImageVector =
    when (this) {
        DownloadCenterTaskStatus.Queued -> Icons.Default.Download
        DownloadCenterTaskStatus.Running -> Icons.Default.Sync
        DownloadCenterTaskStatus.Paused -> Icons.Default.PauseCircle
        DownloadCenterTaskStatus.Success -> Icons.Default.CheckCircle
        DownloadCenterTaskStatus.Failed -> Icons.Default.ErrorOutline
    }
