package br.univali.musicanasescolas.ui.turmas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.databinding.ItemHistoricoBinding
import java.time.format.DateTimeFormatter
import java.util.Locale

class HistoricoAdapter(private val aoAbrir: (ItemHistorico) -> Unit) :
    ListAdapter<ItemHistorico, HistoricoAdapter.Holder>(Diferenca) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemHistoricoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val aula = item.aula
        val b = holder.b
        val ctx = b.root.context
        val realizada = aula.status == StatusAula.REALIZADA

        b.data.text = FORMATO_DATA.format(aula.data).replaceFirstChar { it.uppercase() }
        b.status.setText(if (realizada) R.string.status_realizada else R.string.status_nao_realizada)
        b.status.setTextColor(ContextCompat.getColor(ctx, if (realizada) R.color.realizada else R.color.texto_secundario))
        b.conteudo.text = if (realizada) aula.conteudo else ctx.getString(R.string.historico_motivo, aula.motivo)
        b.observacoes.text = aula.observacoes
        b.observacoes.isVisible = aula.observacoes.isNotBlank()
        b.presenca.text = ctx.getString(R.string.contador_presentes, item.presentes, item.total)
        b.presenca.isVisible = realizada
        b.root.setOnClickListener { aoAbrir(item) }
    }

    class Holder(val b: ItemHistoricoBinding) : RecyclerView.ViewHolder(b.root)

    private object Diferenca : DiffUtil.ItemCallback<ItemHistorico>() {
        override fun areItemsTheSame(a: ItemHistorico, b: ItemHistorico) = a.aula.id == b.aula.id
        override fun areContentsTheSame(a: ItemHistorico, b: ItemHistorico) = a == b
    }

    private companion object {
        val FORMATO_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
    }
}
