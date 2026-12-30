package com.google.ai.edge.gallery.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.google.ai.edge.gallery.common.LatexMath
import com.google.ai.edge.gallery.common.MathNode

/**
 * Dibuja una fórmula matemática como bloque centrado: fracciones apiladas con línea, raíces,
 * superíndices y subíndices reales. Si es más ancha que la pantalla se puede desplazar en
 * horizontal sin partirla. Sin dependencias externas.
 */
@Composable
fun MathFormula(
    latex: String,
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val node = remember(latex) { LatexMath.parse(latex) }
    Box(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.padding(vertical = 4.dp)) {
            MathNodeView(node, fontSize, color)
        }
    }
}

@Composable
private fun MathNodeView(node: MathNode, fontSize: TextUnit, color: Color) {
    when (node) {
        is MathNode.TextNode -> MathText(node.value, fontSize, color)
        is MathNode.RowNode ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                node.children.forEach { MathNodeView(it, fontSize, color) }
            }
        is MathNode.LinesNode ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                node.rows.forEach { MathNodeView(it, fontSize, color) }
            }
        is MathNode.FractionNode ->
            Column(
                modifier = Modifier.padding(horizontal = 3.dp).width(IntrinsicSize.Max),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MathNodeView(node.numerator, fontSize * 0.82f, color)
                Box(Modifier.fillMaxWidth().height(1.5.dp).background(color))
                MathNodeView(node.denominator, fontSize * 0.82f, color)
            }
        is MathNode.ScriptNode -> MathScriptView(node, fontSize, color)
        is MathNode.RootNode -> MathRootView(node, fontSize, color)
    }
}

@Composable
private fun MathScriptView(node: MathNode.ScriptNode, fontSize: TextUnit, color: Color) {
    val shift = with(LocalDensity.current) { (fontSize * 0.30f).toDp() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        MathNodeView(node.base, fontSize, color)
        when {
            node.sup != null && node.sub != null ->
                Column {
                    MathNodeView(node.sup, fontSize * 0.62f, color)
                    MathNodeView(node.sub, fontSize * 0.62f, color)
                }
            node.sup != null ->
                Box(Modifier.offset(y = -shift)) {
                    MathNodeView(node.sup, fontSize * 0.62f, color)
                }
            node.sub != null ->
                Box(Modifier.offset(y = shift)) {
                    MathNodeView(node.sub, fontSize * 0.62f, color)
                }
        }
    }
}

@Composable
private fun MathRootView(node: MathNode.RootNode, fontSize: TextUnit, color: Color) {
    val shift = with(LocalDensity.current) { (fontSize * 0.30f).toDp() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (node.index != null) {
            Box(Modifier.offset(y = -shift)) {
                MathNodeView(node.index, fontSize * 0.6f, color)
            }
        }
        MathText("√", fontSize, color)
        Column(
            modifier = Modifier.width(IntrinsicSize.Max),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(Modifier.fillMaxWidth().height(1.2.dp).background(color))
            MathNodeView(node.radicand, fontSize * 0.95f, color)
        }
    }
}

@Composable
private fun MathText(text: String, fontSize: TextUnit, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        lineHeight = fontSize * 1.2f,
        softWrap = false,
        maxLines = 1,
    )
}
