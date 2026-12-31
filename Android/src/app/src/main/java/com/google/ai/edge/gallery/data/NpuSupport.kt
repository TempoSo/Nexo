package com.google.ai.edge.gallery.data

import android.os.Build
import java.util.Locale

/**
 * BUG-049: LiteRT-LM solo soporta NPU en MediaTek con bundles AOT compilados para el SoC exacto
 * (`..._mt6989.litertlm`, `..._mt6991.litertlm`). En otros SoC MediaTek (p. ej. MT6897 / Dimensity
 * 8300) o con `.litertlm` genéricos el intento de NPU cuelga la app con swap masivo, así que se
 * oculta NPU y se cae a CPU.
 *
 * En fabricantes distintos de MediaTek se deja el comportamiento de siempre (sin cambios).
 */
object NpuSupport {
  /** SoCs MediaTek con soporte oficial de NPU en LiteRT-LM (modelos AOT `_mt<SoC>`). */
  private val MEDIATEK_NPU_SOCS = setOf("mt6989", "mt6991")

  /** Lógica pura, para tests: ¿este SoC/modelo debe bloquear NPU? */
  fun isUnsupportedMediaTekNpu(
    socModel: String?,
    hardware: String?,
    modelFileName: String?,
  ): Boolean {
    val soc = socModel?.trim()?.lowercase(Locale.ROOT).orEmpty()
    val hw = hardware?.trim()?.lowercase(Locale.ROOT).orEmpty()
    val isMediaTek =
      soc.startsWith("mt") ||
        hw.startsWith("mt") ||
        hw.contains("mt6") ||
        hw.contains("mt8") ||
        hw.contains("mt9")
    if (!isMediaTek) return false
    if (soc !in MEDIATEK_NPU_SOCS) return true
    val file = modelFileName?.substringAfterLast('/')?.lowercase(Locale.ROOT).orEmpty()
    return !(file.contains("_$soc") || file.contains("-$soc"))
  }

  fun isUnsupportedForDevice(modelFileName: String?): Boolean {
    val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else ""
    return isUnsupportedMediaTekNpu(soc.ifBlank { Build.HARDWARE }, Build.HARDWARE, modelFileName)
  }

  /** Quita NPU de la lista de aceleradores si no es usable en este dispositivo/modelo. */
  fun filterAccelerators(
    accelerators: List<Accelerator>,
    modelFileName: String?,
  ): List<Accelerator> {
    if (!isUnsupportedForDevice(modelFileName)) return accelerators
    val filtered = accelerators.filterNot { it == Accelerator.NPU }
    return filtered.ifEmpty { listOf(Accelerator.CPU) }
  }

  /** Motor efectivo: NPU no soportado se ejecuta en CPU para no colgar la app. */
  fun effectiveAccelerator(label: String, modelFileName: String?): String =
    if (label.equals(Accelerator.NPU.label, ignoreCase = true) &&
      isUnsupportedForDevice(modelFileName)
    ) {
      Accelerator.CPU.label
    } else {
      label
    }
}
