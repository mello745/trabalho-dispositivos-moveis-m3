package br.univali.musicanasescolas.ui.turmas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.ItemCartaoBinding
import java.time.format.TextStyle
import java.util.Locale

class TurmaAdapter(private val aoAbrir: (ResumoTurma) -> Unit) :
    ListAdapter<ResumoTurma, TurmaAdapter.Holder>(Diferenca) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCartaoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val turma = item.turma
        val ctx = holder.b.root.context
        holder.b.titulo.text = ctx.getString(R.string.turma_titulo, turma.modalidade.rotulo, turma.etapa.rotulo)
        holder.b.subtitulo.text = item.escola.nome
        holder.b.detalhes.text = ctx.getString(
            R.string.turma_detalhes,
            turma.diaSemana.getDisplayName(TextStyle.FULL, PT_BR).replaceFirstChar { it.uppercase() },
            turma.horaInicio.toString(), turma.horaFim.toString(),
            ctx.resources.getQuantityString(R.plurals.alunos, item.alunos, item.alunos),
        )
        holder.b.root.setOnClickListener { aoAbrir(item) }
    }

    class Holder(val b: ItemCartaoBinding) : RecyclerView.ViewHolder(b.root)

    private object Diferenca : DiffUtil.ItemCallback<ResumoTurma>() {
        override fun areItemsTheSame(a: ResumoTurma, b: ResumoTurma) = a.turma.id == b.turma.id
        override fun areContentsTheSame(a: ResumoTurma, b: ResumoTurma) = a == b
    }

    private companion object { val PT_BR: Locale = Locale.forLanguageTag("pt-BR") }
}
