package br.univali.musicanasescolas.ui.aula

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.databinding.ItemAlunoBinding

/** Uma linha por aluno com a caixa de presença. O estado fica no ViewModel, não na tela. */
class ChamadaAdapter(
    private val alunos: List<Aluno>,
    private val estaPresente: (Aluno) -> Boolean,
    private val aoMarcar: (Aluno, Boolean) -> Unit,
) : RecyclerView.Adapter<ChamadaAdapter.Holder>() {

    var editavel = true

    override fun getItemCount() = alunos.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemAlunoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val aluno = alunos[position]
        holder.b.presenca.apply {
            setOnCheckedChangeListener(null) // evita disparar ao reaproveitar a linha
            text = aluno.nome
            isChecked = estaPresente(aluno)
            isEnabled = editavel
            setOnCheckedChangeListener { _, marcado -> aoMarcar(aluno, marcado) }
        }
    }

    class Holder(val b: ItemAlunoBinding) : RecyclerView.ViewHolder(b.root)
}
