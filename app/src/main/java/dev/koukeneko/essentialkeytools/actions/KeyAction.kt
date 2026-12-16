package dev.koukeneko.essentialkeytools.actions

/**
 * A thing the app can do in response to a classified key gesture. Each variant is a pure data
 * description of intent; running it is [ActionExecutor]'s job. Keeping the model free of Android
 * types lets it be serialised for DataStore and unit-tested on the JVM.
 */
sealed interface KeyAction {

    /** Stable identifier persisted in settings. Payload (if any) is stored separately. */
    val id: String

    /** Does nothing. The default mapping for every gesture. */
    data object None : KeyAction {
        override val id: String = ID
        const val ID: String = "none"
    }

    /** Launches an installed app by its package name. */
    data class LaunchApp(val packageName: String) : KeyAction {
        override val id: String = ID

        companion object {
            const val ID: String = "launch_app"
        }
    }

    /** Toggles the device flashlight (back-camera torch). */
    data object ToggleFlashlight : KeyAction {
        override val id: String = ID
        const val ID: String = "toggle_flashlight"
    }

    /** Takes a screenshot via the accessibility global action. */
    data object TakeScreenshot : KeyAction {
        override val id: String = ID
        const val ID: String = "take_screenshot"
    }

    /** Locks the screen via the accessibility global action. */
    data object LockScreen : KeyAction {
        override val id: String = ID
        const val ID: String = "lock_screen"
    }

    /** Opens the Quick Settings panel via the accessibility global action. */
    data object OpenQuickSettings : KeyAction {
        override val id: String = ID
        const val ID: String = "open_quick_settings"
    }

    /** Sends a play/pause media key to the active media session. */
    data object MediaPlayPause : KeyAction {
        override val id: String = ID
        const val ID: String = "media_play_pause"
    }

    /** Skips to the next track in whichever app currently owns media buttons. */
    data object MediaNext : KeyAction {
        override val id: String = ID
        const val ID: String = "media_next"
    }

    /**
     * Skips to the previous track. What "previous" means is the player's decision: many restart the
     * current track instead once it has been playing for a few seconds.
     */
    data object MediaPrevious : KeyAction {
        override val id: String = ID
        const val ID: String = "media_previous"
    }

    /** Cycles the ringer mode: normal -> vibrate -> silent -> normal. */
    data object RingerCycle : KeyAction {
        override val id: String = ID
        const val ID: String = "ringer_cycle"
    }

    /**
     * Switches between normal sound and mute: media is muted and the ringer goes to silent (or
     * vibrate without Do Not Disturb access). Alarms are left alone.
     */
    data object ToggleMute : KeyAction {
        override val id: String = ID
        const val ID: String = "toggle_mute"
    }

    /** Opens the camera, in its secure lock-screen mode while the device is locked. */
    data object OpenCamera : KeyAction {
        override val id: String = ID
        const val ID: String = "open_camera"
    }

    /** Starts the default voice assistant listening. */
    data object OpenVoiceAssistant : KeyAction {
        override val id: String = ID
        const val ID: String = "open_voice_assistant"
    }

    /** Toggles the whole Glyph Matrix on steady, as a light. Only offered on Glyph hardware. */
    data object ToggleGlyphLight : KeyAction {
        override val id: String = ID
        const val ID: String = "toggle_glyph_light"
    }

    companion object {
        /**
         * Rebuilds a [KeyAction] from its persisted [id] and optional [payload]. Unknown ids fall
         * back to [None] so a settings schema change can never crash the reader.
         */
        fun fromPersisted(id: String, payload: String?): KeyAction = when (id) {
            None.ID -> None
            LaunchApp.ID -> if (payload.isNullOrEmpty()) None else LaunchApp(payload)
            ToggleFlashlight.ID -> ToggleFlashlight
            TakeScreenshot.ID -> TakeScreenshot
            LockScreen.ID -> LockScreen
            OpenQuickSettings.ID -> OpenQuickSettings
            MediaPlayPause.ID -> MediaPlayPause
            MediaNext.ID -> MediaNext
            MediaPrevious.ID -> MediaPrevious
            RingerCycle.ID -> RingerCycle
            ToggleMute.ID -> ToggleMute
            OpenCamera.ID -> OpenCamera
            OpenVoiceAssistant.ID -> OpenVoiceAssistant
            ToggleGlyphLight.ID -> ToggleGlyphLight
            else -> None
        }

        /** The optional payload to persist alongside a [KeyAction]'s id, or null if it has none. */
        fun payloadOf(action: KeyAction): String? = when (action) {
            is LaunchApp -> action.packageName
            else -> null
        }
    }
}
