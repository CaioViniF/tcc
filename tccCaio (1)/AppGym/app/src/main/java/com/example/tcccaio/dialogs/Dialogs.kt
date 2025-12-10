package com.example.tcccaio.dialogs

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.text.iterator


// Dias de semana
val dias = arrayOf(
    "Domingo", "Segunda-feira", "Terça-feira",
    "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado"
)


@Composable
fun ShowMessageBox(
    title: String,
    message: String,
    buttons: List<String> = listOf("OK"),
    onResult: (Int) -> Unit,
    onDismiss: () -> Unit = {},
    showDialog: Boolean = true
) {
    var showDialogState by remember { mutableStateOf(showDialog) }

    LaunchedEffect(showDialog) {
        showDialogState = showDialog
    }

    if (showDialogState) {
        AlertDialog(
            onDismissRequest = {
                showDialogState = false
                onDismiss()
            },
            title = { Text(text = title) },
            text = { Text(text = message) },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    buttons.forEachIndexed { index, buttonText ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        TextButton(
                            onClick = {
                                showDialogState = false
                                onResult(index)
                            }
                        ) {
                            Text(text = buttonText)
                        }
                    }
                }
            }
        )
    }
}

// CPF-MF
object CPFUtils {

    /**
     * Formata um CPF no padrão XXX.XXX.XXX-XX
     */
    fun formatarCPF(cpf: String): String {
        val cpfLimpo = cpf.replace(Regex("[^\\d]"), "")

        return if (cpfLimpo.length == 11) {
            "${cpfLimpo.substring(0, 3)}.${cpfLimpo.substring(3, 6)}.${
                cpfLimpo.substring(
                    6,
                    9
                )
            }-${cpfLimpo.substring(9)}"
        } else {
            cpf // Retorna original se não tiver 11 dígitos
        }
    }

    /**
     * Remove a formatação do CPF, deixando apenas números
     */
    fun limparCPF(cpf: String): String {
        return cpf.replace(Regex("[^\\d]"), "")
    }

    /**
     * Valida se um CPF é válido (formato e dígitos verificadores)
     */
    fun validarCPF(cpf: String): Boolean {
        val cpfLimpo = limparCPF(cpf)

        // Verifica se tem 11 dígitos
        if (cpfLimpo.length != 11) return false

        // Verifica se todos os dígitos são iguais (CPF inválido)
        if (cpfLimpo.all { it == cpfLimpo[0] }) return false


        // Calcula e verifica o primeiro dígito verificador
        val digito1 = calcularDigitoCPF(cpfLimpo.substring(0, 9))
        if (digito1 != cpfLimpo[9].toString().toInt()) return false




        // Calcula e verifica o segundo dígito verificador
        val digito2 = calcularDigitoCPF(cpfLimpo.substring(0, 9) + digito1)
        if (digito2 != cpfLimpo[10].toString().toInt()) return false

        return true
    }

    /**
     * Calcula um dígito verificador do CPF
     */
    private fun calcularDigitoCPF(partialCPF: String): Int {
        var soma = 0
        var peso = partialCPF.length + 1

        for (i in partialCPF.indices) {
            soma += partialCPF[i].toString().toInt() * peso
            peso--
        }

        val resto = soma % 11
        return if (resto < 2) 0 else 11 - resto
    }

    /**
     * Valida e formata o CPF se for válido
     */
    fun validarEFormatarCPF(cpf: String): String? {
        return if (validarCPF(cpf)) {
             formatarCPF(cpf)
        } else {
            null
        }
    }
}





// Retorna os dias da semana
fun getDiasDaSemanaLista(): List<String> {
    return dias.toList()
}

// Retorna dias da semana (Domingo ... Sábado)
fun getDigitoSemanaToDescricao(diasSemanaInt: String, flag: Boolean): String {
    val diasDaSemana = mutableListOf<String>()
    for (caractere in diasSemanaInt) {
        val diaInt = caractere.toString().toIntOrNull() ?: -1
        if (diaInt in 0..6) {
            val diaDescricao = if (!flag) dias[diaInt].take(3) else dias[diaInt]
            diasDaSemana.add(diaDescricao)
        }
    }
    return diasDaSemana.joinToString(", ")
}

// Retorna a horário de Brasilia ( São Paulo )
fun getHoraFormatada(): String {
    return LocalTime.now(ZoneId.of("America/Sao_Paulo"))
        .format(DateTimeFormatter.ofPattern("HH:mm:00"))
}

// Função para converter código para lista de dias
fun converterCodigoParaDias(codigo: String): List<String> {
    if (codigo.isBlank()) return emptyList()
    val diasDaSemana = getDiasDaSemanaLista()
    return try {
        if (codigo.all { it.isDigit() }) {
            codigo.map { char ->
                val numero = char.toString().toInt()
                if (numero in 1..7) {
                    diasDaSemana[numero - 1]
                } else {
                    null
                }
            }.filterNotNull()
        } else if (codigo.contains(',')) {
            codigo.split(',').map { numeroStr ->
                val numero = numeroStr.trim().toInt()
                if (numero in 1..7) {
                    diasDaSemana[numero - 1]
                } else {
                    null
                }
            }.filterNotNull()
        } else {
            emptyList()
        }
    } catch (e: Exception) {
        Log.e("CONVERSOR_DIAS", "Erro ao converter: $codigo")
        emptyList()
    }
}

// Função para converter lista de dias para código
fun converterDiasParaCodigo(dias: List<String>): String {
    if (dias.isEmpty()) return ""
    val diasDaSemana = getDiasDaSemanaLista()
    return dias.map { dia ->
        val index = diasDaSemana.indexOf(dia)
        if (index != -1) (index + 1).toString() else null
    }.filterNotNull().joinToString("")
}


@Composable
fun MultiSelectDiasSemanaDialog(
    diasSelecionados: List<String>,
    onDiasChange: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val diasDaSemana = getDiasDaSemanaLista()
    var selecoesTemporarias by remember { mutableStateOf(diasSelecionados.toMutableList()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Selecionar Dias da Semana",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Selecione os dias em que o exercício será realizado:",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                diasDaSemana.forEachIndexed { index, dia ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selecoesTemporarias = if (selecoesTemporarias.contains(dia)) {
                                    selecoesTemporarias.filter { it != dia }.toMutableList()
                                } else {
                                    (selecoesTemporarias + dia).toMutableList()
                                }
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selecoesTemporarias.contains(dia),
                            onCheckedChange = { isChecked ->
                                selecoesTemporarias = if (isChecked) {
                                    (selecoesTemporarias + dia).toMutableList()
                                } else {
                                    selecoesTemporarias.filter { it != dia }.toMutableList()
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${index + 1}. $dia",
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (selecoesTemporarias.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Selecionados: ${selecoesTemporarias.joinToString(", ")}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = { onDiasChange(selecoesTemporarias) },
                    enabled = selecoesTemporarias.isNotEmpty()
                ) {
                    Text("Confirmar")
                }
            }
        }
    )
}
