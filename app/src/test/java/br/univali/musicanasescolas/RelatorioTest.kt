package br.univali.musicanasescolas

import androidx.lifecycle.SavedStateHandle
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Presenca
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.repository.Repositorio
import br.univali.musicanasescolas.ui.relatorio.RelatorioViewModel
import br.univali.musicanasescolas.ui.relatorio.emHoras
import br.univali.musicanasescolas.ui.relatorio.texto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate

// F8 e RN6. Usa janeiro de 2000, onde os dados de exemplo não têm aulas, para os totais serem conhecidos.
class RelatorioTest {

    private val vm = RelatorioViewModel(SavedStateHandle())
    private val inicio = LocalDate.of(2000, 1, 1)
    private val fim = LocalDate.of(2000, 1, 31)

    private fun registrar(turma: Turma, dia: Int, presentes: List<Boolean>?) {
        val status = if (presentes == null) StatusAula.NAO_REALIZADA else StatusAula.REALIZADA
        val alunos = Repositorio.alunosDaTurma(turma.id)
        val presencas = presentes.orEmpty().mapIndexed { i, p -> Presenca(0, 0, alunos[i].id, p) }
        Repositorio.salvarAula(Aula(0, turma.id, turma.academicoId, LocalDate.of(2000, 1, dia), status, "Conteúdo"), presencas)
    }

    @Test
    fun totaisBatemComAsAulasDoPeriodoEFiltroDeEscola() {
        val t1 = checkNotNull(Repositorio.turma(1))
        val t2 = Repositorio.turmas().first { it.escolaId != t1.escolaId && it.academicoId != t1.academicoId }
        registrar(t1, 3, listOf(true, true, true, false))
        registrar(t1, 10, null)
        registrar(t2, 4, listOf(true, true))
        registrar(t1, 1, listOf(true)) // 01/01 entra (limite do período); 01/02 abaixo fica fora
        Repositorio.salvarAula(Aula(0, t1.id, t1.academicoId, LocalDate.of(2000, 2, 1), StatusAula.REALIZADA, "Fora"), emptyList())

        val r = vm.gerar(inicio, fim, null)
        assertEquals(3, r.realizadas)
        assertEquals(1, r.naoRealizadas)
        assertEquals(5, r.alunosAtendidos) // 3 presentes em t1 (o do dia 01 é o mesmo aluno) + 2 em t2

        // RN6: só as realizadas contam horas.
        val horasT1 = r.horas.single { it.academico.id == t1.academicoId }.horas
        assertEquals(t1.duracao.multipliedBy(2), horasT1)
        assertEquals(t1.duracao.multipliedBy(2) + t2.duracao, r.horasTotal)

        val freqT1 = r.frequencias.single { it.turma.id == t1.id }
        assertEquals(2, freqT1.aulas)
        assertEquals(80, freqT1.percentual) // 4 presentes em 5 chamados
        assertEquals(100, r.frequencias.single { it.turma.id == t2.id }.percentual)

        val soT1 = vm.gerar(inicio, fim, t1.escolaId)
        assertEquals(2, soT1.realizadas)
        assertEquals(1, soT1.naoRealizadas)
        assertTrue(soT1.frequencias.none { it.turma.id == t2.id })
    }

    @Test
    fun periodoSemAulasDizIssoNoTexto() {
        val r = vm.gerar(LocalDate.of(1999, 1, 1), LocalDate.of(1999, 1, 31), null)
        assertTrue(r.vazio)
        val texto = r.texto()
        assertTrue(texto.contains("Período: 01/01/1999 a 31/01/1999"))
        assertTrue(texto.contains("Escola: Todas as escolas"))
        assertTrue(texto.contains("Nenhuma aula registrada no período."))
    }

    @Test
    fun horasFormatadas() {
        assertEquals("4h30", Duration.ofMinutes(270).emHoras())
        assertEquals("6h", Duration.ofHours(6).emHoras())
        assertEquals("0h45", Duration.ofMinutes(45).emHoras())
    }
}
