package com.metalref.app.ui.screens.threads

import androidx.lifecycle.ViewModel
import com.metalref.app.domain.thread.ThreadCalculator
import com.metalref.app.domain.thread.ThreadResult
import com.metalref.app.domain.thread.ThreadStandardData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class ThreadStandard(val label: String) {
    METRIC("М — Метрическая"),
    UNC("UNC — Дюймовая крупная"),
    UNF("UNF — Дюймовая мелкая"),
    BSP("G — Трубная цилиндрическая"),
    TRAPEZOIDAL("Tr — Трапецеидальная"),
}

data class ThreadCalcUiState(
    val standard        : ThreadStandard = ThreadStandard.METRIC,
    // Метрическая
    val metricDiams     : List<Double>   = ThreadStandardData.METRIC.keys.toList(),
    val selectedDiam    : Double?        = 10.0,
    val pitches         : List<Double>   = ThreadStandardData.METRIC[10.0]?.pitches ?: emptyList(),
    val selectedPitch   : Double?        = ThreadStandardData.METRIC[10.0]?.coarse,
    // Дюймовая
    val uncThreads      : List<ThreadStandardData.InchThread> = ThreadStandardData.UNC,
    val unfThreads      : List<ThreadStandardData.InchThread> = ThreadStandardData.UNF,
    val selectedInch    : ThreadStandardData.InchThread? = null,
    // Трубная
    val bspThreads      : List<ThreadStandardData.PipeThread> = ThreadStandardData.BSP,
    val selectedBsp     : ThreadStandardData.PipeThread? = null,
    // Трапецеидальная
    val trapDiams       : List<Double>   = ThreadStandardData.TRAP.keys.toList(),
    val selectedTrapDiam: Double?        = null,
    val trapPitches     : List<Double>   = emptyList(),
    val selectedTrapPitch: Double?       = null,
    // Результат
    val result          : ThreadResult?  = ThreadStandardData.METRIC[10.0]?.coarse?.let { ThreadCalculator.calcMetric(10.0, it) },
)

@HiltViewModel
class ThreadCalcViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(ThreadCalcUiState())
    val state: StateFlow<ThreadCalcUiState> = _state.asStateFlow()

    fun selectStandard(std: ThreadStandard) {
        val base = ThreadCalcUiState(standard = std)
        _state.value = when (std) {
            ThreadStandard.METRIC -> {
                val d = 10.0
                val row = ThreadStandardData.METRIC[d]
                val p = row?.coarse ?: row?.pitches?.firstOrNull()
                base.copy(
                    selectedDiam = d, pitches = row?.pitches ?: emptyList(), selectedPitch = p,
                    result = if (p != null) ThreadCalculator.calcMetric(d, p) else null
                )
            }
            ThreadStandard.UNC -> base.uncThreads.firstOrNull().let { t ->
                base.copy(selectedInch = t, result = t?.let { ThreadCalculator.calcInch(it) })
            }
            ThreadStandard.UNF -> base.unfThreads.firstOrNull().let { t ->
                base.copy(selectedInch = t, result = t?.let { ThreadCalculator.calcInch(it) })
            }
            ThreadStandard.BSP -> base.bspThreads.firstOrNull().let { t ->
                base.copy(selectedBsp = t, result = t?.let { ThreadCalculator.calcBsp(it) })
            }
            ThreadStandard.TRAPEZOIDAL -> {
                val d = base.trapDiams.firstOrNull()
                val pitches = d?.let { ThreadStandardData.TRAP[it] } ?: emptyList()
                val p = pitches.firstOrNull()
                base.copy(
                    selectedTrapDiam = d, trapPitches = pitches, selectedTrapPitch = p,
                    result = if (d != null && p != null) ThreadCalculator.calcTrap(d, p) else null
                )
            }
        }
    }

    fun selectMetricDiam(d: Double) {
        val row = ThreadStandardData.METRIC[d]
        val pitches = row?.pitches ?: emptyList()
        val coarse  = row?.coarse ?: pitches.firstOrNull()
        _state.update { it.copy(selectedDiam = d, pitches = pitches, selectedPitch = coarse) }
        coarse?.let { calcMetric(d, it) }
    }

    fun selectMetricPitch(p: Double) {
        val d = _state.value.selectedDiam ?: return
        _state.update { it.copy(selectedPitch = p) }
        calcMetric(d, p)
    }

    fun selectTrapDiam(d: Double) {
        val pitches = ThreadStandardData.TRAP[d] ?: emptyList()
        val p = pitches.firstOrNull()
        _state.update { it.copy(selectedTrapDiam = d, trapPitches = pitches, selectedTrapPitch = p) }
        p?.let { pitch -> _state.update { it.copy(result = ThreadCalculator.calcTrap(d, pitch)) } }
    }

    fun selectTrapPitch(p: Double) {
        val d = _state.value.selectedTrapDiam ?: return
        _state.update { it.copy(selectedTrapPitch = p) }
        _state.update { it.copy(result = ThreadCalculator.calcTrap(d, p)) }
    }

    fun selectInchThread(t: ThreadStandardData.InchThread) {
        _state.update { it.copy(selectedInch = t, result = ThreadCalculator.calcInch(t)) }
    }

    fun selectBspThread(t: ThreadStandardData.PipeThread) {
        _state.update { it.copy(selectedBsp = t, result = ThreadCalculator.calcBsp(t)) }
    }

    private fun calcMetric(d: Double, p: Double) {
        _state.update { it.copy(result = ThreadCalculator.calcMetric(d, p)) }
    }
}
