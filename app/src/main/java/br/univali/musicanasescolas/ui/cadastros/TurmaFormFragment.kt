package br.univali.musicanasescolas.ui.cadastros

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.databinding.FragmentTurmaFormBinding
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// Cadastro e edição de turma (id 0 = nova). Os alunos são cadastrados na tela "Alunos da turma".
class TurmaFormFragment : Fragment(R.layout.fragment_turma_form) {

    private val vm: CadastrosViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentTurmaFormBinding.bind(view)
        val id = requireArguments().getInt("id")
        val turma = vm.turma(id)
        if (savedInstanceState == null && turma != null) {
            vm.selecao["escola"] = turma.escolaId
            vm.selecao["modalidade"] = turma.modalidade.ordinal
            vm.selecao["etapa"] = turma.etapa.ordinal
            vm.selecao["dia"] = turma.diaSemana.value
            vm.selecao["academico"] = turma.academicoId
            b.inicio.setText(turma.horaInicio.toString())
            b.fim.setText(turma.horaFim.toString())
            b.ativo.isChecked = turma.ativa
        }

        val inativo = getString(R.string.inativo).lowercase()
        b.escola.configurar(vm.escolas().map { it.id to if (it.ativa) it.nome else "${it.nome} ($inativo)" }, vm.selecao["escola"]) { vm.selecao["escola"] = it }
        b.modalidade.configurar(Modalidade.entries.map { it.ordinal to it.rotulo }, vm.selecao["modalidade"]) { vm.selecao["modalidade"] = it }
        b.etapa.configurar(Etapa.entries.map { it.ordinal to it.rotulo }, vm.selecao["etapa"]) { vm.selecao["etapa"] = it }
        b.dia.configurar(
            DIAS.map { it.value to it.getDisplayName(TextStyle.FULL, PT_BR).replaceFirstChar { c -> c.uppercase() } },
            vm.selecao["dia"],
        ) { vm.selecao["dia"] = it }
        b.academico.configurar(vm.academicos().map { it.id to if (it.ativo) it.nome else "${it.nome} ($inativo)" }, vm.selecao["academico"]) { vm.selecao["academico"] = it }
        campoDeHora(b.inicio, R.string.campo_inicio)
        campoDeHora(b.fim, R.string.campo_fim)

        // Alunos só depois que a turma existe.
        b.alunos.isVisible = turma != null
        if (turma != null) {
            b.alunos.text = getString(R.string.alunos_da_turma, vm.alunos(id).count { it.ativo })
            b.alunos.setOnClickListener {
                findNavController().navigate(
                    R.id.alunosTurma,
                    bundleOf("turmaId" to id, "titulo" to getString(R.string.turma_titulo, turma.modalidade.rotulo, turma.etapa.rotulo)),
                )
            }
        }

        b.salvar.setOnClickListener {
            val erro = vm.salvarTurma(
                id,
                escolaId = vm.selecao["escola"],
                modalidade = vm.selecao["modalidade"]?.let { Modalidade.entries[it] },
                etapa = vm.selecao["etapa"]?.let { Etapa.entries[it] },
                dia = vm.selecao["dia"]?.let { DayOfWeek.of(it) },
                inicio = b.inicio.text.toString(),
                fim = b.fim.text.toString(),
                academicoId = vm.selecao["academico"],
                ativa = b.ativo.isChecked,
            )
            concluir(erro, mapOf(
                "escola" to b.campoEscola, "modalidade" to b.campoModalidade, "etapa" to b.campoEtapa, "dia" to b.campoDia,
                "inicio" to b.campoInicio, "fim" to b.campoFim, "academico" to b.campoAcademico,
            ))
        }
    }

    private companion object {
        val PT_BR: Locale = Locale.forLanguageTag("pt-BR")
        val DIAS = DayOfWeek.entries.take(6) // segunda a sábado
    }
}
