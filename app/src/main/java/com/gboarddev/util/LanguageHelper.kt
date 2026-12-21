package com.gboarddev.util

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList

enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    RU("ru"),
    EN("en")
}

object LanguageHelper {

    fun getCurrentLanguage(context: Context): AppLanguage {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val lm = context.getSystemService(LocaleManager::class.java)
            val locales = lm?.applicationLocales
            if (locales != null && !locales.isEmpty) {
                val lang = locales[0]?.language.orEmpty()
                return when {
                    lang.equals("ru", ignoreCase = true) -> AppLanguage.RU
                    lang.equals("en", ignoreCase = true) -> AppLanguage.EN
                    else -> AppLanguage.SYSTEM
                }
            }
        }
        return AppLanguage.SYSTEM
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val lm = context.getSystemService(LocaleManager::class.java) ?: return
            lm.applicationLocales = if (language.tag.isEmpty()) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(language.tag)
            }
        }
    }
}
