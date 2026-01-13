package com.goldsikka.xaltrust.utils

import android.content.Context
import android.widget.Toast

object Constants {

    const val BASE_URL = "http://stg-webapi.xaltrust.com:4002/api/"
    const val PREF_NAME = "xaltrust_prefs"
    const val TOKEN = ""

    fun Toasty(context: Context, msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
}
