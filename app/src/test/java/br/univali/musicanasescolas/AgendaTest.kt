package br.univali.musicanasescolas

import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.ui.agenda.AgendaViewModel
import br.univali.musicanasescolas.ui.agenda.LinhaAgenda
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// O Repositorio gera as aulas de exemplo a partir de hoje, então os testes usam datas relativas a hoje.
class AgendaTest {

    private val agenda = AgendaViewModel()
    private val hoje = LocalDate.now()
    private val ana = 2 // turmas 1 (segunda, 08:00) e 9 (terça, 08:00)

    @Test
    fun semanaAgrupaPorDiaSoComAsTurmasDoAcademico() {
        val linhas = agenda.semana(ana, hoje)
        val segunda = hoje.with(DayOfWeek.MONDAY)
        assertEquals(
            listOf(segunda, segunda.plusDays(1)),
            linhas.filterIsInstance<LinhaAgenda.Dia>().map { it.data },
        )
        assertEquals(listOf(1, 9), linhas.filterIsInstance<LinhaAgenda.Item>().map { it.aula.turma.id })
        assertTrue(linhas.first() is LinhaAgenda.Dia)
    }

    @Test
    fun aulaPassadaVemComORegistro() {
        val segundaPassada = hoje.with(TemporalAdjusters.previous(DayOfWeek.MONDAY))
        val aula = agenda.aulasDoDia(ana, segundaPassada).single()
        assertEquals(StatusAula.REALIZADA, aula.registro?.status)
    }

    @Test
    fun diaSemTurmaFicaVazio() {
        val sabado = hoje.with(TemporalAdjusters.next(DayOfWeek.SATURDAY))
        assertTrue(agenda.aulasDoDia(ana, sabado).isEmpty())
    }

    @Test
    fun aulasDoDiaOrdenadasPorHorario() {
        // Bruno (3) tem quarta 09:30 e quinta 08:00; cada dia tem uma, então confere a ordem na semana.
        val horarios = agenda.semana(3, hoje).filterIsInstance<LinhaAgenda.Item>().map { it.aula.data to it.aula.turma.horaInicio }
        assertEquals(horarios.sortedWith(compareBy({ it.first }, { it.second })), horarios)
    }
}
