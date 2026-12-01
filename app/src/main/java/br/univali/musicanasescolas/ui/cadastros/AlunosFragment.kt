package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.databinding.FragmentAlunosBinding
import br.univali.musicanasescolas.databinding.ItemAlunoCadastroBinding

// Alunos da turma: adicionar pelo nome e ativar/desativar. As mudanças valem na hora.
class AlunosFragment : Fragment(R.layout.fragment_alunos) {

    private val vm: CadastrosViewModel by viewModels()
    private lateinit var b: FragmentAlunosBinding
    private val turmaId get() = requireArguments().getInt("turmaId")
    private val adapter = AlunoAdapter { aluno, ativo -> vm.alterarAtivoAluno(aluno, ativo); atualizar() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b = FragmentAlunosBinding.bind(view)
        b.lista.adapter = adapter
        b.adicionar.setOnClickListener {
            val erro = vm.adicionarAluno(turmaId, b.nome.text.toString())
            b.campoNome.error = erro?.let { getString(it.mensagem) }
            if (erro == null) {
                b.nome.text = null
                atualizar()
            }
        }
        atualizar()
    }

    private fun atualizar() {
        val alunos = vm.alunos(turmaId)
        adapter.submitList(alunos)
        b.contador.text = getString(R.string.alunos_ativos, alunos.count { it.ativo }, alunos.size)
        b.vazio.isVisible = alunos.isEmpty()
    }
}

class AlunoAdapter(private val aoMudar: (Aluno, Boolean) -> Unit) : ListAdapter<Aluno, AlunoAdapter.Holder>(Diferenca) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemAlunoCadastroBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val aluno = getItem(position)
        holder.b.ativo.apply {
            setOnCheckedChangeListener(null)
            text = aluno.nome
            isChecked = aluno.ativo
            setOnCheckedChangeListener { _, marcado -> aoMudar(aluno, marcado) }
        }
    }

    class Holder(val b: ItemAlunoCadastroBinding) : RecyclerView.ViewHolder(b.root)

    private object Diferenca : DiffUtil.ItemCallback<Aluno>() {
        override fun areItemsTheSame(a: Aluno, b: Aluno) = a.id == b.id
        override fun areContentsTheSame(a: Aluno, b: Aluno) = a == b
    }
}
