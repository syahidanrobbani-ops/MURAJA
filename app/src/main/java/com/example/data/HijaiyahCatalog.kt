package com.example.data

import com.example.model.HijaiyahLetter

object HijaiyahCatalog {
    val letters: List<HijaiyahLetter> = listOf(
        HijaiyahLetter(
            id = "alif",
            arabic = "أ",
            name = "Alif / Hamzah",
            phonetic = "A",
            speakTextAr = "أَلِف",
            makhrajGroup = "Al-Halq (Pangkal Tenggorokan)",
            articulationPoint = "Aqsha Al-Halq — dasar tenggorokan terdalam (pita suara).",
            sifatHuruf = "Jahr, Syiddah, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Syaikh Aiman Suwaid menekankan: pitanya dirapatkan lalu dilepas lembut tanpa tercekik (tidak terlalu keras/qalqalah)."
        ),
        HijaiyahLetter(
            id = "ba",
            arabic = "ب",
            name = "Ba'",
            phonetic = "Ba",
            speakTextAr = "بَاء",
            makhrajGroup = "Asy-Syafatan (Kedua Bibir)",
            articulationPoint = "Pertemuan bibir atas dan bibir bawah secara rapat (bagian dalam bibir).",
            sifatHuruf = "Jahr, Syiddah, Istifal, Infitah, Idzlaq, Qalqalah",
            aimanSuwaidTip = "Rapatkan kedua bibir dengan mantap tanpa menggembungkan pipi; saat sukun pantulkan (Qalqalah)."
        ),
        HijaiyahLetter(
            id = "ta",
            arabic = "ت",
            name = "Ta'",
            phonetic = "Ta",
            speakTextAr = "تَاء",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah menyentuh pangkal gigi seri atas bagian dalam.",
            sifatHuruf = "Hams, Syiddah, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Syaikh Aiman mengingatkan: jangan keluar desisan 'c' berlebihan; lepaskan sedikit hembusan nafas (Hams) secara halus."
        ),
        HijaiyahLetter(
            id = "tsa",
            arabic = "ث",
            name = "Tsa'",
            phonetic = "Tsa",
            speakTextAr = "ثَاء",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah menyentuh ujung (pinggir) gigi seri atas.",
            sifatHuruf = "Hams, Rakhawah, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Keluarkan sedikit ujung lidah hingga menyentuh ujung gigi seri atas, alirkan suara dan nafas dengan lembut."
        ),
        HijaiyahLetter(
            id = "jim",
            arabic = "ج",
            name = "Jim",
            phonetic = "Ja",
            speakTextAr = "جِيم",
            makhrajGroup = "Al-Lisan (Tengah Lidah)",
            articulationPoint = "Wasath Al-Lisan — tengah lidah menempel rapat ke langit-langit atas.",
            sifatHuruf = "Jahr, Syiddah, Istifal, Infitah, Ishmat, Qalqalah",
            aimanSuwaidTip = "Syaikh Aiman Suwaid menegaskan: Jim yang benar tertutup rapat di tengah lidah (tidak berdesis seperti 'zh' atau 'sy')."
        ),
        HijaiyahLetter(
            id = "ha",
            arabic = "ح",
            name = "Ha'",
            phonetic = "Ha",
            speakTextAr = "حَاء",
            makhrajGroup = "Al-Halq (Tengah Tenggorokan)",
            articulationPoint = "Wasath Al-Halq — katup epiglotis di tengah tenggorokan.",
            sifatHuruf = "Hams, Rakhawah, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Alirkan nafas bersih dari tengah tenggorokan seperti mengembus kaca, tanpa serak kasar (bukan Kho')."
        ),
        HijaiyahLetter(
            id = "kho",
            arabic = "خ",
            name = "Kho'",
            phonetic = "Kho",
            speakTextAr = "خَاء",
            makhrajGroup = "Al-Halq (Ujung Tenggorokan)",
            articulationPoint = "Adna Al-Halq — bagian atas tenggorokan dekat akar lidah & anak tekak.",
            sifatHuruf = "Hams, Rakhawah, Isti'la, Infitah, Ishmat",
            aimanSuwaidTip = "Pangkal lidah terangkat (Tafkhim/tebal) tanpa menggetarkan anak tekak secara berlebihan."
        ),
        HijaiyahLetter(
            id = "dal",
            arabic = "د",
            name = "Dal",
            phonetic = "Da",
            speakTextAr = "دَال",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah menyentuh pangkal gigi seri atas bagian dalam.",
            sifatHuruf = "Jahr, Syiddah, Istifal, Infitah, Ishmat, Qalqalah",
            aimanSuwaidTip = "Sama makhrajnya dengan Ta', tetapi pita suara bergetar penuh (Jahr) tanpa hembusan nafas."
        ),
        HijaiyahLetter(
            id = "dzal",
            arabic = "ذ",
            name = "Dzal",
            phonetic = "Dza",
            speakTextAr = "ذَال",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah menyentuh ujung gigi seri atas.",
            sifatHuruf = "Jahr, Rakhawah, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Pastikan ujung lidah di ujung gigi seri atas agar tidak tertukar dengan bunyi 'Zay' yang berdesir."
        ),
        HijaiyahLetter(
            id = "ra",
            arabic = "ر",
            name = "Ra'",
            phonetic = "Ro",
            speakTextAr = "رَاء",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Punggung ujung lidah menyentuh gusi gigi seri atas dengan celah kecil.",
            sifatHuruf = "Jahr, Tawassuth, Istifal/Tafkhim, Inhiraf, Takrir",
            aimanSuwaidTip = "Syaikh Aiman memperingatkan: cegah getaran lidah berulang-ulang (Takrir berlebih); cukup satu getaran lembut."
        ),
        HijaiyahLetter(
            id = "zay",
            arabic = "ز",
            name = "Zay",
            phonetic = "Za",
            speakTextAr = "زَاي",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah mendekati dinding dalam gigi seri bawah.",
            sifatHuruf = "Jahr, Rakhawah, Istifal, Infitah, Shafir",
            aimanSuwaidTip = "Suara mengalir dengan desiran tajam (Shafir) melewati celah antara gigi seri atas dan bawah."
        ),
        HijaiyahLetter(
            id = "sin",
            arabic = "س",
            name = "Sin",
            phonetic = "Sa",
            speakTextAr = "سِين",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah sejajar gigi seri bawah dengan nafas mengalir ringan.",
            sifatHuruf = "Hams, Rakhawah, Istifal, Infitah, Shafir",
            aimanSuwaidTip = "Tipiskan bunyi (Tarqiq) dan hindari memonyongkan bibir saat mengucapkannya."
        ),
        HijaiyahLetter(
            id = "syin",
            arabic = "ش",
            name = "Syin",
            phonetic = "Sya",
            speakTextAr = "شِين",
            makhrajGroup = "Al-Lisan (Tengah Lidah)",
            articulationPoint = "Tengah lidah terangkat ke langit-langit atas tanpa menutup penuh.",
            sifatHuruf = "Hams, Rakhawah, Istifal, Infitah, Tafasysyi",
            aimanSuwaidTip = "Sebarkan hembusan angin di rongga mulut (Tafasysyi) dengan bibir tetap netral tidak monyong."
        ),
        HijaiyahLetter(
            id = "shod",
            arabic = "ص",
            name = "Shod",
            phonetic = "Sho",
            speakTextAr = "صَاد",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah di gigi seri bawah dengan pangkal lidah terangkat tinggi.",
            sifatHuruf = "Hams, Rakhawah, Isti'la, Ithbaq, Shafir",
            aimanSuwaidTip = "Seperti Sin tetapi pangkal lidah terangkat dan langit-langit penuh suara tebal (Ithbaq), tanpa memonyongkan bibir."
        ),
        HijaiyahLetter(
            id = "dhod",
            arabic = "ض",
            name = "Dhod",
            phonetic = "Dho",
            speakTextAr = "ضَاد",
            makhrajGroup = "Al-Lisan (Tepi Lidah)",
            articulationPoint = "Hafah Al-Lisan — tepi lidah kiri/kanan (atau keduanya) menekan gigi geraham atas.",
            sifatHuruf = "Jahr, Rakhawah, Isti'la, Ithbaq, Istithalah",
            aimanSuwaidTip = "Menurut Syaikh Aiman Suwaid: tekan tepi lidah ke geraham atas, alirkan suara memanjang ke depan (Istithalah) — jangan terdengar seperti Dal atau Dzo!"
        ),
        HijaiyahLetter(
            id = "tho",
            arabic = "ط",
            name = "Tho'",
            phonetic = "Tho",
            speakTextAr = "طَاء",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah menekan pangkal gigi seri atas + pangkal lidah terangkat.",
            sifatHuruf = "Jahr, Syiddah, Isti'la, Ithbaq, Qalqalah",
            aimanSuwaidTip = "Huruf paling tebal! Tahan tekanan kuat tanpa keluar nafas, pantulkan jelas (Qalqalah) saat sukun."
        ),
        HijaiyahLetter(
            id = "zho",
            arabic = "ظ",
            name = "Zho'",
            phonetic = "Zho",
            speakTextAr = "ظَاء",
            makhrajGroup = "Al-Lisan (Ujung Lidah)",
            articulationPoint = "Ujung lidah menyentuh ujung gigi seri atas + pangkal lidah terangkat.",
            sifatHuruf = "Jahr, Rakhawah, Isti'la, Ithbaq, Ishmat",
            aimanSuwaidTip = "Posisi ujung lidah sama dengan Dzal, namun suara menggemuk/tebal di langit-langit atas."
        ),
        HijaiyahLetter(
            id = "ain",
            arabic = "ع",
            name = "'Ain",
            phonetic = "'A",
            speakTextAr = "عَيْن",
            makhrajGroup = "Al-Halq (Tengah Tenggorokan)",
            articulationPoint = "Wasath Al-Halq — penyempitan katup epiglotis di tengah tenggorokan.",
            sifatHuruf = "Jahr, Tawassuth, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Syaikh Aiman menjelaskan: suara mengalir sedang (Tawassuth) dari tengah tenggorokan, tidak terputus seperti Hamzah dan tidak masuk hidung."
        ),
        HijaiyahLetter(
            id = "ghain",
            arabic = "غ",
            name = "Ghain",
            phonetic = "Gho",
            speakTextAr = "غَيْن",
            makhrajGroup = "Al-Halq (Ujung Tenggorokan)",
            articulationPoint = "Adna Al-Halq — akar lidah mendekati anak tekak di atas tenggorokan.",
            sifatHuruf = "Jahr, Rakhawah, Isti'la, Infitah, Ishmat",
            aimanSuwaidTip = "Suara mengalir lembut bergetar di atas tenggorokan; hindari bunyi 'G' keras ala bahasa Indonesia."
        ),
        HijaiyahLetter(
            id = "fa",
            arabic = "ف",
            name = "Fa'",
            phonetic = "Fa",
            speakTextAr = "فَاء",
            makhrajGroup = "Asy-Syafatan (Bibir)",
            articulationPoint = "Ujung gigi seri atas menyentuh bagian dalam bibir bawah.",
            sifatHuruf = "Hams, Rakhawah, Istifal, Infitah, Idzlaq",
            aimanSuwaidTip = "Tempelkan ujung gigi seri atas ke perut bibir bawah secara ringan agar udara mengalir lancar."
        ),
        HijaiyahLetter(
            id = "qaf",
            arabic = "ق",
            name = "Qaf",
            phonetic = "Qo",
            speakTextAr = "قَاف",
            makhrajGroup = "Al-Lisan (Pangkal Lidah)",
            articulationPoint = "Aqsha Al-Lisan — pangkal lidah terangkat menempel langit-langit lunak.",
            sifatHuruf = "Jahr, Syiddah, Isti'la, Infitah, Qalqalah",
            aimanSuwaidTip = "Tebalkan pangkal lidah tanpa mengeluarkan nafas; berbeda dengan Kaf yang lebih ke depan dan berhembus."
        ),
        HijaiyahLetter(
            id = "kaf",
            arabic = "ك",
            name = "Kaf",
            phonetic = "Ka",
            speakTextAr = "كَاف",
            makhrajGroup = "Al-Lisan (Pangkal Lidah)",
            articulationPoint = "Pangkal lidah sedikit lebih ke depan dari Qaf, menempel langit-langit keras/lunak.",
            sifatHuruf = "Hams, Syiddah, Istifal, Infitah, Ishmat",
            aimanSuwaidTip = "Tutup dulu aliran suara (Syiddah) lalu lepaskan nafas halus (Hams) saat sukun/berharakat."
        ),
        HijaiyahLetter(
            id = "lam",
            arabic = "ل",
            name = "Lam",
            phonetic = "La",
            speakTextAr = "لَام",
            makhrajGroup = "Al-Lisan (Tepi Ujung Lidah)",
            articulationPoint = "Tepi depan lidah menyentuh gusi gigi seri hingga gigi taring atas.",
            sifatHuruf = "Jahr, Tawassuth, Istifal, Infitah, Idzlaq, Inhiraf",
            aimanSuwaidTip = "Suara berbelok keluar melalui sisi lidah (Inhiraf). Tipiskan kecuali pada lafaz Allah setelah fathah/dhommah."
        ),
        HijaiyahLetter(
            id = "mim",
            arabic = "م",
            name = "Mim",
            phonetic = "Ma",
            speakTextAr = "مِيم",
            makhrajGroup = "Asy-Syafatan (Kedua Bibir) + Ghunnah",
            articulationPoint = "Kedua bibir merapat lembut disertai dengung dari rongga hidung (Al-Khaisyum).",
            sifatHuruf = "Jahr, Tawassuth, Istifal, Infitah, Idzlaq, Ghunnah",
            aimanSuwaidTip = "Tutup bibir secara alami tanpa menekan keras, rasakan dengung lembut di pangkal hidung."
        ),
        HijaiyahLetter(
            id = "nun",
            arabic = "ن",
            name = "Nun",
            phonetic = "Na",
            speakTextAr = "نُون",
            makhrajGroup = "Al-Lisan (Ujung Lidah) + Ghunnah",
            articulationPoint = "Ujung lidah menyentuh gusi gigi seri atas disertai dengung dari Al-Khaisyum.",
            sifatHuruf = "Jahr, Tawassuth, Istifal, Infitah, Idzlaq, Ghunnah",
            aimanSuwaidTip = "Syaikh Aiman menjelaskan Nun memiliki dua bagian: sentuhan lidah dan dengung hidung."
        ),
        HijaiyahLetter(
            id = "waw",
            arabic = "و",
            name = "Waw",
            phonetic = "Wa",
            speakTextAr = "وَاو",
            makhrajGroup = "Asy-Syafatan (Kedua Bibir)",
            articulationPoint = "Memonyongkan kedua bibir dengan menyisakan celah kecil di tengah.",
            sifatHuruf = "Jahr, Rakhawah, Istifal, Infitah, Lin",
            aimanSuwaidTip = "Bentuk bibir membulat sempurna tanpa menempelkan bibir atas dan bawah."
        ),
        HijaiyahLetter(
            id = "ha_bulat",
            arabic = "هـ",
            name = "Ha' Bulat",
            phonetic = "Ha",
            speakTextAr = "هَاء",
            makhrajGroup = "Al-Halq (Pangkal Tenggorokan)",
            articulationPoint = "Aqsha Al-Halq — pita suara terbuka sebagian dari dasar tenggorokan.",
            sifatHuruf = "Hams, Rakhawah, Istifal, Infitah, Khafa'",
            aimanSuwaidTip = "Jaga kejelasannya di dada/pangkal tenggorokan terutama saat sukun atau di akhir kata."
        ),
        HijaiyahLetter(
            id = "ya",
            arabic = "ي",
            name = "Ya'",
            phonetic = "Ya",
            speakTextAr = "يَاء",
            makhrajGroup = "Al-Lisan (Tengah Lidah)",
            articulationPoint = "Tengah lidah terangkat ke langit-langit atas tanpa menutup aliran suara.",
            sifatHuruf = "Jahr, Rakhawah, Istifal, Infitah, Lin",
            aimanSuwaidTip = "Berbeda dengan Jim yang menutup rapat, Ya' menyisakan celah agar suara mengalir lembut."
        )
    )
}
