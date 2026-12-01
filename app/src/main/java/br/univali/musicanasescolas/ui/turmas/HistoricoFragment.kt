package br.univali.musicanasescolas.ui.turmas

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentListaBinding

// F6 Histórico da turma. Tocar numa aula abre a tela Aula (as regras de edição continuam valendo).
class HistoricoFragment : Fragment(R.layout.fragment_lista) {

    private val turmas: TurmasViewModel by viewModels()
    private lateinit var b: FragmentListaBinding
    private lateinit var adapter: HistoricoAdapter
    private val turmaId get() = requireArguments().getInt("turmaId")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b = FragmentListaBinding.bind(view)
        adapter = HistoricoAdapter { item ->
            findNavController().navigate(R.id.aula, bundleOf("turmaId" to turmaId, "data" to item.aula.data.toString()))
        }
        b.lista.layoutManager = GridLayoutManager(requireContext(), resources.getInteger(R.integer.colunas_lista))
        b.lista.adapter = adapter
        b.vazio.setText(R.string.historico_vazio)
    }

    // Recarrega ao voltar da tela Aula, para mostrar uma edição recém-salva.
    override fun onResume() {
        super.onResume()
        val itens = turmas.historico(turmaId)
        adapter.submitList(itens)
        b.vazio.isVisible = itens.isEmpty()
    }
}
