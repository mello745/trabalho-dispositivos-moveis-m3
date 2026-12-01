package br.univali.musicanasescolas.ui.perfil

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import br.univali.musicanasescolas.MainActivity
import br.univali.musicanasescolas.R
import br.univali.musicanasescolas.ui.SessaoViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Lista dos acadêmicos dos dados de exemplo. Um toque escolhe e entra (meta de 3 toques até a chamada).
class EscolherAcademicoDialog : DialogFragment() {

    private val sessao: SessaoViewModel by activityViewModels()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val academicos = sessao.academicos
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.escolher_academico)
            .setItems(academicos.map { it.nome }.toTypedArray()) { _, posicao ->
                sessao.entrarComoAcademico(academicos[posicao].id)
                (requireActivity() as MainActivity).abrirArea()
            }
            .setNegativeButton(R.string.cancelar, null)
            .create()
    }
}
