package com.mizanidev.testmlkit.extensions

import android.app.Activity
import android.view.LayoutInflater
import androidx.viewbinding.ViewBinding

internal inline fun <T: ViewBinding> Activity.viewBinding(
    crossinline bindInflater: (LayoutInflater) -> T
) = lazy(LazyThreadSafetyMode.NONE) {
    bindInflater.invoke(layoutInflater)
}