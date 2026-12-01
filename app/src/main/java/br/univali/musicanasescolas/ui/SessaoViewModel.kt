package br.univali.musicanasescolas.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import br.univali.musicanasescolas.data.model.Usuario
import br.univali.musicanasescolas.data.repository.Repositorio

/**
 * Quem está usando o app (F1). Compartilhado pela Activity e pelos Fragments (activityViewModels).
 * Guarda só o id no SavedStateHandle: sobrevive a girar a tela e ao Android encerrar o app em segundo plano.
 */
class SessaoViewModel(private val estado: SavedStateHandle) : ViewModel() {

    val usuario: Usuario? get() = estado.get<Int>(CHAVE)?.let { Repositorio.usuario(it) }

    val academicos: List<Usuario> get() = Repositorio.academicos()

    fun entrarComoAcademico(id: Int) { estado[CHAVE] = id }

    fun entrarComoCoordenador() { estado[CHAVE] = Repositorio.coordenador().id }

    fun sair() { estado.remove<Int>(CHAVE) }

    private companion object { const val CHAVE = "usuarioId" }
}
