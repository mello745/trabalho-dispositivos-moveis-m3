package br.univali.musicanasescolas.ui.painel

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.databinding.FragmentPainelBinding
import br.univali.musicanasescolas.ui.cadastros.TipoCadastro
import br.univali.musicanasescolas.ui.cadastros.formatar
import br.univali.musicanasescolas.ui.relatorio.comoSecao
import java.time.LocalDate

// Início do coordenador: o resumo da semana e o que precisa de atenção.
class PainelFragment : Fragment(R.layout.fragment_painel) {

    private val vm: PainelViewModel by viewModels()
    private lateinit var b: FragmentPainelBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b = FragmentPainelBinding.bind(view)
        listOf(b.semana, b.atrasados, b.faltosos).forEach { it.comoSecao() }
        b.semana.titulo.setText(R.string.painel_semana)
        b.atrasados.titulo.setText(R.string.painel_atrasados)
        b.atrasados.subtitulo.setText(R.string.painel_atrasados_dica)
        b.faltosos.titulo.setText(R.string.painel_faltosos)
        b.faltosos.subtitulo.setText(R.string.painel_faltosos_dica)
        // Tocar nos atrasados abre a lista de instrumentos, onde se registra a devolução.
        b.atrasados.root.isClickable = true
        b.atrasados.root.setOnClickListener {
            findNavController().navigate(
                R.id.listaCadastro,
                bundleOf("tipo" to TipoCadastro.INSTRUMENTOS.name, "titulo" to getString(R.string.cadastro_instrumentos)),
            )
        }
    }

    // Em onResume para mostrar o que acabou de mudar em outra tela.
    override fun onResume() {
        super.onResume()
        val hoje = LocalDate.now()
        val r = vm.resumo(hoje)
        b.semana.subtitulo.text = getString(R.string.periodo_valor, r.segunda.formatar(), hoje.formatar())
        b.semana.detalhes.text = listOf(
            "Aulas realizadas: ${r.realizadas}",
            "Aulas não realizadas: ${r.naoRealizadas}",
            "Sem registro ainda (inclui as de hoje): ${r.semRegistro}",
        ).joinToString("\n")

        b.atrasados.detalhes.text = vm.atrasados(hoje).joinToString("\n") { i ->
            "• ${i.tipo} ${i.patrimonio}: ${vm.nome(i.responsavelId)}, devolução em ${i.devolucao?.formatar()}"
        }.ifEmpty { getString(R.string.painel_nenhum) }

        b.faltosos.detalhes.text = vm.faltosos().joinToString("\n") {
            "• ${it.aluno.nome}: ${it.turma.modalidade.rotulo} · ${it.turma.etapa.rotulo}, ${it.escola.nome}"
        }.ifEmpty { getString(R.string.painel_nenhum) }
    }
}
