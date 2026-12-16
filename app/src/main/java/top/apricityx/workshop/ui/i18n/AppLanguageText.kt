package top.apricityx.workshop.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import top.apricityx.workshop.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.English }

@Composable
fun appText(
    english: String,
    chinese: String,
    arabic: String,
): String = when (LocalAppLanguage.current) {
    AppLanguage.English -> english
    AppLanguage.SimplifiedChinese -> chinese
    AppLanguage.Arabic -> arabic
}

fun localizedAppText(
    language: AppLanguage,
    english: String,
    chinese: String,
    arabic: String,
): String = when (language) {
    AppLanguage.English -> english
    AppLanguage.SimplifiedChinese -> chinese
    AppLanguage.Arabic -> arabic
}
