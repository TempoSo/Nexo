package com.google.ai.edge.gallery.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NpuSupportTest {
  @Test fun mediatekNoSoportadoBloqueaNpu() {
    assertTrue(NpuSupport.isUnsupportedMediaTekNpu("MT6897", "mt6897", "gemma-4-E4B-it.litertlm"))
  }

  @Test fun mediatekSoportadoConBundleDelSocPermiteNpu() {
    assertFalse(
      NpuSupport.isUnsupportedMediaTekNpu(
        "MT6989",
        "mt6989",
        "Gemma3-1B-IT_q4_ekv1280_mt6989.litertlm",
      )
    )
  }

  @Test fun mediatekSoportadoConModeloGenericoBloqueaNpu() {
    assertTrue(NpuSupport.isUnsupportedMediaTekNpu("MT6989", "mt6989", "gemma-4-E4B-it.litertlm"))
  }

  @Test fun otrosFabricantesNoSeTocan() {
    assertFalse(NpuSupport.isUnsupportedMediaTekNpu("SM8750", "qcom", "modelo.litertlm"))
    assertFalse(NpuSupport.isUnsupportedMediaTekNpu("", "taro", "modelo.litertlm"))
  }

  @Test fun acceleratedorEfectivoCaeACpuSoloCuandoBloquea() {
    // La lógica de dispositivo usa Build; se prueba el caso puro de listas con el helper de filtro
    // solo si el dispositivo de test lo bloquea. En JVM Build.HARDWARE suele ser desconocido, así
    // que se comprueba que el mapeo de etiqueta CPU/GPU es estable.
    assertEquals("GPU", NpuSupport.effectiveAccelerator("GPU", "modelo.litertlm"))
    assertEquals("CPU", NpuSupport.effectiveAccelerator("CPU", "modelo.litertlm"))
  }
}
