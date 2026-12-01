package br.univali.musicanasescolas.ui.aula

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.Perfil
import br.univali.musicanasescolas.data.model.Presenca
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.model.Usuario
import br.univali.musicanasescolas.data.repository.Repositorio
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Campo do formulário que recebe a mensagem de erro. */
enum class Campo { CONTEUDO, MOTIVO, GERAL }

sealed interface Resultado {
    data object Salvo : Resultado
    data class Erro(val campo: Campo, @param:StringRes val mensagem: Int) : Resultado
}

/**
 * Chamada (F4) e diário (F5) de uma turma numa data. Os argumentos de navegação (turmaId, data)
 * chegam pelo SavedStateHandle. As marcações também ficam nele, então girar a tela não as perde.
 */
class AulaViewModel(private val estado: SavedStateHandle) : ViewModel() {

    val turma: Turma = checkNotNull(Repositorio.turma(checkNotNull(estado.get<Int>("turmaId"))))
    val escola: Escola = checkNotNull(Repositorio.escola(turma.escolaId))
    val data: LocalDate = LocalDate.parse(checkNotNull(estado.get<String>("data")))
    val registro: Aula? = Repositorio.aulaDaTurmaNaData(turma.id, data)

    /**
     * Aula já registrada: os alunos daquela chamada, mesmo os desativados depois (RN8).
     * Aula nova: os alunos ativos da turma. Em ordem alfabética, como na lista de chamada de papel
     * (sem ordenar, o aluno cadastrado depois ia para o fim).
     */
    val alunos: List<Aluno> = (registro
        ?.let { aula -> Repositorio.presencasDaAula(aula.id).mapNotNull { Repositorio.aluno(it.alunoId) } }
        ?.takeIf { it.isNotEmpty() }
        ?: Repositorio.alunosDaTurma(turma.id))
        .sortedBy { it.nome }

    /** Todos começam presentes; o acadêmico desmarca quem faltou (F4). */
    var ausentes: Set<Int>
        get() = estado.get<IntArray>(AUSENTES)?.toSet()
            ?: registro?.let { aula -> Repositorio.presencasDaAula(aula.id).filterNot { it.presente }.map { it.alunoId }.toSet() }
            ?: emptySet()
        set(valor) { estado[AUSENTES] = valor.toIntArray() }

    var realizada: Boolean
        get() = estado.get<Boolean>(REALIZADA) ?: (registro?.status != StatusAula.NAO_REALIZADA)
        set(valor) { estado[REALIZADA] = valor }

    fun alternarPresenca(alunoId: Int, presente: Boolean) {
        ausentes = if (presente) ausentes - alunoId else ausentes + alunoId
    }

    val presentes: Int get() = alunos.count { it.id !in ausentes }

    /** Por que [usuario] não pode registrar ou editar esta aula, ou null se pode. */
    @StringRes
    fun bloqueio(usuario: Usuario, hoje: LocalDate): Int? = when {
        data.isAfter(hoje) -> R.string.bloqueio_data_futura                                        // RN3
        usuario.perfil == Perfil.COORDENADOR -> null                                               // RN5: coordenador edita sempre
        turma.academicoId != usuario.id -> R.string.bloqueio_outra_turma                           // RN2
        registro != null && ChronoUnit.DAYS.between(data, hoje) > PRAZO_EDICAO_DIAS -> R.string.bloqueio_prazo // RN5
        else -> null
    }

    fun salvar(usuario: Usuario, conteudo: String, observacoes: String, motivo: String, hoje: LocalDate): Resultado {
        bloqueio(usuario, hoje)?.let { return Resultado.Erro(Campo.GERAL, it) }

        val aula = if (realizada) {
            // RN4: só conta como realizada com chamada e conteúdo.
            if (alunos.isEmpty()) return Resultado.Erro(Campo.GERAL, R.string.erro_turma_sem_alunos)
            if (conteudo.isBlank()) return Resultado.Erro(Campo.CONTEUDO, R.string.erro_conteudo)
            novaAula(StatusAula.REALIZADA, conteudo = conteudo.trim(), observacoes = observacoes.trim())
        } else {
            if (motivo.isBlank()) return Resultado.Erro(Campo.MOTIVO, R.string.erro_motivo)
            novaAula(StatusAula.NAO_REALIZADA, motivo = motivo.trim())
        }
        val presencas = if (realizada) alunos.map { Presenca(0, 0, it.id, presente = it.id !in ausentes) } else emptyList()
        Repositorio.salvarAula(aula, presencas)
        return Resultado.Salvo
    }

    private fun novaAula(status: StatusAula, conteudo: String = "", observacoes: String = "", motivo: String = "") =
        Aula(registro?.id ?: 0, turma.id, turma.academicoId, data, status, conteudo, observacoes, motivo)

    private companion object {
        const val AUSENTES = "ausentes"
        const val REALIZADA = "realizada"
        const val PRAZO_EDICAO_DIAS = 7L
    }
}
