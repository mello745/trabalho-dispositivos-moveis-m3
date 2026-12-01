package br.univali.musicanasescolas.ui.agenda

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentListaBinding
import java.time.LocalDate

/**
 * Liga a lista do Início e da Agenda: 1 coluna no celular em pé, 2 em telas largas
 * (tablet e paisagem), com os cabeçalhos de dia ocupando a linha toda.
 */
fun Fragment.prepararLista(binding: FragmentListaBinding, hoje: LocalDate): AulaAdapter {
    val adapter = AulaAdapter(hoje) { aula ->
        findNavController().navigate(
            R.id.aula,
            bundleOf("turmaId" to aula.turma.id, "data" to aula.data.toString()),
        )
    }
    val colunas = resources.getInteger(R.integer.colunas_lista)
    binding.lista.layoutManager = GridLayoutManager(requireContext(), colunas).apply {
        spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int) =
                if (adapter.getItemViewType(position) == AulaAdapter.TIPO_DIA) colunas else 1
        }
    }
    binding.lista.adapter = adapter
    return adapter
}
