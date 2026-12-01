package br.univali.musicanasescolas

import androidx.lifecycle.SavedStateHandle
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.EstadoInstrumento
import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Instrumento
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.Presenca
import br.univali.musicanasescolas.data.model.Rede
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.repository.Repositorio
import br.univali.musicanasescolas.data.sample.DadosExemplo
import br.univali.musicanasescolas.ui.cadastros.CadastrosViewModel
import br.univali.musicanasescolas.ui.painel.PainelViewModel
import br.univali.musicanasescolas.ui.relatorio.RelatorioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

// F9 e Painel (etapa 7.1). Os testes criam a própria escola e turma, para não depender dos dados de exemplo.
class InstrumentosTest {

    private val cadastros = CadastrosViewModel()
    private val painel = PainelViewModel()
    private val hoje = LocalDate.of(2026, 12, 1)

    private fun novaTurma(): Turma {
        val escola = Repositorio.salvarEscola(Escola(0, "Escola de Teste", Rede.MUNICIPAL, "", ""))
        return Repositorio.salvarTurma(Turma(0, escola.id, Modalidade.INSTRUMENTO, Etapa.FUNDAMENTAL, DayOfWeek.MONDAY,
            LocalTime.of(8, 0), LocalTime.of(9, 0), Repositorio.academicos().first().id))
    }

    @Test
    fun instrumentoValidaCamposEEmprestimo() {
        fun salvar(patrimonio: String = "T-1", local: Int? = 0, estado: EstadoInstrumento? = EstadoInstrumento.BOM,
                   responsavel: Int? = 0, saida: String = "", devolucao: String = "") =
            cadastros.salvarInstrumento(0, "Violão", patrimonio, local, estado, responsavel, saida, devolucao, true, hoje)?.mensagem

        assertEquals(R.string.erro_patrimonio_repetido, salvar(patrimonio = "mne-001")) // já existe nos dados de exemplo
        assertEquals(R.string.erro_selecione, salvar(local = null))
        assertEquals(R.string.erro_selecione, salvar(estado = null))
        assertEquals(R.string.erro_data, salvar(responsavel = 3))
        assertEquals(R.string.erro_data_futura, salvar(responsavel = 3, saida = "02/12/2026", devolucao = "10/12/2026"))
        assertEquals(R.string.erro_devolucao, salvar(responsavel = 3, saida = "20/11/2026", devolucao = "19/11/2026"))
        assertNull(salvar(responsavel = 3, saida = "20/11/2026", devolucao = "30/11/2026"))

        val salvo = Repositorio.instrumentos().single { it.patrimonio == "T-1" }
        assertNull(salvo.escolaId) // 0 = sede
        assertTrue(salvo.atrasado(hoje))
        assertTrue(painel.atrasados(hoje).contains(salvo))
        assertTrue(painel.atrasados(LocalDate.of(2026, 11, 30)).none { it.id == salvo.id }) // devolução hoje ainda não é atraso
    }

    @Test
    fun faltaPorTurmaContaSoOsBonsEAtivos() {
        val turma = novaTurma()
        repeat(3) { Repositorio.salvarAluno(Aluno(0, "Aluno $it", turma.id)) }
        fun instrumento(estado: EstadoInstrumento, ativo: Boolean = true) =
            Repositorio.salvarInstrumento(Instrumento(0, "Flauta", "F-${Repositorio.instrumentos().size}", turma.escolaId, estado, ativo = ativo))
        instrumento(EstadoInstrumento.BOM)
        instrumento(EstadoInstrumento.BOM)
        instrumento(EstadoInstrumento.REPARO)
        instrumento(EstadoInstrumento.BOM, ativo = false)

        val falta = RelatorioViewModel(SavedStateHandle()).gerar(hoje, hoje, turma.escolaId).faltas.single()
        assertEquals(3, falta.alunos)
        assertEquals(2, falta.instrumentos)
        assertEquals(1, falta.falta)
    }

    @Test
    fun painelAchaQuemFaltouAsTresUltimasAulas() {
        val turma = novaTurma()
        val sempreFalta = Repositorio.salvarAluno(Aluno(0, "Sempre Falta", turma.id))
        val veioUmaVez = Repositorio.salvarAluno(Aluno(0, "Veio Uma Vez", turma.id))
        fun aula(dia: Int, veio: Boolean) = Repositorio.salvarAula(
            Aula(0, turma.id, turma.academicoId, LocalDate.of(2001, 1, dia), StatusAula.REALIZADA, "Conteúdo"),
            listOf(Presenca(0, 0, sempreFalta.id, false), Presenca(0, 0, veioUmaVez.id, veio)),
        )
        aula(1, false)
        aula(8, false)
        assertTrue(painel.faltosos().none { it.turma.id == turma.id }) // só 2 aulas: ainda não conta
        aula(15, true)
        assertEquals(listOf(sempreFalta), painel.faltosos().filter { it.turma.id == turma.id }.map { it.aluno })
    }

    @Test
    fun resumoDaSemanaContaRegistrosEPendentes() {
        val quarta = LocalDate.of(2002, 1, 9)
        val antes = painel.resumo(quarta)
        assertEquals(LocalDate.of(2002, 1, 7), antes.segunda)
        val turma = Repositorio.turmas().first { it.ativa && it.diaSemana == DayOfWeek.MONDAY }
        Repositorio.salvarAula(Aula(0, turma.id, turma.academicoId, antes.segunda, StatusAula.NAO_REALIZADA, motivo = "Feriado"), emptyList())
        val depois = painel.resumo(quarta)
        assertEquals(antes.naoRealizadas + 1, depois.naoRealizadas)
        assertEquals(antes.semRegistro - 1, depois.semRegistro)
    }

    @Test
    fun dadosDeExemploTemUmEmprestimoAtrasado() {
        val dados = DadosExemplo(hoje)
        assertEquals(1, dados.instrumentos.count { it.atrasado(hoje) })
        assertEquals(dados.instrumentos.size, dados.instrumentos.map { it.patrimonio }.toSet().size)
    }
}
