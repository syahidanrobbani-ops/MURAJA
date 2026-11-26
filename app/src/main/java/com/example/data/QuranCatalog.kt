package com.example.data

import com.example.model.AyahData
import com.example.model.SurahMeta

object QuranCatalog {
    // Complete list of 48 Surahs across Juz 30 (78..114) and Juz 29 (67..77)
    val allSurahs: List<SurahMeta> = listOf(
        // JUZ 30 (Juz 'Amma) - 37 Surahs
        SurahMeta(78, "النَّبَأ", "An-Naba'", "Berita Besar", 40, 30),
        SurahMeta(79, "النَّازِعَات", "An-Nazi'at", "Malaikat Pencabut", 46, 30),
        SurahMeta(80, "عَبَسَ", "'Abasa", "Ia Bermuka Masam", 42, 30),
        SurahMeta(81, "التَّكْوِير", "At-Takwir", "Menggulung", 29, 30),
        SurahMeta(82, "الانْفِطَار", "Al-Infithar", "Terbelah", 19, 30),
        SurahMeta(83, "المُطَفِّفِين", "Al-Muthaffifin", "Orang yang Curang", 36, 30),
        SurahMeta(84, "الانْشِقَاق", "Al-Insyiqaq", "Terbelah", 25, 30),
        SurahMeta(85, "البُرُوج", "Al-Buruj", "Gugusan Bintang", 22, 30),
        SurahMeta(86, "الطَّارِق", "Ath-Thariq", "Yang Datang Malam", 17, 30),
        SurahMeta(87, "الأَعْلَى", "Al-A'la", "Yang Paling Tinggi", 19, 30),
        SurahMeta(88, "الغَاشِيَة", "Al-Ghasyiyah", "Hari Pembalasan", 26, 30),
        SurahMeta(89, "الفَجْر", "Al-Fajr", "Fajar", 30, 30),
        SurahMeta(90, "البَلَد", "Al-Balad", "Negeri", 20, 30),
        SurahMeta(91, "الشَّمْس", "Asy-Syams", "Matahari", 15, 30),
        SurahMeta(92, "اللَّيْل", "Al-Lail", "Malam", 21, 30),
        SurahMeta(93, "الضُّحَى", "Adh-Dhuha", "Waktu Dhuha", 11, 30),
        SurahMeta(94, "الشَّرْح", "Al-Insyirah", "Melapangkan", 8, 30),
        SurahMeta(95, "التِّين", "At-Tin", "Buah Tin", 8, 30),
        SurahMeta(96, "العَلَق", "Al-'Alaq", "Segumpal Darah", 19, 30),
        SurahMeta(97, "القَدْر", "Al-Qadr", "Kemuliaan", 5, 30),
        SurahMeta(98, "البَيِّنَة", "Al-Bayyinah", "Pembuktian", 8, 30),
        SurahMeta(99, "الزَّلْزَلَة", "Az-Zalzalah", "Kegoncangan", 8, 30),
        SurahMeta(100, "العَادِيَات", "Al-'Adiyat", "Kuda Perang", 11, 30),
        SurahMeta(101, "القَارِعَة", "Al-Qari'ah", "Hari Kiamat", 11, 30),
        SurahMeta(102, "التَّكَاثُر", "At-Takatsur", "Bermegah-megahan", 8, 30),
        SurahMeta(103, "العَصْر", "Al-'Ashr", "Masa", 3, 30),
        SurahMeta(104, "الهُمَزَة", "Al-Humazah", "Pengumpat", 9, 30),
        SurahMeta(105, "الفِيل", "Al-Fil", "Gajah", 5, 30),
        SurahMeta(106, "قُرَيْش", "Quraisy", "Suku Quraisy", 4, 30),
        SurahMeta(107, "المَاعُون", "Al-Ma'un", "Barang Berguna", 7, 30),
        SurahMeta(108, "الكَوْثَر", "Al-Kautsar", "Nikmat Berlimpah", 3, 30),
        SurahMeta(109, "الكَافِرُون", "Al-Kafirun", "Orang-Orang Kafir", 6, 30),
        SurahMeta(110, "النَّصْر", "An-Nashr", "Pertolongan", 3, 30),
        SurahMeta(111, "المَسَد", "Al-Lahab", "Gejolak Api", 5, 30),
        SurahMeta(112, "الإِخْلَاص", "Al-Ikhlas", "Ikhlas", 4, 30),
        SurahMeta(113, "الفَلَق", "Al-Falaq", "Waktu Subuh", 5, 30),
        SurahMeta(114, "النَّاس", "An-Nas", "Manusia", 6, 30),

        // JUZ 29 (Juz Tabarak) - 11 Surahs
        SurahMeta(67, "المُلْك", "Al-Mulk", "Kerajaan", 30, 29),
        SurahMeta(68, "القَلَم", "Al-Qalam", "Pena", 52, 29),
        SurahMeta(69, "الحَاقَّة", "Al-Haqqah", "Hari Kiamat", 52, 29),
        SurahMeta(70, "المَعَارِج", "Al-Ma'arij", "Tempat Naik", 44, 29),
        SurahMeta(71, "نُوح", "Nuh", "Nabi Nuh", 28, 29),
        SurahMeta(72, "الجِنّ", "Al-Jinn", "Jin", 28, 29),
        SurahMeta(73, "المُزَّمِّل", "Al-Muzzammil", "Yang Berselimut", 20, 29),
        SurahMeta(74, "المُدَّثِّر", "Al-Muddassir", "Yang Berkemul", 56, 29),
        SurahMeta(75, "القِيَامَة", "Al-Qiyamah", "Hari Kiamat", 40, 29),
        SurahMeta(76, "الإِنْسَان", "Al-Insan", "Manusia", 31, 29),
        SurahMeta(77, "المُرْسَلَات", "Al-Mursalat", "Malaikat yang Diutus", 50, 29)
    )

    val juz30SurahIds: Set<String> = allSurahs.filter { it.juz == 30 }.map { it.number.toString() }.toSet()
    val juz29SurahIds: Set<String> = allSurahs.filter { it.juz == 29 }.map { it.number.toString() }.toSet()
    const val LONGEST_JUZ_30_SURAH_ID = "79" // An-Nazi'at (46 ayat) - terbanyak di Juz 30
    const val LONGEST_JUZ_29_SURAH_ID = "74" // Al-Muddassir (56 ayat) - terbanyak di Juz 29

    fun findSurah(number: Int): SurahMeta? = allSurahs.firstOrNull { it.number == number }

    // Authentic offline seed fallback for key starter surahs (so users can practice immediately even offline)
    val offlineSeedAyahs: Map<Int, List<AyahData>> = mapOf(
        78 to listOf(
            AyahData(1, "عَمَّ يَتَسَاءَلُونَ", "Tentang apakah mereka saling bertanya-tanya?"),
            AyahData(2, "عَنِ النَّبَإِ الْعَظِيمِ", "Tentang berita yang besar,"),
            AyahData(3, "الَّذِي هُمْ فِيهِ مُخْتَلِفُونَ", "yang mereka perselisihkan tentang ini."),
            AyahData(4, "كَلَّا سَيَعْلَمُونَ", "Sekali-kali tidak; kelak mereka akan mengetahui,"),
            AyahData(5, "ثُمَّ كَلَّا سَيَعْلَمُونَ", "kemudian sekali-kali tidak; kelak mereka akan mengetahui."),
            AyahData(6, "أَلَمْ نَجْعَلِ الْأَرْضَ مِهَادًا", "Bukankah Kami telah menjadikan bumi itu sebagai hamparan?"),
            AyahData(7, "وَالْجِبَالَ أَوْتَادًا", "dan gunung-gunung sebagai pasak?"),
            AyahData(8, "وَخَلَقْنَاكُمْ أَزْوَاجًا", "dan Kami jadikan kamu berpasang-pasangan,"),
            AyahData(9, "وَجَعَلْنَا نَوْمَكُمْ سُبَاتًا", "dan Kami jadikan tidurmu untuk istirahat,"),
            AyahData(10, "وَجَعَلْنَا اللَّيْلَ لِبَاسًا", "dan Kami jadikan malam sebagai pakaian,"),
            AyahData(11, "وَجَعَلْنَا النَّهَارَ مَعَاشًا", "dan Kami jadikan siang untuk mencari penghidupan,"),
            AyahData(12, "وَبَنَيْنَا فَوْقَكُمْ سَبْعًا شِدَادًا", "dan Kami bangun di atas kamu tujuh buah (langit) yang kokoh,"),
            AyahData(13, "وَجَعَلْنَا سِرَاجًا وَهَّاجًا", "dan Kami jadikan pelita yang amat terang (matahari),"),
            AyahData(14, "وَأَنْزَلْنَا مِنَ الْمُعْصِرَاتِ مَاءً ثَجَّاجًا", "dan Kami turunkan dari awan air yang banyak tercurah,"),
            AyahData(15, "لِنُخْرِجَ بِهِ حَبًّا وَنَبَاتًا", "supaya Kami tumbuhkan dengan air itu biji-bijian dan tumbuh-tumbuhan,"),
            AyahData(16, "وَجَنَّاتٍ أَلْفَافًا", "dan kebun-kebun yang lebat?"),
            AyahData(17, "إِنَّ يَوْمَ الْفَصْلِ كَانَ مِيقَاتًا", "Sesungguhnya Hari Keputusan adalah suatu waktu yang ditetapkan,"),
            AyahData(18, "يَوْمَ يُنْفَخُ فِي الصُّورِ فَتَأْتُونَ أَفْوَاجًا", "yaitu hari (yang pada waktu itu) ditiup sangkakala lalu kamu datang berkelompok-kelompok,"),
            AyahData(19, "وَفُتِحَتِ السَّمَاءُ فَكَانَتْ أَبْوَابًا", "dan dibukalah langit, maka terdapatlah beberapa pintu,"),
            AyahData(20, "وَسُيِّرَتِ الْجِبَالُ فَكَانَتْ سَرَابًا", "dan dijalankanlah gunung-gunung maka menjadi fatamorganalah ia."),
            AyahData(21, "إِنَّ جَهَنَّمَ كَانَتْ مِرْصَادًا", "Sesungguhnya neraka Jahannam itu (padanya) ada tempat pengintai,"),
            AyahData(22, "لِلطَّاغِينَ مَآبًا", "lagi menjadi tempat kembali bagi orang-orang yang melampaui batas,"),
            AyahData(23, "لَابِثِينَ فِيهَا أَحْقَابًا", "mereka tinggal di dalamnya berabad-abad lamanya,"),
            AyahData(24, "لَا يَذُوقُونَ فِيهَا بَرْدًا وَلَا شَرَابًا", "mereka tidak merasakan kesejukan di dalamnya dan tidak (pula mendapat) minuman,"),
            AyahData(25, "إِلَّا حَمِيمًا وَغَسَّاقًا", "selain air yang mendidih dan nanah,"),
            AyahData(26, "جَزَاءً وِفَاقًا", "sebagai pambalasan yang setimpal."),
            AyahData(27, "إِنَّهُمْ كَانُوا لَا يَرْجُونَ حِسَابًا", "Sesungguhnya mereka tidak berharap (takut) kepada hisab,"),
            AyahData(28, "وَكَذَّبُوا بِآيَاتِنَا كِذَّابًا", "dan mereka mendustakan ayat-ayat Kami dengan sesungguh-sungguhnya."),
            AyahData(29, "وَكُلَّ شَيْءٍ أَحْصَيْنَاهُ كِتَابًا", "Dan segala sesuatu telah Kami catat dalam suatu kitab."),
            AyahData(30, "فَذُوقُوا فَلَنْ نَزِيدَكُمْ إِلَّا عَذَابًا", "Karena itu rasakanlah. Dan Kami sekali-kali tidak akan menambah kepada kamu selain daripada azab."),
            AyahData(31, "إِنَّ لِلْمُتَّقِينَ مَفَازًا", "Sesungguhnya orang-orang yang bertakwa mendapat kemenangan,"),
            AyahData(32, "حَدَائِقَ وَأَعْنَابًا", "(yaitu) kebun-kebun dan buah anggur,"),
            AyahData(33, "وَكَوَاعِبَ أَتْرَابًا", "dan gadis-gadis remaja yang sebaya,"),
            AyahData(34, "وَكَأْسًا دِهَاقًا", "dan gelas-gelas yang penuh (berisi minuman)."),
            AyahData(35, "لَا يَسْمَعُونَ فِيهَا لَغْوًا وَلَا كِذَّابًا", "Di dalamnya mereka tidak mendengar perkataan yang sia-sia dan tidak (pula) perkataan dusta."),
            AyahData(36, "جَزَاءً مِنْ رَبِّكَ عَطَاءً حِسَابًا", "Sebagai pembalasan dari Tuhanmu dan pemberian yang cukup banyak,"),
            AyahData(37, "رَبِّ السَّمَاوَاتِ وَالْأَرْضِ وَمَا بَيْنَهُمَا الرَّحْمَٰنِ ۖ لَا يَمْلِكُونَ مِنْهُ خِطَابًا", "Tuhan Yang memelihara langit dan bumi dan apa yang ada di antara keduanya; Yang Maha Pemurah. Mereka tidak dapat berbicara dengan Dia."),
            AyahData(38, "يَوْمَ يَقُومُ الرُّوحُ وَالْمَلَائِكَةُ صَفًّا ۖ لَا يَتَكَلَّمُونَ إِلَّا مَنْ أَذِنَ لَهُ الرَّحْمَٰنُ وَقَالَ صَوَابًا", "Pada hari, ketika ruh dan para malaikat berdiri bershaf-shaf, mereka tidak berkata-kata, kecuali siapa yang telah diberi izin kepadanya oleh Tuhan Yang Maha Pemurah; dan ia mengucapkan kata yang benar."),
            AyahData(39, "ذَٰلِكَ الْيَوْمُ الْحَقُّ ۖ فَمَنْ شَاءَ اتَّخَذَ إِلَىٰ رَبِّهِ مَآبًا", "Itulah hari yang pasti terjadi. Maka barangsiapa yang menghendaki, niscaya ia menempuh jalan kembali kepada Tuhannya."),
            AyahData(40, "إِنَّا أَنْذَرْنَاكُمْ عَذَابًا قَرِيبًا يَوْمَ يَنْظُرُ الْمَرْءُ مَا قَدَّمَتْ يَدَاهُ وَيَقُولُ الْكَافِرُ يَا لَيْتَنِي كُنْتُ تُرَابًا", "Sesungguhnya Kami telah memperingatkan kepadamu (hai orang kafir) siksa yang dekat, pada hari manusia melihat apa yang telah diperbuat oleh kedua tangannya; dan orang kafir berkata: Alangkah baiknya sekiranya aku dahulu adalah tanah.")
        ),
        103 to listOf(
            AyahData(1, "وَالْعَصْرِ", "Demi masa."),
            AyahData(2, "إِنَّ الْإِنْسَانَ لَفِي خُسْرٍ", "Sesungguhnya manusia itu benar-benar dalam kerugian,"),
            AyahData(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "kecuali orang-orang yang beriman dan mengerjakan amal saleh dan nasehat menasehati supaya mentaati kebenaran dan nasehat menasehati supaya menetapi kesabaran.")
        ),
        108 to listOf(
            AyahData(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Sesungguhnya Kami telah memberikan kepadamu nikmat yang banyak."),
            AyahData(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Maka dirikanlah shalat karena Tuhanmu; dan berkorbanlah."),
            AyahData(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Sesungguhnya orang-orang yang membenci kamu dialah yang terputus.")
        ),
        112 to listOf(
            AyahData(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Katakanlah: Dialah Allah, Yang Maha Esa."),
            AyahData(2, "اللَّهُ الصَّمَدُ", "Allah adalah Tuhan yang bergantung kepada-Nya segala sesuatu."),
            AyahData(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Dia tiada beranak dan tidak pula diperanakkan,"),
            AyahData(4, "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ", "dan tidak ada seorangpun yang setara dengan Dia.")
        ),
        113 to listOf(
            AyahData(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Katakanlah: Aku berlindung kepada Tuhan Yang Menguasai subuh,"),
            AyahData(2, "مِنْ شَرِّ مَا خَلَقَ", "dari kejahatan makhluk-Nya,"),
            AyahData(3, "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ", "dan dari kejahatan malam apabila telah gelap gulita,"),
            AyahData(4, "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "dan dari kejahatan wanita-wanita tukang sihir yang menghembus pada buhul-buhul,"),
            AyahData(5, "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ", "dan dari kejahatan pendengki bila ia dengki.")
        ),
        114 to listOf(
            AyahData(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Katakanlah: Aku berlindung kepada Tuhan (yang memelihara dan menguasai) manusia."),
            AyahData(2, "مَلِكِ النَّاسِ", "Raja manusia."),
            AyahData(3, "إِلَٰهِ النَّاسِ", "Sembahan manusia."),
            AyahData(4, "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Dari kejahatan (bisikan) syaitan yang biasa bersembunyi,"),
            AyahData(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
            AyahData(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "dari (golongan) jin dan manusia.")
        )
    )
}
