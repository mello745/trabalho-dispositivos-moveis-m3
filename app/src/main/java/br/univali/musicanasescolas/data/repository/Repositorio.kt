package br.univali.musicanasescolas.data.repository

import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.Instrumento
import br.univali.musicanasescolas.data.model.Perfil
import br.univali.musicanasescolas.data.model.Presenca
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.model.Usuario
import br.univali.musicanasescolas.data.sample.DadosExemplo
import java.time.LocalDate

/**
 * A única classe que conhece os dados. É um `object` (uma instância só enquanto o app está aberto),
 * para que todas as telas vejam o que as outras salvaram.
 * shortcut: dados só em memória, somem ao fechar o app; trocar o conteúdo desta classe por um banco (Room) se um dia precisar.
 */
object Repositorio {

    private val dados = DadosExemplo(LocalDate.now())
    private val usuarios = dados.usuarios.toMutableList()
    private val escolas = dados.escolas.toMutableList()
    private val turmas = dados.turmas.toMutableList()
    private val alunos = dados.alunos.toMutableList()
    private val instrumentos = dados.instrumentos.toMutableList()
    private val aulas = dados.aulas
    private val presencas = dados.presencas

    // Usuários
    fun academicos(): List<Usuario> = usuarios.filter { it.perfil == Perfil.ACADEMICO && it.ativo }
    fun todosAcademicos(): List<Usuario> = usuarios.filter { it.perfil == Perfil.ACADEMICO }
    fun coordenador(): Usuario = usuarios.first { it.perfil == Perfil.COORDENADOR }
    fun usuario(id: Int): Usuario? = usuarios.find { it.id == id }

    // Escolas e turmas
    fun escolas(): List<Escola> = escolas.toList()
    fun escola(id: Int): Escola? = escolas.find { it.id == id }
    fun turmas(): List<Turma> = turmas.toList()
    fun turma(id: Int): Turma? = turmas.find { it.id == id }

    /** RN2: o acadêmico só vê as turmas em que está. */
    fun turmasDoAcademico(academicoId: Int): List<Turma> =
        turmas.filter { it.academicoId == academicoId && it.ativa }

    // Alunos (RN8: desativados saem da chamada, mas continuam no histórico pelas presenças)
    fun alunosDaTurma(turmaId: Int): List<Aluno> = alunos.filter { it.turmaId == turmaId && it.ativo }
    fun aluno(id: Int): Aluno? = alunos.find { it.id == id }
    fun todosAlunosDaTurma(turmaId: Int): List<Aluno> = alunos.filter { it.turmaId == turmaId }

    // Cadastros (F7). Id 0 cria; outro id substitui. Nada é apagado: desativar é salvar com ativo = false (RN8).
    fun salvarUsuario(usuario: Usuario): Usuario = usuarios.salvar(usuario, { it.id }) { u, id -> u.copy(id = id) }
    fun salvarEscola(escola: Escola): Escola = escolas.salvar(escola, { it.id }) { e, id -> e.copy(id = id) }
    fun salvarTurma(turma: Turma): Turma = turmas.salvar(turma, { it.id }) { t, id -> t.copy(id = id) }
    fun salvarAluno(aluno: Aluno): Aluno = alunos.salvar(aluno, { it.id }) { a, id -> a.copy(id = id) }

    fun salvarInstrumento(instrumento: Instrumento): Instrumento = instrumentos.salvar(instrumento, { it.id }) { i, id -> i.copy(id = id) }

    // Instrumentos (F9)
    fun instrumentos(): List<Instrumento> = instrumentos.toList()
    fun instrumento(id: Int): Instrumento? = instrumentos.find { it.id == id }

    private fun <T> MutableList<T>.salvar(item: T, id: (T) -> Int, comId: (T, Int) -> T): T {
        val salvo = if (id(item) == 0) comId(item, (maxOfOrNull(id) ?: 0) + 1) else item
        val posicao = indexOfFirst { id(it) == id(salvo) }
        if (posicao >= 0) set(posicao, salvo) else add(salvo)
        return salvo
    }

    // Aulas e presenças
    fun aulasDaTurma(turmaId: Int): List<Aula> =
        aulas.filter { it.turmaId == turmaId }.sortedByDescending { it.data }

    fun aulaDaTurmaNaData(turmaId: Int, data: LocalDate): Aula? =
        aulas.find { it.turmaId == turmaId && it.data == data }

    fun aulasNoPeriodo(inicio: LocalDate, fim: LocalDate): List<Aula> =
        aulas.filter { it.data in inicio..fim }

    fun presencasDaAula(aulaId: Int): List<Presenca> = presencas.filter { it.aulaId == aulaId }

    /**
     * Cria (id 0) ou substitui uma aula e grava as presenças dela.
     * As regras RN3 a RN5 ficam no ViewModel da aula, antes de chamar este método.
     */
    fun salvarAula(aula: Aula, presencasDaAula: List<Presenca>): Aula {
        val salva = if (aula.id == 0) aula.copy(id = (aulas.maxOfOrNull { it.id } ?: 0) + 1) else aula
        aulas.removeAll { it.id == salva.id }
        aulas += salva

        presencas.removeAll { it.aulaId == salva.id }
        var proximoId = (presencas.maxOfOrNull { it.id } ?: 0) + 1
        presencasDaAula.forEach { presencas += it.copy(id = proximoId++, aulaId = salva.id) }
        return salva
    }
}
