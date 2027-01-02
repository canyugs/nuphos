package ai.nuphos.android

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ai.nuphos.android.voice.ChineseScript
import ai.nuphos.android.voice.DEFAULT_WHISPER_PROMPT
import ai.nuphos.android.voice.DeviceVoiceSettings
import ai.nuphos.android.voice.NuphosWhisperTransport
import ai.nuphos.android.voice.VoiceServices
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** The transcription prompt as the device stores it. No login, key, audio or network. */
@RunWith(AndroidJUnit4::class)
class VoicePromptDeviceTest {
    /** The stored prompt: the default until one is saved, then what was saved, for the next reader too. */
    @Test fun storedPromptIsTheDefaultUntilEdited() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("nuphos.voice-prompt", Context.MODE_PRIVATE)
        val saved = prefs.getString("prompt", null)
        try {
            check(prefs.edit().clear().commit())
            assertEquals(DEFAULT_WHISPER_PROMPT, DeviceVoiceSettings(context).prompt)
            DeviceVoiceSettings(context).prompt = "Fixture vocabulary"
            assertEquals("Fixture vocabulary", DeviceVoiceSettings(context).prompt)
        } finally {
            prefs.edit().apply { if (saved == null) clear() else putString("prompt", saved) }.commit()
        }
    }

    /** The Chinese characters choice: Auto until picked, then what was picked, and transcripts follow it. */
    @Test fun storedChineseScriptIsAutoUntilPicked() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("nuphos.voice-prompt", Context.MODE_PRIVATE)
        val saved = prefs.getString("chinese-script", null)
        try {
            check(prefs.edit().remove("chinese-script").commit())
            assertEquals(ChineseScript.Auto, DeviceVoiceSettings(context).chineseScript)
            DeviceVoiceSettings(context).chineseScript = ChineseScript.Traditional
            val services = VoiceServices(DeviceVoiceSettings(context), NuphosWhisperTransport(), { error("unused") })
            assertEquals("發佈軟件", services.chineseScript("发布软件"))
            DeviceVoiceSettings(context).chineseScript = ChineseScript.Simplified
            assertEquals("发布软件", services.chineseScript("發佈軟件"))
            // Already Simplified stays as heard.
            for (text in listOf("显著提高", "发布软件", "乾隆时期", "乾隆", "慰藉", "我在大阪", "他在摔跤")) assertEquals(text, services.chineseScript(text))
            // A mixed take still loses its Traditional characters.
            assertEquals("请打开设定", services.chineseScript("请打开設定"))
            assertEquals("显著提高，请看", services.chineseScript("显著提高，請看"))
        } finally {
            prefs.edit().apply { if (saved == null) remove("chinese-script") else putString("chinese-script", saved) }.commit()
        }
    }
}
