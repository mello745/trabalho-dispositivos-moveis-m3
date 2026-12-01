package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentCadastrosBinding
import br.univali.musicanasescolas.databinding.ItemCartaoBinding

// Aba Cadastros do coordenador: escolhe o que cadastrar. Os alunos ficam dentro de cada turma.
class CadastrosFragment : Fragment(R.layout.fragment_cadastros) {

    private val vm: CadastrosViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentCadastrosBinding.bind(view)
        mostrar(b.escolas, TipoCadastro.ESCOLAS, R.string.cadastro_escolas, R.string.cadastro_escolas_dica, vm.escolas().map { it.ativa })
        mostrar(b.turmas, TipoCadastro.TURMAS, R.string.cadastro_turmas, R.string.cadastro_turmas_dica, vm.turmas().map { it.ativa })
        mostrar(b.academicos, TipoCadastro.ACADEMICOS, R.string.cadastro_academicos, R.string.cadastro_academicos_dica, vm.academicos().map { it.ativo })
        mostrar(b.instrumentos, TipoCadastro.INSTRUMENTOS, R.string.cadastro_instrumentos, R.string.cadastro_instrumentos_dica, vm.instrumentos().map { it.ativo })
    }

    private fun mostrar(cartao: ItemCartaoBinding, tipo: TipoCadastro, titulo: Int, dica: Int, ativos: List<Boolean>) {
        cartao.titulo.setText(titulo)
        cartao.subtitulo.setText(dica)
        cartao.detalhes.text = getString(R.string.cadastro_contagem, ativos.count { it }, ativos.size)
        cartao.root.setOnClickListener {
            findNavController().navigate(R.id.listaCadastro, bundleOf("tipo" to tipo.name, "titulo" to getString(titulo)))
        }
    }
}
