package top.apricityx.workshop.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import top.apricityx.workshop.AddGameUiState
import top.apricityx.workshop.data.SteamGame
import top.apricityx.workshop.ui.component.GameShowcaseCard
import top.apricityx.workshop.ui.component.MessageTone
import top.apricityx.workshop.ui.component.ScreenSummaryCard
import top.apricityx.workshop.ui.component.SectionHeading
import top.apricityx.workshop.ui.component.WorkshopCenteredState
import top.apricityx.workshop.ui.component.WorkshopLoadingBlock
import top.apricityx.workshop.ui.component.WorkshopMessageBanner
import top.apricityx.workshop.ui.component.WorkshopPanelCard
import top.apricityx.workshop.ui.component.WorkshopButton
import top.apricityx.workshop.ui.component.WorkshopOutlinedTextField
import top.apricityx.workshop.ui.theme.workshopListContentPadding
import top.apricityx.workshop.ui.i18n.appText

@Composable
fun AddGameScreen(
    state: AddGameUiState,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onDirectAppIdChange: (String) -> Unit,
    onAddById: () -> Unit,
    onAddGame: (SteamGame) -> Unit,
    onOpenGame: (SteamGame) -> Unit,
    onRetryFeaturedLoad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = workshopListContentPadding(topExtra = 20.dp, bottomExtra = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenSummaryCard(
                title = appText("Add game", "添加游戏", "إضافة لعبة"),
                subtitle = appText("Search by game name, enter a GameID directly, or quickly add a popular Workshop game.", "你可以搜索游戏名、直接输入 GameID，或者从热门创意工坊游戏里快速加入。", "يمكنك البحث باسم اللعبة، أو إدخال GameID مباشرةً، أو إضافة لعبة شائعة من Workshop."),
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        item {
            WorkshopPanelCard {
                Text(
                    text = appText("Search games", "搜索游戏", "البحث عن الألعاب"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WorkshopOutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        label = { Text(appText("Search games", "搜索游戏", "البحث عن الألعاب")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    WorkshopButton(onClick = onSearch, modifier = Modifier.padding(top = 8.dp)) {
                        Text(appText("Search", "搜索", "بحث"))
                    }
                }
            }
        }

        item {
            WorkshopPanelCard {
                Text(
                    text = appText("Enter GameID directly", "直接填写 GameID", "أدخل GameID مباشرةً"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WorkshopOutlinedTextField(
                        value = state.directAppIdText,
                        onValueChange = onDirectAppIdChange,
                        label = { Text(appText("Enter GameID directly", "直接填写 GameID", "أدخل GameID مباشرةً")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    WorkshopButton(onClick = onAddById, modifier = Modifier.padding(top = 8.dp)) {
                        Text(appText("Add", "添加", "إضافة"))
                    }
                }
            }
        }

        state.message?.let { message ->
            item {
                WorkshopMessageBanner(
                    message = message,
                    tone = if (message.contains("失败") || message.contains("超时")) MessageTone.Error else MessageTone.Info,
                )
            }
        }

        if (state.isSearching) {
            item {
                WorkshopLoadingBlock(label = appText("Searching for games that support Workshop…", "正在搜索支持创意工坊的游戏。", "جارٍ البحث عن الألعاب التي تدعم Workshop…"))
            }
        }

        if (state.searchResults.isNotEmpty()) {
            item {
                SectionHeading(
                    title = appText("Search results", "搜索结果", "نتائج البحث"),
                    subtitle = appText("Add a result to your library or open its Workshop right away.", "找到后可以直接加入游戏库，或者马上打开它的创意工坊。", "يمكنك إضافة اللعبة إلى مكتبتك أو فتح Workshop الخاص بها مباشرةً."),
                )
            }

            items(state.searchResults, key = { "search-${it.appId}" }) { game ->
                GameShowcaseCard(
                    game = game,
                    primaryActionLabel = appText("Add to library", "加入游戏库", "إضافة إلى المكتبة"),
                    onPrimaryAction = { onAddGame(game) },
                    secondaryActionLabel = appText("Open directly", "直接打开", "فتح مباشرةً"),
                    onSecondaryAction = { onOpenGame(game) },
                )
            }
        } else if (state.searchQuery.isNotBlank() && !state.isSearching && !state.searchRequestFailed) {
            item {
                WorkshopCenteredState(
                    title = appText("No results found", "没有找到结果", "لم يتم العثور على نتائج"),
                    message = appText("Try a shorter keyword or enter the game's AppID directly.", "试试更短的关键字，或者直接填写游戏的 AppID。", "جرّب كلمة بحث أقصر أو أدخل AppID اللعبة مباشرةً."),
                )
            }
        }

        item {
            SectionHeading(
                title = appText("Popular Workshop games", "热门创意工坊游戏", "ألعاب Workshop الشائعة"),
            )
        }

        if (state.isLoadingFeatured) {
            item {
                WorkshopLoadingBlock(label = appText("Loading popular Workshop games…", "正在加载热门创意工坊游戏。", "جارٍ تحميل ألعاب Workshop الشائعة…"))
            }
        } else if (state.featuredGames.isEmpty() && !state.featuredErrorMessage.isNullOrBlank()) {
            item {
                WorkshopCenteredState(
                    title = appText("Loading failed", "加载失败", "فشل التحميل"),
                    message = state.featuredErrorMessage,
                    actionLabel = appText("Retry", "重试", "إعادة المحاولة"),
                    onAction = onRetryFeaturedLoad,
                )
            }
        } else if (state.featuredGames.isEmpty()) {
            item {
                WorkshopCenteredState(
                    title = localizedText("No featured recommendations right now", "暂时没有热门推荐", "لا توجد توصيات شائعة حالياً"),
                    message = appText("Try again later, or add a game using search or GameID.", "稍后重试，或者直接使用搜索 / GameID 添加。", "أعد المحاولة لاحقاً، أو أضف لعبة باستخدام البحث أو GameID."),
                )
            }
        } else {
            items(state.featuredGames, key = { "featured-${it.appId}" }) { game ->
                GameShowcaseCard(
                    game = game,
                    primaryActionLabel = appText("Add to library", "加入游戏库", "إضافة إلى المكتبة"),
                    onPrimaryAction = { onAddGame(game) },
                    secondaryActionLabel = appText("Open directly", "直接打开", "فتح مباشرةً"),
                    onSecondaryAction = { onOpenGame(game) },
                )
            }
        }
    }
}
