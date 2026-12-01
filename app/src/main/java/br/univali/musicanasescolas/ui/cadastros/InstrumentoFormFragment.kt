package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.EstadoInstrumento
import br.univali.musicanasescolas.databinding.FragmentInstrumentoFormBinding

// F9: cadastro e edição de instrumento (id 0 = novo). "Com quem está" mostra as datas só quando há alguém.
class InstrumentoFormFragment : Fragment(R.layout.fragment_instrumento_form) {

    private val vm: CadastrosViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentInstrumentoFormBinding.bind(view)
        val id = requireArguments().getInt("id")
        if (savedInstanceState == null) vm.instrumento(id)?.let {
            b.tipo.setText(it.tipo)
            b.patrimonio.setText(it.patrimonio)
            vm.selecao["local"] = it.escolaId ?: 0
            vm.selecao["estado"] = it.estado.ordinal
            vm.selecao["responsavel"] = it.responsavelId ?: 0
            b.saida.setText(it.saida?.formatar())
            b.devolucao.setText(it.devolucao?.formatar())
            b.ativo.isChecked = it.ativo
        }

        val inativo = getString(R.string.inativo).lowercase()
        b.local.configurar(
            listOf(0 to getString(R.string.sede)) + vm.escolas().map { it.id to if (it.ativa) it.nome else "${it.nome} ($inativo)" },
            vm.selecao["local"],
        ) { vm.selecao["local"] = it }
        b.estado.configurar(EstadoInstrumento.entries.map { it.ordinal to it.rotulo }, vm.selecao["estado"]) { vm.selecao["estado"] = it }
        b.responsavel.configurar(
            listOf(0 to getString(R.string.ninguem)) + vm.academicos().filter { it.ativo }.map { it.id to it.nome },
            vm.selecao["responsavel"] ?: 0,
        ) {
            vm.selecao["responsavel"] = it
            b.datas.isVisible = it != 0
        }
        b.datas.isVisible = (vm.selecao["responsavel"] ?: 0) != 0
        campoDeData(b.saida, R.string.campo_saida, soPassado = true)
        campoDeData(b.devolucao, R.string.campo_devolucao, soPassado = false)

        b.salvar.setOnClickListener {
            val erro = vm.salvarInstrumento(
                id, b.tipo.text.toString(), b.patrimonio.text.toString(), vm.selecao["local"],
                vm.selecao["estado"]?.let { EstadoInstrumento.entries[it] }, vm.selecao["responsavel"],
                b.saida.text.toString(), b.devolucao.text.toString(), b.ativo.isChecked,
            )
            concluir(erro, mapOf(
                "tipo" to b.campoTipo, "patrimonio" to b.campoPatrimonio, "local" to b.campoLocal, "estado" to b.campoEstado,
                "saida" to b.campoSaida, "devolucao" to b.campoDevolucao,
            ))
        }
    }
}
