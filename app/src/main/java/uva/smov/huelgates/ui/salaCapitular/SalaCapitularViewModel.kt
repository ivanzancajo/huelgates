package uva.smov.huelgates.ui.salaCapitular

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.ui.GameViewModel

// Se añade gameViewModel al constructor para poder aplicar penalizaciones.
class SalaCapitularViewModel(private val gameViewModel: GameViewModel) : ViewModel() {

    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    /**
     * Evalúa qué pista mostrar.
     */
    fun checkHints() {
        // 1. Comprobar estado de la Gema Roja (¿La tiene o ya la puso?)
        val hasRedGem = gameViewModel.hasItem("GEMA_ROJA")
        val consumedRedGem = gameViewModel.hasConsumedItem("GEMA_ROJA")
        val isRedGemFound = hasRedGem || consumedRedGem

        // 2. Comprobar estado de la Llave (¿La tiene o ya la usó?)
        val hasKey = gameViewModel.hasItem("LLAVE")
        val consumedKey = gameViewModel.hasConsumedItem("LLAVE")
        val isKeyFound = hasKey || consumedKey

        // LÓGICA DE PISTAS:
        // - Si NO ha encontrado la llave -> Debe buscarla primero.
        // - Si YA tiene la llave pero NO la gema roja -> Debe centrarse en los armarios.
        // - Si tiene ambas -> Ha terminado esta sala.

        val text = when {
            // Prioridad 1: La pista de las sillas (llave) no debe desaparecer hasta conseguir la llave.
            !isKeyFound -> "Mira bien en los asientos de la sala..."

            // Prioridad 2: Si ya tiene la llave, buscar la gema en los armarios.
            !isRedGemFound -> "Revisa bien en los armarios"

            // Si tiene ambas cosas, no hay más pistas.
            else -> ""
        }

        _hintText.value = text
    }

    /**
     * Se llama cuando el usuario pulsa el botón de pista.
     * Esta función notifica al GameViewModel para que aplique la penalización.
     */
    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }
}

/**
 * Factory necesaria para crear una instancia de SalaCapitularViewModel,
 * pasándole el GameViewModel como parámetro en su constructor.
 */
class SalaCapitularViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalaCapitularViewModel::class.java)) {
            return SalaCapitularViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
