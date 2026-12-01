package br.univali.musicanasescolas.ui.aula

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.data.model.Usuario
import br.univali.musicanasescolas.databinding.FragmentAulaBinding
import br.univali.musicanasescolas.ui.cadastros.mostrarErro
import br.univali.musicanasescolas.ui.SessaoViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// F4 Chamada e F5 Diário na mesma tela: Início → Fazer chamada → desmarcar faltas → conteúdo → Salvar.
class AulaFragment : Fragment(R.layout.fragment_aula) {

    private val sessao: SessaoViewModel by activityViewModels()
    private val aula: AulaViewModel by viewModels()
    private lateinit var b: FragmentAulaBinding
    private val hoje = LocalDate.now()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b = FragmentAulaBinding.bind(view)
        val usuario = sessao.usuario ?: return
        val turma = aula.turma

        b.titulo.text = getString(R.string.turma_titulo, turma.modalidade.rotulo, turma.etapa.rotulo)
        b.subtitulo.text = getString(
            R.string.aula_subtitulo, aula.escola.nome,
            FORMATO_DATA.format(aula.data), turma.horaInicio.toString(), turma.horaFim.toString(),
        )

        val adapter = ChamadaAdapter(aula.alunos, { it.id !in aula.ausentes }) { aluno, presente ->
            aula.alternarPresenca(aluno.id, presente)
            mostrarContador()
        }
        b.listaAlunos.adapter = adapter
        b.semAlunos.isVisible = aula.alunos.isEmpty()
        b.dica.isVisible = aula.registro == null // a dica só vale para a chamada nova
        mostrarContador()

        // Texto do registro só na primeira abertura; ao girar, os campos restauram o que foi digitado.
        if (savedInstanceState == null) aula.registro?.let {
            b.conteudo.setText(it.conteudo)
            b.observacoes.setText(it.observacoes)
            b.motivo.setText(it.motivo)
        }

        b.opcaoStatus.check(if (aula.realizada) R.id.opcaoRealizada else R.id.opcaoNaoRealizada)
        mostrarGrupos()
        b.opcaoStatus.addOnButtonCheckedListener { _, id, marcado ->
            if (marcado) {
                aula.realizada = id == R.id.opcaoRealizada
                mostrarGrupos()
            }
        }

        val bloqueio = aula.bloqueio(usuario, hoje)
        if (bloqueio != null) {
            b.aviso.setText(bloqueio)
            b.aviso.isVisible = true
            adapter.editavel = false
            listOf(b.opcaoRealizada, b.opcaoNaoRealizada, b.campoConteudo, b.campoObservacoes, b.campoMotivo)
                .forEach { it.isEnabled = false }
            b.salvar.isVisible = false
        }

        b.salvar.setOnClickListener { salvar(usuario) }
    }

    private fun salvar(usuario: Usuario) {
        listOf(b.campoConteudo, b.campoMotivo).forEach { it.error = null }
        val resultado = aula.salvar(
            usuario,
            conteudo = b.conteudo.text.toString(),
            observacoes = b.observacoes.text.toString(),
            motivo = b.motivo.text.toString(),
            hoje = hoje,
        )
        when (resultado) {
            Resultado.Salvo -> {
                Toast.makeText(requireContext(), R.string.aula_salva, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
            is Resultado.Erro -> when (resultado.campo) {
                Campo.CONTEUDO -> b.campoConteudo.mostrarErro(getString(resultado.mensagem))
                Campo.MOTIVO -> b.campoMotivo.mostrarErro(getString(resultado.mensagem))
                Campo.GERAL -> Toast.makeText(requireContext(), resultado.mensagem, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarGrupos() {
        b.grupoRealizada.isVisible = aula.realizada
        b.grupoDiario?.isVisible = aula.realizada // só existe no layout de tela larga
        b.campoMotivo.isVisible = !aula.realizada
    }

    private fun mostrarContador() {
        b.contador.text = getString(R.string.contador_presentes, aula.presentes, aula.alunos.size)
    }

    private companion object {
        val FORMATO_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, dd/MM", Locale.forLanguageTag("pt-BR"))
    }
}
