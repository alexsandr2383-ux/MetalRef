package com.metalref.app.domain.search

import com.metalref.app.domain.inserts.CarbideReference
import com.metalref.app.domain.inserts.InsertReference
import com.metalref.app.domain.steel.SteelReference
import com.metalref.app.domain.thread.ThreadReference
import com.metalref.app.ui.navigation.Screen

data class SearchHit(
    val category: String,
    val title: String,
    val subtitle: String,
    val route: String,
)

data class SectionRef(
    val title: String,
    val subtitle: String,
    val keywords: String,
    val route: String,
)

/** Сквозной поиск по разделам и справочникам MetalRef. */
object AppSearch {

    val SECTIONS: List<SectionRef> = listOf(
        SectionRef("Резьбы", "Метрические, дюймовые, трубные, трапецеидальные",
            "резьба болт гайка шаг сверло гост iso 965 метрическая дюймовая трубная трапецеидальная коническая буровая",
            Screen.ThreadCalc.route),
        SectionRef("Делительная головка (УДГ)", "Простое, угловое и дифференциальное деление",
            "удг делительная головка 1:40 простое угловое дифференциальное деление",
            Screen.DividingHead.route),
        SectionRef("Допуски и посадки", "ISO 286 / ГОСТ 25346, предпочтительные посадки",
            "допуск посадка зазор натяг iso 286 гост 25346 вал отверстие it6 it7",
            Screen.Tolerances.route),
        SectionRef("ISO 1101 / ГОСТ 2.308", "Геометрические допуски: форма, ориентация, расположение",
            "iso 1101 гост 2.308 форма расположение биение плоскостность перпендикулярность соосность база",
            Screen.Tolerances.route),
        SectionRef("Режимы резания", "Точение, фрезеровка, сверление, шероховатость",
            "режимы резания скорость обороты подача мощность сверление зенкерование развёртывание шероховатость ra",
            Screen.Cutting.route),
        SectionRef("Шлифование", "Скорость круга и частота ЧП, профили станков",
            "шлифование круг скорость частота чп преобразователь частоты шпиндель 3г71 3г71м 3л722 абразивный износ",
            Screen.Grinding.route),
        SectionRef("Сменные пластины", "Марки, размеры, сплавы, стружколомы",
            "пластины cnmg wnmg dcmt knux mgmn сплавы iso 513 стружколомы твёрдый сплав",
            Screen.Inserts.route),
        SectionRef("Вес проката", "Геометрия и сортамент ГОСТ",
            "вес масса прокат двутавр швеллер уголок труба сортамент гост",
            Screen.Weight.route),
        SectionRef("Марки сталей", "ГОСТ ↔ DIN ↔ AISI",
            "стали марки гост din aisi аналоги",
            Screen.Steels.route),
        SectionRef("Конвертер", "Единицы, твёрдость, шероховатость",
            "конвертер единицы мм дюйм давление температура твёрдость hrc hb hv ra rz шероховатость",
            Screen.Converter.route),
        SectionRef("Избранное", "Сохранённые расчёты и параметры",
            "избранное сохранённые записи",
            Screen.Favorites.route),
        SectionRef("Связь и отзывы", "Группы MAX и Telegram",
            "связь отзывы max telegram автор",
            Screen.Feedback.route),
    )

    private fun plural(n: Int, one: String, few: String, many: String): String {
        val m10 = n % 10
        val m100 = n % 100
        return "$n " + when {
            m10 == 1 && m100 != 11 -> one
            m10 in 2..4 && m100 !in 12..14 -> few
            else -> many
        }
    }

    fun searchSections(query: String): List<SectionRef> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return SECTIONS
        return SECTIONS.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) ||
                it.keywords.lowercase().contains(q)
        }
    }

    fun searchAll(query: String): List<SearchHit> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val out = mutableListOf<SearchHit>()

        searchSections(q).take(6).forEach {
            out.add(SearchHit("Разделы", it.title, it.subtitle, it.route))
        }

        // Справочник резьб
        ThreadReference.ENTRIES.filter { e ->
            e.name.lowercase().contains(q) || e.standard.lowercase().contains(q) ||
                e.description.lowercase().contains(q)
        }.take(6).forEach { e ->
            out.add(SearchHit("Резьбы", e.name, e.standard, Screen.ThreadCalc.route))
        }

        // Пластины: по буквенной марке группируем, по размеру/державке — конкретные коды
        val insMatches = InsertReference.search(q)
        if (insMatches.isNotEmpty()) {
            if (q.any { it.isDigit() } || q.contains(" ")) {
                insMatches.take(10).forEach { ins ->
                    out.add(SearchHit("Пластины", ins.code, "${ins.shapeName} · ${ins.kind} · R${ins.noseRadiusMm}", Screen.Inserts.route))
                }
            } else {
                insMatches.groupBy { InsertReference.seriesOf(it.code) }.forEach { (series, list) ->
                    if (out.count { it.category == "Пластины" } < 10) {
                        out.add(
                            SearchHit(
                                "Пластины", series,
                                plural(list.size, "вариант", "варианта", "вариантов") + " · ${list.first().shapeName}",
                                Screen.Inserts.route
                            )
                        )
                    }
                }
            }
        }

        // Стали
        SteelReference.search(q).take(8).forEach { s ->
            out.add(SearchHit("Стали", "${s.gost} — ${s.din}", "${s.aisi} · ${s.note}", Screen.Steels.route))
        }

        // Твёрдые сплавы и стружколомы
        CarbideReference.searchIso(q).take(6).forEach { g ->
            out.add(SearchHit("Сплавы ISO 513", "${g.code} — ${g.title}", g.materials, Screen.Inserts.route))
        }
        CarbideReference.searchGost(q).take(6).forEach { g ->
            out.add(SearchHit("Марки ГОСТ 3882", g.mark, "${g.family} · ${g.application}", Screen.Inserts.route))
        }
        CarbideReference.searchChipbreakers(q).take(6).forEach { c ->
            out.add(SearchHit("Стружколомы", c.code, "${c.task} · ${c.title}", Screen.Inserts.route))
        }

        return out
    }
}
