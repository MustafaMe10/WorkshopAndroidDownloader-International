package top.apricityx.workshop.ui.screen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import top.apricityx.workshop.WorkshopModStatus
import top.apricityx.workshop.WorkshopItemDetailUiState
import top.apricityx.workshop.formatBinaryFileSize
import top.apricityx.workshop.workshopChangeNotesUrl
import top.apricityx.workshop.data.WorkshopBrowseItem
import top.apricityx.workshop.data.WorkshopComment
import top.apricityx.workshop.data.WorkshopRequiredItem
import top.apricityx.workshop.ui.component.WorkshopChangeNotesDialog
import top.apricityx.workshop.ui.component.MessageTone
import top.apricityx.workshop.ui.component.MetricPill
import top.apricityx.workshop.ui.component.MetricFlow
import top.apricityx.workshop.ui.component.ScreenSummaryCard
import top.apricityx.workshop.ui.component.WorkshopButton
import top.apricityx.workshop.ui.component.WorkshopCenteredState
import top.apricityx.workshop.ui.component.WorkshopLoadingBlock
import top.apricityx.workshop.ui.component.WorkshopMessageBanner
import top.apricityx.workshop.ui.component.WorkshopOutlinedButton
import top.apricityx.workshop.ui.component.WorkshopPanelCard
import top.apricityx.workshop.ui.theme.workshopChromePadding
import top.apricityx.workshop.ui.i18n.appText

@Composable
internal fun WorkshopItemDetailScreen(
    state: WorkshopItemDetailUiState,
    downloadedItemIds: Set<ULong>,
    isInModLibrary: Boolean,
    modStatus: WorkshopModStatus,
    onRetry: () -> Unit,
    onRetryComments: () -> Unit,
    onLoadPreviousCommentsPage: () -> Unit,
    onLoadNextCommentsPage: () -> Unit,
    onTranslateDescription: () -> Unit,
    onAddToLibrary: () -> Unit,
    onDownload: (WorkshopBrowseItem) -> Unit,
    onViewDownloadedMod: (WorkshopBrowseItem) -> Unit,
    onOpenRequiredItem: (WorkshopBrowseItem) -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = state.detail
    val description = detail?.description?.ifBlank { state.item.descriptionSnippet }.orEmpty()
    val canTranslateDescription = detail != null && description.isNotBlank()
    val changeNotes = detail?.changeNotes.orEmpty()
    val changeNotesUrl = detail?.changeNotesUrl ?: workshopChangeNotesUrl(state.item.publishedFileId)
    var showChangeNotesDialog by remember(
        state.item.publishedFileId,
        changeNotes,
    ) {
        mutableStateOf(false)
    }
    val summaryMetrics = buildList {
        add(
            WorkshopItemSummaryMetric(
                icon = Icons.Default.Person,
                label = appText("Author", "作者", "المؤلف"),
                value = detail?.authorName ?: state.item.authorName,
            ),
        )
        detail?.subscriptions?.let {
            add(
                WorkshopItemSummaryMetric(
                    icon = Icons.Default.Download,
                    label = appText("Subscriptions", "订阅", "الاشتراكات"),
                    value = formatCount(it),
                ),
            )
        }
        detail?.views?.let {
            add(
                WorkshopItemSummaryMetric(
                    icon = Icons.Default.Visibility,
                    label = appText("Views", "浏览", "المشاهدات"),
                    value = formatCount(it),
                ),
            )
        }
        detail?.fileSizeBytes?.let {
            add(
                WorkshopItemSummaryMetric(
                    icon = Icons.Default.Storage,
                    label = appText("Size", "大小", "الحجم"),
                    value = formatBinaryFileSize(it),
                ),
            )
        }
        detail?.requiredItems?.takeIf { requiredItems -> requiredItems.isNotEmpty() }?.let { requiredItems ->
            add(
                WorkshopItemSummaryMetric(
                    icon = Icons.Default.Extension,
                    label = appText("Dependencies", "前置", "المتطلبات"),
                    value = requiredItems.size.toString(),
                ),
            )
        }
        detail?.commentCount?.let {
            add(
                WorkshopItemSummaryMetric(
                    icon = Icons.AutoMirrored.Filled.Comment,
                    label = appText("Comments", "评论", "التعليقات"),
                    value = formatCount(it),
                ),
            )
        }
    }

    if (state.showConnectionErrorState) {
        WorkshopCenteredState(
            title = appText("Oops, loading timed out", "啊哦，加载超时", "عذراً، انتهت مهلة التحميل"),
            message = state.message
                ?: appText("Your network may not support direct access to Steam Workshop. Try a supported network route or accelerator, then retry.", "啊哦，加载超时，您的网络环境可能不支持直连创意工坊，请开启加速器加速 steam 或科学上网后重试。", "قد لا تدعم شبكتك الاتصال المباشر بـ Steam Workshop. جرّب مسار اتصال مناسباً أو مسرّعاً ثم أعد المحاولة."),
            actionLabel = appText("Retry", "重试", "إعادة المحاولة"),
            onAction = onRetry,
            modifier = modifier.workshopChromePadding(topExtra = 24.dp, bottomExtra = 24.dp),
        )
    } else {
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .workshopChromePadding(topExtra = 8.dp, bottomExtra = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenSummaryCard(
                title = detail?.title ?: state.item.title,
                subtitle = "PublishedFileID ${state.item.publishedFileId}",
            ) {
                if (summaryMetrics.isNotEmpty()) {
                    WorkshopItemSummaryMetricFlow(metrics = summaryMetrics)
                }
                WorkshopDetailHeaderImage(
                    thumbnailUrl = state.item.previewImageUrl,
                    fullImageUrl = detail?.previewImageUrl,
                    contentDescription = state.item.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                )

                WorkshopOutlinedButton(
                    onClick = onAddToLibrary,
                    enabled = !isInModLibrary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isInModLibrary) appText("In mod library", "已在模组库中", "موجود في مكتبة المودات") else appText("Add to library", "添加到库", "إضافة إلى المكتبة"))
                }

                WorkshopButton(
                    onClick = {
                        if (modStatus.isViewActionEnabled()) {
                            onViewDownloadedMod(state.item)
                        } else if (modStatus.isDownloadActionEnabled()) {
                            onDownload(state.item)
                        }
                    },
                    enabled = modStatus.isViewActionEnabled() || modStatus.isDownloadActionEnabled(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CompositionLocalProvider(LocalContentColor provides Color.Black) {
                        if (modStatus == WorkshopModStatus.Downloading) {
                            DownloadingAnimatedIcon(tint = Color.Black)
                        } else {
                            Icon(
                                imageVector = modStatus.actionIcon(),
                                contentDescription = null,
                                tint = Color.Black,
                            )
                        }
                        Text(
                            text = " ${modStatus.actionLabel()}",
                            color = Color.Black,
                        )
                    }
                }

                if (state.message != null) {
                    WorkshopOutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                        )
                        Text(appText(" Retry loading details", " 重试加载详情", " إعادة محاولة تحميل التفاصيل"))
                    }
                }
            }

            if (
                description.isNotBlank() ||
                canTranslateDescription ||
                detail != null ||
                state.translationErrorMessage != null ||
                !state.translatedDescription.isNullOrBlank()
            ) {
                WorkshopPanelCard {
                    Text(
                        text = appText("Description", "简介", "الوصف"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (description.isNotBlank()) {
                        if (state.translatedDescription != null) {
                            Text(
                                text = appText("Original", "原文", "النص الأصلي"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        SelectionContainer {
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    if (canTranslateDescription) {
                        WorkshopOutlinedButton(
                            onClick = onTranslateDescription,
                            enabled = !state.isTranslatingDescription,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (state.isTranslatingDescription) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(appText(" Translating description…", " 正在翻译描述…", " جارٍ ترجمة الوصف…"))
                            } else {
                                Text(
                                    if (state.translatedDescription == null) {
                                        appText("Translate description", "翻译描述", "ترجمة الوصف")
                                    } else {
                                        appText("Translate description again", "重新翻译描述", "إعادة ترجمة الوصف")
                                    },
                                )
                            }
                        }
                    }

                    if (detail != null) {
                        WorkshopOutlinedButton(
                            onClick = {
                                if (changeNotes.isNotBlank()) {
                                    showChangeNotesDialog = true
                                } else {
                                    onOpenExternalUrl(changeNotesUrl)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(appText("View changelog", "查看更新日志", "عرض سجل التغييرات"))
                        }
                    }

                    state.translationErrorMessage?.let { translationErrorMessage ->
                        WorkshopMessageBanner(
                            message = translationErrorMessage,
                            tone = MessageTone.Error,
                        )
                    }

                    state.translatedDescription?.takeIf(String::isNotBlank)?.let { translatedDescription ->
                        Text(
                            text = appText("Translation", "译文", "الترجمة"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        SelectionContainer {
                            Text(
                                text = translatedDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            if (state.isLoading) {
                WorkshopLoadingBlock(label = appText("Loading more mod details…", "正在加载更完整的模组详情。", "جارٍ تحميل تفاصيل إضافية للمود…"))
            }

            state.message?.let { message ->
                WorkshopMessageBanner(
                    message = localizedText("$message\nIf your network is unstable, try again later. Downloads are still available.", "$message\n如果网络不稳定，可以稍后重试；下载功能仍可直接使用。", "$message\nإذا كانت الشبكة غير مستقرة، فأعد المحاولة لاحقاً؛ لا يزال بإمكانك التنزيل."),
                    tone = MessageTone.Error,
                )
            }

            detail?.requiredItems?.takeIf { requiredItems -> requiredItems.isNotEmpty() }?.let { requiredItems ->
                WorkshopPanelCard {
                    Text(
                        text = appText("Dependencies", "前置内容", "المتطلبات"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = appText("Before downloading this item, prepare these ${requiredItems.size} required Workshop items.", "下载这个内容前，建议先准备以下 ${requiredItems.size} 个前置工坊物品。", "قبل تنزيل هذا العنصر، يُنصح بتجهيز عناصر Workshop المطلوبة وعددها ${requiredItems.size}."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    requiredItems.forEach { requiredItem ->
                        RequiredItemLine(
                            item = requiredItem,
                            isDownloaded = requiredItem.publishedFileId in downloadedItemIds,
                            onClick = { onOpenRequiredItem(requiredItem.toBrowseItem()) },
                        )
                    }
                }
            }

            detail?.let {
                WorkshopPanelCard {
                    Text(
                        text = appText("Comments", "评论区", "التعليقات"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = when {
                            state.isLoadingComments && it.comments.isEmpty() ->
                                appText("Loading comments…", "评论区加载中…", "جارٍ تحميل التعليقات…")
                            it.commentCount == 0L ->
                                appText("This mod has no public comments yet.", "这件模组目前没有公开评论。", "لا توجد تعليقات عامة لهذا المود حالياً.")
                            it.commentCount != null && it.commentTotalPages != null ->
                                appText("Page ${it.commentPage} of ${it.commentTotalPages}; ${formatCount(it.commentCount)} Steam comments in total.", "当前第 ${it.commentPage} / ${it.commentTotalPages} 页，Steam 共 ${formatCount(it.commentCount)} 条评论。", "الصفحة ${it.commentPage} من ${it.commentTotalPages}؛ إجمالي تعليقات Steam هو ${formatCount(it.commentCount)}.")
                            it.commentCount != null ->
                                appText("Page ${it.commentPage}; ${formatCount(it.commentCount)} Steam comments in total.", "当前第 ${it.commentPage} 页，Steam 共 ${formatCount(it.commentCount)} 条评论。", "الصفحة ${it.commentPage}؛ إجمالي تعليقات Steam هو ${formatCount(it.commentCount)}.")
                            it.comments.isNotEmpty() ->
                                appText("Page ${it.commentPage}; ${it.comments.size} public comments loaded.", "当前第 ${it.commentPage} 页，已加载 ${it.comments.size} 条公开评论。", "الصفحة ${it.commentPage}؛ تم تحميل ${it.comments.size} تعليقاً عاماً.")
                            else ->
                                appText("No public comments could be loaded. You can also open the Steam comments page directly.", "暂时没有读取到公开评论，你也可以直接打开 Steam 评论页查看。", "تعذّر تحميل التعليقات العامة حالياً. يمكنك أيضاً فتح صفحة تعليقات Steam مباشرةً.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    state.commentErrorMessage?.let { commentErrorMessage ->
                        WorkshopMessageBanner(
                            message = commentErrorMessage,
                            tone = MessageTone.Error,
                        )
                        WorkshopOutlinedButton(
                            onClick = onRetryComments,
                            enabled = !state.isLoadingComments,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                            )
                            Text(appText(" Retry loading comments", " 重试加载评论", " إعادة محاولة تحميل التعليقات"))
                        }
                    }

                    if (state.isLoadingComments) {
                        CommentLoadingBlock(
                            message = if (it.comments.isEmpty()) {
                                appText("Loading", "加载中", "جارٍ التحميل")
                            } else {
                                appText("Loading comments…", "正在加载评论…", "جارٍ تحميل التعليقات…")
                            },
                        )
                    }

                    if (it.commentTotalPages?.let { totalPages -> totalPages > 1 } == true ||
                        it.hasPreviousCommentPage ||
                        it.hasNextCommentPage
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            WorkshopOutlinedButton(
                                onClick = onLoadPreviousCommentsPage,
                                enabled = !state.isLoadingComments && it.hasPreviousCommentPage,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(appText("Previous", "上一页", "السابق"))
                            }
                            WorkshopOutlinedButton(
                                onClick = onLoadNextCommentsPage,
                                enabled = !state.isLoadingComments && it.hasNextCommentPage,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(appText("Next", "下一页", "التالي"))
                            }
                        }
                    }

                    it.comments.forEach { comment ->
                        CommentLine(comment = comment)
                    }

                    WorkshopOutlinedButton(
                        onClick = { onOpenExternalUrl(it.commentsUrl) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            appText("Open this comments page in Steam", "在 Steam 中打开对应评论页", "فتح صفحة التعليقات هذه في Steam"),
                        )
                    }
                }

                WorkshopPanelCard {
                    Text(
                        text = appText("Mod information", "模组信息", "معلومات المود"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    MetricFlow(
                        metrics = listOfNotNull(
                            it.timeUpdatedEpochSeconds?.let(::formatUpdatedTime)?.let { value -> appText("Updated $value", "更新 $value", "تم التحديث $value") },
                            it.favorited?.let(::formatCount)?.let { value -> appText("Favorites $value", "收藏 $value", "المفضلة $value") },
                            it.tags.takeIf { tags -> tags.isNotEmpty() }?.let { tags -> appText("${tags.size} tags", "标签 ${tags.size}", "${tags.size} وسوم") },
                        ),
                    )
                    DetailLine(
                        label = appText("File size", "文件大小", "حجم الملف"),
                        value = it.fileSizeBytes?.let(::formatBinaryFileSize) ?: appText("Unknown", "未知", "غير معروف"),
                    )
                    DetailLine(label = appText("Updated", "更新时间", "وقت التحديث"), value = it.timeUpdatedEpochSeconds?.let(::formatUpdatedTime) ?: appText("Unknown", "未知", "غير معروف"))
                    DetailLine(label = appText("Subscriptions", "订阅数", "عدد الاشتراكات"), value = it.subscriptions?.let(::formatCount) ?: appText("Unknown", "未知", "غير معروف"))
                    DetailLine(label = appText("Favorites", "收藏数", "عدد المفضّلات"), value = it.favorited?.let(::formatCount) ?: appText("Unknown", "未知", "غير معروف"))
                    DetailLine(label = appText("Views", "浏览量", "عدد المشاهدات"), value = it.views?.let(::formatCount) ?: appText("Unknown", "未知", "غير معروف"))
                    DetailLine(
                        label = appText("Tags", "标签", "الوسوم"),
                        value = it.tags.takeIf { tags -> tags.isNotEmpty() }?.joinToString(" / ") ?: appText("No tags", "暂无标签", "لا توجد وسوم"),
                    )
                }
            }
        }
    }

    if (showChangeNotesDialog) {
        WorkshopChangeNotesDialog(
            title = detail?.title?.ifBlank { state.item.title } ?: state.item.title,
            markdown = changeNotes,
            onDismissRequest = { showChangeNotesDialog = false },
            onOpenExternalUrl = { onOpenExternalUrl(changeNotesUrl) },
        )
    }
}

@Composable
private fun CommentLoadingBlock(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
        )
        Text(
            text = " $message",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CommentLine(
    comment: WorkshopComment,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = comment.authorName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                MetricPill(
                    text = comment.postedEpochSeconds
                        ?.let(::formatUpdatedTime)
                        ?: comment.postedDisplayText.ifBlank { appText("Unknown time", "时间未知", "وقت غير معروف") },
                )
            }
            SelectionContainer {
                Text(
                    text = comment.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun WorkshopDetailHeaderImage(
    thumbnailUrl: String,
    fullImageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.clip(MaterialTheme.shapes.large)) {
        if (thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        val resolvedFullImageUrl = fullImageUrl?.ifBlank { null }
        if (resolvedFullImageUrl != null && resolvedFullImageUrl != thumbnailUrl) {
            AsyncImage(
                model = resolvedFullImageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (thumbnailUrl.isBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RequiredItemLine(
    item: WorkshopRequiredItem,
    isDownloaded: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isDownloaded) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.previewImageUrl.isNotBlank()) {
                AsyncImage(
                    model = item.previewImageUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(MaterialTheme.shapes.medium),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = appText("No\ncover", "暂无\n封面", "لا يوجد\nغلاف"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isDownloaded) {
                        MetricPill(text = appText("Downloaded", "已下载", "تم التنزيل"))
                    }
                }
                Text(
                    text = item.descriptionSnippet.ifBlank { appText("No description", "暂无描述", "لا يوجد وصف") },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun formatUpdatedTime(epochSeconds: Long): String =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        .format(
            Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneId.systemDefault()),
        )

private fun formatCount(value: Long): String = "%,d".format(value)

private data class WorkshopItemSummaryMetric(
    val icon: ImageVector,
    val label: String,
    val value: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkshopItemSummaryMetricFlow(
    metrics: List<WorkshopItemSummaryMetric>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        metrics.forEach { metric ->
            WorkshopItemSummaryMetricPill(metric = metric)
        }
    }
}

@Composable
private fun WorkshopItemSummaryMetricPill(
    metric: WorkshopItemSummaryMetric,
    modifier: Modifier = Modifier,
) {
    val isLiquidGlass = top.apricityx.workshop.ui.theme.isLiquidGlassFrontendEnabled()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (isLiquidGlass) {
            MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.22f else 0.16f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = if (isLiquidGlass) {
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.14f else 0.1f),
            )
        } else {
            null
        },
        tonalElevation = if (isLiquidGlass) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = metric.icon,
                contentDescription = metric.label,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = metric.value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
