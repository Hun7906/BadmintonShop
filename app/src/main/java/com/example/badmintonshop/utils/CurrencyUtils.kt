package com.example.badmintonshop.utils

import java.text.DecimalFormat

fun Double.formatVnd(): String {
    val formatter = DecimalFormat("#,###")
    return "${formatter.format(this)} đ"
}
