package com.example.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val indonesianLocale = Locale("id", "ID")

fun formatRupiah(amount: Long, showSign: Boolean = false): String {
    val nf = NumberFormat.getNumberInstance(indonesianLocale).apply {
        maximumFractionDigits = 0
    }
    val absFormatted = nf.format(abs(amount))
    return when {
        amount < 0 -> "-Rp$absFormatted"
        showSign && amount > 0 -> "+Rp$absFormatted"
        else -> "Rp$absFormatted"
    }
}

fun formatCompactRupiah(amount: Long): String {
    val absAmt = abs(amount)
    val prefix = if (amount < 0) "-" else ""
    return when {
        absAmt >= 1_000_000_000L -> String.format(indonesianLocale, "%sRp%.1fM", prefix, absAmt / 1_000_000_000.0)
        absAmt >= 1_000_000L -> String.format(indonesianLocale, "%sRp%.1fjt", prefix, absAmt / 1_000_000.0)
        absAmt >= 1_000L -> String.format(indonesianLocale, "%sRp%drb", prefix, absAmt / 1_000L)
        else -> "${prefix}Rp$absAmt"
    }
}

fun monthNameId(month: Int): String = when (month) {
    1 -> "Januari"
    2 -> "Februari"
    3 -> "Maret"
    4 -> "April"
    5 -> "Mei"
    6 -> "Juni"
    7 -> "Juli"
    8 -> "Agustus"
    9 -> "September"
    10 -> "Oktober"
    11 -> "November"
    12 -> "Desember"
    else -> "Bulan $month"
}

fun shortMonthNameId(month: Int): String = when (month) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "Mei"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Agu"
    9 -> "Sep"
    10 -> "Okt"
    11 -> "Nov"
    12 -> "Des"
    else -> "$month"
}

fun yearMonthKey(year: Int, month: Int): String =
    String.format(Locale.US, "%04d-%02d", year, month)

fun dateMillisToParts(dateMillis: Long): Triple<Int, Int, String> {
    val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    return Triple(y, m, yearMonthKey(y, m))
}

fun formatDateShortId(dateMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", indonesianLocale)
    return sdf.format(Date(dateMillis))
}

fun formatDayAndDateId(dateMillis: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd MMM", indonesianLocale)
    return sdf.format(Date(dateMillis))
}

fun categoryIcon(iconKey: String): ImageVector = when (iconKey.lowercase(Locale.US)) {
    "receipt" -> Icons.Rounded.ReceiptLong
    "home" -> Icons.Rounded.Home
    "savings" -> Icons.Rounded.Savings
    "restaurant" -> Icons.Rounded.Restaurant
    "palette" -> Icons.Rounded.Palette
    "directions_car" -> Icons.Rounded.DirectionsCar
    "medical_services" -> Icons.Rounded.MedicalServices
    "local_cafe" -> Icons.Rounded.LocalCafe
    "shopping_bag" -> Icons.Rounded.ShoppingBag
    "work" -> Icons.Rounded.Work
    "credit_card" -> Icons.Rounded.CreditCard
    "swap_horiz" -> Icons.Rounded.SwapHoriz
    "account_balance" -> Icons.Rounded.AccountBalance
    else -> Icons.Rounded.AttachMoney
}

fun iconKeyForCategoryCode(code: String): String = when (code.uppercase(Locale.US)) {
    "A" -> "receipt"
    "B" -> "home"
    "C" -> "savings"
    "D" -> "restaurant"
    "E" -> "palette"
    "F" -> "directions_car"
    "G" -> "medical_services"
    "H" -> "local_cafe"
    "I" -> "shopping_bag"
    "J" -> "work"
    "K" -> "credit_card"
    "TRF" -> "swap_horiz"
    else -> "attach_money"
}
