package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.SubjectType

fun SubjectType.icon(): ImageVector = when (this) {
    SubjectType.MATEMATIKA -> Icons.Filled.Calculate
    SubjectType.IPA -> Icons.Filled.Science
    SubjectType.IPS -> Icons.Filled.Public
    SubjectType.SEJARAH_ISLAM -> Icons.Filled.HistoryEdu
    SubjectType.SEJARAH_UMUM -> Icons.Filled.AccountBalance
    SubjectType.PKN -> Icons.Filled.Gavel
    SubjectType.BAHASA_INDONESIA -> Icons.Filled.RecordVoiceOver
    SubjectType.BAHASA_INGGRIS -> Icons.Filled.Language
    SubjectType.INFORMATIKA -> Icons.Filled.Computer
    SubjectType.PENJASKES -> Icons.Filled.SportsSoccer
    SubjectType.SENI_BUDAYA -> Icons.Filled.Palette
    SubjectType.ALQURAN_HADITS -> Icons.AutoMirrored.Filled.MenuBook
    SubjectType.FIKIH -> Icons.Filled.Balance
}
