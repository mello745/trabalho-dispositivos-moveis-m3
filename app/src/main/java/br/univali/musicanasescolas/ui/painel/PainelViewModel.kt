package br.univali.musicanasescolas.ui.painel

import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.Instrumento
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.repository.Repositorio
import java.time.DayOfWeek
import java.time.LocalDate

/** De segunda até hoje. [semRegistro] = aulas previstas nas turmas ativas que ninguém registrou (inclui as de hoje). */
data class ResumoSemana(val segunda: LocalDate, val realizadas: Int, val naoRealizadas: Int, val semRegistro: Int)

data class AlunoFaltoso(val aluno: Aluno, val turma: Turma, val escola: Escola)

/** Painel do coordenador (etapa 7.1): resumo da semana e os avisos que pedem uma ação. */
class PainelViewModel : ViewModel() {

    fun resumo(hoje: LocalDate): ResumoSemana {
        val segunda = hoje.with(DayOfWeek.MONDAY)
        val aulas = Repositorio.aulasNoPeriodo(segunda, hoje)
        val previstas = generateSequence(segunda) { it.plusDays(1) }.takeWhile { !it.isAfter(hoje) }
            .flatMap { dia -> Repositorio.turmas().filter { it.ativa && it.diaSemana == dia.dayOfWeek }.map { it to dia } }
        return ResumoSemana(
            segunda,
            realizadas = aulas.count { it.status == StatusAula.REALIZADA },
            naoRealizadas = aulas.count { it.status == StatusAula.NAO_REALIZADA },
            semRegistro = previstas.count { (turma, dia) -> Repositorio.aulaDaTurmaNaData(turma.id, dia) == null },
        )
    }

    fun nome(usuarioId: Int?): String = usuarioId?.let { Repositorio.usuario(it)?.nome }.orEmpty()

    fun atrasados(hoje: LocalDate): List<Instrumento> =
        Repositorio.instrumentos().filter { it.ativo && it.atrasado(hoje) }.sortedBy { it.devolucao }

    /** Alunos ativos que faltaram às 3 últimas aulas realizadas da turma. */
    fun faltosos(): List<AlunoFaltoso> = Repositorio.turmas().filter { it.ativa }.flatMap { turma ->
        val ultimas = Repositorio.aulasDaTurma(turma.id).filter { it.status == StatusAula.REALIZADA }.take(3)
        if (ultimas.size < 3) return@flatMap emptyList()
        val presencas = ultimas.flatMap { Repositorio.presencasDaAula(it.id) }
        val escola = checkNotNull(Repositorio.escola(turma.escolaId))
        Repositorio.alunosDaTurma(turma.id)
            .filter { aluno -> presencas.filter { it.alunoId == aluno.id }.let { it.size == 3 && it.none { p -> p.presente } } }
            .map { AlunoFaltoso(it, turma, escola) }
    }.sortedBy { it.aluno.nome }
}
