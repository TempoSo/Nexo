package com.google.ai.edge.gallery.common

/** Árbol de una fórmula para dibujarla con Compose (fracciones apiladas, raíces, etc.). */
sealed interface MathNode {
    data class TextNode(val value: String) : MathNode

    data class RowNode(val children: List<MathNode>) : MathNode

    data class LinesNode(val rows: List<MathNode>) : MathNode

    data class FractionNode(val numerator: MathNode, val denominator: MathNode) : MathNode

    data class ScriptNode(val base: MathNode, val sup: MathNode?, val sub: MathNode?) : MathNode

    data class RootNode(val index: MathNode?, val radicand: MathNode) : MathNode
}

/**
 * Analizador de LaTeX matemático para mostrarlo como fórmula de verdad en el chat.
 * Cubre lo que suelen devolver los modelos: texto, fracciones, raíces, superíndices y subíndices,
 * letras griegas, operadores, matrices sencillas y los delimitadores de tamaño. La versión en
 * línea (`LatexText`) sigue usando Unicode; esta se reserva para las fórmulas en bloque.
 */
object LatexMath {
    fun parse(raw: String): MathNode = Parser(raw).parseAll()

    private class Parser(private val src: String) {
        private var i = 0

        fun parseAll(): MathNode = parseSequence(stopAtBrace = false, textMode = false)

        fun parseText(): MathNode = parseSequence(stopAtBrace = false, textMode = true)

        private fun parseSequence(stopAtBrace: Boolean, textMode: Boolean): MathNode {
            val lines = mutableListOf<MutableList<MathNode>>()
            var current = mutableListOf<MathNode>()

            fun nextLine() {
                lines.add(current)
                current = mutableListOf()
            }

            while (i < src.length) {
                val c = src[i]
                if (stopAtBrace && c == '}') {
                    i++
                    break
                }
                if (c == '\\') {
                    if (i + 1 < src.length && src[i + 1] == '\\') {
                        i += 2
                        // Separación opcional de LaTeX: \\[4pt]
                        if (i < src.length && src[i] == '[') {
                            val end = src.indexOf(']', i + 1)
                            if (end > 0) i = end + 1
                        }
                        nextLine()
                        continue
                    }
                    val node = parseCommand(textMode)
                    if (node != null) appendNode(current, node)
                    continue
                }
                if (c == '{') {
                    i++
                    appendNode(current, parseSequence(stopAtBrace = true, textMode = textMode))
                    continue
                }
                if (c == '}') {
                    i++
                    continue
                }
                if (textMode) {
                    if (c == '~') appendText(current, " ") else appendText(current, c.toString())
                    i++
                    continue
                }
                when (c) {
                    '^' -> {
                        i++
                        attachScript(current, isSup = true, arg = parseArg())
                    }
                    '_' -> {
                        i++
                        attachScript(current, isSup = false, arg = parseArg())
                    }
                    '\'' -> {
                        i++
                        appendText(current, "′")
                    }
                    '~' -> {
                        i++
                        appendSpace(current)
                    }
                    '&' -> {
                        i++
                        appendText(current, "  ")
                    }
                    '-' -> {
                        i++
                        appendText(current, "−")
                    }
                    '*' -> {
                        i++
                        appendText(current, "∗")
                    }
                    ' ', '\n', '\r', '\t' -> {
                        i++
                        appendSpace(current)
                    }
                    else -> {
                        i++
                        appendText(current, c.toString())
                    }
                }
            }
            lines.add(current)
            val rows = lines.map { sequenceNode(it) }
            return if (rows.size > 1) MathNode.LinesNode(rows) else rows.firstOrNull()
                ?: MathNode.RowNode(emptyList())
        }

        private fun parseCommand(textMode: Boolean): MathNode? {
            i++ // barra invertida
            if (i >= src.length) return null
            val c = src[i]
            if (!c.isLetter()) {
                i++
                return when (c) {
                    ',', ';', ':', '!', ' ', '\n', '\t' -> MathNode.TextNode(" ")
                    '{' -> MathNode.TextNode("{")
                    '}' -> MathNode.TextNode("}")
                    '%' -> MathNode.TextNode("%")
                    '$' -> MathNode.TextNode("$")
                    '&' -> MathNode.TextNode("&")
                    '_' -> MathNode.TextNode("_")
                    '#' -> MathNode.TextNode("#")
                    '|' -> MathNode.TextNode("‖")
                    '\\' -> null
                    else -> MathNode.TextNode(c.toString())
                }
            }
            val start = i
            while (i < src.length && src[i].isLetter()) i++
            val name = src.substring(start, i)
            if (i < src.length && src[i] == '*') i++

            if (name in LatexText.TEXT_COMMANDS) {
                val raw = readBracedRaw() ?: return null
                return Parser(raw).parseText()
            }
            if (name in LatexText.IGNORED_COMMANDS) {
                if (name == "phantom" || name == "vphantom" || name == "hphantom") {
                    readBracedRaw()
                }
                return null
            }
            if (name in LatexText.FUNCTIONS) {
                return MathNode.TextNode(name)
            }
            if (name == "not") return MathNode.TextNode("¬")
            if (name == "mathbb" || name == "mathbbm") {
                val raw = readBracedRaw() ?: return null
                return MathNode.TextNode(
                    buildString { for (ch in raw) append(LatexText.DOUBLE_STRUCK[ch] ?: ch) }
                )
            }
            if (name in setOf(
                    "mathcal", "mathscr", "mathfrak", "mathbf", "mathrm", "mathit", "mathsf",
                    "mathtt", "boldsymbol",
                )
            ) {
                val raw = readBracedRaw() ?: return null
                return Parser(raw).parseAll()
            }
            if (name == "frac" || name == "dfrac" || name == "tfrac" || name == "cfrac") {
                val num = parseArg()
                val den = parseArg()
                return MathNode.FractionNode(num, den)
            }
            if (name == "sqrt") {
                val index = readBracketRaw()?.let { Parser(it).parseAll() }
                return MathNode.RootNode(index, parseArg())
            }
            if (name == "left" || name == "right" || name == "middle") {
                return readDelimiter()
            }
            if (name == "begin" || name == "end") {
                readBracedRaw()
                return null
            }
            if (name == "color") {
                readBracedRaw()
                return null
            }
            if (name == "textcolor") {
                readBracedRaw()
                return parseArg()
            }
            if (name == "href") {
                readBracedRaw()
                return parseArg()
            }
            if (name == "url") {
                val raw = readBracedRaw() ?: return null
                return MathNode.TextNode(raw)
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
                return applyAccent(parseArg(), mark)
            }
            if (name == "overset" || name == "underset" || name == "stackrel") {
                parseArg()
                return parseArg()
            }
            LatexText.SYMBOLS[name]?.let { return MathNode.TextNode(it) }
            // Comando desconocido: si lleva grupo, se procesa el grupo y se omite el nombre.
            val save = i
            skipSpaces()
            if (i < src.length && src[i] == '{') {
                i = save
                return null
            }
            i = save
            return MathNode.TextNode(name)
        }

        private fun parseArg(): MathNode {
            skipSpaces()
            if (i >= src.length) return MathNode.RowNode(emptyList())
            return when (src[i]) {
                '{' -> {
                    i++
                    parseSequence(stopAtBrace = true, textMode = false)
                }
                '\\' -> parseCommand(false) ?: MathNode.RowNode(emptyList())
                else -> {
                    val ch = src[i]
                    i++
                    MathNode.TextNode(convertChar(ch))
                }
            }
        }

        private fun attachScript(list: MutableList<MathNode>, isSup: Boolean, arg: MathNode) {
            val mapped = flattenText(arg)?.let { mapScript(it, isSup) }
            val last = list.lastOrNull()
            if (mapped != null && last is MathNode.TextNode) {
                list[list.lastIndex] = MathNode.TextNode(last.value + mapped)
                return
            }
            if (mapped != null && last == null) {
                list.add(MathNode.TextNode(mapped))
                return
            }
            val base: MathNode =
                when {
                    last is MathNode.TextNode && last.value.isNotEmpty() -> {
                        val prefix = last.value.dropLast(1)
                        if (prefix.isNotEmpty()) {
                            list[list.lastIndex] = MathNode.TextNode(prefix)
                        } else {
                            list.removeAt(list.lastIndex)
                        }
                        MathNode.TextNode(last.value.takeLast(1))
                    }
                    last != null && last !is MathNode.TextNode -> {
                        list.removeAt(list.lastIndex)
                        last
                    }
                    else -> MathNode.TextNode("")
                }
            val existing = base as? MathNode.ScriptNode
            val combined =
                if (existing != null) {
                    MathNode.ScriptNode(
                        existing.base,
                        if (isSup) arg else existing.sup,
                        if (isSup) existing.sub else arg,
                    )
                } else {
                    MathNode.ScriptNode(base, if (isSup) arg else null, if (!isSup) arg else null)
                }
            list.add(combined)
        }

        private fun mapScript(text: String, isSup: Boolean): String? {
            val compact = text.replace(Regex("\\s+"), "")
            if (compact.isEmpty()) return null
            val table = if (isSup) LatexText.SUPERSCRIPT else LatexText.SUBSCRIPT
            val out = StringBuilder()
            for (ch in compact) {
                val mapped = table[ch] ?: return null
                out.append(mapped)
            }
            return out.toString()
        }

        private fun applyAccent(node: MathNode, mark: String): MathNode {
            val raw = flattenText(node) ?: return node
            if (raw.isEmpty()) return node
            return MathNode.TextNode(raw.map { it.toString() + mark }.joinToString(""))
        }

        private fun readDelimiter(): MathNode? {
            if (i >= src.length) return null
            if (src[i] == '.') {
                i++
                return null
            }
            if (src[i] == '\\') {
                i++
                if (i >= src.length) return null
                val ch = src[i]
                i++
                return when (ch) {
                    '{' -> MathNode.TextNode("{")
                    '}' -> MathNode.TextNode("}")
                    '|' -> MathNode.TextNode("‖")
                    else -> MathNode.TextNode(ch.toString())
                }
            }
            val ch = src[i]
            i++
            return MathNode.TextNode(ch.toString())
        }

        private fun readBracedRaw(): String? {
            val save = i
            skipSpaces()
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
                if (ch == '{') {
                    depth++
                } else if (ch == '}') {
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

        private fun readBracketRaw(): String? {
            val save = i
            skipSpaces()
            if (i >= src.length || src[i] != '[') {
                i = save
                return null
            }
            i++
            val start = i
            var depth = 0
            while (i < src.length) {
                when (src[i]) {
                    '{' -> depth++
                    '}' -> depth--
                    ']' -> if (depth == 0) {
                        val raw = src.substring(start, i)
                        i++
                        return raw
                    }
                }
                i++
            }
            return src.substring(start)
        }

        private fun skipSpaces() {
            while (i < src.length && src[i].isWhitespace()) i++
        }

        private fun appendNode(list: MutableList<MathNode>, node: MathNode) {
            when (node) {
                is MathNode.TextNode -> appendText(list, node.value)
                is MathNode.RowNode -> {
                    if (node.children.isEmpty()) return
                    for (child in node.children) appendNode(list, child)
                }
                else -> list.add(node)
            }
        }

        private fun appendText(list: MutableList<MathNode>, text: String) {
            if (text.isEmpty()) return
            val last = list.lastOrNull()
            if (last is MathNode.TextNode) {
                list[list.lastIndex] = MathNode.TextNode(last.value + text)
            } else {
                list.add(MathNode.TextNode(text))
            }
        }

        private fun appendSpace(list: MutableList<MathNode>) {
            if (list.isEmpty()) return
            val last = list.lastOrNull()
            if (last is MathNode.TextNode) {
                if (!last.value.endsWith(" ")) {
                    list[list.lastIndex] = MathNode.TextNode(last.value + " ")
                }
            } else {
                list.add(MathNode.TextNode(" "))
            }
        }

        private fun sequenceNode(nodes: List<MathNode>): MathNode =
            when (nodes.size) {
                0 -> MathNode.RowNode(emptyList())
                1 -> nodes[0]
                else -> MathNode.RowNode(nodes)
            }

        private fun flattenText(node: MathNode): String? =
            when (node) {
                is MathNode.TextNode -> node.value
                is MathNode.RowNode -> {
                    val sb = StringBuilder()
                    for (child in node.children) {
                        val part = flattenText(child) ?: return null
                        sb.append(part)
                    }
                    sb.toString()
                }
                else -> null
            }

        private fun convertChar(ch: Char): String =
            when (ch) {
                '-' -> "−"
                '*' -> "∗"
                else -> ch.toString()
            }
    }
}
