package com.metalref.app.domain.thread

/**
 * Справочник по видам резьб (аналог раздела «Справочник» в HTML-версии).
 */
object ThreadReference {

    data class Link(val title: String, val url: String)

    data class Entry(
        val name: String,
        val icon: String,
        val standard: String,
        val description: String,
        val links: List<Link>,
    )

    val ENTRIES: List<Entry> = listOf(
        Entry(
            "Метрическая резьба", "⚙",
            "ГОСТ 24705-2004 · ISO 724",
            "Профиль — равносторонний треугольник с углом 60°. Основной тип резьбы для крепежа во всём мире. Обозначение: M10 × 1.5",
            listOf(
                Link("ГОСТ 24705 — текст", "https://vsegost.com/Catalog/39/3907.shtml"),
                Link("Метрическая резьба — описание", "https://studref.com/545943/prochie/metricheskaya_rezba"),
                Link("Размеры M1–M48", "https://detalmach.ru/spravka428.html")
            )
        ),
        Entry(
            "Дюймовая UNC/UNF", "🔩",
            "ASME B1.1 · ISO 898",
            "Угол профиля 60°. UNC — крупный шаг (Unified National Coarse), UNF — мелкий (Fine). Широко применяется в США, Канаде, Великобритании.",
            listOf(
                Link("Описание UNC/UNF", "https://detalmach.ru/spravka429.html"),
                Link("Таблица размеров UNC", "https://detalmach.ru/spravka430.html"),
                Link("ГОСТ Р 56601 (дюймовые)", "https://docs.cntd.ru/document/1200118694")
            )
        ),
        Entry(
            "Трубная цилиндрическая G", "🚿",
            "ГОСТ 6357-81 · ISO 228",
            "Угол профиля 55° (Whitworth). Применяется для трубных соединений. Обозначение: G 1/2\". Герметичность обеспечивается уплотнителем.",
            listOf(
                Link("ГОСТ 6357 — текст", "https://vsegost.com/Catalog/23/23058.shtml"),
                Link("Профиль и размеры G", "https://detalmach.ru/spravka696.html"),
                Link("Трубная резьба — обзор", "https://studref.com/545945/prochie/trubnaya_rezba")
            )
        ),
        Entry(
            "Трапецеидальная Tr", "📐",
            "ГОСТ 9484-81 · ISO 2904",
            "Профиль — трапеция с углом 30°. Применяется в ходовых парах (ходовые винты станков, домкраты, прессы). Обозначение: Tr 20×4.",
            listOf(
                Link("ГОСТ 9484 — текст", "https://vsegost.com/Catalog/22/22279.shtml"),
                Link("Описание и размеры Tr", "https://detalmach.ru/spravka701.html"),
                Link("Трапецеидальная резьба", "https://studref.com/524832/tehnika/rezba_trapetseidalnaya_gost_9484")
            )
        ),
        Entry(
            "Коническая метрическая К", "🔺",
            "ГОСТ 25229-82",
            "Конусность 1:16. Применяется для конических соединений в гидравлике и пневматике. Самоуплотнение за счёт конуса. Обозначение: МК20×1,5.",
            listOf(
                Link("ГОСТ 25229 — текст", "https://vsegost.com/Catalog/52/52024.shtml"),
                Link("Коническая метрическая К", "https://detalmach.ru/spravka698.html")
            )
        ),
        Entry(
            "Коническая трубная NPT", "🔺",
            "ANSI/ASME B1.20.1",
            "Американская коническая трубная резьба. Конусность 1:16. Обеспечивает герметичность без дополнительного уплотнителя. Угол профиля 60°.",
            listOf(
                Link("NPT — размеры и описание", "https://detalmach.ru/spravka441.html"),
                Link("Коническая трубная резьба", "https://detalmach.ru/spravka700.html")
            )
        ),
        Entry(
            "BSPT / Rc", "🔺",
            "ISO 7-1 · ГОСТ 6111",
            "Британская коническая трубная резьба. Конусность 1:16, угол профиля 55° (Whitworth). Обозначение: Rc 1/2\".",
            listOf(
                Link("ГОСТ 6111 — текст", "https://vsegost.com/Catalog/22/22081.shtml"),
                Link("Коническая трубная ГОСТ 6211", "https://studref.com/524831/tehnika/rezba_trubnaya_konicheskaya_gost_6211")
            )
        ),
        Entry(
            "Упорная резьба", "📐",
            "ГОСТ 10177-82 · ISO 10952",
            "Профиль — несимметричная трапеция: рабочая сторона под углом 3°, нерабочая — 30°. Применяется при больших односторонних нагрузках (домкраты, прессы). Обозначение: S 24×5.",
            listOf(
                Link("ГОСТ 10177 — текст", "https://vsegost.com/Catalog/30/30014.shtml"),
                Link("Упорная резьба — профиль", "https://studref.com/545947/prochie/upornaya_rezba"),
                Link("Упорная резьба (описание)", "https://detalmach.ru/spravka435.html")
            )
        ),
        Entry(
            "Резьба Уитворта BSW", "🚿",
            "BS 84 · ISO 226",
            "Исторически первая стандартизированная резьба. Угол профиля 55°. Применяется в старом британском оборудовании. Обозначение: 1/2\" BSW.",
            listOf(
                Link("BSW — размеры и шаги", "https://detalmach.ru/spravka431.html"),
                Link("Резьба Уитворта — обзор", "https://detalmach.ru/spravka441.html")
            )
        ),
        Entry(
            "Буровые / замковые (API)", "⛏",
            "API Spec 7-2",
            "Конические резьбы для бурильного инструмента: NC, REG, FH, PAC. Конусность 1:6. Угол профиля 60°. Обозначение: NC38, 3-1/2 REG.",
            listOf(
                Link("ГОСТ 27834 — текст", "https://docs.cntd.ru/document/1200027053"),
                Link("ГОСТ Р 50864 — замковые", "https://docs.cntd.ru/document/1200003785")
            )
        ),
        Entry(
            "Модульная резьба", "📐",
            "ГОСТ 10593-74",
            "Применяется в червячных передачах. Шаг определяется через модуль m: P = πm. Угол профиля 40°. Обозначение: m2 (модуль 2).",
            listOf(
                Link("ГОСТ 10593 — текст", "https://docs.cntd.ru/document/1200036124"),
                Link("Модульная и питчевая резьбы", "https://detalmach.ru/spravka437.html")
            )
        ),
        Entry(
            "Питчевая резьба", "📐",
            "ГОСТ 13518-68",
            "Применяется в червячных передачах (дюймовая система). Шаг через диаметральный питч Dp. Угол профиля 40°. Обозначение: DP 8.",
            listOf(
                Link("ГОСТ 13518 — текст", "https://docs.cntd.ru/document/1200036123"),
                Link("Питчевая резьба — размеры", "https://detalmach.ru/spravka438.html")
            )
        ),
        Entry(
            "Окулярная резьба", "⚙",
            "ГОСТ 5765-72",
            "Применяется в оптических приборах (микроскопы, фотообъективы). Угол профиля 60°. Стандартизированы основные размеры для оптики.",
            listOf(
                Link("ГОСТ 5765 — текст", "https://docs.cntd.ru/document/1200036120"),
                Link("Специальные резьбы оптики", "https://detalmach.ru/spravka441.html")
            )
        ),
        Entry(
            "Круглая резьба Rd", "⚙",
            "ГОСТ 13536-68",
            "Профиль — скруглённый треугольник. Применяется в пожарных кранах, осветительной арматуре (цоколи ламп). Обозначение: Rd 12×P2.54.",
            listOf(
                Link("ГОСТ 13536 — текст", "https://docs.cntd.ru/document/1200036122"),
                Link("Круглая резьба Rd", "https://studref.com/545948/prochie/kruglaya_rezba")
            )
        )
    )
}
