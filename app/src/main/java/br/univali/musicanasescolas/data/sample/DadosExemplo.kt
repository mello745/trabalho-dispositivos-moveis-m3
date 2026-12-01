package br.univali.musicanasescolas.data.sample

import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.EstadoInstrumento
import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Instrumento
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.Perfil
import br.univali.musicanasescolas.data.model.Presenca
import br.univali.musicanasescolas.data.model.Rede
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.model.Usuario
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import kotlin.random.Random

/**
 * Cenário fictício da seção 2.3: 1 coordenador, 8 acadêmicos, 5 escolas, 10 turmas,
 * cerca de 25 alunos por turma, aulas registradas nas 3 semanas antes de [hoje] e o acervo de instrumentos (F9).
 * Nomes, endereços e telefones são inventados (RNF6).
 */
class DadosExemplo(hoje: LocalDate) {

    // Semente fixa: os mesmos alunos e presenças em toda execução, bom para a demonstração.
    private val aleatorio = Random(42)

    val usuarios = listOf(
        Usuario(1, "Helena Prado", "coordenacao@exemplo.edu.br", Perfil.COORDENADOR),
        Usuario(2, "Ana Beatriz Souza", "ana.souza@exemplo.edu.br", Perfil.ACADEMICO, periodo = 3),
        Usuario(3, "Bruno Lima", "bruno.lima@exemplo.edu.br", Perfil.ACADEMICO, periodo = 5),
        Usuario(4, "Carla Mendes", "carla.mendes@exemplo.edu.br", Perfil.ACADEMICO, periodo = 2),
        Usuario(5, "Diego Ramos", "diego.ramos@exemplo.edu.br", Perfil.ACADEMICO, periodo = 7),
        Usuario(6, "Eduarda Costa", "eduarda.costa@exemplo.edu.br", Perfil.ACADEMICO, periodo = 4),
        Usuario(7, "Felipe Rocha", "felipe.rocha@exemplo.edu.br", Perfil.ACADEMICO, periodo = 6),
        Usuario(8, "Gabriela Nunes", "gabriela.nunes@exemplo.edu.br", Perfil.ACADEMICO, periodo = 3),
        Usuario(9, "Henrique Alves", "henrique.alves@exemplo.edu.br", Perfil.ACADEMICO, periodo = 8),
    )

    val escolas = listOf(
        Escola(1, "Escola Municipal Ipê Amarelo", Rede.MUNICIPAL, "Rua das Acácias, 120", "(47) 3000-0101"),
        Escola(2, "Escola Municipal Maré Alta", Rede.MUNICIPAL, "Av. dos Pescadores, 455", "(47) 3000-0102"),
        Escola(3, "Centro Educacional Municipal Gaivota", Rede.MUNICIPAL, "Rua do Farol, 78", "(47) 3000-0103"),
        Escola(4, "Escola Estadual Rio Azul", Rede.ESTADUAL, "Rua Ribeirinha, 900", "(47) 3000-0104"),
        Escola(5, "Escola Estadual Morro da Cruz", Rede.ESTADUAL, "Rua das Palmeiras, 32", "(47) 3000-0105"),
    )

    val turmas = listOf(
        Turma(1, 1, Modalidade.CORAL, Etapa.FUNDAMENTAL, MONDAY, hora(8, 0), hora(9, 0), 2),
        Turma(2, 1, Modalidade.MUSICALIZACAO, Etapa.INFANTIL, WEDNESDAY, hora(9, 30), hora(10, 30), 3),
        Turma(3, 2, Modalidade.INSTRUMENTO, Etapa.FUNDAMENTAL, TUESDAY, hora(14, 0), hora(15, 30), 4),
        Turma(4, 2, Modalidade.CORAL, Etapa.MEDIO, THURSDAY, hora(14, 0), hora(15, 0), 5),
        Turma(5, 3, Modalidade.MUSICALIZACAO, Etapa.INFANTIL, MONDAY, hora(14, 0), hora(15, 0), 6),
        Turma(6, 3, Modalidade.INSTRUMENTO, Etapa.MEDIO, FRIDAY, hora(8, 0), hora(9, 30), 7),
        Turma(7, 4, Modalidade.CORAL, Etapa.FUNDAMENTAL, WEDNESDAY, hora(14, 0), hora(15, 0), 8),
        Turma(8, 4, Modalidade.INSTRUMENTO, Etapa.FUNDAMENTAL, FRIDAY, hora(14, 0), hora(15, 30), 9),
        Turma(9, 5, Modalidade.MUSICALIZACAO, Etapa.FUNDAMENTAL, TUESDAY, hora(8, 0), hora(9, 0), 2),
        Turma(10, 5, Modalidade.CORAL, Etapa.MEDIO, THURSDAY, hora(8, 0), hora(9, 0), 3),
    )

    val alunos: List<Aluno> = buildList {
        for (turma in turmas) {
            val quantidade = aleatorio.nextInt(22, 29) // "cerca de 25"
            nomesDeAlunos(quantidade).forEach { add(Aluno(size + 1, it, turma.id)) }
        }
    }

    /** Alunos que faltaram às 3 aulas, para o Painel ter o que mostrar: o primeiro da turma 1 e o da turma 5. */
    private val faltosos = setOf(1, 5).map { t -> alunos.first { it.turmaId == t }.id }.toSet()

    /**
     * Acervo: flautas nas escolas com turma de Instrumento (menos que os alunos, para aparecer a falta)
     * e violões e teclados na sede, dois deles emprestados (um atrasado).
     */
    val instrumentos: List<Instrumento> = buildList {
        fun novo(tipo: String, escolaId: Int?, estado: EstadoInstrumento = EstadoInstrumento.BOM) =
            add(Instrumento(size + 1, tipo, "MNE-%03d".format(size + 1), escolaId, estado))
        repeat(12) { novo("Flauta doce", 2) }
        novo("Flauta doce", 2, EstadoInstrumento.REPARO)
        repeat(20) { novo("Flauta doce", 3) }
        novo("Flauta doce", 3, EstadoInstrumento.FORA_DE_USO)
        repeat(8) { novo("Violão", 4) }
        novo("Violão", 4, EstadoInstrumento.REPARO)
        repeat(4) { novo("Violão", null) }
        repeat(2) { novo("Teclado", null) }
        set(size - 1, last().copy(responsavelId = 9, saida = hoje.minusDays(10), devolucao = hoje.minusDays(3)))
        set(size - 3, this[size - 3].copy(responsavelId = 3, saida = hoje.minusDays(2), devolucao = hoje.plusDays(5)))
    }

    val aulas = mutableListOf<Aula>()
    val presencas = mutableListOf<Presenca>()

    init {
        for (turma in turmas) {
            // As 3 últimas ocorrências do dia da turma antes de hoje; a de hoje fica pendente.
            val ultima = hoje.with(TemporalAdjusters.previous(turma.diaSemana))
            for (semanasAtras in 2L downTo 0L) {
                val data = ultima.minusWeeks(semanasAtras)
                val id = aulas.size + 1
                // Uma aula "não realizada" em parte das turmas, para o relatório ter os dois status.
                if (semanasAtras == 2L && turma.id % 4 == 0) {
                    aulas += Aula(id, turma.id, turma.academicoId, data, StatusAula.NAO_REALIZADA,
                        motivo = "Escola fechada para reunião pedagógica")
                    continue
                }
                val conteudos = CONTEUDOS.getValue(turma.modalidade)
                aulas += Aula(id, turma.id, turma.academicoId, data, StatusAula.REALIZADA,
                    conteudo = conteudos[(2 - semanasAtras).toInt() % conteudos.size],
                    observacoes = if (semanasAtras == 0L) "Turma participativa. Revisar na próxima aula." else "")
                alunos.filter { it.turmaId == turma.id }.forEach {
                    // O sorteio vem primeiro, para não mudar a sequência dos outros alunos.
                    val presente = aleatorio.nextInt(100) < 85 && it.id !in faltosos
                    presencas += Presenca(presencas.size + 1, id, it.id, presente)
                }
            }
        }
    }

    private fun nomesDeAlunos(quantidade: Int): List<String> =
        generateSequence { "${PRIMEIROS_NOMES.random(aleatorio)} ${SOBRENOMES.random(aleatorio)}" }
            .distinct().take(quantidade).sorted().toList()

    private companion object {
        fun hora(h: Int, m: Int): LocalTime = LocalTime.of(h, m)

        val PRIMEIROS_NOMES = listOf(
            "Alice", "Arthur", "Beatriz", "Benício", "Caio", "Cecília", "Davi", "Elisa", "Enzo",
            "Gael", "Giovana", "Heitor", "Isabela", "Isaac", "Joana", "Júlia", "Kauã", "Laura",
            "Leonardo", "Lívia", "Lorenzo", "Luana", "Manuela", "Mateus", "Miguel", "Nicole",
            "Otávio", "Pedro", "Rafaela", "Samuel", "Sofia", "Theo", "Valentina", "Vitor", "Yasmin",
        )
        val SOBRENOMES = listOf(
            "Almeida", "Barbosa", "Cardoso", "Carvalho", "Correia", "Dias", "Fernandes", "Freitas",
            "Gomes", "Lopes", "Machado", "Martins", "Moreira", "Oliveira", "Pereira", "Pinto",
            "Ribeiro", "Santos", "Silva", "Teixeira", "Vieira",
        )
        val CONTEUDOS = mapOf(
            Modalidade.CORAL to listOf(
                "Aquecimento vocal e respiração diafragmática",
                "Afinação em uníssono com a canção \"Asa Branca\"",
                "Divisão de naipes e primeira leitura a duas vozes",
            ),
            Modalidade.INSTRUMENTO to listOf(
                "Postura e primeiras notas na flauta doce",
                "Escala de dó maior e exercício de dedilhado",
                "Leitura rítmica com semínimas e colcheias",
            ),
            Modalidade.MUSICALIZACAO to listOf(
                "Pulsação com brincadeiras de roda",
                "Sons graves e agudos com instrumentos de percussão",
                "Cantigas com gestos e jogo de imitação",
            ),
        )
    }
}
