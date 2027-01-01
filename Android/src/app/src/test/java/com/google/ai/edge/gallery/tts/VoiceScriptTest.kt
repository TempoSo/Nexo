package com.google.ai.edge.gallery.tts

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceScriptTest {
  @Test fun estimaLaDuracionHablada() {
    assertEquals(0.3f, VoiceScript.estimateSeconds("hola"), 0.01f)
    assertEquals(0.6f, VoiceScript.estimateSeconds("hola buenos días"), 0.01f)
    val larga = "hola buenos días como te encuentras el día de hoy? espero que estés bien en este maravilloso día"
    assertEquals(4.05f, VoiceScript.estimateSeconds(larga), 0.01f)
    assertEquals(0f, VoiceScript.estimateSeconds("   "), 0.01f)
  }

  @Test fun elGuionPorDefectoCaeEnElRangoIdeal() {
    val seconds = VoiceScript.estimateSeconds(VoiceScript.DEFAULT)
    assertEquals(VoiceScript.Fit.IDEAL, VoiceScript.fit(seconds))
    assertEquals(10.75f, seconds, 0.2f)
  }

  @Test fun elGuionInglesTambienCaeEnElRangoIdeal() {
    val seconds = VoiceScript.estimateSeconds(VoiceScript.DEFAULT_EN)
    assertEquals(VoiceScript.Fit.IDEAL, VoiceScript.fit(seconds))
    assertEquals(VoiceScript.DEFAULT, VoiceScript.defaultForLanguage("es"))
    assertEquals(VoiceScript.DEFAULT_EN, VoiceScript.defaultForLanguage("en"))
    assertEquals(VoiceScript.DEFAULT_FR, VoiceScript.defaultForLanguage("fr"))
    assertEquals(VoiceScript.DEFAULT_DE, VoiceScript.defaultForLanguage("de"))
    assertEquals(VoiceScript.DEFAULT_IT, VoiceScript.defaultForLanguage("it"))
    assertEquals(VoiceScript.DEFAULT_PT, VoiceScript.defaultForLanguage("pt"))
    assertEquals(VoiceScript.DEFAULT_ZH, VoiceScript.defaultForLanguage("zh"))
    assertEquals(VoiceScript.DEFAULT_HI, VoiceScript.defaultForLanguage("hi"))
    assertEquals(VoiceScript.DEFAULT_RU, VoiceScript.defaultForLanguage("ru"))
    assertEquals(VoiceScript.DEFAULT_JA, VoiceScript.defaultForLanguage("ja"))
    assertEquals(VoiceScript.DEFAULT_KO, VoiceScript.defaultForLanguage("ko"))
    assertEquals(VoiceScript.DEFAULT, VoiceScript.defaultForLanguage("und"))
    for (script in listOf(VoiceScript.DEFAULT_FR, VoiceScript.DEFAULT_DE, VoiceScript.DEFAULT_IT,
      VoiceScript.DEFAULT_PT, VoiceScript.DEFAULT_HI, VoiceScript.DEFAULT_RU, VoiceScript.DEFAULT_KO)) {
      assertEquals("Guion fuera de rango: $script", VoiceScript.Fit.IDEAL,
        VoiceScript.fit(VoiceScript.estimateSeconds(script)))
    }
  }

  @Test fun clasificaLosRangos() {
    assertEquals(VoiceScript.Fit.CORTO, VoiceScript.fit(4.9f))
    assertEquals(VoiceScript.Fit.IDEAL, VoiceScript.fit(5f))
    assertEquals(VoiceScript.Fit.IDEAL, VoiceScript.fit(12f))
    assertEquals(VoiceScript.Fit.LARGO, VoiceScript.fit(12.1f))
  }
}
