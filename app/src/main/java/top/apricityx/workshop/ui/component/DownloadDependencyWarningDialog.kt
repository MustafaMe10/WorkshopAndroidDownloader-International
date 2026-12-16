package top.apricityx.workshop.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.apricityx.workshop.data.WorkshopBrowseItem
import top.apricityx.workshop.data.WorkshopRequiredItem
import top.apricityx.workshop.ui.i18n.appText

@Composable
fun DownloadDependencyWarningDialog(
    item: WorkshopBrowseItem,
    requiredItems: List<WorkshopRequiredItem>,
    onDismissRequest: () -> Unit,
    onDownloadAllWithDependencies: () -> Unit,
    onDownloadOnlyCurrent: () -> Unit,
) {
    WorkshopDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(appText("Some dependencies are not downloaded", "还有前置未下载", "بعض المتطلبات لم تُنزّل بعد")) },
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End,
            ) {
                WorkshopButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDownloadAllWithDependencies,
                ) {
                    Text(appText("Download all dependencies and the mod", "下载所有前置并下载模组", "تنزيل كل المتطلبات والمود"))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                ) {
                    WorkshopTextButton(onClick = onDismissRequest) {
                        Text(appText("Cancel", "取消", "إلغاء"))
                    }
                    WorkshopOutlinedButton(onClick = onDownloadOnlyCurrent) {
                        Text(appText("Download mod only", "只下载模组", "تنزيل المود فقط"))
                    }
                }
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(appText("“${item.title}” has ${requiredItems.size} Workshop dependencies that have not been downloaded.", "「${item.title}」还有 ${requiredItems.size} 个前置工坊物品未下载。", "يحتوي «${item.title}» على ${requiredItems.size} من متطلبات Workshop التي لم تُنزّل بعد."))
            Text(appText("You can download all dependencies before downloading the mod, or download only the current mod.", "你可以选择下载所有前置后再下载模组，或者只下载当前模组。", "يمكنك تنزيل جميع المتطلبات قبل تنزيل المود، أو تنزيل المود الحالي فقط."))
            Text(
                text = requiredItems.joinToString(separator = "\n") { "• ${it.title}" },
            )
        }
    }
}
