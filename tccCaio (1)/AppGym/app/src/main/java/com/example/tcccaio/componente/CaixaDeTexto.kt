package com.example.tcccaio.Componente

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tcccaio.ui.theme.MarketDisabledColor
import com.example.tcccaio.ui.theme.MarketFocusColor
import com.example.tcccaio.ui.theme.MarketOnSurfaceColor
import com.example.tcccaio.ui.theme.MarketOnSurfaceVariant
import com.example.tcccaio.ui.theme.MarketPrimaryColor
import com.example.tcccaio.ui.theme.MarketSurfaceColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class CalendarMode {
    DATE_ONLY,
    TIME_ONLY,
    DATE_AND_TIME
}

enum class TipoNumero {
    INT, DOUBLE
}

data class ComboBoxMode(
    val options: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaixaDeTexto(
    value: String = "",
    onValueChange: (String) -> Unit = { _ -> },
    label: String,
    placeholder: String = "",
    maxLines: Int = 1,
    maxLength: Int = Int.MAX_VALUE,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textAlign: TextAlign = TextAlign.Start,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    inputFontSize: TextUnit = 18.sp,
    labelFontSize: TextUnit = 16.sp,
    placeholderFontSize: TextUnit = 16.sp,
    focusedBorderColor: Color = MarketFocusColor,
    unfocusedBorderColor: Color = MarketPrimaryColor.copy(alpha = 0.5f),
    disabledBorderColor: Color = MarketDisabledColor,
    calendarMode: CalendarMode? = null,
    onCalendarClick: (() -> Unit)? = null,
    comboBoxMode: ComboBoxMode? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    statusCheckboxMode: Boolean? = null,
    onStatusChange: ((Boolean) -> Unit)? = null
) {
    val currentValue = value ?: ""
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }
    var expanded by remember { mutableStateOf(false) }

    val textColor = if (enabled) MarketOnSurfaceColor else MarketOnSurfaceColor.copy(alpha = 0.5f)
    val placeholderColor =
        if (enabled) MarketOnSurfaceColor.copy(alpha = 0.6f) else MarketOnSurfaceColor.copy(alpha = 0.3f)

    val captionLabel = label.trim().removeSuffix("*")
    val isObrigatorio = label.trim().endsWith("*")

    val isCalendarField = calendarMode != null
    val isComboBoxField = comboBoxMode != null
    val isStatusCheckboxField = statusCheckboxMode != null

    val displayValue = remember(currentValue, calendarMode) {
        if (isCalendarField && currentValue.isNotEmpty()) {
            try {
                when (calendarMode) {
                    CalendarMode.DATE_ONLY -> {
                        if (currentValue.contains("/")) {
                            val partes = currentValue.split("/")
                            if (partes.size == 3) {
                                val date = LocalDate.of(
                                    partes[2].toInt(),
                                    partes[1].toInt(),
                                    partes[0].toInt()
                                )
                                date.format(
                                    DateTimeFormatter.ofPattern(
                                        "dd/MM/yyyy",
                                        Locale("pt", "BR")
                                    )
                                )
                            } else {
                                currentValue
                            }
                        } else {
                            currentValue
                        }
                    }

                    CalendarMode.TIME_ONLY -> {
                        currentValue
                    }

                    CalendarMode.DATE_AND_TIME -> {
                        currentValue
                    }

                    null -> currentValue
                }
            } catch (e: Exception) {
                currentValue
            }
        } else {
            currentValue
        }
    }

    val defaultPlaceholder = when {
        isCalendarField -> when (calendarMode) {
            CalendarMode.DATE_ONLY -> "DD/MM/AAAA"
            CalendarMode.TIME_ONLY -> "HH:MM"
            CalendarMode.DATE_AND_TIME -> "DD/MM/AAAA HH:MM"
            null -> placeholder
        }

        isComboBoxField -> "Selecione uma opção"
        isStatusCheckboxField -> "Status"
        else -> placeholder
    }

    Box(modifier = modifier) {
        Column {
            if (captionLabel.isNotEmpty()) {
                Row(
                    modifier = Modifier.padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = captionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = labelFontSize,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (enabled) MarketPrimaryColor else MarketDisabledColor,
                        modifier = Modifier
                            .background(MarketSurfaceColor)
                            .padding(start = 5.dp, top = 5.dp)
                    )

                    if (isObrigatorio) {
                        Text(
                            text = "*",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = labelFontSize,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.Red,
                            modifier = Modifier
                                .background(MarketSurfaceColor)
                                .padding(top = 5.dp)
                        )
                    }
                }
            }

            if (isStatusCheckboxField) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            color = MarketSurfaceColor,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (enabled) unfocusedBorderColor else disabledBorderColor,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clickable(
                            enabled = enabled,
                            onClick = { onStatusChange?.invoke(!(statusCheckboxMode ?: true)) }
                        )
                ) {
                    StatusCheckbox(
                        isActive = statusCheckboxMode ?: true,
                        onStatusChange = { isActive ->
                            onStatusChange?.invoke(isActive)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else if (isComboBoxField) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = {
                        if (enabled) {
                            expanded = it
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .onFocusChanged { focusState ->
                                onFocusChanged?.invoke(focusState.isFocused)
                            },
                        readOnly = true,
                        value = currentValue,
                        onValueChange = { },
                        label = {},
                        placeholder = {
                            Text(
                                text = if (placeholder.isEmpty()) defaultPlaceholder else placeholder,
                                textAlign = textAlign,
                                color = placeholderColor,
                                fontSize = placeholderFontSize,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        enabled = enabled,
                        textStyle = TextStyle(
                            textAlign = textAlign,
                            color = textColor,
                            fontSize = inputFontSize
                        ),
                        trailingIcon = {
                            trailingIcon?.invoke() ?: run {
                                Row {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            disabledTextColor = textColor,
                            focusedContainerColor = MarketSurfaceColor,
                            unfocusedContainerColor = MarketSurfaceColor,
                            disabledContainerColor = MarketSurfaceColor.copy(alpha = 0.5f),
                            focusedIndicatorColor = focusedBorderColor,
                            unfocusedIndicatorColor = unfocusedBorderColor,
                            disabledIndicatorColor = disabledBorderColor,
                            cursorColor = MarketPrimaryColor,
                            focusedLabelColor = MarketPrimaryColor,
                            unfocusedLabelColor = MarketOnSurfaceVariant,
                            focusedPlaceholderColor = placeholderColor,
                            unfocusedPlaceholderColor = placeholderColor,
                            disabledPlaceholderColor = placeholderColor,
                            focusedTrailingIconColor = MarketPrimaryColor,
                            unfocusedTrailingIconColor = MarketOnSurfaceVariant,
                            disabledTrailingIconColor = MarketDisabledColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded && enabled,
                        onDismissRequest = { expanded = false }
                    ) {
                        comboBoxMode.options.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        fontSize = inputFontSize,
                                        color = MarketOnSurfaceColor
                                    )
                                },
                                onClick = {
                                    onValueChange(option)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            } else if (isCalendarField) {
                OutlinedTextField(
                    value = displayValue,
                    onValueChange = { newValue ->
                        if (!isCalendarField) {
                            if (newValue.length <= maxLength) {
                                onValueChange(newValue)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState ->
                            onFocusChanged?.invoke(focusState.isFocused)
                            if (isCalendarField && focusState.isFocused && enabled) {
                                onCalendarClick?.invoke()
                            }
                        }
                        .then(
                            if (isCalendarField) {
                                Modifier.clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) {
                                    if (enabled) {
                                        onCalendarClick?.invoke()
                                    }
                                }
                            } else {
                                Modifier
                            }
                        ),
                    label = {},
                    placeholder = {
                        Text(
                            text = if (placeholder.isEmpty()) defaultPlaceholder else placeholder,
                            textAlign = textAlign,
                            color = placeholderColor,
                            fontSize = placeholderFontSize,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    maxLines = maxLines,
                    singleLine = maxLines == 1,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isCalendarField) KeyboardType.Number else keyboardType
                    ),
                    enabled = enabled && !isCalendarField,
                    readOnly = isCalendarField || readOnly,
                    visualTransformation = visualTransformation,
                    trailingIcon = {
                        if (isCalendarField) {
                            Row {
                                when (calendarMode) {
                                    CalendarMode.DATE_ONLY -> {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = "Abrir calendário",
                                            tint = if (enabled) MarketPrimaryColor else MarketDisabledColor,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clickable(
                                                    enabled = enabled,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    onCalendarClick?.invoke()
                                                }
                                        )
                                    }

                                    CalendarMode.TIME_ONLY -> {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = "Abrir seletor de hora",
                                            tint = if (enabled) MarketPrimaryColor else MarketDisabledColor,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clickable(
                                                    enabled = enabled,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    onCalendarClick?.invoke()
                                                }
                                        )
                                    }

                                    CalendarMode.DATE_AND_TIME -> {
                                        Row {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = "Abrir calendário",
                                                tint = if (enabled) MarketPrimaryColor else MarketDisabledColor,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clickable(
                                                        enabled = enabled,
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        onCalendarClick?.invoke()
                                                    }
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Abrir seletor de hora",
                                                tint = if (enabled) MarketPrimaryColor else MarketDisabledColor,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clickable(
                                                        enabled = enabled,
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        onCalendarClick?.invoke()
                                                    }
                                            )
                                        }
                                    }

                                    null -> {}
                                }
                            }
                        } else {
                            trailingIcon?.invoke()
                        }
                    },
                    textStyle = TextStyle(
                        textAlign = textAlign,
                        color = textColor,
                        fontSize = inputFontSize
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        disabledTextColor = textColor,
                        focusedContainerColor = MarketSurfaceColor,
                        unfocusedContainerColor = MarketSurfaceColor,
                        disabledContainerColor = MarketSurfaceColor.copy(alpha = 0.5f),
                        focusedIndicatorColor = focusedBorderColor,
                        unfocusedIndicatorColor = unfocusedBorderColor,
                        disabledIndicatorColor = disabledBorderColor,
                        cursorColor = MarketPrimaryColor,
                        focusedLabelColor = MarketPrimaryColor,
                        unfocusedLabelColor = MarketOnSurfaceVariant,
                        focusedPlaceholderColor = placeholderColor,
                        unfocusedPlaceholderColor = placeholderColor,
                        disabledPlaceholderColor = placeholderColor,
                        focusedTrailingIconColor = MarketPrimaryColor,
                        unfocusedTrailingIconColor = MarketOnSurfaceVariant,
                        disabledTrailingIconColor = MarketDisabledColor
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            } else {
                OutlinedTextField(
                    value = currentValue,
                    onValueChange = { newValue ->
                        if (newValue.length <= maxLength) {
                            onValueChange(newValue)
                        }
                    },
                    label = {},
                    placeholder = {
                        Text(
                            text = if (placeholder.isEmpty()) defaultPlaceholder else placeholder,
                            textAlign = textAlign,
                            color = placeholderColor,
                            fontSize = placeholderFontSize,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            onFocusChanged?.invoke(focusState.isFocused)
                        },
                    maxLines = maxLines,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    enabled = enabled && !readOnly,
                    readOnly = readOnly,
                    textStyle = TextStyle(
                        textAlign = textAlign,
                        color = textColor,
                        fontSize = inputFontSize
                    ),
                    visualTransformation = visualTransformation,
                    trailingIcon = trailingIcon,
                    singleLine = maxLines == 1,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        disabledTextColor = textColor,
                        focusedContainerColor = MarketSurfaceColor,
                        unfocusedContainerColor = MarketSurfaceColor,
                        disabledContainerColor = MarketSurfaceColor.copy(alpha = 0.5f),
                        focusedIndicatorColor = focusedBorderColor,
                        unfocusedIndicatorColor = unfocusedBorderColor,
                        disabledIndicatorColor = disabledBorderColor,
                        cursorColor = MarketPrimaryColor,
                        focusedLabelColor = MarketPrimaryColor,
                        unfocusedLabelColor = MarketOnSurfaceVariant,
                        focusedPlaceholderColor = placeholderColor,
                        unfocusedPlaceholderColor = placeholderColor,
                        disabledPlaceholderColor = placeholderColor,
                        focusedTrailingIconColor = MarketPrimaryColor,
                        unfocusedTrailingIconColor = MarketOnSurfaceVariant,
                        disabledTrailingIconColor = MarketDisabledColor
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

@Composable
fun StatusCheckbox(
    isActive: Boolean,
    onStatusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clickable { onStatusChange(!isActive) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isActive,
            onCheckedChange = onStatusChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF4CAF50),
                uncheckedColor = Color(0xFFF44336),
                checkmarkColor = Color.White
            )
        )
        Text(
            text = if (isActive) "Ativo" else "Inativo",
            modifier = Modifier.padding(start = 2.dp),
            fontSize = 12.sp
        )
    }
}

private fun String.isValidNumber(): Boolean {
    return try {
        when {
            this.contains(',') -> this.replace(',', '.').toDouble()
            this.isNotEmpty() -> this.toDouble()
            else -> 0.0
        }
        true
    } catch (e: NumberFormatException) {
        false
    }
}

private fun convertToInt(value: String): Number {
    return try {
        if (value.contains(',')) {
            value.replace(',', '.').toDouble().toInt()
        } else {
            value.toInt()
        }
    } catch (e: NumberFormatException) {
        0
    }
}

private fun convertToDouble(value: String): Number {
    return try {
        if (value.contains(',')) {
            value.replace(',', '.').toDouble()
        } else {
            value.toDouble()
        }
    } catch (e: NumberFormatException) {
        0.0
    }
}

@Composable
fun BoxCaixaDeTexto(
    value: String? = null,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    maxLines: Int = 1,
    enabled: Boolean = true
) {
    val currentValue = value ?: ""

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        BasicTextField(
            value = currentValue,
            onValueChange = { newValue ->
                onValueChange(if (newValue.isEmpty()) null else newValue)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            textStyle = LocalTextStyle.current.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp
            ),
            maxLines = maxLines,
            enabled = enabled,
            decorationBox = { innerTextField ->
                Box {
                    if (currentValue.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}