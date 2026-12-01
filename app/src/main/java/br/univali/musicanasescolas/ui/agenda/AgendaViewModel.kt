package br.univali.musicanasescolas.ui.agenda

import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.repository.Repositorio
import java.time.DayOfWeek
import java.time.LocalDate

/** Uma aula prevista numa data. [registro] é a aula salva nesse dia, ou null se ainda está pendente. */
data class AulaAgendada(val turma: Turma, val escola: Escola, val data: LocalDate, val registro: Aula?)

/** Linhas da lista da agenda: o cabeçalho de cada dia, seguido das aulas dele. */
sealed interface LinhaAgenda {
    data class Dia(val data: LocalDate) : LinhaAgenda
    data class Item(val aula: AulaAgendada) : LinhaAgenda
}

/**
 * Monta as aulas do acadêmico a partir das turmas dele (F2 Início e F3 Agenda).
 * Não guarda estado: as telas pedem de novo ao voltar, para mostrar o que acabou de ser registrado.
 */
class AgendaViewModel : ViewModel() {

    fun aulasDoDia(academicoId: Int, data: LocalDate): List<AulaAgendada> =
        Repositorio.turmasDoAcademico(academicoId)
            .filter { it.diaSemana == data.dayOfWeek }
            .sortedBy { it.horaInicio }
            .map { turma ->
                AulaAgendada(
                    turma = turma,
                    escola = checkNotNull(Repositorio.escola(turma.escolaId)) { "Turma ${turma.id} sem escola" },
                    data = data,
                    registro = Repositorio.aulaDaTurmaNaData(turma.id, data),
                )
            }

    /** A semana de [hoje], de segunda a domingo. Dias sem aula não aparecem. */
    fun semana(academicoId: Int, hoje: LocalDate): List<LinhaAgenda> {
        val segunda = hoje.with(DayOfWeek.MONDAY)
        return (0L until 7L).map(segunda::plusDays).flatMap { dia ->
            val aulas = aulasDoDia(academicoId, dia)
            if (aulas.isEmpty()) emptyList()
            else listOf(LinhaAgenda.Dia(dia)) + aulas.map { LinhaAgenda.Item(it) }
        }
    }
}
