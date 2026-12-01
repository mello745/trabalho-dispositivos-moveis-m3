package br.univali.musicanasescolas.ui.agenda

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.databinding.ItemAulaBinding
import br.univali.musicanasescolas.databinding.ItemDiaBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Lista do Início e da Agenda: cabeçalhos de dia e cartões de aula.
 * [aoAbrir] é chamado pelo botão do cartão; o botão só aparece no dia da aula ou depois (RN3).
 */
class AulaAdapter(
    private val hoje: LocalDate,
    private val aoAbrir: (AulaAgendada) -> Unit,
) : ListAdapter<LinhaAgenda, RecyclerView.ViewHolder>(Diferenca) {

    override fun getItemViewType(position: Int) = if (getItem(position) is LinhaAgenda.Dia) TIPO_DIA else TIPO_AULA

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TIPO_DIA) DiaHolder(ItemDiaBinding.inflate(inflater, parent, false))
        else AulaHolder(ItemAulaBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val linha = getItem(position)) {
            is LinhaAgenda.Dia -> (holder as DiaHolder).mostrar(linha.data)
            is LinhaAgenda.Item -> (holder as AulaHolder).mostrar(linha.aula)
        }
    }

    inner class DiaHolder(private val b: ItemDiaBinding) : RecyclerView.ViewHolder(b.root) {
        fun mostrar(data: LocalDate) {
            val texto = FORMATO_DIA.format(data).replaceFirstChar { it.uppercase() }
            b.titulo.text = if (data == hoje) b.root.context.getString(R.string.dia_hoje, texto) else texto
        }
    }

    inner class AulaHolder(private val b: ItemAulaBinding) : RecyclerView.ViewHolder(b.root) {
        fun mostrar(aula: AulaAgendada) {
            val ctx = b.root.context
            val turma = aula.turma
            b.horario.text = ctx.getString(R.string.horario, turma.horaInicio.toString(), turma.horaFim.toString())
            b.titulo.text = ctx.getString(R.string.turma_titulo, turma.modalidade.rotulo, turma.etapa.rotulo)
            b.escola.text = aula.escola.nome

            val (status, cor) = when (aula.registro?.status) {
                null -> R.string.status_pendente to R.color.pendente
                StatusAula.REALIZADA -> R.string.status_realizada to R.color.realizada
                StatusAula.NAO_REALIZADA -> R.string.status_nao_realizada to R.color.texto_secundario
            }
            b.status.setText(status)
            b.status.setTextColor(ContextCompat.getColor(ctx, cor))

            b.botao.isVisible = !aula.data.isAfter(hoje)
            // Fazer chamada é a ação principal (cor cheia); Ver aula fica num tom claro.
            val pendente = aula.registro == null
            b.botao.setText(if (pendente) R.string.fazer_chamada else R.string.ver_aula)
            b.botao.backgroundTintList = ContextCompat.getColorStateList(ctx, if (pendente) R.color.primaria else R.color.primaria_clara)
            b.botao.setTextColor(ContextCompat.getColor(ctx, if (pendente) R.color.fundo else R.color.primaria))
            b.botao.setOnClickListener { aoAbrir(aula) }
        }
    }

    private object Diferenca : DiffUtil.ItemCallback<LinhaAgenda>() {
        override fun areItemsTheSame(a: LinhaAgenda, b: LinhaAgenda) = when {
            a is LinhaAgenda.Dia && b is LinhaAgenda.Dia -> a.data == b.data
            a is LinhaAgenda.Item && b is LinhaAgenda.Item -> a.aula.turma.id == b.aula.turma.id && a.aula.data == b.aula.data
            else -> false
        }
        override fun areContentsTheSame(a: LinhaAgenda, b: LinhaAgenda) = a == b
    }

    companion object {
        const val TIPO_DIA = 0
        const val TIPO_AULA = 1
        private val FORMATO_DIA = DateTimeFormatter.ofPattern("EEEE, dd/MM", Locale.forLanguageTag("pt-BR"))
    }
}
