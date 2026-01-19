package com.goldsikka.xaltrust.utils

import android.content.Context
import android.widget.Toast

object Constants {

    const val BASE_URL = "http://stg-webapi.xaltrust.com:4002/api/"
//    https://api.xaltrust.com/api
    const val PREF_NAME = "xaltrust_prefs"
    const val TOKEN = ""

    fun Toasty(context: Context, msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun formatIndianPrice(amount: Long?): String {
        if (amount == null) return "₹ 0"

        return when {
            amount >= 1_00_00_000 -> { // 1 Cr
                "₹ %.2f Cr".format(amount / 1_00_00_000.0)
            }
            amount >= 1_00_000 -> { // 1 Lakh
                "₹ %.2f L".format(amount / 1_00_000.0)
            }
            amount >= 1_000 -> { // 1 Thousand
                "₹ %.2f K".format(amount / 1_000.0)
            }
            else -> {
                "₹ $amount"
            }
        }
    }

}
