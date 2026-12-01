package br.univali.musicanasescolas

import br.univali.musicanasescolas.data.model.Aula
import br.univali.musicanasescolas.data.model.Etapa
import br.univali.musicanasescolas.data.model.Modalidade
import br.univali.musicanasescolas.data.model.Perfil
import br.univali.musicanasescolas.data.model.Presenca
import br.univali.musicanasescolas.data.model.Rede
import br.univali.musicanasescolas.data.model.StatusAula
import br.univali.musicanasescolas.data.repository.Repositorio
import br.univali.musicanasescolas.data.sample.DadosExemplo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate

class DadosTest {

    private val hoje = LocalDate.of(2026, 11, 30) // segunda-feira
    private val dados = DadosExemplo(hoje)

    @Test
    fun cenarioTemOsNumerosDoPlanejamento() {
        assertEquals(1, dados.usuarios.count { it.perfil == Perfil.COORDENADOR })
        assertEquals(8, dados.usuarios.count { it.perfil == Perfil.ACADEMICO })
        assertEquals(3, dados.escolas.count { it.rede == Rede.MUNICIPAL })
        assertEquals(2, dados.escolas.count { it.rede == Rede.ESTADUAL })
        assertEquals(10, dados.turmas.size)
        assertEquals(Modalidade.entries.toSet(), dados.turmas.map { it.modalidade }.toSet())
        assertEquals(Etapa.entries.toSet(), dados.turmas.map { it.etapa }.toSet())
        dados.turmas.forEach { t ->
            assertTrue(dados.alunos.count { it.turmaId == t.id } in 22..28)
        }
        // Todo acadêmico tem pelo menos uma turma
        assertEquals(dados.usuarios.filter { it.perfil == Perfil.ACADEMICO }.map { it.id }.toSet(),
            dados.turmas.map { it.academicoId }.toSet())
    }

    @Test
    fun idsSaoUnicosEReferenciasExistem() {
        assertEquals(dados.alunos.size, dados.alunos.map { it.id }.toSet().size)
        assertEquals(dados.aulas.size, dados.aulas.map { it.id }.toSet().size)
        val turmaIds = dados.turmas.map { it.id }.toSet()
        assertTrue(dados.turmas.all { t -> dados.escolas.any { it.id == t.escolaId } })
        assertTrue(dados.alunos.all { it.turmaId in turmaIds })
        assertTrue(dados.presencas.all { p -> dados.aulas.any { it.id == p.aulaId } })
    }

    @Test
    fun aulasDeExemploSaoPassadasECoerentes() {
        assertEquals(30, dados.aulas.size) // 3 semanas x 10 turmas
        assertTrue(dados.aulas.all { it.data.isBefore(hoje) }) // a aula de hoje fica para a demonstração
        assertTrue(dados.aulas.any { it.status == StatusAula.NAO_REALIZADA })
        dados.aulas.forEach { aula ->
            val temChamada = dados.presencas.any { it.aulaId == aula.id }
            if (aula.status == StatusAula.REALIZADA) {
                assertTrue(aula.conteudo.isNotBlank() && temChamada) // RN4
            } else {
                assertTrue(aula.motivo.isNotBlank() && !temChamada)
            }
        }
    }

    @Test
    fun duracaoDaTurma() {
        assertEquals(Duration.ofMinutes(90), dados.turmas.first { it.id == 3 }.duracao)
    }

    @Test
    fun salvarAulaNovaEEditarSubstituiPresencas() {
        val turma = Repositorio.turmasDoAcademico(2).first()
        val alunos = Repositorio.alunosDaTurma(turma.id)
        val nova = Aula(0, turma.id, 2, LocalDate.now(), StatusAula.REALIZADA, conteudo = "Teste")

        val salva = Repositorio.salvarAula(nova, alunos.map { Presenca(0, 0, it.id, true) })
        assertTrue(salva.id > 0)
        assertEquals(alunos.size, Repositorio.presencasDaAula(salva.id).count { it.presente })

        Repositorio.salvarAula(salva, alunos.map { Presenca(0, 0, it.id, false) })
        assertEquals(1, Repositorio.aulasDaTurma(turma.id).count { it.id == salva.id })
        assertEquals(alunos.size, Repositorio.presencasDaAula(salva.id).size)
        assertTrue(Repositorio.presencasDaAula(salva.id).none { it.presente })
    }
}
