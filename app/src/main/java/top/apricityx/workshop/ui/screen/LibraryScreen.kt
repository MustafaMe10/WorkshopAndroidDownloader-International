package top.apricityx.workshop.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.apricityx.workshop.LibraryErrorUiState
import top.apricityx.workshop.data.SteamGame
import top.apricityx.workshop.ui.component.GameShowcaseCard
import top.apricityx.workshop.ui.component.MessageTone
import top.apricityx.workshop.ui.component.ScreenSummaryCard
import top.apricityx.workshop.ui.component.SectionHeading
import top.apricityx.workshop.ui.component.WorkshopCenteredState
import top.apricityx.workshop.ui.component.WorkshopLoadingBlock
import top.apricityx.workshop.ui.component.WorkshopMessageBanner
import top.apricityx.workshop.ui.theme.workshopChromePadding
import top.apricityx.workshop.ui.theme.workshopListContentPadding
import top.apricityx.workshop.ui.i18n.appText

@Composable
fun LibraryScreen(
    games: List<SteamGame>,
    isLoading: Boolean,
    message: String?,
    error: LibraryErrorUiState?,
    onRetry: () -> Unit,
    onOpenGame: (SteamGame) -> Unit,
    onRemoveGame: (SteamGame) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        isLoading && games.isEmpty() -> WorkshopLoadingBlock(
            label = "",
            modifier = modifier.workshopChromePadding(topExtra = 24.dp, bottomExtra = 24.dp),
        )

        error != null && games.isEmpty() -> WorkshopCenteredState(
            title = appText("Game library failed to load", "游戏库加载失败", "فشل تحميل مكتبة الألعاب"),
            message = buildString {
                append(error.reason)
                if (error.showAcceleratorHint) {
                    append("\n\n啊哦，您的网络环境貌似不支持直连创意工坊，尝试开启科学上网或者开启加速器后重试。")
                }
            },
            actionLabel = appText("Retry", "重试", "إعادة المحاولة"),
            onAction = onRetry,
            modifier = modifier.workshopChromePadding(topExtra = 24.dp, bottomExtra = 24.dp),
        )

        games.isEmpty() -> WorkshopCenteredState(
            title = appText("Your game library is empty", "游戏库还是空的", "مكتبة الألعاب فارغة"),
            message = message ?: appText("Tap + in the top-right corner to add a game that supports Workshop.", "点右上角 + 添加支持创意工坊的游戏。", "اضغط على + في أعلى اليمين لإضافة لعبة تدعم Workshop."),
            modifier = modifier.workshopChromePadding(topExtra = 24.dp, bottomExtra = 24.dp),
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = workshopListContentPadding(topExtra = 20.dp, bottomExtra = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {

            if (isLoading) {
                item {
                    WorkshopMessageBanner(
                        message = appText("Refreshing game library", "正在刷新游戏库", "جارٍ تحديث مكتبة الألعاب"),
                        tone = MessageTone.Info,
                    )
                }
            }

            message?.let { info ->
                item {
                    WorkshopMessageBanner(
                        message = info,
                        tone = MessageTone.Info,
                    )
                }
            }

            item {
                SectionHeading(
                    title = appText("Added games", "已添加的游戏", "الألعاب المضافة"),
                    subtitle = appText("Tap “View Workshop” to open this game's Workshop list.", "点击“查看工坊”进入该游戏的创意工坊列表。", "اضغط على «عرض الورشة» لفتح قائمة Workshop الخاصة بهذه اللعبة."),
                )
            }

            items(games, key = { it.appId.toString() }) { game ->
                GameShowcaseCard(
                    game = game,
                    primaryActionLabel = appText("View Workshop", "查看工坊", "عرض الورشة"),
                    onPrimaryAction = { onOpenGame(game) },
                    secondaryActionLabel = appText("Remove from library", "移出游戏库", "إزالة من المكتبة"),
                    onSecondaryAction = { onRemoveGame(game) },
                )
            }
        }
    }
}
