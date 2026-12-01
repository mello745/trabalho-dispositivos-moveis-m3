package br.univali.musicanasescolas.data.model

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

// Modelo de dados da seção 2.2 do planejamento. Sem banco: o Repositorio guarda listas destas classes.

enum class Perfil { ACADEMICO, COORDENADOR }

enum class Rede(val rotulo: String) { MUNICIPAL("Municipal"), ESTADUAL("Estadual") }

enum class Modalidade(val rotulo: String) {
    CORAL("Coral"), INSTRUMENTO("Instrumento"), MUSICALIZACAO("Musicalização")
}

enum class Etapa(val rotulo: String) {
    INFANTIL("Infantil"), FUNDAMENTAL("Fundamental"), MEDIO("Médio")
}

enum class StatusAula { REALIZADA, NAO_REALIZADA }

data class Usuario(
    val id: Int,
    val nome: String,
    val email: String,
    val perfil: Perfil,
    val periodo: Int? = null, // período no curso (F7); só para acadêmicos
    val ativo: Boolean = true,
)

data class Escola(
    val id: Int,
    val nome: String,
    val rede: Rede,
    val endereco: String,
    val contato: String,
    val ativa: Boolean = true,
)

data class Turma(
    val id: Int,
    val escolaId: Int,
    val modalidade: Modalidade,
    val etapa: Etapa,
    val diaSemana: DayOfWeek,
    val horaInicio: LocalTime,
    val horaFim: LocalTime,
    val academicoId: Int,
    val ativa: Boolean = true,
) {
    /** Duração de cada aula da turma. Usada para somar as horas do acadêmico (RN6). */
    val duracao: Duration get() = Duration.between(horaInicio, horaFim)
}

data class Aluno(
    val id: Int,
    val nome: String,
    val turmaId: Int,
    val ativo: Boolean = true,
)

data class Aula(
    val id: Int,
    val turmaId: Int,
    val academicoId: Int,
    val data: LocalDate,
    val status: StatusAula,
    val conteudo: String = "",
    val observacoes: String = "",
    val motivo: String = "", // preenchido só quando NAO_REALIZADA
)

data class Presenca(
    val id: Int,
    val aulaId: Int,
    val alunoId: Int,
    val presente: Boolean,
)

// F9 Instrumentos (etapa 7.1).
enum class EstadoInstrumento(val rotulo: String) {
    BOM("Bom"), REPARO("Precisa de reparo"), FORA_DE_USO("Fora de uso")
}

data class Instrumento(
    val id: Int,
    val tipo: String, // "Flauta doce", "Violão"…
    val patrimonio: String,
    val escolaId: Int?, // onde fica; null = sede do projeto
    val estado: EstadoInstrumento,
    val responsavelId: Int? = null, // acadêmico que está com ele; null = está no local
    val saida: LocalDate? = null,
    val devolucao: LocalDate? = null, // devolução prevista
    val ativo: Boolean = true,
) {
    fun atrasado(hoje: LocalDate): Boolean = responsavelId != null && devolucao != null && devolucao.isBefore(hoje)
}
