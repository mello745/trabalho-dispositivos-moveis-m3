package br.univali.musicanasescolas.ui.perfil

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import br.univali.musicanasescolas.MainActivity
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentPerfilBinding
import br.univali.musicanasescolas.ui.SessaoViewModel

// F1 Seleção de perfil. Simulação de login, sem senha.
class PerfilFragment : Fragment(R.layout.fragment_perfil) {

    private val sessao: SessaoViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentPerfilBinding.bind(view)
        binding.btnAcademico.setOnClickListener { findNavController().navigate(R.id.escolherAcademico) }
        binding.btnCoordenador.setOnClickListener {
            sessao.entrarComoCoordenador()
            (requireActivity() as MainActivity).abrirArea()
        }
    }
}
