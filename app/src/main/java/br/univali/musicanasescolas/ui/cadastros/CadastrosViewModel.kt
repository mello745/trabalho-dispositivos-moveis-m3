package br.univali.musicanasescolas.ui.cadastros

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.Aluno
import br.univali.musicanasescolas.data.model.Escola
import br.univali.musicanasescolas.data.model.EstadoInstrumento
import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Instrumento
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.Perfil
import br.univali.musicanasescolas.data.model.Rede
import br.univali.musicanasescolas.data.model.Turma
import br.univali.musicanasescolas.data.model.Usuario
import br.univali.musicanasescolas.data.repository.Repositorio
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

enum class TipoCadastro { ESCOLAS, TURMAS, ACADEMICOS, INSTRUMENTOS }

/** Erro de validação num campo do formulário. [campo] é o nome do campo, usado pela tela para achar a caixa. */
data class ErroCampo(val campo: String, @param:StringRes val mensagem: Int)

/**
 * F7 Cadastros (somente coordenador, RN7). Valida e salva; nada é apagado (RN8).
 * [selecao] guarda as escolhas das listas suspensas do formulário (id escolhido por campo),
 * para não se perderem ao girar a tela.
 */
class CadastrosViewModel : ViewModel() {

    val selecao = mutableMapOf<String, Int>()

    fun escolas(): List<Escola> = Repositorio.escolas().sortedWith(compareBy({ !it.ativa }, { it.nome }))
    fun academicos(): List<Usuario> = Repositorio.todosAcademicos().sortedWith(compareBy({ !it.ativo }, { it.nome }))
    fun turmas(): List<Turma> = Repositorio.turmas().sortedWith(compareBy({ !it.ativa }, { it.diaSemana }, { it.horaInicio }))
    /** Emprestados primeiro (atrasados no topo), para o Painel levar direto a eles; inativos no fim. */
    fun instrumentos(hoje: LocalDate = LocalDate.now()): List<Instrumento> = Repositorio.instrumentos().sortedWith(
        compareBy({ !it.ativo }, { !it.atrasado(hoje) }, { it.responsavelId == null }, { it.tipo }, { it.patrimonio }),
    )
    fun alunos(turmaId: Int): List<Aluno> = Repositorio.todosAlunosDaTurma(turmaId).sortedBy { it.nome }

    fun escola(id: Int) = Repositorio.escola(id)
    fun turma(id: Int) = Repositorio.turma(id)
    fun usuario(id: Int) = Repositorio.usuario(id)
    fun instrumento(id: Int) = Repositorio.instrumento(id)

    fun salvarEscola(id: Int, nome: String, rede: Rede?, endereco: String, contato: String, ativa: Boolean): ErroCampo? {
        if (nome.isBlank()) return ErroCampo("nome", R.string.erro_obrigatorio)
        if (rede == null) return ErroCampo("rede", R.string.erro_selecione)
        Repositorio.salvarEscola(Escola(id, nome.trim(), rede, endereco.trim(), contato.trim(), ativa))
        return null
    }

    fun salvarAcademico(id: Int, nome: String, email: String, periodo: String, ativo: Boolean): ErroCampo? {
        if (nome.isBlank()) return ErroCampo("nome", R.string.erro_obrigatorio)
        if (!EMAIL.matches(email.trim())) return ErroCampo("email", R.string.erro_email)
        val numero = periodo.trim().toIntOrNull()
        if (numero == null || numero !in 1..10) return ErroCampo("periodo", R.string.erro_periodo)
        Repositorio.salvarUsuario(Usuario(id, nome.trim(), email.trim(), Perfil.ACADEMICO, numero, ativo))
        return null
    }

    fun salvarTurma(
        id: Int, escolaId: Int?, modalidade: Modalidade?, etapa: Etapa?, dia: DayOfWeek?,
        inicio: String, fim: String, academicoId: Int?, ativa: Boolean,
    ): ErroCampo? {
        if (escolaId == null) return ErroCampo("escola", R.string.erro_selecione)
        if (modalidade == null) return ErroCampo("modalidade", R.string.erro_selecione)
        if (etapa == null) return ErroCampo("etapa", R.string.erro_selecione)
        if (dia == null) return ErroCampo("dia", R.string.erro_selecione)
        val horaInicio = hora(inicio) ?: return ErroCampo("inicio", R.string.erro_horario)
        val horaFim = hora(fim) ?: return ErroCampo("fim", R.string.erro_horario)
        if (!horaFim.isAfter(horaInicio)) return ErroCampo("fim", R.string.erro_horario_ordem)
        if (academicoId == null) return ErroCampo("academico", R.string.erro_selecione)
        Repositorio.salvarTurma(Turma(id, escolaId, modalidade, etapa, dia, horaInicio, horaFim, academicoId, ativa))
        return null
    }

    /**
     * F9. [localId] 0 = sede do projeto; [responsavelId] 0 ou null = ninguém (o instrumento está no local).
     * Com alguém, saída (não futura) e devolução prevista (não antes da saída) são obrigatórias.
     */
    fun salvarInstrumento(
        id: Int, tipo: String, patrimonio: String, localId: Int?, estado: EstadoInstrumento?,
        responsavelId: Int?, saida: String, devolucao: String, ativo: Boolean, hoje: LocalDate = LocalDate.now(),
    ): ErroCampo? {
        if (tipo.isBlank()) return ErroCampo("tipo", R.string.erro_obrigatorio)
        if (patrimonio.isBlank()) return ErroCampo("patrimonio", R.string.erro_obrigatorio)
        if (Repositorio.instrumentos().any { it.id != id && it.patrimonio.equals(patrimonio.trim(), ignoreCase = true) })
            return ErroCampo("patrimonio", R.string.erro_patrimonio_repetido)
        if (localId == null) return ErroCampo("local", R.string.erro_selecione)
        if (estado == null) return ErroCampo("estado", R.string.erro_selecione)
        val responsavel = responsavelId?.takeIf { it != 0 }
        var dataSaida: LocalDate? = null
        var dataDevolucao: LocalDate? = null
        if (responsavel != null) {
            dataSaida = lerData(saida) ?: return ErroCampo("saida", R.string.erro_data)
            if (dataSaida.isAfter(hoje)) return ErroCampo("saida", R.string.erro_data_futura)
            dataDevolucao = lerData(devolucao) ?: return ErroCampo("devolucao", R.string.erro_data)
            if (dataDevolucao.isBefore(dataSaida)) return ErroCampo("devolucao", R.string.erro_devolucao)
        }
        Repositorio.salvarInstrumento(Instrumento(
            id, tipo.trim(), patrimonio.trim(), localId.takeIf { it != 0 }, estado, responsavel, dataSaida, dataDevolucao, ativo,
        ))
        return null
    }

    fun adicionarAluno(turmaId: Int, nome: String): ErroCampo? {
        if (nome.isBlank()) return ErroCampo("nome", R.string.erro_obrigatorio)
        Repositorio.salvarAluno(Aluno(0, nome.trim(), turmaId))
        return null
    }

    /** RN8: o aluno desativado sai da chamada, mas continua no histórico. */
    fun alterarAtivoAluno(aluno: Aluno, ativo: Boolean) {
        Repositorio.salvarAluno(aluno.copy(ativo = ativo))
    }

    private fun hora(texto: String): LocalTime? =
        try { LocalTime.parse(texto.trim()) } catch (_: DateTimeParseException) { null }

    private companion object {
        // Verificação simples de formato; não confirma se o e-mail existe.
        val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
