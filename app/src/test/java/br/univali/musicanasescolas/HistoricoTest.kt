package br.univali.musicanasescolas

import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.ui.turmas.TurmasViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoricoTest {

    private val vm = TurmasViewModel()

    @Test
    fun turmasSoDoAcademicoNaOrdemDaSemana() {
        assertEquals(listOf(1, 9), vm.turmasDoAcademico(2).map { it.turma.id }) // Ana: segunda e terça
        assertTrue(vm.turmasDoAcademico(2).all { it.alunos in 22..28 })
    }

    @Test
    fun historicoDaMaisRecenteParaAMaisAntigaComPresenca() {
        // Turma 8 não é usada pelos testes que salvam aulas: só os 3 registros de exemplo.
        val itens = vm.historico(8)
        assertEquals(3, itens.size)
        assertEquals(itens.sortedByDescending { it.aula.data }, itens)

        val naoRealizada = itens.last() // a mais antiga é a "não realizada" do exemplo
        assertEquals(StatusAula.NAO_REALIZADA, naoRealizada.aula.status)
        assertEquals(0, naoRealizada.total)

        itens.filter { it.aula.status == StatusAula.REALIZADA }.forEach {
            assertTrue(it.total > 0 && it.presentes in 0..it.total)
        }
    }
}
