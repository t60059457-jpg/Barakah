package com.example.data

data class QuranAyah(
    val number: Int,
    val arabic: String,
    val latin: String,
    val translation: String,
)

data class QuranSurah(
    val number: Int,
    val nameLatin: String,
    val nameArabic: String,
    val meaning: String,
    val revelationType: String,
    val totalAyahCount: Int,
    val summary: String,
    val ayahs: List<QuranAyah>,
)

object QuranData {
    val surahs: List<QuranSurah> = listOf(
        QuranSurah(
            number = 1,
            nameLatin = "Al-Fatihah",
            nameArabic = "الفاتحة",
            meaning = "Pembukaan",
            revelationType = "Makkiyah",
            totalAyahCount = 7,
            summary = "Induk Al-Quran (Ummul Kitab) yang dibaca di setiap rakaat sholat.",
            ayahs = listOf(
                QuranAyah(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", "Bismillaahir-rahmaanir-rahiim", "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang."),
                QuranAyah(2, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ", "Al-hamdu lillaahi rabbil-'aalamiin", "Segala puji bagi Allah, Tuhan seluruh alam."),
                QuranAyah(3, "الرَّحْمٰنِ الرَّحِيْمِ", "Ar-rahmaanir-rahiim", "Yang Maha Pengasih, Maha Penyayang."),
                QuranAyah(4, "مٰلِكِ يَوْمِ الدِّيْنِ", "Maaliki yaumid-diin", "Pemilik hari pembalasan."),
                QuranAyah(5, "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَعِيْنُ", "Iyyaaka na'budu wa iyyaaka nasta'iin", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan."),
                QuranAyah(6, "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ", "Ihdinas-shiraatal-mustaqiim", "Tunjukilah kami jalan yang lurus."),
                QuranAyah(7, "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ەۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ", "Shiraatal-ladziina an'amta 'alaihim ghairil-maghdhuubi 'alaihim wa ladh-dhaalliin", "(Yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat."),
            )
        ),
        QuranSurah(
            number = 2,
            nameLatin = "Ayat Kursi (Al-Baqarah: 255)",
            nameArabic = "آية الكرسي",
            meaning = "Ayat Teragung",
            revelationType = "Madaniyah",
            totalAyahCount = 1,
            summary = "Ayat paling agung dalam Al-Quran, dianjurkan dibaca ba'da sholat & sebelum tidur.",
            ayahs = listOf(
                QuranAyah(
                    255,
                    "اَللّٰهُ لَآ اِلٰهَ اِلَّا هُوَۚ اَلْحَيُّ الْقَيُّوْمُ ەۚ لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌۗ لَهٗ مَا فِى السَّمٰوٰتِ وَمَا فِى الْاَرْضِۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهٗٓ اِلَّا بِاِذْنِهٖۗ يَعْلَمُ مَا بَيْنَ اَيْدِيْهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهٖٓ اِلَّا بِمَا شَاۤءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْاَرْضَۚ وَلَا يَـُٔوْدُهٗ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
                    "Allaahu laa ilaaha illaa huwal-hayyul-qayyuum, laa ta'khudzuhuu sinatuw-wa laa nauum, lahuu maa fis-samaawaati wa maa fil-ardh, man dzal-ladzii yasyfa'u 'indahuu illaa bi-idznih, ya'lamu maa baina aidiihim wa maa khalfahum, wa laa yuhiithuuna bi-syai-im min 'ilmihii illaa bimaa syaa', wasi'a kursiyyuhus-samaawaati wal-ardh, wa laa ya-uuduhuu hifzhuhumaa, wa huwal-'aliyyul-'azhiim",
                    "Allah, tidak ada tuhan selain Dia. Yang Mahahidup, Yang terus menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur. Milik-Nya apa yang ada di langit dan apa yang ada di bumi. Tidak ada yang dapat memberi syafaat di sisi-Nya tanpa izin-Nya. Dia mengetahui apa yang di hadapan mereka dan apa yang di belakang mereka, dan mereka tidak mengetahui sesuatu apa pun tentang ilmu-Nya melainkan apa yang Dia kehendaki. Kursi-Nya meliputi langit dan bumi. Dan Dia tidak merasa berat memelihara keduanya, dan Dia Mahatinggi, Mahabesar."
                )
            )
        ),
        QuranSurah(
            number = 93,
            nameLatin = "Ad-Dhuha",
            nameArabic = "الضحى",
            meaning = "Waktu Dhuha",
            revelationType = "Makkiyah",
            totalAyahCount = 11,
            summary = "Penenang hati bahwa Allah tidak pernah meninggalkan hamba-Nya.",
            ayahs = listOf(
                QuranAyah(1, "وَالضُّحٰىۙ", "Wadh-dhuhaa", "Demi waktu dhuha (ketika matahari naik sepenggalah),"),
                QuranAyah(2, "وَالَّيْلِ اِذَا سَجٰىۙ", "Wal-laili idzaa sajaa", "dan demi malam apabila telah sunyi,"),
                QuranAyah(3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلٰىۗ", "Maa wadda'aka rabbuka wa maa qalaa", "Tuhanmu tidak meninggalkan engkau (Muhammad) dan tidak (pula) membencimu,"),
                QuranAyah(4, "وَلَلْاٰخِرَةُ خَيْرٌ لَّكَ مِنَ الْاُوْلٰىۗ", "Wa lal-aakhiratu khairul-laka minal-uulaa", "dan sungguh, yang kemudian itu lebih baik bagimu daripada yang permulaan."),
                QuranAyah(5, "وَلَسَوْفَ يُعْطِيْكَ رَبُّكَ فَتَرْضٰىۗ", "Wa lasaufa yu'thiika rabbuka fatardhaa", "Dan sungguh, kelak Tuhanmu pasti memberikan karunia-Nya kepadamu, sehingga engkau menjadi puas."),
                QuranAyah(6, "اَلَمْ يَجِدْكَ يَتِيْمًا فَاٰوٰىۖ", "Alam yajidka yatiiman fa-aawaa", "Bukankah Dia mendapatimu sebagai seorang yatim, lalu Dia melindungi(mu),"),
                QuranAyah(7, "وَوَجَدَكَ ضَاۤلًّا فَهَدٰىۖ", "Wa wajadaka dhaallan fahadaa", "dan Dia mendapatimu sebagai seorang yang bingung, lalu Dia memberikan petunjuk,"),
                QuranAyah(8, "وَوَجَدَكَ عَاۤىِٕلًا فَاَغْنٰىۗ", "Wa wajadaka 'aa-ilan fa-aghnaa", "dan Dia mendapatimu sebagai seorang yang kekurangan, lalu Dia memberikan kecukupan."),
                QuranAyah(9, "فَاَمَّا الْيَتِيْمَ فَلَا تَقْهَرْۗ", "Fa-ammal-yatiima falaa taqhar", "Maka terhadap anak yatim janganlah engkau berlaku sewenang-wenang."),
                QuranAyah(10, "وَاَمَّا السَّاۤىِٕلَ فَلَا تَنْهَرْ", "Wa ammas-saa-ila falaa tanhar", "Dan terhadap orang yang meminta-minta janganlah engkau menghardik(nya)."),
                QuranAyah(11, "وَاَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ ࣖ", "Wa ammaa bini'mati rabbika fahaddits", "Dan terhadap nikmat Tuhanmu hendaklah engkau nyatakan (dengan bersyukur)."),
            )
        ),
        QuranSurah(
            number = 94,
            nameLatin = "Al-Insyirah",
            nameArabic = "الشرح",
            meaning = "Kelapangan",
            revelationType = "Makkiyah",
            totalAyahCount = 8,
            summary = "Pengingat bahwa bersama setiap kesulitan selalu ada kemudahan.",
            ayahs = listOf(
                QuranAyah(1, "اَلَمْ نَشْرَحْ لَكَ صَدْرَكَۙ", "Alam nasyrah laka shadrak", "Bukankah Kami telah melapangkan dadamu (Muhammad)?"),
                QuranAyah(2, "وَوَضَعْنَا عَنْكَ وِزْرَكَۙ", "Wa wadha'naa 'anka wizrak", "dan Kami pun telah menurunkan bebanmu darimu,"),
                QuranAyah(3, "الَّذِيْٓ اَنْقَضَ ظَهْرَكَۙ", "Alladzii anqadha zhahrak", "yang memberatkan punggungmu,"),
                QuranAyah(4, "وَرَفَعْنَا لَكَ ذِكْرَكَۗ", "Wa rafa'naa laka dzikrak", "dan Kami tinggikan sebutan (nama)mu bagimu."),
                QuranAyah(5, "فَاِنَّ مَعَ الْعُسْرِ يُسْرًاۙ", "Fa-inna ma'al-'usri yusraa", "Maka sesungguhnya beserta kesulitan ada kemudahan,"),
                QuranAyah(6, "اِنَّ مَعَ الْعُسْرِ يُسْرًاۗ", "Inna ma'al-'usri yusraa", "sesungguhnya beserta kesulitan itu ada kemudahan."),
                QuranAyah(7, "فَاِذَا فَرَغْتَ فَانْصَبْۙ", "Fa-idzaa faraghta fanshab", "Maka apabila engkau telah selesai (dari sesuatu urusan), tetaplah bekerja keras (untuk urusan yang lain),"),
                QuranAyah(8, "وَاِلٰى رَبِّكَ فَارْغَبْ ࣖ", "Wa ilaa rabbika farghab", "dan hanya kepada Tuhanmulah engkau berharap."),
            )
        ),
        QuranSurah(
            number = 95,
            nameLatin = "At-Tin",
            nameArabic = "التين",
            meaning = "Buah Tin",
            revelationType = "Makkiyah",
            totalAyahCount = 8,
            summary = "Kemuliaan manusia yang diciptakan dalam bentuk terbaik.",
            ayahs = listOf(
                QuranAyah(1, "وَالتِّيْنِ وَالزَّيْتُوْنِۙ", "Wat-tiini waz-zaituun", "Demi (buah) Tin dan (buah) Zaitun,"),
                QuranAyah(2, "وَطُوْرِ سِيْنِيْنَۙ", "Wa thuuri siiniin", "demi gunung Sinai,"),
                QuranAyah(3, "وَهٰذَا الْبَلَدِ الْاَمِيْنِۙ", "Wa haadzal-baladil-amiin", "dan demi negeri (Mekah) yang aman ini."),
                QuranAyah(4, "لَقَدْ خَلَقْنَا الْاِنْسَانَ فِيْٓ اَحْسَنِ تَقْوِيْمٍۖ", "Laqad khalaqnal-insaana fii ahsani taqwiim", "Sungguh, Kami telah menciptakan manusia dalam bentuk yang sebaik-baiknya,"),
                QuranAyah(5, "ثُمَّ رَدَدْنٰهُ اَسْفَلَ سٰفِلِيْنَۙ", "Tsumma radadnaahu asfala saafiliin", "kemudian Kami kembalikan dia ke tempat yang serendah-rendahnya,"),
                QuranAyah(6, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصّٰلِحٰتِ فَلَهُمْ اَجْرٌ غَيْرُ مَمْنُوْنٍۗ", "Illal-ladziina aamanuu wa 'amilush-shaalihaati falahum ajrun ghairu mamnuun", "kecuali orang-orang yang beriman dan mengerjakan kebajikan; maka mereka akan mendapat pahala yang tidak ada putus-putusnya."),
                QuranAyah(7, "فَمَا يُكَذِّبُكَ بَعْدُ بِالدِّيْنِۗ", "Famaa yukadz-dzibuka ba'du bid-diin", "Maka apa yang menyebabkan (mereka) mendustakanmu (tentang) hari pembalasan setelah (adanya keterangan-keterangan) itu?"),
                QuranAyah(8, "اَلَيْسَ اللّٰهُ بِاَحْكَمِ الْحٰكِمِيْنَ ࣖ", "Alaisallaahu bi-ahkamil-haakimiin", "Bukankah Allah hakim yang paling adil?"),
            )
        ),
        QuranSurah(
            number = 97,
            nameLatin = "Al-Qadr",
            nameArabic = "القدر",
            meaning = "Kemuliaan",
            revelationType = "Makkiyah",
            totalAyahCount = 5,
            summary = "Keutamaan malam Lailatul Qadr yang lebih baik dari seribu bulan.",
            ayahs = listOf(
                QuranAyah(1, "اِنَّآ اَنْزَلْنٰهُ فِيْ لَيْلَةِ الْقَدْرِ", "Innaa anzalnaahu fii lailatil-qadr", "Sesungguhnya Kami telah menurunkannya (Al-Quran) pada malam qadar."),
                QuranAyah(2, "وَمَآ اَدْرٰىكَ مَا لَيْلَةُ الْقَدْرِۗ", "Wa maa adraaka maa lailatul-qadr", "Dan tahukah kamu apakah malam kemuliaan itu?"),
                QuranAyah(3, "لَيْلَةُ الْقَدْرِ ەۙ خَيْرٌ مِّنْ اَلْفِ شَهْرٍۗ", "Lailatul-qadri khairum-min alfi syahr", "Malam kemuliaan itu lebih baik daripada seribu bulan."),
                QuranAyah(4, "تَنَزَّلُ الْمَلٰۤىِٕكَةُ وَالرُّوْحُ فِيْهَا بِاِذْنِ رَبِّهِمْۚ مِنْ كُلِّ اَمْرٍۛ", "Tanazzalul-malaa-ikatu war-ruuhu fiihaa bi-idzni rabbihim min kulli amr", "Pada malam itu turun para malaikat dan Ruh (Jibril) dengan izin Tuhannya untuk mengatur semua urusan."),
                QuranAyah(5, "سَلٰمٌ ۛهِيَ حَتّٰى مَطْلَعِ الْفَجْرِ ࣖ", "Salaamun hiya hattaa mathla'il-fajr", "Sejahteralah (malam itu) sampai terbit fajar."),
            )
        ),
        QuranSurah(
            number = 103,
            nameLatin = "Al-Asr",
            nameArabic = "العصر",
            meaning = "Masa",
            revelationType = "Makkiyah",
            totalAyahCount = 3,
            summary = "Prinsip utama produktivitas Muslim: iman, amal shalih, saling menasihati.",
            ayahs = listOf(
                QuranAyah(1, "وَالْعَصْرِۙ", "Wal-'ashr", "Demi masa,"),
                QuranAyah(2, "اِنَّ الْاِنْسَانَ لَفِيْ خُسْرٍۙ", "Innal-insaana lafii khusr", "sungguh, manusia berada dalam kerugian,"),
                QuranAyah(3, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصّٰلِحٰتِ وَتَوَاصَوْا بِالْحَقِّ ەۙ وَتَوَاصَوْا بِالصَّبْرِ ࣖ", "Illal-ladziina aamanuu wa 'amilush-shaalihaati wa tawaashau bil-haqqi wa tawaashau bish-shabr", "kecuali orang-orang yang beriman dan mengerjakan kebajikan serta saling menasihati untuk kebenaran dan saling menasihati untuk kesabaran."),
            )
        ),
        QuranSurah(
            number = 108,
            nameLatin = "Al-Kautsar",
            nameArabic = "الكوثر",
            meaning = "Nikmat yang Banyak",
            revelationType = "Makkiyah",
            totalAyahCount = 3,
            summary = "Surah terpendek tentang syukur atas nikmat yang melimpah.",
            ayahs = listOf(
                QuranAyah(1, "اِنَّآ اَعْطَيْنٰكَ الْكَوْثَرَۗ", "Innaa a'thainaakal-kautsar", "Sungguh, Kami telah memberimu (Muhammad) nikmat yang banyak."),
                QuranAyah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْۗ", "Fashalli lirabbika wanhar", "Maka laksanakanlah sholat karena Tuhanmu, dan berkurbanlah (sebagai ibadah dan mendekatkan diri kepada Allah)."),
                QuranAyah(3, "اِنَّ شَانِئَكَ هُوَ الْاَبْتَرُ ࣖ", "Inna syaani-aka huwal-abtar", "Sungguh, orang-orang yang membencimu dialah yang terputus (dari rahmat Allah)."),
            )
        ),
        QuranSurah(
            number = 109,
            nameLatin = "Al-Kafirun",
            nameArabic = "الكافرون",
            meaning = "Orang-Orang Kafir",
            revelationType = "Makkiyah",
            totalAyahCount = 6,
            summary = "Keteguhan akidah dan prinsip toleransi dalam beragama.",
            ayahs = listOf(
                QuranAyah(1, "قُلْ يٰٓاَيُّهَا الْكٰفِرُوْنَۙ", "Qul yaa ayyuhal-kaafiruun", "Katakanlah (Muhammad), \"Wahai orang-orang kafir!\""),
                QuranAyah(2, "لَآ اَعْبُدُ مَا تَعْبُدُوْنَۙ", "Laa a'budu maa ta'buduun", "Aku tidak akan menyembah apa yang kamu sembah,"),
                QuranAyah(3, "وَلَآ اَنْتُمْ عٰبِدُوْنَ مَآ اَعْبُدُۚ", "Wa laa antum 'aabiduuna maa a'bud", "dan kamu bukan penyembah apa yang aku sembah,"),
                QuranAyah(4, "وَلَآ اَنَا۠ عَابِدٌ مَّا عَبَدْتُّمْۙ", "Wa laa ana 'aabidum-maa 'abattum", "dan aku tidak pernah menjadi penyembah apa yang kamu sembah,"),
                QuranAyah(5, "وَلَآ اَنْتُمْ عٰبِدُوْنَ مَآ اَعْبُدُۗ", "Wa laa antum 'aabiduuna maa a'bud", "dan kamu tidak pernah (pula) menjadi penyembah apa yang aku sembah."),
                QuranAyah(6, "لَكُمْ دِيْنُكُمْ وَلِيَ دِيْنِ ࣖ", "Lakum diinukum wa liya diin", "Untukmu agamamu, dan untukku agamaku.\""),
            )
        ),
        QuranSurah(
            number = 110,
            nameLatin = "An-Nasr",
            nameArabic = "النصر",
            meaning = "Pertolongan",
            revelationType = "Madaniyah",
            totalAyahCount = 3,
            summary = "Pertolongan Allah datang beserta kemenangan; perbanyak tasbih & istighfar.",
            ayahs = listOf(
                QuranAyah(1, "اِذَا جَاۤءَ نَصْرُ اللّٰهِ وَالْفَتْحُۙ", "Idzaa jaa-a nashrullaahi wal-fath", "Apabila telah datang pertolongan Allah dan kemenangan,"),
                QuranAyah(2, "وَرَاَيْتَ النَّاسَ يَدْخُلُوْنَ فِيْ دِيْنِ اللّٰهِ اَفْوَاجًاۙ", "Wa ra-aitan-naasa yadkhuluuna fii diinillaahi afwaajaa", "dan engkau melihat manusia berbondong-bondong masuk agama Allah,"),
                QuranAyah(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُۗ اِنَّهٗ كَانَ تَوَّابًا ࣖ", "Fasabbih bihamdi rabbika wastaghfirh, innahuu kaana tawwaabaa", "maka bertasbihlah dengan memuji Tuhanmu dan mohonlah ampunan kepada-Nya. Sungguh, Dia Maha Penerima tobat."),
            )
        ),
        QuranSurah(
            number = 112,
            nameLatin = "Al-Ikhlas",
            nameArabic = "الإخلاص",
            meaning = "Ikhlas / Kemurnian Keesaan",
            revelationType = "Makkiyah",
            totalAyahCount = 4,
            summary = "Inti tauhid; nilainya setara sepertiga Al-Quran.",
            ayahs = listOf(
                QuranAyah(1, "قُلْ هُوَ اللّٰهُ اَحَدٌۚ", "Qul huwallaahu ahad", "Katakanlah (Muhammad), \"Dialah Allah, Yang Maha Esa.\""),
                QuranAyah(2, "اَللّٰهُ الصَّمَدُۚ", "Allaahush-shamad", "Allah tempat meminta segala sesuatu."),
                QuranAyah(3, "لَمْ يَلِدْ وَلَمْ يُوْلَدْۙ", "Lam yalid wa lam yuulad", "(Allah) tidak beranak dan tidak pula diperanakkan."),
                QuranAyah(4, "وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ ࣖ", "Wa lam yakul-lahuu kufuwan ahad", "Dan tidak ada sesuatu yang setara dengan Dia."),
            )
        ),
        QuranSurah(
            number = 113,
            nameLatin = "Al-Falaq",
            nameArabic = "الفلق",
            meaning = "Waktu Subuh",
            revelationType = "Makkiyah",
            totalAyahCount = 5,
            summary = "Permohonan perlindungan kepada Allah dari segala keburukan.",
            ayahs = listOf(
                QuranAyah(1, "قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِۙ", "Qul a'uudzu birabbil-falaq", "Katakanlah, \"Aku berlindung kepada Tuhan yang menguasai subuh (fajar),"),
                QuranAyah(2, "مِنْ شَرِّ مَا خَلَقَۙ", "Min syarri maa khalaq", "dari kejahatan (makhluk yang) Dia ciptakan,"),
                QuranAyah(3, "وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَۙ", "Wa min syarri ghaasiqin idzaa waqab", "dan dari kejahatan malam apabila telah gelap gulita,"),
                QuranAyah(4, "وَمِنْ شَرِّ النَّفّٰثٰتِ فِى الْعُقَدِۙ", "Wa min syarrin-naffaatsaati fil-'uqad", "dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya),"),
                QuranAyah(5, "وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ ࣖ", "Wa min syarri haasidin idzaa hasad", "dan dari kejahatan orang yang dengki apabila dia dengki.\""),
            )
        ),
        QuranSurah(
            number = 114,
            nameLatin = "An-Nas",
            nameArabic = "الناس",
            meaning = "Manusia",
            revelationType = "Makkiyah",
            totalAyahCount = 6,
            summary = "Permohonan perlindungan dari bisikan kejahatan ke dalam dada manusia.",
            ayahs = listOf(
                QuranAyah(1, "قُلْ اَعُوْذُ بِرَبِّ النَّاسِۙ", "Qul a'uudzu birabbin-naas", "Katakanlah, \"Aku berlindung kepada Tuhannya manusia,"),
                QuranAyah(2, "مَلِكِ النَّاسِۙ", "Malikin-naas", "Raja manusia,"),
                QuranAyah(3, "اِلٰهِ النَّاسِۙ", "Ilaahin-naas", "sembahan manusia,"),
                QuranAyah(4, "مِنْ شَرِّ الْوَسْوَاسِ ەۙ الْخَنَّاسِۙ", "Min syarril-waswaasil-khannaas", "dari kejahatan (bisikan) setan yang bersembunyi,"),
                QuranAyah(5, "الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِۙ", "Alladzii yuwaswisu fii shuduurin-naas", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
                QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ ࣖ", "Minal-jinnati wan-naas", "dari (golongan) jin dan manusia.\""),
            )
        ),
    )

    fun surahByNumber(number: Int): QuranSurah =
        surahs.firstOrNull { it.number == number } ?: surahs.first()
}
