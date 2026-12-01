package br.univali.musicanasescolas.ui.turmas

import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.repository.Repositorio

data class ResumoTurma(val turma: Turma, val escola: Escola, val alunos: Int)

/** Uma aula do histórico com a contagem da chamada (0 de 0 quando não foi realizada). */
data class ItemHistorico(val aula: Aula, val presentes: Int, val total: Int)

/** F6: as turmas do acadêmico e o histórico de cada uma, para quem assume a turma saber o que já foi feito. */
class TurmasViewModel : ViewModel() {

    /** RN2: só as turmas do acadêmico, na ordem da semana. */
    fun turmasDoAcademico(academicoId: Int): List<ResumoTurma> =
        Repositorio.turmasDoAcademico(academicoId)
            .sortedWith(compareBy({ it.diaSemana }, { it.horaInicio }))
            .map { ResumoTurma(it, checkNotNull(Repositorio.escola(it.escolaId)), Repositorio.alunosDaTurma(it.id).size) }

    /** Aulas registradas da turma, da mais recente para a mais antiga. */
    fun historico(turmaId: Int): List<ItemHistorico> =
        Repositorio.aulasDaTurma(turmaId).map { aula ->
            val presencas = Repositorio.presencasDaAula(aula.id)
            ItemHistorico(aula, presencas.count { it.presente }, presencas.size)
        }
}
