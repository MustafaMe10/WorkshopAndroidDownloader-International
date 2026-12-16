package top.apricityx.workshop

enum class WorkshopBrowseSortOption(
    val browseSortValue: String,
    val actualSortValue: String,
    val supportsTimeWindow: Boolean,
) {
    MostPopular(
        browseSortValue = "trend",
        actualSortValue = "trend",
        supportsTimeWindow = true,
    ),
    MostRecent(
        browseSortValue = "mostrecent",
        actualSortValue = "mostrecent",
        supportsTimeWindow = false,
    ),
    LastUpdated(
        browseSortValue = "lastupdated",
        actualSortValue = "lastupdated",
        supportsTimeWindow = false,
    ),
    MostSubscribed(
        browseSortValue = "totaluniquesubscribers",
        actualSortValue = "totaluniquesubscribers",
        supportsTimeWindow = false,
    ),
}

enum class WorkshopBrowseTimeWindow(
    val daysValue: Int,
) {
    Today(1),
    OneWeek(7),
    ThirtyDays(30),
    ThreeMonths(90),
    SixMonths(180),
    OneYear(365),
    AllTime(-1),
}

fun WorkshopBrowseSortOption.displayName(language: AppLanguage = AppLanguage.English): String =
    when (this) {
        WorkshopBrowseSortOption.MostPopular -> when (language) {
            AppLanguage.English -> "Popular"
            AppLanguage.SimplifiedChinese -> "热门"
            AppLanguage.Arabic -> "الأكثر شعبية"
        }
        WorkshopBrowseSortOption.MostRecent -> when (language) {
            AppLanguage.English -> "Recently published"
            AppLanguage.SimplifiedChinese -> "最新发布"
            AppLanguage.Arabic -> "الأحدث نشراً"
        }
        WorkshopBrowseSortOption.LastUpdated -> when (language) {
            AppLanguage.English -> "Recently updated"
            AppLanguage.SimplifiedChinese -> "最近更新"
            AppLanguage.Arabic -> "الأحدث تحديثاً"
        }
        WorkshopBrowseSortOption.MostSubscribed -> when (language) {
            AppLanguage.English -> "Most subscribed"
            AppLanguage.SimplifiedChinese -> "订阅最多"
            AppLanguage.Arabic -> "الأكثر اشتراكاً"
        }
    }

fun WorkshopBrowseTimeWindow.displayName(language: AppLanguage = AppLanguage.English): String =
    when (this) {
        WorkshopBrowseTimeWindow.Today -> when (language) {
            AppLanguage.English -> "Today"
            AppLanguage.SimplifiedChinese -> "今日"
            AppLanguage.Arabic -> "اليوم"
        }
        WorkshopBrowseTimeWindow.OneWeek -> when (language) {
            AppLanguage.English -> "This week"
            AppLanguage.SimplifiedChinese -> "本周"
            AppLanguage.Arabic -> "هذا الأسبوع"
        }
        WorkshopBrowseTimeWindow.ThirtyDays -> "30 days"
        WorkshopBrowseTimeWindow.ThreeMonths -> when (language) {
            AppLanguage.English -> "3 months"
            AppLanguage.SimplifiedChinese -> "3个月"
            AppLanguage.Arabic -> "3 أشهر"
        }
        WorkshopBrowseTimeWindow.SixMonths -> when (language) {
            AppLanguage.English -> "6 months"
            AppLanguage.SimplifiedChinese -> "6个月"
            AppLanguage.Arabic -> "6 أشهر"
        }
        WorkshopBrowseTimeWindow.OneYear -> when (language) {
            AppLanguage.English -> "1 year"
            AppLanguage.SimplifiedChinese -> "1年"
            AppLanguage.Arabic -> "سنة واحدة"
        }
        WorkshopBrowseTimeWindow.AllTime -> when (language) {
            AppLanguage.English -> "All time"
            AppLanguage.SimplifiedChinese -> "全部时间"
            AppLanguage.Arabic -> "كل الوقت"
        }
    }
