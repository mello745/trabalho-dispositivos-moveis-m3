package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentAcademicoFormBinding

// Cadastro e edição de acadêmico (id 0 = novo).
class AcademicoFormFragment : Fragment(R.layout.fragment_academico_form) {

    private val vm: CadastrosViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentAcademicoFormBinding.bind(view)
        val id = requireArguments().getInt("id")
        if (savedInstanceState == null) vm.usuario(id)?.let {
            b.nome.setText(it.nome)
            b.email.setText(it.email)
            b.periodo.setText(it.periodo?.toString().orEmpty())
            b.ativo.isChecked = it.ativo
        }
        b.salvar.setOnClickListener {
            val erro = vm.salvarAcademico(id, b.nome.text.toString(), b.email.text.toString(), b.periodo.text.toString(), b.ativo.isChecked)
            concluir(erro, mapOf("nome" to b.campoNome, "email" to b.campoEmail, "periodo" to b.campoPeriodo))
        }
    }
}
