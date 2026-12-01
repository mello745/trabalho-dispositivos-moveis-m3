package br.univali.musicanasescolas.ui.inicio

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentListaBinding
import br.univali.musicanasescolas.ui.SessaoViewModel
import br.univali.musicanasescolas.ui.agenda.AgendaViewModel
import br.univali.musicanasescolas.ui.agenda.AulaAdapter
import br.univali.musicanasescolas.ui.agenda.LinhaAgenda
import br.univali.musicanasescolas.ui.agenda.prepararLista
import java.time.LocalDate

// F2 Início: aulas de hoje do acadêmico, cada uma com o botão para a chamada.
class InicioFragment : Fragment(R.layout.fragment_lista) {

    private val sessao: SessaoViewModel by activityViewModels()
    private val agenda: AgendaViewModel by viewModels()
    private lateinit var binding: FragmentListaBinding
    private lateinit var adapter: AulaAdapter
    private val hoje = LocalDate.now()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding = FragmentListaBinding.bind(view)
        binding.vazio.setText(R.string.nenhuma_aula_hoje)
        adapter = prepararLista(binding, hoje)
    }

    override fun onResume() {
        super.onResume()
        val academicoId = sessao.usuario?.id ?: return
        val aulas = agenda.aulasDoDia(academicoId, hoje)
        adapter.submitList(if (aulas.isEmpty()) emptyList() else listOf(LinhaAgenda.Dia(hoje)) + aulas.map { LinhaAgenda.Item(it) })
        binding.vazio.isVisible = aulas.isEmpty()
    }
}
