package br.univali.musicanasescolas.ui.relatorio

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.EstadoInstrumento
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.model.Usuario
import br.univali.musicanasescolas.data.repository.Repositorio
import br.univali.musicanasescolas.ui.cadastros.formatar
import java.time.Duration
import java.time.LocalDate

data class HorasAcademico(val academico: Usuario, val horas: Duration)

/** Frequência média de uma turma = presentes / chamados, somando as aulas realizadas no período. */
data class FrequenciaTurma(val turma: Turma, val escola: Escola, val aulas: Int, val percentual: Int)

/** F9: alunos ativos de uma turma de Instrumento x instrumentos em bom estado da escola (situação de hoje). */
data class FaltaTurma(val turma: Turma, val escola: Escola, val alunos: Int, val instrumentos: Int) {
    val falta: Int get() = (alunos - instrumentos).coerceAtLeast(0)
}

data class Relatorio(
    val inicio: LocalDate,
    val fim: LocalDate,
    val escola: Escola?, // null = todas
    val realizadas: Int,
    val naoRealizadas: Int,
    val alunosAtendidos: Int,
    val horas: List<HorasAcademico>,
    val frequencias: List<FrequenciaTurma>,
    val faltas: List<FaltaTurma> = emptyList(),
) {
    val vazio: Boolean get() = realizadas + naoRealizadas == 0
    val horasTotal: Duration get() = horas.fold(Duration.ZERO) { soma, h -> soma + h.horas }
}

/**
 * F8 Relatório (somente coordenador). Os filtros ficam no SavedStateHandle para sobreviver a girar a tela.
 * Padrão: os últimos 30 dias, todas as escolas.
 */
class RelatorioViewModel(private val estado: SavedStateHandle) : ViewModel() {

    var inicio: LocalDate
        get() = estado.get<String>(INICIO)?.let(LocalDate::parse) ?: LocalDate.now().minusDays(29)
        set(valor) { estado[INICIO] = valor.toString() }

    var fim: LocalDate
        get() = estado.get<String>(FIM)?.let(LocalDate::parse) ?: LocalDate.now()
        set(valor) { estado[FIM] = valor.toString() }

    /** 0 = todas as escolas. */
    var escolaId: Int
        get() = estado.get<Int>(ESCOLA) ?: 0
        set(valor) { estado[ESCOLA] = valor }

    fun escolas(): List<Escola> = Repositorio.escolas().sortedBy { it.nome }

    fun gerar(): Relatorio = gerar(inicio, fim, escolaId.takeIf { it != 0 })

    fun gerar(inicio: LocalDate, fim: LocalDate, escolaId: Int?): Relatorio {
        val aulas = Repositorio.aulasNoPeriodo(inicio, fim)
            .map { it to checkNotNull(Repositorio.turma(it.turmaId)) }
            .filter { (_, turma) -> escolaId == null || turma.escolaId == escolaId }
        val realizadas = aulas.filter { (aula, _) -> aula.status == StatusAula.REALIZADA }
        val presencas = realizadas.associate { (aula, _) -> aula.id to Repositorio.presencasDaAula(aula.id) }

        // RN6: horas = soma da duração das aulas realizadas, para quem deu a aula.
        val horas = realizadas.groupBy({ (aula, _) -> aula.academicoId }, { (_, turma) -> turma.duracao })
            .map { (id, duracoes) -> HorasAcademico(checkNotNull(Repositorio.usuario(id)), duracoes.fold(Duration.ZERO, Duration::plus)) }
            .sortedBy { it.academico.nome }

        val frequencias = realizadas.groupBy({ (_, turma) -> turma }, { (aula, _) -> presencas.getValue(aula.id) })
            .map { (turma, chamadas) ->
                val lista = chamadas.flatten()
                val percentual = if (lista.isEmpty()) 0 else lista.count { it.presente } * 100 / lista.size
                FrequenciaTurma(turma, checkNotNull(Repositorio.escola(turma.escolaId)), chamadas.size, percentual)
            }
            .sortedWith(compareBy({ it.escola.nome }, { it.turma.diaSemana }, { it.turma.horaInicio }))

        return Relatorio(
            inicio = inicio,
            fim = fim,
            escola = escolaId?.let(Repositorio::escola),
            realizadas = realizadas.size,
            naoRealizadas = aulas.size - realizadas.size,
            alunosAtendidos = presencas.values.flatten().filter { it.presente }.map { it.alunoId }.toSet().size,
            horas = horas,
            frequencias = frequencias,
            faltas = faltas(escolaId),
        )
    }

    /** Não depende do período: compara o acervo de hoje com os alunos ativos. As turmas da escola dividem os instrumentos. */
    private fun faltas(escolaId: Int?): List<FaltaTurma> {
        val bons = Repositorio.instrumentos().filter { it.ativo && it.estado == EstadoInstrumento.BOM }
        return Repositorio.turmas()
            .filter { it.ativa && it.modalidade == Modalidade.INSTRUMENTO && (escolaId == null || it.escolaId == escolaId) }
            .map { t ->
                FaltaTurma(t, checkNotNull(Repositorio.escola(t.escolaId)), Repositorio.alunosDaTurma(t.id).size, bons.count { it.escolaId == t.escolaId })
            }
            .sortedWith(compareBy({ it.escola.nome }, { it.turma.diaSemana }))
    }

    private companion object {
        const val INICIO = "inicio"
        const val FIM = "fim"
        const val ESCOLA = "escolaId"
    }
}

/** "6h" ou "4h30". (toMinutesPart() só existe a partir da API 31.) */
fun Duration.emHoras(): String {
    val min = toMinutes() % 60
    return if (min == 0L) "${toHours()}h" else "${toHours()}h%02d".format(min)
}

// As seções do relatório, usadas na tela e no texto compartilhado (o app é só em português, RNF8).
fun Relatorio.secaoAulas(): String = listOf(
    "Aulas realizadas: $realizadas",
    "Aulas não realizadas: $naoRealizadas",
    "Alunos atendidos: $alunosAtendidos",
).joinToString("\n")

fun Relatorio.secaoHoras(): String =
    (horas.map { "${it.academico.nome}: ${it.horas.emHoras()}" } + "Total: ${horasTotal.emHoras()}").joinToString("\n")

/** Agrupada por escola: o nome da escola aparece uma vez, e as turmas embaixo. */
fun Relatorio.secaoFrequencia(): String = frequencias.groupBy { it.escola }.entries.joinToString("\n\n") { (escola, turmas) ->
    escola.nome + "\n" + turmas.joinToString("\n") {
        "• ${it.turma.modalidade.rotulo} · ${it.turma.etapa.rotulo}: ${it.percentual}% (${it.aulas} ${if (it.aulas == 1) "aula" else "aulas"})"
    }
}

fun Relatorio.secaoFaltas(): String = faltas.groupBy { it.escola }.entries.joinToString("\n\n") { (escola, turmas) ->
    escola.nome + "\n" + turmas.joinToString("\n") {
        "• ${it.turma.etapa.rotulo}: ${it.alunos} alunos, ${it.instrumentos} instrumentos bons – " +
            if (it.falta == 0) "sem falta" else "faltam ${it.falta}"
    }
}

/** Texto enviado pelo botão Compartilhar. */
fun Relatorio.texto(): String = buildString {
    appendLine("Relatório – Música nas Escolas")
    appendLine("Período: ${inicio.formatar()} a ${fim.formatar()}")
    appendLine("Escola: ${escola?.nome ?: "Todas as escolas"}")
    appendLine()
    if (vazio) {
        append("Nenhuma aula registrada no período.")
    } else {
        appendLine(secaoAulas())
        appendLine()
        appendLine("Horas por acadêmico")
        appendLine(secaoHoras())
        if (frequencias.isNotEmpty()) {
            appendLine()
            appendLine("Frequência média por turma")
            append(secaoFrequencia())
        }
    }
    if (faltas.isNotEmpty()) {
        append("\n\nInstrumentos nas turmas de Instrumento\n")
        append(secaoFaltas())
    }
}.trimEnd()
