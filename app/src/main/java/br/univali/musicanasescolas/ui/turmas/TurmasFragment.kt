package br.univali.musicanasescolas.ui.turmas

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentListaBinding
import br.univali.musicanasescolas.ui.SessaoViewModel

// Aba Turmas do acadêmico: toca numa turma para ver o histórico (F6).
class TurmasFragment : Fragment(R.layout.fragment_lista) {

    private val sessao: SessaoViewModel by activityViewModels()
    private val turmas: TurmasViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentListaBinding.bind(view)
        val academicoId = sessao.usuario?.id ?: return
        val adapter = TurmaAdapter { item ->
            findNavController().navigate(
                R.id.historico,
                bundleOf("turmaId" to item.turma.id, "titulo" to getString(R.string.turma_titulo, item.turma.modalidade.rotulo, item.turma.etapa.rotulo)),
            )
        }
        b.lista.layoutManager = GridLayoutManager(requireContext(), resources.getInteger(R.integer.colunas_lista))
        b.lista.adapter = adapter
        val lista = turmas.turmasDoAcademico(academicoId)
        adapter.submitList(lista)
        b.vazio.setText(R.string.nenhuma_turma)
        b.vazio.isVisible = lista.isEmpty()
    }
}
