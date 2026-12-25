package com.example.data

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class QuizTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpPerCorrect: Int,
    val questions: List<QuizQuestion>,
)

data class DzikirPreset(
    val id: String,
    val title: String,
    val arabic: String,
    val latin: String,
    val meaning: String,
    val targetCount: Int,
)

object QuizAndDzikirData {
    val dzikirPresets: List<DzikirPreset> = listOf(
        DzikirPreset(
            id = "subhanallah",
            title = "Tasbih",
            arabic = "سُبْحَانَ اللّٰهِ",
            latin = "Subhanallah",
            meaning = "Mahasuci Allah",
            targetCount = 33,
        ),
        DzikirPreset(
            id = "alhamdulillah",
            title = "Tahmid",
            arabic = "اَلْحَمْدُ لِلّٰهِ",
            latin = "Alhamdulillah",
            meaning = "Segala puji bagi Allah",
            targetCount = 33,
        ),
        DzikirPreset(
            id = "allahuakbar",
            title = "Takbir",
            arabic = "اَللّٰهُ اَكْبَرُ",
            latin = "Allahu Akbar",
            meaning = "Allah Mahabesar",
            targetCount = 33,
        ),
        DzikirPreset(
            id = "istighfar",
            title = "Istighfar",
            arabic = "اَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ",
            latin = "Astaghfirullahal 'Azhim",
            meaning = "Aku memohon ampun kepada Allah Yang Maha Agung",
            targetCount = 100,
        ),
        DzikirPreset(
            id = "shalawat",
            title = "Shalawat",
            arabic = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ",
            latin = "Allahumma shalli 'ala Sayyidina Muhammad",
            meaning = "Ya Allah, limpahkanlah rahmat kepada Nabi Muhammad",
            targetCount = 100,
        ),
        DzikirPreset(
            id = "tahlil",
            title = "Tahlil",
            arabic = "لَآ اِلٰهَ اِلَّا اللّٰهُ",
            latin = "Laa ilaaha illallah",
            meaning = "Tiada tuhan selain Allah",
            targetCount = 100,
        ),
    )

    val quizTopics: List<QuizTopic> = listOf(
        QuizTopic(
            id = "fiqih_sholat",
            title = "Fiqih Sholat",
            subtitle = "Rukun, syarat & sunnah ibadah sholat",
            xpPerCorrect = 20,
            questions = listOf(
                QuizQuestion(
                    "Berapakah total rakaat sholat fardhu dalam sehari semalam?",
                    listOf("15 rakaat", "17 rakaat", "19 rakaat", "21 rakaat"),
                    1,
                    "Subuh (2) + Dzuhur (4) + Ashar (4) + Maghrib (3) + Isya (4) = 17 rakaat."
                ),
                QuizQuestion(
                    "Sholat sunnah yang dikerjakan di waktu pagi setelah matahari naik sepenggalah disebut...",
                    listOf("Tahajud", "Dhuha", "Witir", "Rawatib"),
                    1,
                    "Sholat Dhuha dikerjakan mulai sekitar 15-20 menit setelah terbit matahari hingga menjelang dzuhur."
                ),
                QuizQuestion(
                    "Gerakan tenang sejenak dalam setiap rukun sholat seperti rukuk dan sujud disebut...",
                    listOf("Tuma'ninah", "Tasyahud", "Istiftah", "Tawadhu"),
                    0,
                    "Tuma'ninah adalah salah satu rukun sholat agar gerakan tidak tergesa-gesa."
                ),
                QuizQuestion(
                    "Surah yang wajib dibaca pada setiap rakaat sholat adalah...",
                    listOf("Al-Ikhlas", "Al-Fatihah", "Al-Asr", "Al-Baqarah"),
                    1,
                    "Membaca Al-Fatihah termasuk rukun qauli dalam setiap rakaat sholat."
                ),
                QuizQuestion(
                    "Jumlah rakaat sholat sunnah Witir minimal adalah...",
                    listOf("1 rakaat", "2 rakaat", "4 rakaat", "6 rakaat"),
                    0,
                    "Sholat Witir berjumlah ganjil, minimal 1 rakaat dan umumnya 3 rakaat."
                ),
            ),
        ),
        QuizTopic(
            id = "pengetahuan_quran",
            title = "Pengetahuan Al-Quran",
            subtitle = "Surah, ayat & keutamaan kitab suci",
            xpPerCorrect = 20,
            questions = listOf(
                QuizQuestion(
                    "Berapakah jumlah keseluruhan surah dalam Al-Quran?",
                    listOf("110 surah", "112 surah", "114 surah", "120 surah"),
                    2,
                    "Al-Quran terdiri dari 30 juz, 114 surah, dan lebih dari 6.200 ayat."
                ),
                QuizQuestion(
                    "Surah terpendek dalam Al-Quran yang hanya terdiri dari 3 ayat dan berada di urutan 108 adalah...",
                    listOf("Al-Ikhlas", "Al-Kautsar", "An-Nas", "Al-Falaq"),
                    1,
                    "Surah Al-Kautsar terdiri dari 3 ayat tentang syukur atas nikmat yang berlimpah."
                ),
                QuizQuestion(
                    "Ayat paling agung dalam Al-Quran (Surah Al-Baqarah ayat 255) dikenal sebagai...",
                    listOf("Ayat Dain", "Ayat Kursi", "Ayat Nur", "Ayat Qadr"),
                    1,
                    "Ayat Kursi menjelaskan keagungan dan sifat Maha Mengurus Allah SWT."
                ),
                QuizQuestion(
                    "Wahyu pertama yang diturunkan kepada Nabi Muhammad SAW di Gua Hira adalah...",
                    listOf("Al-Fatihah 1-7", "Al-Muddatstsir 1-5", "Al-Alaq 1-5", "Al-Ikhlas 1-4"),
                    2,
                    "Surah Al-Alaq ayat 1-5 diawali dengan perintah 'Iqra' (bacalah)."
                ),
                QuizQuestion(
                    "Malam turunnya Al-Quran yang lebih baik dari seribu bulan disebut...",
                    listOf("Lailatul Qadr", "Isra Mi'raj", "Nisfu Sya'ban", "Tahun Baru Hijriah"),
                    0,
                    "Hal ini dijelaskan langsung dalam Surah Al-Qadr ayat 3."
                ),
            ),
        ),
        QuizTopic(
            id = "sejarah_islam",
            title = "Sejarah Islam",
            subtitle = "Kisah Nabi, sahabat & peradaban Islam",
            xpPerCorrect = 20,
            questions = listOf(
                QuizQuestion(
                    "Siapakah Khulafaur Rasyidin pertama setelah wafatnya Nabi Muhammad SAW?",
                    listOf("Umar bin Khattab", "Abu Bakar Ash-Shiddiq", "Utsman bin Affan", "Ali bin Abi Thalib"),
                    1,
                    "Abu Bakar Ash-Shiddiq menjabat sebagai khalifah pertama (632–634 M)."
                ),
                QuizQuestion(
                    "Peristiwa hijrah Nabi Muhammad SAW bersama Abu Bakar berlangsung dari Mekah menuju...",
                    listOf("Thaif", "Yaman", "Madinah", "Syam"),
                    2,
                    "Hijrah ke Yatsrib (Madinah) menjadi awal penanggalan kalender Hijriah."
                ),
                QuizQuestion(
                    "Ilmuwan Muslim yang dijuluki Bapak Aljabar adalah...",
                    listOf("Ibnu Sina", "Al-Khawarizmi", "Al-Biruni", "Ibnu Khaldun"),
                    1,
                    "Muhammad ibn Musa al-Khawarizmi menulis kitab Al-Jabr wal-Muqabalah."
                ),
                QuizQuestion(
                    "Masjid pertama yang dibangun oleh Nabi Muhammad SAW saat tiba di pinggiran Madinah adalah...",
                    listOf("Masjidil Haram", "Masjid Quba", "Masjid Al-Aqsha", "Masjid Istiqlal"),
                    1,
                    "Masjid Quba didirikan di atas ketakwaan saat perjalanan hijrah tahun 1 H."
                ),
                QuizQuestion(
                    "Bulan ke-9 dalam kalender Hijriah yang menjadi kewajiban berpuasa adalah...",
                    listOf("Sya'ban", "Rajab", "Ramadhan", "Syawal"),
                    2,
                    "Puasa Ramadhan adalah rukun Islam yang keempat."
                ),
            ),
        ),
        QuizTopic(
            id = "akhlak_adab",
            title = "Akhlak & Adab",
            subtitle = "Karakter mulia dalam keseharian",
            xpPerCorrect = 20,
            questions = listOf(
                QuizQuestion(
                    "Sifat terpuji berupa rendah hati dan tidak sombong disebut...",
                    listOf("Tawadhu", "Riya", "Takabur", "Ghibah"),
                    0,
                    "Tawadhu menjaga hati tetap bersih saat menerima ilmu, rezeki, atau pujian."
                ),
                QuizQuestion(
                    "Berbuat baik dan berbakti kepada kedua orang tua dalam Islam dikenal dengan istilah...",
                    listOf("Silaturahmi", "Birrul Walidain", "Tawakal", "Qanaah"),
                    1,
                    "Birrul Walidain menempati kedudukan sangat mulia setelah bertauhid kepada Allah."
                ),
                QuizQuestion(
                    "Sikap merasa cukup dan bersyukur atas rezeki halal yang dimiliki disebut...",
                    listOf("Hasad", "Qanaah", "Israf", "Sum'ah"),
                    1,
                    "Qanaah membuat hati tenang dan terhindar dari gaya hidup konsumtif berlebihan."
                ),
                QuizQuestion(
                    "Kebiasaan mengucapkan terima kasih kepada sesama manusia selaras dengan anjuran...",
                    listOf("Bersyukur kepada Allah", "Menunda kebaikan", "Menyimpan amarah", "Berbangga diri"),
                    0,
                    "Tidak bersyukur kepada Allah orang yang tidak berterima kasih kepada manusia (HR. Abu Dawud)."
                ),
                QuizQuestion(
                    "Harta yang dikeluarkan sebagian di jalan kebaikan untuk membersihkan harta dan jiwa disebut...",
                    listOf("Riba", "Israf", "Sedekah / Zakat", "Gharar"),
                    2,
                    "Zakat dan sedekah menumbuhkan keberkahan dan memperkuat kepedulian sosial."
                ),
            ),
        ),
        QuizTopic(
            id = "produktivitas",
            title = "Produktivitas Muslim",
            subtitle = "Manajemen waktu, fokus & keuangan",
            xpPerCorrect = 20,
            questions = listOf(
                QuizQuestion(
                    "Waktu pagi setelah Subuh sangat dianjurkan untuk mulai berkarya karena Rasulullah mendoakan...",
                    listOf("Kekayaan instan", "Keberkahan di waktu pagi", "Tidur lebih lama", "Menunda target"),
                    1,
                    "Nabi SAW bersabda: 'Ya Allah, berkahilah umatku di waktu pagi mereka.' (HR. Tirmidzi)."
                ),
                QuizQuestion(
                    "Prinsip 'Itqan' dalam bekerja memiliki makna...",
                    listOf("Asal selesai cepat", "Profesional, teliti & terbaik", "Meniru tanpa belajar", "Bekerja tanpa istirahat"),
                    1,
                    "Itqan mendorong setiap Muslim menghasilkan karya yang rapi, amanah, dan berkualitas."
                ),
                QuizQuestion(
                    "Metode keuangan sehat yang membagi anggaran kebutuhan, tabungan/investasi, dan sedekah bertujuan mencegah...",
                    listOf("Sikap israf (boros)", "Disiplin diri", "Kemandirian finansial", "Dana darurat"),
                    0,
                    "Islam melarang israf (berlebihan) dan mendorong keseimbangan antara dunia dan akhirat."
                ),
                QuizQuestion(
                    "Dalam Surah Al-Asr, salah satu kunci agar manusia tidak merugi adalah...",
                    listOf("Mengejar pujian", "Beramal shalih & menjaga waktu", "Menumpuk harta tanpa batas", "Menyendiri dari masyarakat"),
                    1,
                    "Empat pilar Al-Asr: iman, amal shalih, saling menasihati dalam kebenaran dan kesabaran."
                ),
                QuizQuestion(
                    "Teknik menulis 3 prioritas utama setiap pagi membantu menjaga...",
                    listOf("Multitasking berlebihan", "Fokus & ketenangan pikiran", "Penundaan tugas", "Kecemasan harian"),
                    1,
                    "Membatasi prioritas harian menjaga energi fokus pada hal yang paling berdampak."
                ),
            ),
        ),
    )

    fun topicById(id: String): QuizTopic =
        quizTopics.firstOrNull { it.id == id } ?: quizTopics.first()
}
