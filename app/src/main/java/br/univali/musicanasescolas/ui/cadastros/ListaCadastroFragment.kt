package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentListaBinding
import br.univali.musicanasescolas.databinding.ItemCartaoBinding
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Linha de uma lista de cadastro. */
data class ItemCadastro(val id: Int, val titulo: String, val subtitulo: String, val ativo: Boolean)

// Lista de escolas, turmas ou acadêmicos (argumento "tipo"). Inativos aparecem no fim, marcados.
class ListaCadastroFragment : Fragment(R.layout.fragment_lista) {

    private val vm: CadastrosViewModel by viewModels()
    private lateinit var b: FragmentListaBinding
    private val adapter = CadastroAdapter { abrir(it) }
    private val tipo get() = TipoCadastro.valueOf(requireArguments().getString("tipo")!!)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b = FragmentListaBinding.bind(view)
        b.lista.layoutManager = GridLayoutManager(requireContext(), resources.getInteger(R.integer.colunas_lista))
        b.lista.adapter = adapter
        b.lista.updatePadding(bottom = resources.getDimensionPixelSize(R.dimen.espaco_fab))
        b.vazio.setText(R.string.cadastro_vazio)
        b.novo.isVisible = true
        b.novo.setOnClickListener { abrir(0) }
    }

    override fun onResume() {
        super.onResume()
        val itens = when (tipo) {
            TipoCadastro.ESCOLAS -> vm.escolas().map { ItemCadastro(it.id, it.nome, "${it.rede.rotulo} · ${it.endereco}", it.ativa) }
            TipoCadastro.ACADEMICOS -> vm.academicos().map {
                ItemCadastro(it.id, it.nome, getString(R.string.academico_detalhes, it.email, it.periodo ?: 0), it.ativo)
            }
            TipoCadastro.TURMAS -> vm.turmas().map { t ->
                ItemCadastro(
                    t.id,
                    getString(R.string.turma_titulo, t.modalidade.rotulo, t.etapa.rotulo),
                    listOfNotNull(
                        vm.escola(t.escolaId)?.nome,
                        t.diaSemana.getDisplayName(TextStyle.SHORT, PT_BR) + " " + t.horaInicio,
                        vm.usuario(t.academicoId)?.nome,
                    ).joinToString(" · "),
                    t.ativa,
                )
            }
            TipoCadastro.INSTRUMENTOS -> vm.instrumentos().map { i ->
                val local = i.escolaId?.let { vm.escola(it)?.nome } ?: getString(R.string.sede)
                val comQuem = i.responsavelId?.let { r ->
                    getString(if (i.atrasado(LocalDate.now())) R.string.com_atrasado else R.string.com_ate,
                        vm.usuario(r)?.nome, i.devolucao?.formatar())
                }
                ItemCadastro(i.id, "${i.tipo} · ${i.patrimonio}", listOfNotNull(local, i.estado.rotulo, comQuem).joinToString(" · "), i.ativo)
            }
        }
        adapter.submitList(itens)
        b.vazio.isVisible = itens.isEmpty()
    }

    private fun abrir(id: Int) {
        val destino = when (tipo) {
            TipoCadastro.ESCOLAS -> R.id.escolaForm
            TipoCadastro.TURMAS -> R.id.turmaForm
            TipoCadastro.ACADEMICOS -> R.id.academicoForm
            TipoCadastro.INSTRUMENTOS -> R.id.instrumentoForm
        }
        findNavController().navigate(destino, bundleOf("id" to id))
    }

    private companion object { val PT_BR: Locale = Locale.forLanguageTag("pt-BR") }
}

class CadastroAdapter(private val aoAbrir: (Int) -> Unit) : ListAdapter<ItemCadastro, CadastroAdapter.Holder>(Diferenca) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCartaoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.b.titulo.text = item.titulo
        holder.b.subtitulo.text = item.subtitulo
        holder.b.detalhes.setText(R.string.inativo)
        holder.b.detalhes.isVisible = !item.ativo
        holder.b.root.alpha = if (item.ativo) 1f else 0.6f
        holder.b.root.setOnClickListener { aoAbrir(item.id) }
    }

    class Holder(val b: ItemCartaoBinding) : RecyclerView.ViewHolder(b.root)

    private object Diferenca : DiffUtil.ItemCallback<ItemCadastro>() {
        override fun areItemsTheSame(a: ItemCadastro, b: ItemCadastro) = a.id == b.id
        override fun areContentsTheSame(a: ItemCadastro, b: ItemCadastro) = a == b
    }
}
