package br.univali.musicanasescolas

import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.Rede
import br.univali.musicanasescolas.data.repository.Repositorio
import br.univali.musicanasescolas.ui.cadastros.CadastrosViewModel
import br.univali.musicanasescolas.ui.cadastros.ErroCampo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

// F7 e RN8. Cada teste cria os próprios registros para não mexer nos dados usados pelos outros testes.
class CadastrosTest {

    private val vm = CadastrosViewModel()

    @Test
    fun escolaExigeNomeERede() {
        val antes = Repositorio.escolas().size
        assertEquals(ErroCampo("nome", R.string.erro_obrigatorio), vm.salvarEscola(0, " ", Rede.MUNICIPAL, "", "", true))
        assertEquals(ErroCampo("rede", R.string.erro_selecione), vm.salvarEscola(0, "Escola Nova", null, "", "", true))
        assertNull(vm.salvarEscola(0, " Escola Nova ", Rede.ESTADUAL, "Rua A, 1", "", true))
        assertEquals(antes + 1, Repositorio.escolas().size)
        assertTrue(Repositorio.escolas().any { it.nome == "Escola Nova" })
    }

    @Test
    fun academicoValidaEmailEPeriodoEDesativarNaoApaga() {
        assertEquals("email", vm.salvarAcademico(0, "Iris", "iris@", "3", true)?.campo)
        assertEquals("periodo", vm.salvarAcademico(0, "Iris", "iris@exemplo.edu.br", "11", true)?.campo)
        assertNull(vm.salvarAcademico(0, "Iris", "iris@exemplo.edu.br", "3", true))
        val iris = Repositorio.todosAcademicos().single { it.nome == "Iris" }
        assertTrue(Repositorio.academicos().contains(iris))

        assertNull(vm.salvarAcademico(iris.id, "Iris", iris.email, "3", false))
        assertFalse(Repositorio.academicos().any { it.id == iris.id })      // some da escolha de perfil
        assertFalse(Repositorio.todosAcademicos().single { it.id == iris.id }.ativo) // mas continua cadastrada
    }

    @Test
    fun turmaValidaHorarioEEditarNaoDuplica() {
        vm.salvarAcademico(0, "Joel", "joel@exemplo.edu.br", "2", true)
        val joel = Repositorio.todosAcademicos().single { it.nome == "Joel" }.id
        fun salvar(id: Int, inicio: String, fim: String) =
            vm.salvarTurma(id, 1, Modalidade.CORAL, Etapa.MEDIO, DayOfWeek.FRIDAY, inicio, fim, joel, true)

        assertEquals(ErroCampo("inicio", R.string.erro_horario), salvar(0, "", "10:00"))
        assertEquals(ErroCampo("fim", R.string.erro_horario_ordem), salvar(0, "10:00", "09:00"))
        assertEquals("academico", vm.salvarTurma(0, 1, Modalidade.CORAL, Etapa.MEDIO, DayOfWeek.FRIDAY, "09:00", "10:00", null, true)?.campo)

        assertNull(salvar(0, "09:00", "10:00"))
        val turma = Repositorio.turmasDoAcademico(joel).single()
        assertEquals(LocalTime.of(10, 0), turma.horaFim)

        assertNull(salvar(turma.id, "09:00", "10:30"))
        assertEquals(LocalTime.of(10, 30), Repositorio.turmasDoAcademico(joel).single().horaFim)
    }

    @Test
    fun alunoDesativadoSaiDaChamadaMasNaoEApagado() {
        assertEquals("nome", vm.adicionarAluno(6, "  ")?.campo)
        assertNull(vm.adicionarAluno(6, "Zeca Teste"))
        val zeca = Repositorio.alunosDaTurma(6).single { it.nome == "Zeca Teste" }

        vm.alterarAtivoAluno(zeca, false)
        assertFalse(Repositorio.alunosDaTurma(6).any { it.id == zeca.id })
        assertTrue(Repositorio.todosAlunosDaTurma(6).any { it.id == zeca.id })
    }
}
