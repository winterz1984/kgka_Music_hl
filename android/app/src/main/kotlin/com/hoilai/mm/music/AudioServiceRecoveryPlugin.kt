package com.hoilai.mm.music

import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodChannel

/**
 * Keeps the Android audio_service listener guard alive with the shared FlutterEngine.
 * This plugin only repairs the existing MediaSession; it does not publish another
 * notification or create another MediaSession.
 */
internal class AudioServiceRecoveryPlugin : FlutterPlugin {
    private var channel: MethodChannel? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        val mediaSessionChannel = MethodChannel(
            binding.binaryMessenger,
            "kgka_music_hl/media_session"
        )
        channel = mediaSessionChannel
        mediaSessionChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "ensureListenerBound" -> {
                    result.success(AudioServiceListenerGuard.ensureListenerBound("dart_sync"))
                }
                else -> result.notImplemented()
            }
        }
        AudioServiceListenerGuard.setRecoveryCallback {
            mediaSessionChannel.invokeMethod("onServiceRecovered", null)
        }
        AudioServiceListenerGuard.ensureListenerBound("engine_attached")
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel?.setMethodCallHandler(null)
        channel = null
        AudioServiceListenerGuard.onEngineDetached()
    }
}
