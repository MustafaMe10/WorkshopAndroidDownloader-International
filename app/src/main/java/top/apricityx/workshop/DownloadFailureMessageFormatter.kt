package top.apricityx.workshop

import top.apricityx.workshop.ui.i18n.localizedAppText

private const val STEAM_CDN_UNAUTHORIZED_MESSAGE = "Steam CDN request failed: 401"

internal fun formatDownloadFailureMessage(
    rawMessage: String,
    gameTitle: String,
    hasBoundAccount: Boolean,
    ownershipStatus: SteamAppOwnershipStatus,
    language: AppLanguage = AppLanguage.SimplifiedChinese,
): String {
    val normalizedMessage = rawMessage.trim().ifBlank {
        localizedAppText(language, "Download failed.", "下载失败。", "فشل التنزيل.")
    }
    if (!normalizedMessage.contains(STEAM_CDN_UNAUTHORIZED_MESSAGE)) {
        return normalizedMessage
    }

    val generalMessage = localizedAppText(
        language,
        "Steam CDN returned 401. This item may require signing in with a Steam account that owns the game.",
        "Steam CDN 返回 401，该内容可能需要登录购买过游戏的 Steam 账号才能下载。",
        "أعاد Steam CDN الرمز 401. قد يتطلب هذا العنصر تسجيل الدخول بحساب Steam يملك اللعبة.",
    )
    if (!hasBoundAccount) {
        return generalMessage
    }

    return when (ownershipStatus) {
        SteamAppOwnershipStatus.NotOwned -> {
            val resolvedGameTitle = gameTitle.ifBlank {
                localizedAppText(language, "the game", "对应游戏", "اللعبة")
            }
            localizedAppText(
                language,
                "Steam CDN returned 401. The bound account does not appear to own “$resolvedGameTitle”. Sign in with a Steam account that owns the game to download this item.",
                "Steam CDN 返回 401，当前绑定账号未检测到拥有《$resolvedGameTitle》，该内容可能需要登录购买过游戏的 Steam 账号才能下载。",
                "أعاد Steam CDN الرمز 401. لا يبدو أن الحساب المرتبط يملك «$resolvedGameTitle». سجّل الدخول بحساب Steam يملك اللعبة لتنزيل هذا العنصر.",
            )
        }
        SteamAppOwnershipStatus.Owned -> normalizedMessage
        SteamAppOwnershipStatus.Unknown -> generalMessage
    }
}
