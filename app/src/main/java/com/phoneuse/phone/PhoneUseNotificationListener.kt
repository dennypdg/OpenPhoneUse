package com.phoneuse.phone

import android.content.Context

/** Disabled in TNA: no notification access, collection, replies or cancellation. */
object PhoneUseNotificationListener {
    fun enabled(context: Context): Boolean = false
    fun cancel(keys: List<String>) = Unit
}
