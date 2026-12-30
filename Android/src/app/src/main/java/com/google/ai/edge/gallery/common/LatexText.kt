package com.google.ai.edge.gallery.common

/**
 * Convierte las fórmulas LaTeX que devuelven los modelos (por ejemplo `$$\text{x} = \frac{a}{b}$$`)
 * en texto Unicode legible para el chat, sin depender de motores ni librerías externas.
 *
 * Se cubre lo habitual en las respuestas de los LLM: delimitadores `$...$`, `$$...$$`, `\(...\)` y
 * `\[...\]`; comandos de texto, fracciones, raíces, superíndices/subíndices, letras griegas y los
 * símbolos matemáticos más frecuentes. Los bloques de código no se tocan.
 */
object LatexText {
    internal val TEXT_COMMANDS =
        setOf(
            "text", "textrm", "textbf", "textit", "textsf", "texttt", "textnormal",
            "operatorname", "mbox", "hbox",
        )
    internal val IGNORED_COMMANDS =
        setOf(
            "displaystyle", "textstyle", "scriptstyle", "scriptscriptstyle", "limits", "nolimits",
            "big", "Big", "bigg", "Bigg", "bigl", "bigr", "Bigl", "Bigr", "biggl", "biggr",
            "Biggl", "Biggr", "mathstrut", "phantom", "vphantom", "hphantom",
        )
    internal val FUNCTIONS =
        setOf(
            "sin", "cos", "tan", "cot", "sec", "csc", "sinh", "cosh", "tanh", "coth",
            "arcsin", "arccos", "arctan", "log", "ln", "exp", "lim", "max", "min", "sup", "inf",
            "det", "gcd", "deg", "dim", "ker", "arg", "Pr", "mod", "bmod",
        )

    internal val SYMBOLS =
        mapOf(
            "times" to "×", "cdot" to "·", "div" to "÷", "pm" to "±", "mp" to "∓",
            "le" to "≤", "leq" to "≤", "ge" to "≥", "geq" to "≥", "ne" to "≠", "neq" to "≠",
            "approx" to "≈", "equiv" to "≡", "sim" to "∼", "simeq" to "≃", "cong" to "≅",
            "propto" to "∝", "ll" to "≪", "gg" to "≫",
            "to" to "→", "rightarrow" to "→", "leftarrow" to "←", "gets" to "←",
            "leftrightarrow" to "↔", "Rightarrow" to "⇒", "Leftarrow" to "⇐",
            "Leftrightarrow" to "⇔", "mapsto" to "↦", "uparrow" to "↑", "downarrow" to "↓",
            "infty" to "∞", "partial" to "∂", "nabla" to "∇", "sum" to "∑", "prod" to "∏",
            "int" to "∫", "iint" to "∬", "iiint" to "∭", "oint" to "∮",
            "in" to "∈", "notin" to "∉", "ni" to "∋", "subset" to "⊂", "subseteq" to "⊆",
            "supset" to "⊃", "supseteq" to "⊇", "cup" to "∪", "cap" to "∩",
            "emptyset" to "∅", "varnothing" to "∅", "forall" to "∀", "exists" to "∃",
            "nexists" to "∄", "neg" to "¬", "lnot" to "¬", "land" to "∧", "wedge" to "∧",
            "lor" to "∨", "vee" to "∨", "oplus" to "⊕", "otimes" to "⊗",
            "angle" to "∠", "perp" to "⊥", "parallel" to "∥", "triangle" to "△",
            "degree" to "°", "circ" to "∘", "prime" to "′",
            "dots" to "…", "ldots" to "…", "cdots" to "⋯", "vdots" to "⋮", "ddots" to "⋱",
            "quad" to " ", "qquad" to "  ", "enspace" to " ", "thinspace" to " ",
            "langle" to "⟨", "rangle" to "⟩", "lfloor" to "⌊", "rfloor" to "⌋",
            "lceil" to "⌈", "rceil" to "⌉", "lvert" to "|", "rvert" to "|", "vert" to "|",
            "lVert" to "‖", "rVert" to "‖", "Vert" to "‖", "mid" to "|",
            "aleph" to "ℵ", "hbar" to "ℏ", "ell" to "ℓ", "Re" to "ℜ", "Im" to "ℑ",
            "copyright" to "©", "S" to "§", "P" to "¶", "pounds" to "£", "euro" to "€",
            "LaTeX" to "LaTeX", "TeX" to "TeX",
            // Letras griegas.
            "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ", "epsilon" to "ε",
            "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η", "theta" to "θ",
            "vartheta" to "ϑ", "iota" to "ι", "kappa" to "κ", "lambda" to "λ", "mu" to "μ",
            "nu" to "ν", "xi" to "ξ", "omicron" to "ο", "pi" to "π", "varpi" to "ϖ",
            "rho" to "ρ", "varrho" to "ϱ", "sigma" to "σ", "varsigma" to "ς", "tau" to "τ",
            "upsilon" to "υ", "phi" to "φ", "varphi" to "φ", "chi" to "χ", "psi" to "ψ",
            "omega" to "ω", "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ",
            "Xi" to "Ξ", "Pi" to "Π", "Sigma" to "Σ", "Upsilon" to "Υ", "Phi" to "Φ",
            "Psi" to "Ψ", "Omega" to "Ω",
        )

    internal val DOUBLE_STRUCK =
        mapOf(
            'C' to "ℂ", 'H' to "ℍ", 'N' to "ℕ", 'P' to "ℙ", 'Q' to "ℚ", 'R' to "ℝ", 'Z' to "ℤ",
        )

    internal val SUPERSCRIPT =
        mapOf(
            '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴", '5' to "⁵",
            '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹",
            '+' to "⁺", '-' to "⁻", '−' to "⁻", '=' to "⁼", '(' to "⁽", ')' to "⁾",
            'a' to "ᵃ", 'b' to "ᵇ", 'c' to "ᶜ", 'd' to "ᵈ", 'e' to "ᵉ", 'f' to "ᶠ",
            'g' to "ᵍ", 'h' to "ʰ", 'i' to "ⁱ", 'j' to "ʲ", 'k' to "ᵏ", 'l' to "ˡ",
            'm' to "ᵐ", 'n' to "ⁿ", 'o' to "ᵒ", 'p' to "ᵖ", 'r' to "ʳ", 's' to "ˢ",
            't' to "ᵗ", 'u' to "ᵘ", 'v' to "ᵛ", 'w' to "ʷ", 'x' to "ˣ", 'y' to "ʸ",
            'z' to "ᶻ", 'A' to "ᴬ", 'B' to "ᴮ", 'D' to "ᴰ", 'E' to "ᴱ", 'G' to "ᴳ",
            'H' to "ᴴ", 'I' to "ᴵ", 'J' to "ᴶ", 'K' to "ᴷ", 'L' to "ᴸ", 'M' to "ᴹ",
            'N' to "ᴺ", 'O' to "ᴼ", 'P' to "ᴾ", 'R' to "ᴿ", 'T' to "ᵀ", 'U' to "ᵁ",
            'V' to "ⱽ", 'W' to "ᵂ", '′' to "′", '°' to "°", '∘' to "°",
        )

    internal val SUBSCRIPT =
        mapOf(
            '0' to "₀", '1' to "₁", '2' to "₂", '3' to "₃", '4' to "₄", '5' to "₅",
            '6' to "₆", '7' to "₇", '8' to "₈", '9' to "₉",
            '+' to "₊", '-' to "₋", '−' to "₋", '=' to "₌", '(' to "₍", ')' to "₎",
            'a' to "ₐ", 'e' to "ₑ", 'h' to "ₕ", 'i' to "ᵢ", 'j' to "ⱼ", 'k' to "ₖ",
            'l' to "ₗ", 'm' to "ₘ", 'n' to "ₙ", 'o' to "ₒ", 'p' to "ₚ", 'r' to "ᵣ",
            's' to "ₛ", 't' to "ₜ", 'u' to "ᵤ", 'v' to "ᵥ", 'x' to "ₓ",
        )

    /** Devuelve el texto listo para mostrarse en el chat (con Markdown). */
    fun toReadable(text: String): String {
        if (!text.contains('$') && !text.contains("\\[") && !text.contains("\\(")) return text
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            // Los bloques de código y el código en línea se muestran tal cual.
            if (text.startsWith("```", i)) {
                val end = text.indexOf("```", i + 3)
                if (end < 0) {
                    out.append(text, i, text.length)
                    break
                }
                out.append(text, i, end + 3)
                i = end + 3
                continue
            }
            if (text[i] == '`') {
                val end = text.indexOf('`', i + 1)
                if (end < 0) {
                    out.append(text, i, text.length)
                    break
                }
                out.append(text, i, end + 1)
                i = end + 1
                continue
            }
            // Un dólar escapado es un dólar literal, no una fórmula.
            if (text[i] == '\\' && i + 1 < text.length && text[i + 1] == '$') {
                out.append("\\$")
                i += 2
                continue
            }
            if (text.startsWith("$$", i)) {
                val end = text.indexOf("$$", i + 2)
                val body = if (end < 0) text.substring(i + 2) else text.substring(i + 2, end)
                out.append(escapeForMarkdown(convertMath(body)))
                i = if (end < 0) text.length else end + 2
                continue
            }
            if (text.startsWith("\\[", i)) {
                val end = text.indexOf("\\]", i + 2)
                val body = if (end < 0) text.substring(i + 2) else text.substring(i + 2, end)
                out.append(escapeForMarkdown(convertMath(body)))
                i = if (end < 0) text.length else end + 2
                continue
            }
            if (text.startsWith("\\(", i)) {
                val end = text.indexOf("\\)", i + 2)
                val body = if (end < 0) text.substring(i + 2) else text.substring(i + 2, end)
                out.append(escapeForMarkdown(convertMath(body)))
                i = if (end < 0) text.length else end + 2
                continue
            }
            if (text[i] == '$') {
                val next = text.getOrNull(i + 1)
                if (next != null && next != '$') {
                    val close = findInlineClose(text, i + 1)
                    if (close > i + 1) {
                        val body = text.substring(i + 1, close)
                        val estricto =
                            !next.isWhitespace() && !text[close - 1].isWhitespace()
                        // Con espacios alrededor solo se acepta si parece fórmula, no moneda.
                        val pareceFormula =
                            body.any { it == '\\' || it == '^' || it == '_' || it == '{' || it == '}' ||
                                it == '=' || it == '+' || it == '×' || it == '÷' || it == '±' || it == '≤' ||
                                it == '≥' || it == '<' || it == '>'
                            }
                        if (estricto || pareceFormula) {
                            out.append(escapeForMarkdown(convertMath(body)))
                            i = close + 1
                            continue
                        }
                    }
                }
            }
            out.append(text[i])
            i++
        }
        return out.toString()
    }

    private fun findInlineClose(text: String, start: Int): Int {
        var j = start
        while (j < text.length) {
            val c = text[j]
            if (c == '\n' || c == '\r') return -1
            if (c == '\\' && j + 1 < text.length && text[j + 1] == '$') {
                j += 2
                continue
            }
            if (c == '$' && j > start) {
                val after = text.getOrNull(j + 1)
                if (after == null || !after.isDigit()) return j
            }
            j++
        }
        return -1
    }

    private fun convertMath(raw: String): String {
        if (raw.isBlank()) return ""
        val parsed = MathParser(raw).parse()
        return cleanupMath(parsed)
    }

    private fun cleanupMath(input: String): String {
        var t = input.replace(Regex("[ \\t]+"), " ")
        t = t.replace(Regex(" ?\\n ?"), "\n")
        t =
            t.replace(
                Regex("\\s*([=+×·÷±≤≥≠≈≡∼∝→←↔⇒⇐⇔∈∉⊂⊆⊃⊇∪∩])\\s*"),
                " $1 ",
            )
        t = t.replace(Regex("\\s+([,.;:!?])"), "$1")
        t = t.replace(Regex("\\(\\s+"), "(")
        t = t.replace(Regex("\\s+\\)"), ")")
        t = t.replace(Regex("\\[\\s+"), "[")
        t = t.replace(Regex("\\s+\\]"), "]")
        t = t.replace(Regex(" +"), " ")
        t = t.replace(Regex(" *\\n *"), "\n")
        return t.trim()
    }

    private fun escapeForMarkdown(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (c in s) {
            if (c in "*_`#[]<>~|") sb.append('\\')
            sb.append(c)
        }
        return sb.toString()
    }

    /** Trozo de un mensaje: Markdown normal o fórmula en bloque para dibujar aparte. */
    data class LatexPart(val text: String, val isMath: Boolean)

    /**
     * Separa las fórmulas en bloque (`$$...$$` y `\\[...\\]`) del Markdown para poder dibujarlas
     * con fracciones apiladas. Respeta bloques y fragmentos de código. Si no hay fórmulas devuelve
     * el texto completo como un único trozo Markdown.
     */
    fun splitDisplayMath(text: String): List<LatexPart> {
        if (!text.contains("$$") && !text.contains("\\[")) {
            return listOf(LatexPart(text, false))
        }
        val parts = mutableListOf<LatexPart>()
        val md = StringBuilder()
        fun flush() {
            if (md.isNotBlank()) parts.add(LatexPart(md.toString(), false))
            md.setLength(0)
        }
        var i = 0
        while (i < text.length) {
            if (text.startsWith("```", i)) {
                val end = text.indexOf("```", i + 3)
                val stop = if (end < 0) text.length else end + 3
                md.append(text, i, stop)
                i = stop
                continue
            }
            if (text[i] == '`') {
                val end = text.indexOf('`', i + 1)
                val stop = if (end < 0) text.length else end + 1
                md.append(text, i, stop)
                i = stop
                continue
            }
            if (text[i] == '\\' && i + 1 < text.length && text[i + 1] == '$') {
                md.append(text, i, i + 2)
                i += 2
                continue
            }
            if (text.startsWith("$$", i)) {
                val end = text.indexOf("$$", i + 2)
                val body = if (end < 0) text.substring(i + 2) else text.substring(i + 2, end)
                flush()
                if (body.isNotBlank()) parts.add(LatexPart(body, true))
                i = if (end < 0) text.length else end + 2
                continue
            }
            if (text.startsWith("\\[", i)) {
                val end = text.indexOf("\\]", i + 2)
                val body = if (end < 0) text.substring(i + 2) else text.substring(i + 2, end)
                flush()
                if (body.isNotBlank()) parts.add(LatexPart(body, true))
                i = if (end < 0) text.length else end + 2
                continue
            }
            md.append(text[i])
            i++
        }
        flush()
        return if (parts.isEmpty()) listOf(LatexPart(text, false)) else parts
    }

    private class MathParser(private val src: String) {
        private var i = 0

        fun parse(stopAtBrace: Boolean = false, textMode: Boolean = false): String {
            val out = StringBuilder()
            while (i < src.length) {
                val c = src[i]
                if (c == '\\') {
                    out.append(parseCommand(textMode))
                    continue
                }
                if (c == '{') {
                    i++
                    out.append(parse(stopAtBrace = true, textMode = textMode))
                    continue
                }
                if (c == '}') {
                    i++
                    if (stopAtBrace) return out.toString()
                    continue
                }
                if (textMode) {
                    out.append(c)
                    i++
                    continue
                }
                when (c) {
                    '^' -> {
                        i++
                        out.append(script(isSup = true))
                    }
                    '_' -> {
                        i++
                        out.append(script(isSup = false))
                    }
                    '~' -> {
                        i++
                        out.append(' ')
                    }
                    '&' -> {
                        i++
                        out.append("  ")
                    }
                    '\'' -> {
                        i++
                        out.append('′')
                    }
                    '-' -> {
                        i++
                        out.append('−')
                    }
                    '*' -> {
                        i++
                        out.append('∗')
                    }
                    else -> {
                        out.append(c)
                        i++
                    }
                }
            }
            return out.toString()
        }

        private fun parseCommand(textMode: Boolean): String {
            i++ // barra invertida
            if (i >= src.length) return ""
            val c = src[i]
            if (!c.isLetter()) {
                i++
                return when (c) {
                    ',', ';', ':', '!', ' ' -> " "
                    '\\' -> "\n"
                    '{' -> "{"
                    '}' -> "}"
                    '%' -> "%"
                    '$' -> "$"
                    '&' -> "&"
                    '_' -> "_"
                    '#' -> "#"
                    '|' -> "‖"
                    else -> c.toString()
                }
            }
            val start = i
            while (i < src.length && src[i].isLetter()) i++
            val name = src.substring(start, i)
            if (i < src.length && src[i] == '*') i++

            if (name in TEXT_COMMANDS) {
                val raw = readBracedRaw() ?: return ""
                return MathParser(raw).parse(textMode = true)
            }
            if (name in IGNORED_COMMANDS) return ""
            if (name in FUNCTIONS) return name
            if (name == "not") return "¬"
            if (name == "mathbb" || name == "mathbbm") {
                val raw = readBracedRaw() ?: return ""
                val inner = MathParser(raw).parse(textMode = false)
                return buildString {
                    for (ch in inner) append(DOUBLE_STRUCK[ch] ?: ch.toString())
                }
            }
            if (name == "mathcal" || name == "mathscr" || name == "mathfrak" ||
                name == "mathbf" || name == "mathrm" || name == "mathit" ||
                name == "mathsf" || name == "mathtt"
            ) {
                val raw = readBracedRaw() ?: return ""
                return MathParser(raw).parse(textMode = false)
            }
            if (name == "frac" || name == "dfrac" || name == "tfrac" || name == "cfrac") {
                val num = readArg()
                val den = readArg()
                return fraction(num, den)
            }
            if (name == "sqrt") {
                while (i < src.length && src[i].isWhitespace()) i++
                var index = ""
                if (i < src.length && src[i] == '[') {
                    val end = src.indexOf(']', i + 1)
                    if (end > i) {
                        index = MathParser(src.substring(i + 1, end)).parse()
                        i = end + 1
                    }
                }
                val arg = readArg()
                val prefix = if (index.isNotEmpty()) superscript(index) else ""
                return prefix + "√(" + arg + ")"
            }
            if (name == "left" || name == "right" || name == "middle") {
                if (i < src.length && src[i] == '.') i++
                return ""
            }
            if (name == "begin" || name == "end") {
                readBracedRaw()
                return ""
            }
            if (name == "color") {
                readBracedRaw()
                return ""
            }
            if (name == "textcolor") {
                readBracedRaw()
                return readArg()
            }
            if (name == "overline" || name == "bar" || name == "hat" || name == "widehat" ||
                name == "tilde" || name == "widetilde" || name == "vec" || name == "dot" ||
                name == "ddot"
            ) {
                val mark =
                    when (name) {
                        "overline", "bar" -> "\u0305"
                        "hat", "widehat" -> "\u0302"
                        "tilde", "widetilde" -> "\u0303"
                        "vec" -> "\u20D7"
                        "dot" -> "\u0307"
                        else -> "\u0308"
                    }
                return combineMark(readArg(), mark)
            }
            if (name == "overset" || name == "underset" || name == "stackrel") {
                val top = readArg()
                val base = readArg()
                return if (base.isNotBlank()) base else top
            }
            SYMBOLS[name]?.let { return it }
            // Comando desconocido: si lleva grupo, el contenido se procesa en la siguiente vuelta.
            return if (src.getOrNull(i) == '{') "" else name
        }

        private fun readBracedRaw(): String? {
            val save = i
            while (i < src.length && src[i].isWhitespace()) i++
            if (i >= src.length || src[i] != '{') {
                i = save
                return null
            }
            i++
            val start = i
            var depth = 1
            while (i < src.length && depth > 0) {
                val ch = src[i]
                if (ch == '\\') {
                    i += if (i + 1 < src.length) 2 else 1
                    continue
                }
                if (ch == '{') depth++
                else if (ch == '}') {
                    depth--
                    if (depth == 0) {
                        val raw = src.substring(start, i)
                        i++
                        return raw
                    }
                }
                i++
            }
            return src.substring(start)
        }

        private fun readArg(): String {
            while (i < src.length && src[i].isWhitespace()) i++
            if (i >= src.length) return ""
            return when (src[i]) {
                '{' -> {
                    i++
                    parse(stopAtBrace = true, textMode = false)
                }
                '\\' -> parseCommand(false)
                else -> {
                    val c = src[i]
                    i++
                    when (c) {
                        '-' -> "−"
                        '*' -> "∗"
                        else -> c.toString()
                    }
                }
            }
        }

        private fun script(isSup: Boolean): String {
            val arg = readArg()
            val compact = arg.replace(Regex("\\s+"), "")
            val table = if (isSup) SUPERSCRIPT else SUBSCRIPT
            val mapped = StringBuilder()
            var all = compact.isNotEmpty()
            for (ch in compact) {
                val m = table[ch]
                if (m == null) {
                    all = false
                    break
                }
                mapped.append(m)
            }
            if (all) return mapped.toString()
            return if (compact.length == 1) {
                (if (isSup) "^" else "_") + compact
            } else {
                (if (isSup) "^(" else "_(") + arg + ")"
            }
        }

        private fun superscript(arg: String): String {
            val compact = arg.replace(Regex("\\s+"), "")
            val mapped = StringBuilder()
            for (ch in compact) mapped.append(SUPERSCRIPT[ch] ?: return "^($arg)")
            return mapped.toString()
        }

        private fun fraction(num: String, den: String): String {
            val n = if (needsParens(num)) "($num)" else num
            val d = if (needsParens(den)) "($den)" else den
            return "$n/$d"
        }

        private fun needsParens(s: String): Boolean =
            s.length > 1 &&
                (s.any { it.isWhitespace() } || s.any { it in "+−×÷=<>≤≥" } || s.contains("/"))

        private fun combineMark(arg: String, mark: String): String =
            if (arg.isEmpty()) "" else if (arg.length == 1) arg + mark else arg + mark
    }
}
