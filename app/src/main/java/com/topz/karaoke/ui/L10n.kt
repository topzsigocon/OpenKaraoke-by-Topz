package com.topz.karaoke.ui

/** Small app-level localization helper for English and Taglish UI copy. */
fun uiText(language: String, english: String, taglish: String = english): String =
    if (language == "TAGLISH") taglish else english
