package com.metalref.app.ui.screens.threads

import androidx.lifecycle.ViewModel
import com.metalref.app.domain.thread.SpecialThreadCalculator
import com.metalref.app.domain.thread.SpecialThreadData
import com.metalref.app.domain.thread.ThreadCalculator
import com.metalref.app.domain.thread.ThreadResult
import com.metalref.app.domain.thread.ThreadStandardData
import com.metalref.app.domain.thread.UniversalThreadCalculator
import com.metalref.app.domain.thread.UniversalThreadResult
import com.metalref.app.domain.thread.UniversalThreadType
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
    CONICAL_K("МК — Коническая метрическая"),
    NPT("NPT — Коническая трубная"),
    BSPT("Rc — Коническая трубная BSPT"),
    API_DRILL("API / З — Буровая замковая"),
}

enum class ThreadMode(val label: String) {
    TABLES("📋  Резьбы"),
    CALCULATOR("🧮  Калькулятор"),
}

data class ThreadCalcUiState(
    val mode            : ThreadMode = ThreadMode.TABLES,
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
    // Конические K / NPT / BSPT
    val conicalK        : List<SpecialThreadData.ConicalSize> = SpecialThreadData.CONICAL_K,
    val npt             : List<SpecialThreadData.ConicalSize> = SpecialThreadData.NPT,
    val bspt            : List<SpecialThreadData.ConicalSize> = SpecialThreadData.BSPT,
    val selectedConicalK: String?        = null,
    val selectedNpt     : String?        = null,
    val selectedBspt    : String?        = null,
    // Буровые / замковые API
    val apiGroups       : List<SpecialThreadData.ApiGroup> = SpecialThreadData.API_GROUPS,
    val selectedApiGroup: String?        = null,
    val selectedApiSize : String?        = null,
    // Универсальный расчёт по формулам
    val universalType   : UniversalThreadType = UniversalThreadType.METRIC60,
    val universalDText  : String         = "10",
    val universalPText  : String         = "1.5",
    val universalDInch  : Boolean        = false,
    val universalPTpi   : Boolean        = false,
    // Результат
    val result          : ThreadResult?  = ThreadStandardData.METRIC[10.0]?.coarse?.let { ThreadCalculator.calcMetric(10.0, it) },
)

@HiltViewModel
class ThreadCalcViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(ThreadCalcUiState())
    val state: StateFlow<ThreadCalcUiState> = _state.asStateFlow()

    private fun universalResult(
        type: UniversalThreadType, dText: String, pText: String, dInch: Boolean, pTpi: Boolean,
    ): ThreadResult? {
        val dRaw = dText.trim().replace(',', '.').toDoubleOrNull() ?: return null
        val pRaw = pText.trim().replace(',', '.').toDoubleOrNull() ?: return null
        if (dRaw <= 0.0 || pRaw <= 0.0) return null
        val dMm = if (dInch) dRaw * 25.4 else dRaw
        val pMm = if (pTpi) 25.4 / pRaw else pRaw
        val u: UniversalThreadResult = UniversalThreadCalculator.calculate(type, dMm, pMm) ?: return null
        return ThreadCalculator.calcUniversal(u)
    }

    private fun recalcUniversal() {
        _state.update { s ->
            if (s.mode != ThreadMode.CALCULATOR) s
            else s.copy(
                result = universalResult(
                    s.universalType, s.universalDText, s.universalPText, s.universalDInch, s.universalPTpi
                )
            )
        }
    }

    private fun tableResult(s: ThreadCalcUiState): ThreadResult? = when (s.standard) {
        ThreadStandard.METRIC -> {
            val d = s.selectedDiam
            val p = s.selectedPitch
            if (d != null && p != null) ThreadCalculator.calcMetric(d, p) else null
        }
        ThreadStandard.UNC, ThreadStandard.UNF -> s.selectedInch?.let { ThreadCalculator.calcInch(it) }
        ThreadStandard.BSP -> s.selectedBsp?.let { ThreadCalculator.calcBsp(it) }
        ThreadStandard.TRAPEZOIDAL -> {
            val d = s.selectedTrapDiam
            val p = s.selectedTrapPitch
            if (d != null && p != null) ThreadCalculator.calcTrap(d, p) else null
        }
        ThreadStandard.CONICAL_K -> s.conicalK.firstOrNull { it.label == s.selectedConicalK }?.let { SpecialThreadCalculator.calcConicalK(it) }
        ThreadStandard.NPT -> s.npt.firstOrNull { it.label == s.selectedNpt }?.let { SpecialThreadCalculator.calcNpt(it) }
        ThreadStandard.BSPT -> s.bspt.firstOrNull { it.label == s.selectedBspt }?.let { SpecialThreadCalculator.calcBspt(it) }
        ThreadStandard.API_DRILL -> {
            val g = s.apiGroups.firstOrNull { it.key == s.selectedApiGroup }
            val size = g?.sizes?.firstOrNull { it.label == s.selectedApiSize }
            if (g != null && size != null) SpecialThreadCalculator.calcApi(g, size) else null
        }
    }

    fun setMode(mode: ThreadMode) {
        _state.update { s ->
            val res = if (mode == ThreadMode.CALCULATOR) {
                universalResult(s.universalType, s.universalDText, s.universalPText, s.universalDInch, s.universalPTpi)
            } else tableResult(s)
            s.copy(mode = mode, result = res)
        }
    }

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
            ThreadStandard.CONICAL_K -> base.conicalK.firstOrNull().let { s ->
                base.copy(selectedConicalK = s?.label, result = s?.let { SpecialThreadCalculator.calcConicalK(it) })
            }
            ThreadStandard.NPT -> base.npt.firstOrNull().let { s ->
                base.copy(selectedNpt = s?.label, result = s?.let { SpecialThreadCalculator.calcNpt(it) })
            }
            ThreadStandard.BSPT -> base.bspt.firstOrNull().let { s ->
                base.copy(selectedBspt = s?.label, result = s?.let { SpecialThreadCalculator.calcBspt(it) })
            }
            ThreadStandard.API_DRILL -> {
                val g = base.apiGroups.firstOrNull()
                val s = g?.sizes?.firstOrNull()
                base.copy(
                    selectedApiGroup = g?.key, selectedApiSize = s?.label,
                    result = if (g != null && s != null) SpecialThreadCalculator.calcApi(g, s) else null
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

    fun selectConicalK(label: String) {
        val s = _state.value.conicalK.firstOrNull { it.label == label } ?: return
        _state.update { it.copy(selectedConicalK = label, result = SpecialThreadCalculator.calcConicalK(s)) }
    }

    fun selectNpt(label: String) {
        val s = _state.value.npt.firstOrNull { it.label == label } ?: return
        _state.update { it.copy(selectedNpt = label, result = SpecialThreadCalculator.calcNpt(s)) }
    }

    fun selectBspt(label: String) {
        val s = _state.value.bspt.firstOrNull { it.label == label } ?: return
        _state.update { it.copy(selectedBspt = label, result = SpecialThreadCalculator.calcBspt(s)) }
    }

    fun selectApiGroup(key: String) {
        val g = _state.value.apiGroups.firstOrNull { it.key == key } ?: return
        val s = g.sizes.firstOrNull()
        _state.update {
            it.copy(
                selectedApiGroup = key,
                selectedApiSize = s?.label,
                result = if (s != null) SpecialThreadCalculator.calcApi(g, s) else null
            )
        }
    }

    fun selectApiSize(label: String) {
        val s = _state.value
        val g = s.apiGroups.firstOrNull { it.key == s.selectedApiGroup } ?: return
        val size = g.sizes.firstOrNull { it.label == label } ?: return
        _state.update { it.copy(selectedApiSize = label, result = SpecialThreadCalculator.calcApi(g, size)) }
    }

    fun selectUniversalType(t: UniversalThreadType) {
        _state.update { it.copy(universalType = t) }
        recalcUniversal()
    }

    fun setUniversalD(text: String) {
        _state.update { it.copy(universalDText = text) }
        recalcUniversal()
    }

    fun setUniversalP(text: String) {
        _state.update { it.copy(universalPText = text) }
        recalcUniversal()
    }

    fun setUniversalDInch(v: Boolean) {
        _state.update { it.copy(universalDInch = v) }
        recalcUniversal()
    }

    fun setUniversalPTpi(v: Boolean) {
        _state.update { it.copy(universalPTpi = v) }
        recalcUniversal()
    }

    private fun calcMetric(d: Double, p: Double) {
        _state.update { it.copy(result = ThreadCalculator.calcMetric(d, p)) }
    }
}
