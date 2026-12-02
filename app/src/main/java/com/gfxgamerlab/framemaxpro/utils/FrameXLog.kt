package com.gfxgamerlab.framemaxpro.utils

import android.util.Log

/**
 * Production logging utility for GFX FrameMax Pro.
 * Wraps android.util.Log to provide consistent tagging and release stripping capability.
 */
object FrameMaxLog {
    private const val DEFAULT_TAG = "GFX FrameMax Pro"

    fun d(message: String, tag: String = DEFAULT_TAG) {
        runCatching { Log.d(tag, message) }
    }

    fun i(message: String, tag: String = DEFAULT_TAG) {
        runCatching { Log.i(tag, message) }
    }

    fun w(message: String, throwable: Throwable? = null, tag: String = DEFAULT_TAG) {
        runCatching {
            if (throwable != null) {
                Log.w(tag, message, throwable)
            } else {
                Log.w(tag, message)
            }
        }
    }

    fun e(message: String, throwable: Throwable? = null, tag: String = DEFAULT_TAG) {
        runCatching {
            if (throwable != null) {
                Log.e(tag, message, throwable)
            } else {
                Log.e(tag, message)
            }
        }
    }
}

typealias FrameXLog = FrameMaxLog
