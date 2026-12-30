package com.google.ai.edge.gallery.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatexTextTest {
    @Test
    fun renderizaFormulaDeLaCaptura() {
        val raw = "\$\$\\text{Salvación} = \\text{(Inteligencia Artificial)} \\times \\text{(Voluntad Política/Humana)}\$\$"
        val out = LatexText.toReadable(raw)
        assertEquals("Salvación = (Inteligencia Artificial) × (Voluntad Política/Humana)", out)
        assertFalse(out.contains("\\"))
        assertFalse(out.contains("\$"))
    }

    @Test
    fun convierteComandosFrecuentes() {
        assertEquals("E = mc²", LatexText.toReadable("\$E = mc^2\$"))
        assertEquals("H₂O", LatexText.toReadable("\$H_2O\$"))
        assertEquals("α + β = γ", LatexText.toReadable("\$\\alpha + \\beta = \\gamma\$"))
        assertEquals("√(x² + y²)", LatexText.toReadable("\$\\sqrt{x^2 + y^2}\$"))
        assertEquals("(a + b)/c", LatexText.toReadable("\$\\frac{a+b}{c}\$"))
        assertEquals("x₁ + x₂", LatexText.toReadable("\$x_1 + x_2\$"))
        assertEquals("ℝ", LatexText.toReadable("\$\\mathbb{R}\$"))
    }

    @Test
    fun noRompePreciosNiCodigo() {
        assertEquals("Cuesta \$5 y \$10.", LatexText.toReadable("Cuesta \$5 y \$10."))
        assertEquals("Código: `\\\$x^2\\\$` y texto", LatexText.toReadable("Código: `\\\$x^2\\\$` y texto"))
        val bloque = "```tex\n\\frac{a}{b}\n```"
        assertEquals(bloque, LatexText.toReadable(bloque))
    }

    @Test
    fun soportaDelimitadoresLatexYFormulaSinCerrar() {
        assertEquals("x² + 1", LatexText.toReadable("\\(x^2 + 1\\)"))
        assertEquals("a/b", LatexText.toReadable("\\[\\frac{a}{b}\\]"))
        // Mientras el modelo sigue escribiendo (sin el \$\$ final) no deben quedar los signos.
        val abierta = LatexText.toReadable("\$\$\\text{Hola} = 1")
        assertEquals("Hola = 1", abierta)
        assertTrue(abierta.none { it == '\\' || it == '$' })
    }
}
