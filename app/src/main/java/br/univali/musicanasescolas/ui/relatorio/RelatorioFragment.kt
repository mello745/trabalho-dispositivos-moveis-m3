package br.univali.musicanasescolas.ui.relatorio

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.util.Pair
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentRelatorioBinding
import br.univali.musicanasescolas.databinding.ItemCartaoBinding
import br.univali.musicanasescolas.ui.cadastros.DIA_MS
import br.univali.musicanasescolas.ui.cadastros.configurar
import br.univali.musicanasescolas.ui.cadastros.formatar
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import java.time.LocalDate

// F8 Relatório do coordenador: filtra por período e escola e compartilha o resumo como texto.
class RelatorioFragment : Fragment(R.layout.fragment_relatorio) {

    private val vm: RelatorioViewModel by viewModels()
    private lateinit var b: FragmentRelatorioBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b = FragmentRelatorioBinding.bind(view)
        listOf(b.aulas, b.horas, b.frequencia, b.instrumentos).forEach { it.comoSecao() }

        b.periodo.setOnClickListener { abrirPeriodo() }
        // Depois de girar a tela, o calendário volta aberto, mas sem o ouvinte: liga de novo.
        @Suppress("UNCHECKED_CAST")
        (childFragmentManager.findFragmentByTag(PERIODO) as? MaterialDatePicker<Pair<Long, Long>>)?.let(::ouvir)

        b.escola.configurar(listOf(0 to getString(R.string.todas_escolas)) + vm.escolas().map { it.id to it.nome }, vm.escolaId) {
            vm.escolaId = it
            mostrar()
        }
        b.compartilhar.setOnClickListener { compartilhar() }
        mostrar()
    }

    private fun mostrar() {
        val r = vm.gerar()
        b.periodo.setText(getString(R.string.periodo_valor, r.inicio.formatar(), r.fim.formatar()))
        if (r.vazio) secao(b.aulas, R.string.relatorio_vazio, R.string.relatorio_vazio_dica, null)
        else secao(b.aulas, R.string.relatorio_aulas, null, r.secaoAulas())
        b.horas.root.isVisible = !r.vazio
        secao(b.horas, R.string.relatorio_horas, R.string.relatorio_horas_dica, r.secaoHoras())
        b.frequencia.root.isVisible = r.frequencias.isNotEmpty()
        secao(b.frequencia, R.string.relatorio_frequencia, R.string.relatorio_frequencia_dica, r.secaoFrequencia())
        b.instrumentos.root.isVisible = r.faltas.isNotEmpty()
        secao(b.instrumentos, R.string.relatorio_instrumentos, R.string.relatorio_instrumentos_dica, r.secaoFaltas())
    }

    private fun secao(cartao: ItemCartaoBinding, titulo: Int, dica: Int?, conteudo: String?) {
        cartao.titulo.setText(titulo)
        cartao.subtitulo.isVisible = dica != null
        dica?.let(cartao.subtitulo::setText)
        cartao.detalhes.isVisible = conteudo != null
        cartao.detalhes.text = conteudo
    }

    private fun abrirPeriodo() {
        MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.campo_periodo_relatorio)
            .setSelection(Pair(vm.inicio.emMilis(), vm.fim.emMilis()))
            // Sem datas futuras: não há aula registrada depois de hoje (RN3).
            .setCalendarConstraints(CalendarConstraints.Builder().setValidator(DateValidatorPointBackward.now()).build())
            .build()
            .also(::ouvir)
            .show(childFragmentManager, PERIODO)
    }

    private fun ouvir(calendario: MaterialDatePicker<Pair<Long, Long>>) {
        calendario.addOnPositiveButtonClickListener { escolha ->
            vm.inicio = LocalDate.ofEpochDay(escolha.first / DIA_MS)
            vm.fim = LocalDate.ofEpochDay(escolha.second / DIA_MS)
            mostrar()
        }
    }

    private fun compartilhar() {
        val envio = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.relatorio_assunto))
            .putExtra(Intent.EXTRA_TEXT, vm.gerar().texto())
        startActivity(Intent.createChooser(envio, getString(R.string.compartilhar)))
    }

    private companion object {
        const val PERIODO = "periodo"
    }

    private fun LocalDate.emMilis() = toEpochDay() * DIA_MS
}

/** Cartão usado como seção de texto (Relatório e Painel): sem toque, conteúdo no tamanho de leitura. */
fun ItemCartaoBinding.comoSecao() {
    root.isClickable = false
    root.isFocusable = false
    detalhes.setTextColor(ContextCompat.getColor(root.context, R.color.texto))
    detalhes.setTextSize(TypedValue.COMPLEX_UNIT_PX, root.resources.getDimension(R.dimen.texto_corpo))
    detalhes.setLineSpacing(0f, 1.3f)
}
