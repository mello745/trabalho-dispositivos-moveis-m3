package br.univali.musicanasescolas.ui.agenda

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentListaBinding
import br.univali.musicanasescolas.ui.SessaoViewModel
import java.time.LocalDate

// F3 Agenda semanal: aulas da semana agrupadas por dia.
class AgendaFragment : Fragment(R.layout.fragment_lista) {

    private val sessao: SessaoViewModel by activityViewModels()
    private val agenda: AgendaViewModel by viewModels()
    private lateinit var binding: FragmentListaBinding
    private lateinit var adapter: AulaAdapter
    private val hoje = LocalDate.now()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding = FragmentListaBinding.bind(view)
        binding.vazio.setText(R.string.nenhuma_aula_semana)
        adapter = prepararLista(binding, hoje)
    }

    override fun onResume() {
        super.onResume()
        val academicoId = sessao.usuario?.id ?: return
        val linhas = agenda.semana(academicoId, hoje)
        adapter.submitList(linhas)
        binding.vazio.isVisible = linhas.isEmpty()
    }
}
