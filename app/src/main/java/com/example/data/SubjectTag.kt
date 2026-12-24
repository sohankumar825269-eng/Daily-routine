package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class SubjectTag(@param:StringRes val labelRes: Int) {
    PHYSICS(R.string.subject_physics),
    CHEMISTRY(R.string.subject_chemistry),
    MATH(R.string.subject_math),
    ENGLISH(R.string.subject_english),
    GENERAL(R.string.subject_general);

    companion object {
        fun fromStored(value: String): SubjectTag =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: GENERAL
    }
}
