package br.univali.musicanasescolas

import androidx.lifecycle.SavedStateHandle
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.repository.Repositorio
import br.univali.musicanasescolas.ui.aula.AulaViewModel
import br.univali.musicanasescolas.ui.aula.Campo
import br.univali.musicanasescolas.ui.aula.Resultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

// Regras RN2 a RN5. O Repositorio é compartilhado entre os testes, então cada teste que salva usa uma turma própria.
class AulaTest {

    private val hoje = LocalDate.now()
    private val bruno = Repositorio.usuario(3)!!       // turmas 2 e 10
    private val diego = Repositorio.usuario(5)!!       // turma 4
    private val coordenador = Repositorio.coordenador()

    private fun aula(turmaId: Int, data: LocalDate) =
        AulaViewModel(SavedStateHandle(mapOf("turmaId" to turmaId, "data" to data.toString())))

    @Test
    fun rn3NaoDeixaFazerChamadaDeDataFutura() {
        val vm = aula(2, hoje.plusDays(1))
        assertEquals(R.string.bloqueio_data_futura, vm.bloqueio(bruno, hoje))
        assertEquals(R.string.bloqueio_data_futura, vm.bloqueio(coordenador, hoje))
        assertTrue(vm.salvar(bruno, "Conteúdo", "", "", hoje) is Resultado.Erro)
        assertNull(Repositorio.aulaDaTurmaNaData(2, hoje.plusDays(1)))
    }

    @Test
    fun rn2AcademicoNaoEditaTurmaDeOutro() {
        assertEquals(R.string.bloqueio_outra_turma, aula(2, hoje).bloqueio(diego, hoje))
    }

    @Test
    fun rn4RealizadaExigeConteudo() {
        val vm = aula(10, hoje)
        assertEquals(Resultado.Erro(Campo.CONTEUDO, R.string.erro_conteudo), vm.salvar(bruno, "   ", "", "", hoje))
        assertNull(Repositorio.aulaDaTurmaNaData(10, hoje))
    }

    @Test
    fun salvaChamadaComTodosPresentesMenosOsDesmarcados() {
        val vm = aula(2, hoje)
        val (faltou1, faltou2) = vm.alunos.take(2)
        vm.alternarPresenca(faltou1.id, false)
        vm.alternarPresenca(faltou2.id, false)
        assertEquals(vm.alunos.size - 2, vm.presentes)

        assertEquals(Resultado.Salvo, vm.salvar(bruno, " Escalas ", "", "", hoje))
        val salva = Repositorio.aulaDaTurmaNaData(2, hoje)!!
        assertEquals(StatusAula.REALIZADA, salva.status)
        assertEquals("Escalas", salva.conteudo)
        val presencas = Repositorio.presencasDaAula(salva.id)
        assertEquals(vm.alunos.size, presencas.size)
        assertEquals(setOf(faltou1.id, faltou2.id), presencas.filterNot { it.presente }.map { it.alunoId }.toSet())

        // Reabrir a aula traz as marcações salvas.
        assertEquals(setOf(faltou1.id, faltou2.id), aula(2, hoje).ausentes)
    }

    @Test
    fun naoRealizadaExigeMotivoESemChamada() {
        val vm = aula(4, hoje)
        vm.realizada = false
        assertEquals(Resultado.Erro(Campo.MOTIVO, R.string.erro_motivo), vm.salvar(diego, "", "", "", hoje))
        assertEquals(Resultado.Salvo, vm.salvar(diego, "", "", "Feriado", hoje))
        val salva = Repositorio.aulaDaTurmaNaData(4, hoje)!!
        assertEquals(StatusAula.NAO_REALIZADA, salva.status)
        assertTrue(Repositorio.presencasDaAula(salva.id).isEmpty())
    }

    @Test
    fun rn5AcademicoEditaAte7DiasDepoisSoOCoordenador() {
        val turma = Repositorio.turma(10)!!
        val ultima = hoje.with(TemporalAdjusters.previous(turma.diaSemana)) // 1 a 7 dias atrás
        val anterior = ultima.minusWeeks(1)                                  // 8 a 14 dias atrás
        assertNull(aula(10, ultima).bloqueio(bruno, hoje))
        assertEquals(R.string.bloqueio_prazo, aula(10, anterior).bloqueio(bruno, hoje))
        assertNull(aula(10, anterior).bloqueio(coordenador, hoje))
    }

    @Test
    fun chamadaEmOrdemAlfabeticaMesmoComAlunoCadastradoDepois() {
        Repositorio.salvarAluno(Aluno(0, "Aaron Abreu", turmaId = 7))
        val nomes = aula(7, hoje).alunos.map { it.nome }
        assertEquals("Aaron Abreu", nomes.first())
        assertEquals(nomes.sorted(), nomes)
    }

    @Test
    fun turmaSemAlunosSoSalvaComoNaoRealizada() {
        val felipe = Repositorio.usuario(7)!!
        val vazia = Repositorio.salvarTurma(
            Turma(0, 1, Modalidade.CORAL, Etapa.INFANTIL, hoje.dayOfWeek, LocalTime.of(7, 0), LocalTime.of(8, 0), felipe.id),
        )
        val vm = aula(vazia.id, hoje)
        assertTrue(vm.alunos.isEmpty())
        assertEquals(Resultado.Erro(Campo.GERAL, R.string.erro_turma_sem_alunos), vm.salvar(felipe, "Conteúdo", "", "", hoje))
        vm.realizada = false
        assertEquals(Resultado.Salvo, vm.salvar(felipe, "", "", "Turma ainda sem alunos", hoje))
    }
}
