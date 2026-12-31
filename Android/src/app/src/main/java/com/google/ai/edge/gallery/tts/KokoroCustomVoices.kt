package com.google.ai.edge.gallery.tts

import android.content.Context
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Construye un `voices.bin` derivado para una mezcla propia de Kokoro.
 *
 * sherpa-onnx valida que `voices.bin` tenga exactamente `n_speakers × 510 × 256` floats (54 voces
 * en `kokoro-multi-lang-v1_0`), así que **no se pueden añadir voces al final**: la app anterior
 * concatenaba la mezcla (55 voces) y sherpa abortaba el proceso con «Corrupted --kokoro-voices».
 * Ahora la mezcla ocupa la ranura 0 del archivo derivado y se usa con `sid=0`; las voces oficiales
 * siguen usando el `voices.bin` original sin tocar. Se guarda un derivado por mezcla en
 * `files/tts/kokoro_custom/<modelo>_<mezcla>_voices.bin` (el original del modelo nunca se modifica).
 */
object KokoroCustomVoices {
  private const val DIR = "tts/kokoro_custom"

  /** Archivo derivado para [customFile] con su vector en la ranura 0, o null si no es válido. */
  @Synchronized
  fun ensureVoice(
    context: Context,
    modelId: String,
    baseVoices: File,
    customFile: File,
  ): File? {
    if (!baseVoices.isFile || baseVoices.length() < KokoroVoiceMix.VOICE_BYTES) return null
    if (!customFile.isFile || customFile.length() != KokoroVoiceMix.VOICE_BYTES.toLong()) return null
    val dir = File(context.filesDir, DIR).apply { mkdirs() }
    val name = "${TtsModels.slug(modelId)}_${TtsModels.slug(customFile.nameWithoutExtension)}_voices.bin"
    val out = File(dir, name)
    val signature =
      "${baseVoices.absolutePath}:${baseVoices.length()}:${baseVoices.lastModified()}|" +
        "${customFile.absolutePath}:${customFile.length()}:${customFile.lastModified()}"
    val sigFile = File(out.absolutePath + ".sig")
    if (!out.isFile ||
      out.length() != baseVoices.length() ||
      !sigFile.isFile ||
      runCatching { sigFile.readText() }.getOrNull() != signature
    ) {
      componerVoz(baseVoices, customFile, out)
      sigFile.writeText(signature)
    }
    return out
  }

  /** Copia [baseVoices] en [out] sustituyendo su primera voz (ranura 0) por [customFile]. */
  fun componerVoz(baseVoices: File, customFile: File, out: File) {
    require(baseVoices.isFile && baseVoices.length() >= KokoroVoiceMix.VOICE_BYTES) {
      "voices.bin base no tiene el formato esperado de voces Kokoro."
    }
    require(customFile.isFile && customFile.length() == KokoroVoiceMix.VOICE_BYTES.toLong()) {
      "La voz Kokoro «${customFile.name}» no mide ${KokoroVoiceMix.VOICE_BYTES} bytes."
    }
    out.parentFile?.mkdirs()
    val tmp = File(out.parentFile, out.name + ".tmp")
    FileOutputStream(tmp).use { fos ->
      // Ranura 0 = mezcla propia; el resto de voces oficiales se copian tal cual.
      FileInputStream(customFile).use { it.copyTo(fos) }
      FileInputStream(baseVoices).use { input ->
        var toSkip = KokoroVoiceMix.VOICE_BYTES.toLong()
        while (toSkip > 0) {
          val skipped = input.skip(toSkip)
          if (skipped <= 0) break
          toSkip -= skipped
        }
        val buf = ByteArray(1 shl 16)
        while (true) {
          val n = input.read(buf)
          if (n <= 0) break
          fos.write(buf, 0, n)
        }
      }
    }
    if (out.exists()) out.delete()
    if (!tmp.renameTo(out)) {
      tmp.copyTo(out, overwrite = true)
      tmp.delete()
    }
  }
}
