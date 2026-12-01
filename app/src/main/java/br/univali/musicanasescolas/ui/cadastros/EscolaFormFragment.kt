package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.Rede
import br.univali.musicanasescolas.databinding.FragmentEscolaFormBinding

// Cadastro e edição de escola (id 0 = nova).
class EscolaFormFragment : Fragment(R.layout.fragment_escola_form) {

    private val vm: CadastrosViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentEscolaFormBinding.bind(view)
        val id = requireArguments().getInt("id")
        if (savedInstanceState == null) vm.escola(id)?.let {
            b.nome.setText(it.nome)
            b.endereco.setText(it.endereco)
            b.contato.setText(it.contato)
            b.ativo.isChecked = it.ativa
            vm.selecao["rede"] = it.rede.ordinal
        }
        b.rede.configurar(Rede.entries.map { it.ordinal to it.rotulo }, vm.selecao["rede"]) { vm.selecao["rede"] = it }

        b.salvar.setOnClickListener {
            val erro = vm.salvarEscola(
                id, b.nome.text.toString(), vm.selecao["rede"]?.let { Rede.entries[it] },
                b.endereco.text.toString(), b.contato.text.toString(), b.ativo.isChecked,
            )
            concluir(erro, mapOf("nome" to b.campoNome, "rede" to b.campoRede))
        }
    }
}
