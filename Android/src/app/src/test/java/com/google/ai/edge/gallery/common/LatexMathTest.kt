package com.google.ai.edge.gallery.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatexMathTest {
    private fun flat(node: MathNode): String =
        when (node) {
            is MathNode.TextNode -> node.value
            is MathNode.RowNode -> node.children.joinToString("") { flat(it) }
            is MathNode.LinesNode -> node.rows.joinToString("\n") { flat(it) }
            is MathNode.ScriptNode ->
                flat(node.base) +
                    (node.sup?.let { flat(it) } ?: "") +
                    (node.sub?.let { flat(it) } ?: "")
            else -> ""
        }

    @Test
    fun fraccionApiladaConSubindicesYSuperindices() {
        val node = LatexMath.parse("F = G \\frac{m_1 m_2}{r^2}")
        assertTrue(node is MathNode.RowNode)
        val children = (node as MathNode.RowNode).children
        val fraccion = children.filterIsInstance<MathNode.FractionNode>().single()
        assertEquals("m₁ m₂", flat(fraccion.numerator))
        assertEquals("r²", flat(fraccion.denominator))
        assertEquals("F = G ", flat(children.first()))
    }

    @Test
    fun raizYParentesis() {
        val node = LatexMath.parse("\\sqrt{x^2 + y^2}")
        assertTrue(node is MathNode.RootNode)
        val radicand = (node as MathNode.RootNode).radicand
        assertEquals("x² + y²", flat(radicand))
    }

    @Test
    fun divideFormulaEnBloqueYRespetaCodigo() {
        val raw =
            "Antes\n\$\$\\text{Salvación} = \\frac{a}{b}\$\$\nDespués"
        val parts = LatexText.splitDisplayMath(raw)
        assertEquals(3, parts.size)
        assertFalse(parts[0].isMath)
        assertTrue(parts[1].isMath)
        assertTrue(parts[1].text.contains("\\frac{a}{b}"))
        assertFalse(parts[2].isMath)

        val soloInline = "Cuesta \$5 y \$10, formula \$x^2\$."
        val inlineParts = LatexText.splitDisplayMath(soloInline)
        assertEquals(1, inlineParts.size)
        assertFalse(inlineParts.single().isMath)

        val code = "```tex\n\$\$x^2\$\$\n```"
        val codeParts = LatexText.splitDisplayMath(code)
        assertEquals(1, codeParts.size)
        assertFalse(codeParts.single().isMath)
    }

    @Test
    fun corchetesDeFormulaEnBloque() {
        val parts = LatexText.splitDisplayMath("Hola\n\\[\\frac{a}{b}\\]\nAdiós")
        assertEquals(3, parts.size)
        assertTrue(parts[1].isMath)
        assertEquals("\\frac{a}{b}", parts[1].text)
    }
}
