package com.vutheanh.baseandroid.presentation.common

import androidx.annotation.StringRes
import com.vutheanh.baseandroid.R
import com.vutheanh.baseandroid.core.network.NetworkError

/** Maps any failure to a localized, user-facing message. */
@StringRes
fun Throwable.toMessageRes(): Int = when (NetworkError.from(this)) {
    NetworkError.NoInternet -> R.string.error_no_internet
    NetworkError.Timeout -> R.string.error_timeout
    is NetworkError.Server -> R.string.error_server
    else -> R.string.common_error
}
