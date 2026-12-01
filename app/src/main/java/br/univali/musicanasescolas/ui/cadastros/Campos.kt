package br.univali.musicanasescolas.ui.cadastros

import android.graphics.Rect
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import br.univali.musicanasescolas.R
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

// Ajudantes dos formulários de cadastro.

/** Lista suspensa: mostra os rótulos e devolve o id da opção escolhida. */
fun MaterialAutoCompleteTextView.configurar(opcoes: List<Pair<Int, String>>, selecionado: Int?, aoEscolher: (Int) -> Unit) {
    setSimpleItems(opcoes.map { it.second }.toTypedArray())
    opcoes.find { it.first == selecionado }?.let { setText(it.second, false) }
    setOnItemClickListener { _, _, posicao, _ ->
        (parent?.parent as? TextInputLayout)?.error = null // escolheu: o "Escolha uma opção" deixa de valer
        aoEscolher(opcoes[posicao].first)
    }
}

/**
 * Campo de horário que abre o relógio do Material ao tocar (formato 24 h, texto "hh:mm").
 * Depois de girar a tela o relógio volta aberto, mas sem o ouvinte: a etiqueta por campo permite ligar de novo.
 */
fun Fragment.campoDeHora(campo: TextInputEditText, @StringRes titulo: Int) {
    val etiqueta = "hora_${campo.id}"
    fun ouvir(relogio: MaterialTimePicker) =
        relogio.addOnPositiveButtonClickListener { campo.setText(LocalTime.of(relogio.hour, relogio.minute).toString()) }
    (childFragmentManager.findFragmentByTag(etiqueta) as? MaterialTimePicker)?.let(::ouvir)
    campo.setOnClickListener {
        val atual = runCatching { LocalTime.parse(campo.text.toString()) }.getOrDefault(LocalTime.of(8, 0))
        MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(atual.hour).setMinute(atual.minute)
            .setTitleText(titulo)
            .build()
            .also(::ouvir)
            .show(childFragmentManager, etiqueta)
    }
}

private val DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun LocalDate.formatar(): String = format(DATA)
fun lerData(texto: String): LocalDate? = try { LocalDate.parse(texto.trim(), DATA) } catch (_: DateTimeParseException) { null }

/** O calendário do Material trabalha com milissegundos em UTC, à meia-noite. */
const val DIA_MS = 24 * 60 * 60 * 1000L

/** Campo de data que abre o calendário do Material (texto "dd/MM/yyyy"). [soPassado] bloqueia datas futuras. Gira como o [campoDeHora]. */
fun Fragment.campoDeData(campo: TextInputEditText, @StringRes titulo: Int, soPassado: Boolean) {
    val etiqueta = "data_${campo.id}"
    fun ouvir(calendario: MaterialDatePicker<Long>) =
        calendario.addOnPositiveButtonClickListener { campo.setText(LocalDate.ofEpochDay(it / DIA_MS).formatar()) }
    @Suppress("UNCHECKED_CAST")
    (childFragmentManager.findFragmentByTag(etiqueta) as? MaterialDatePicker<Long>)?.let(::ouvir)
    campo.setOnClickListener {
        val atual = lerData(campo.text.toString()) ?: LocalDate.now()
        val construtor = MaterialDatePicker.Builder.datePicker().setTitleText(titulo).setSelection(atual.toEpochDay() * DIA_MS)
        if (soPassado) construtor.setCalendarConstraints(CalendarConstraints.Builder().setValidator(DateValidatorPointBackward.now()).build())
        construtor.build().also(::ouvir).show(childFragmentManager, etiqueta)
    }
}

/** Mostra o erro no campo certo, ou confirma e volta para a lista. */
fun Fragment.concluir(erro: ErroCampo?, campos: Map<String, TextInputLayout>) {
    campos.values.forEach { it.error = null }
    if (erro == null) {
        Toast.makeText(requireContext(), R.string.salvo, Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
        return
    }
    campos[erro.campo]?.mostrarErro(getString(erro.mensagem))
}

/**
 * Mostra o erro e rola até o campo inteiro, com a mensagem embaixo dele: só o requestFocus deixava
 * a mensagem escondida atrás do botão fixo em telas baixas (celular pequeno deitado).
 */
fun TextInputLayout.mostrarErro(mensagem: String) {
    error = mensagem
    editText?.requestFocus()
    post { requestRectangleOnScreen(Rect(0, 0, width, height)) } // depois do layout, já com a mensagem
}
