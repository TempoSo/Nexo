package com.google.ai.edge.gallery.tts

import android.content.Context
import com.google.ai.edge.gallery.R
import com.google.ai.edge.gallery.i18n.NexoLocale
import kotlin.math.max

/**
 * Guion opcional de la pestaña «Tomas». Es solo referencia para leer en voz alta: Voice Studio no
 * genera audio a partir de texto. El estimador orienta sobre cuánto durará la toma para acertar con
 * los 5-12 s que aprovecha el limpiador y el clonador.
 */
object VoiceScript {
  /** Unos 10 s hablados con calma: suficiente para la referencia sin llegar al límite de 12 s. */
  const val DEFAULT =
    "Hola, buenos días. Hoy voy a leer este texto con calma para que la voz aprenda mi forma de hablar. " +
      "Me gusta que suene natural, sin prisa y con una pausa breve entre las frases. " +
      "Así podré escuchar el resultado con claridad."

  /** Versión inglesa equivalente (~10-11 s hablados), pensada para la interfaz en inglés. */
  const val DEFAULT_EN =
    "Hello, good morning. Today I am going to read this text slowly so the voice can learn how I speak. " +
      "I like it to sound natural, unhurried, with a short pause between sentences. " +
      "This way I will be able to hear the result clearly."

  /** Guiones equivalentes en cada idioma de interfaz (~10-12 s hablados). */
  const val DEFAULT_FR =
    "Bonjour, bonjour. Aujourd'hui, je vais lire ce texte tranquillement pour que la voix " +
      "apprenne ma façon de parler. J'aime que le résultat soit naturel, sans hâte et avec une " +
      "courte pause entre les phrases. Ainsi, je pourrai écouter le résultat clairement."

  const val DEFAULT_DE =
    "Hallo, guten Morgen. Heute lese ich diesen Text in Ruhe, damit die Stimme lernt, wie ich " +
      "spreche. Ich mag es, wenn es natürlich klingt, ohne Eile und mit einer kurzen Pause " +
      "zwischen den Sätzen. So kann ich das Ergebnis klar anhören."

  const val DEFAULT_IT =
    "Ciao, buongiorno. Oggi leggerò questo testo con calma, così la voce imparerà il mio modo " +
      "di parlare. Mi piace che suoni naturale, senza fretta e con una breve pausa tra le frasi. " +
      "Così potrò ascoltare il risultato con chiarezza."

  const val DEFAULT_PT =
    "Olá, bom dia. Hoje vou ler este texto com calma para que a voz aprenda a minha forma de " +
      "falar. Gosto que soe natural, sem pressa e com uma pausa curta entre as frases. Assim " +
      "poderei ouvir o resultado com clareza."

  const val DEFAULT_ZH =
    "你好，早上好。今天我会慢慢地读这段文字，让声音学习我说话的方式。" +
      "我喜欢听起来自然、不慌不忙，句子之间有短暂的停顿。这样我就能清楚地听到效果。"

  const val DEFAULT_HI =
    "नमस्ते, सुप्रभात। आज मैं इस पाठ को आराम से पढ़ूँगा ताकि आवाज़ मेरे बोलने का तरीका सीख सके। " +
      "मुझे चाहिए कि यह स्वाभाविक लगे, बिना जल्दबाज़ी के, और वाक्यों के बीच थोड़ा विराम हो। " +
      "इस तरह मैं परिणाम को साफ़ सुन सकूँगा।"

  const val DEFAULT_RU =
    "Привет, доброе утро. Сегодня я не спеша прочитаю этот текст, чтобы голос запомнил, как я " +
      "говорю. Мне нравится, когда звучит естественно, без спешки и с короткой паузой между " +
      "фразами. Так я смогу ясно услышать результат."

  const val DEFAULT_JA =
    "こんにちは、おはようございます。今日は、声が私の話し方を学べるように、この文章をゆっくり読みます。" +
      "自然で、急がず、文と文の間に短い間を置くのが好きです。これで結果をはっきり聞くことができます。"

  const val DEFAULT_KO =
    "안녕하세요, 좋은 아침입니다. 오늘은 목소리가 제 말투를 배울 수 있도록 이 글을 천천히 읽어 보겠습니다. " +
      "자연스럽고 서두르지 않으며 문장 사이에 짧은 쉼이 있는 편을 좋아합니다. 이렇게 하면 결과를 선명하게 들을 수 있습니다."

  /** Guion de ejemplo según el código de idioma de la interfaz (español si no está traducido). */
  fun defaultForLanguage(code: String): String =
    when (code) {
      "en" -> DEFAULT_EN
      "fr" -> DEFAULT_FR
      "de" -> DEFAULT_DE
      "it" -> DEFAULT_IT
      "pt" -> DEFAULT_PT
      "zh" -> DEFAULT_ZH
      "hi" -> DEFAULT_HI
      "ru" -> DEFAULT_RU
      "ja" -> DEFAULT_JA
      "ko" -> DEFAULT_KO
      else -> DEFAULT
    }

  /** Guion de ejemplo en el idioma efectivo de Nexo (preferencia o idioma del sistema). */
  fun defaultFor(context: Context): String = defaultForLanguage(NexoLocale.effectiveCode(context))

  enum class Fit { CORTO, IDEAL, LARGO }

  /**
   * Aproximación sencilla: 0,2 s por palabra y pausas por signos de puntuación. Coincide con la
   * referencia práctica (hola ≈ 0,3 s; hola buenos días ≈ 0,6 s; una frase larga ≈ 4-5 s).
   */
  fun estimateSeconds(text: String): Float {
    val words = text.split(Regex("\\s+")).count { it.any { c -> c.isLetterOrDigit() } }
    if (words == 0) return 0f
    var seconds = words * 0.2f
    for (ch in text) {
      seconds +=
        when (ch) {
          ',' -> 0.25f
          ';', ':' -> 0.3f
          '.', '?', '!' -> 0.45f
          else -> 0f
        }
    }
    return max(0.3f, seconds)
  }

  fun fit(seconds: Float): Fit =
    when {
      seconds <= 0f -> Fit.CORTO
      seconds < 5f -> Fit.CORTO
      seconds <= 12f -> Fit.IDEAL
      else -> Fit.LARGO
    }

  /** Texto listo para mostrar con el significado del rango. */
  fun describe(seconds: Float): String =
    when (fit(seconds)) {
      Fit.CORTO -> "≈ %.1f s · demasiado corto (mínimo 5 s)".format(seconds)
      Fit.IDEAL -> "≈ %.1f s · rango ideal (5-12 s)".format(seconds)
      Fit.LARGO -> "≈ %.1f s · demasiado largo (el motor usa 12 s)".format(seconds)
    }

  /** Texto localizado para mostrar en la interfaz. */
  fun describe(context: Context, seconds: Float): String =
    when (fit(seconds)) {
      Fit.CORTO -> context.getString(R.string.ttsx_script_describe_short, seconds)
      Fit.IDEAL -> context.getString(R.string.ttsx_script_describe_ideal, seconds)
      Fit.LARGO -> context.getString(R.string.ttsx_script_describe_long, seconds)
    }
}
