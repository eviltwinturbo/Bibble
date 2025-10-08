package com.bibble.app.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Baby(
    val id: String = "",
    val name: String = "",
    val birthdate: Date? = null,
    val gender: Gender? = null,
    val photoUrl: String? = null,
    val theme: AppTheme = AppTheme.POWDER_BLUE,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) : Parcelable {
    
    val ageInMonths: Int
        get() {
            birthdate?.let { birth ->
                val now = Date()
                val diffInMillis = now.time - birth.time
                return (diffInMillis / (1000L * 60 * 60 * 24 * 30)).toInt()
            }
            return 0
        }
    
    val ageDisplay: String
        get() {
            val months = ageInMonths
            return when {
                months < 1 -> "Newborn"
                months < 12 -> "$months month${if (months != 1) "s" else ""}"
                else -> {
                    val years = months / 12
                    val remainingMonths = months % 12
                    when {
                        remainingMonths == 0 -> "$years year${if (years != 1) "s" else ""}"
                        else -> "$years year${if (years != 1) "s" else ""} $remainingMonths month${if (remainingMonths != 1) "s" else ""}"
                    }
                }
            }
        }
}

enum class Gender {
    MALE, FEMALE, OTHER
}

enum class AppTheme {
    POWDER_BLUE, SOFT_PINK, SOFT_YELLOW, SOFT_GREEN
}