@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalLayoutApi::class, ExperimentalDesignUiApi::class)

package dev.deftu.streamhider.config.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.deftu.streamhider.redact.CustomRules
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Chip
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.TextField
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi

private val USERNAME = Regex("[A-Za-z0-9_]{1,16}")

@Composable
fun NameListEditor(prop: Property<*>, placeholder: String, empty: String, modifier: Modifier = Modifier) {
    val names = rememberStoredText(prop, CustomRules::names, CustomRules::encodeNames)
    var input by remember(prop) { mutableStateOf("") }
    val theme = PolyTheme.current
    val spacing = theme.spacing

    fun isDuplicate(name: String): Boolean = names.value.any { it.equals(name, ignoreCase = true) }

    // Reads the field at call time: Compose may hand the button a callback from an earlier frame.
    fun add() {
        val name = input.trim()
        if (!USERNAME.matches(name) || isDuplicate(name)) return
        names.commit(names.value + name)
        input = ""
    }

    val candidate = input.trim()
    val valid = USERNAME.matches(candidate)
    val duplicate = isDuplicate(candidate)

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        if (names.value.isEmpty()) {
            Text(empty, Modifier, theme.textColorSecondary, PolyTheme.typography.small)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.s), verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                for (name in names.value) {
                    Chip(name, false, { names.commit(names.value - name) }, icon = "close", contentDescription = "Remove $name")
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
            TextField(
                input,
                { input = it.filterNot(Char::isWhitespace) },
                Modifier.width(220.dp),
                placeholder = placeholder,
                invalid = candidate.isNotEmpty() && !valid,
                maxLength = 16,
                onSubmit = { add() },
            )
            TextButton("Add", "plus", { add() }, style = ControlStyle.Primary, enabled = valid && !duplicate)
            when {
                candidate.isNotEmpty() && !valid -> Text("Usernames use letters, numbers and _ only.", Modifier, theme.error, PolyTheme.typography.small)
                duplicate -> Text("Already on the list.", Modifier, theme.textColorSecondary, PolyTheme.typography.small)
            }
        }
    }
}
