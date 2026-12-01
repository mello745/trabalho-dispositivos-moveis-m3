package br.univali.musicanasescolas

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import br.univali.musicanasescolas.data.model.Perfil
import br.univali.musicanasescolas.databinding.ActivityMainBinding
import br.univali.musicanasescolas.ui.SessaoViewModel

/**
 * Activity única. Cada perfil tem o seu grafo de navegação e o seu menu na barra inferior,
 * então o acadêmico nem tem caminho para as telas do coordenador (F7, RN7).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val sessao: SessaoViewModel by viewModels()
    private val navController by lazy {
        (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Abas principais não mostram a seta de voltar.
        val abas = setOf(R.id.inicio, R.id.agenda, R.id.turmas, R.id.painel, R.id.cadastros, R.id.relatorio)
        binding.toolbar.setupWithNavController(navController, AppBarConfiguration(abas))
        binding.barraInferior.setupWithNavController(navController)
        // A barra de abas (embaixo, ou na lateral em telas largas) só aparece nas abas: nas telas internas sobra espaço.
        navController.addOnDestinationChangedListener { _, destino, _ ->
            binding.barraInferior.isVisible = destino.id in abas
        }
        binding.toolbar.setOnMenuItemClickListener {
            sessao.sair()
            abrirArea()
            true
        }
        abrirArea()
    }

    /** Mostra a área do perfil logado. Também é chamado ao girar a tela, e aí o Navigation restaura a pilha. */
    fun abrirArea() {
        val usuario = sessao.usuario
        val (grafo, menu) = when (usuario?.perfil) {
            null -> R.navigation.nav_perfil to null
            Perfil.ACADEMICO -> R.navigation.nav_academico to R.menu.menu_academico
            Perfil.COORDENADOR -> R.navigation.nav_coordenador to R.menu.menu_coordenador
        }
        binding.barraInferior.menu.clear()
        menu?.let { binding.barraInferior.inflateMenu(it) }
        binding.toolbar.isVisible = usuario != null
        binding.toolbar.subtitle = usuario?.nome
        navController.setGraph(grafo)
    }
}
