package com.example.data.content

import com.example.data.model.Lesson
import com.example.data.model.QuestionType
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion

data class CuratedCurriculumBundle(
    val category: QuizCategory,
    val lesson: Lesson,
    val questions: List<QuizQuestion>
)

internal object CuratedQuizLibrary {

    private fun mc(
        id: String,
        lessonId: String,
        catId: String,
        order: Long,
        qEn: String,
        qBn: String,
        arabic: String = "",
        optEn: List<String>,
        optBn: List<String>,
        correctIndex: Long,
        expEn: String,
        expBn: String,
        ref: String
    ) = QuizQuestion(
        id = id,
        lessonId = lessonId,
        categoryId = catId,
        type = QuestionType.MULTIPLE_CHOICE.key,
        questionEn = qEn,
        questionBn = qBn,
        arabicText = arabic,
        optionsEn = optEn,
        optionsBn = optBn,
        correctIndex = correctIndex,
        explanationEn = expEn,
        explanationBn = expBn,
        referenceSource = ref,
        orderIndex = order
    )

    private fun tf(
        id: String,
        lessonId: String,
        catId: String,
        order: Long,
        qEn: String,
        qBn: String,
        isTrue: Boolean,
        expEn: String,
        expBn: String,
        ref: String
    ) = QuizQuestion(
        id = id,
        lessonId = lessonId,
        categoryId = catId,
        type = QuestionType.TRUE_FALSE.key,
        questionEn = qEn,
        questionBn = qBn,
        optionsEn = listOf("True", "False"),
        optionsBn = listOf("সত্য", "মিথ্যা"),
        correctIndex = if (isTrue) 0L else 1L,
        explanationEn = expEn,
        explanationBn = expBn,
        referenceSource = ref,
        orderIndex = order
    )

    val bundles: List<CuratedCurriculumBundle> = listOf(
        // 1. Stories of the Prophets (Qisas al-Anbiya)
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_prophets",
                titleEn = "Stories of the Prophets",
                titleBn = "নবীদের কাহিনী",
                descriptionEn = "Authentic lessons from the lives of Allah's Prophets (Qisas al-Anbiya)",
                descriptionBn = "কুরআন ও সুন্নাহর আলোকে নবীদের জীবনী থেকে শিক্ষা",
                iconName = "auto_stories",
                orderIndex = 0L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_prophets",
                categoryId = "cur_cat_prophets",
                titleEn = "Stories of the Prophets (Qisas al-Anbiya)",
                titleBn = "নবীদের কাহিনী (কাসাসুল আম্বিয়া)",
                descriptionEn = "Test your knowledge of Adam, Nuh, Ibrahim, Yusuf, Musa, Yunus & Isa (AS)",
                descriptionBn = "আদম, নূহ, ইবরাহীম, ইউসুফ, মূসা, ইউনুস ও ঈসা (আ.)-এর কাহিনীভিত্তিক কুইজ",
                levelNumber = 1L,
                xpReward = 30L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_p1", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 0L,
                    qEn = "Which Surah of the Noble Quran is described by Allah as 'Ahsan al-Qasas' (the best of stories)?",
                    qBn = "পবিত্র কুরআনের কোন সূরাকে আল্লাহ 'আহসানুল কাসাস' (সর্বোত্তম কাহিনী) বলেছেন?",
                    optEn = listOf("Surah Yusuf", "Surah Al-Kahf", "Surah Maryam", "Surah Ibrahim"),
                    optBn = listOf("সূরা ইউসুফ", "সূরা আল-কাহফ", "সূরা মরিয়ম", "সূরা ইবরাহীম"),
                    correctIndex = 0L,
                    expEn = "Allah opens Surah Yusuf (12:3) by calling the narrative revealed to Prophet Muhammad ﷺ the best of stories.",
                    expBn = "আল্লাহ সূরা ইউসুফের ৩নং আয়াতে এই কাহিনীকে 'আহসানুল কাসাস' বা সর্বোত্তম কাহিনী বলে উল্লেখ করেছেন।",
                    ref = "Quran 12:3"
                ),
                mc(
                    id = "cur_q_p2", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 1L,
                    qEn = "For how many years did Prophet Nuh (AS) invite his people to Tawhid before the Flood?",
                    qBn = "মহাপ্লাবনের আগে হযরত নূহ (আ.) তাঁর জাতিকে কত বছর ধরে তাওহীদের দাওয়াত দিয়েছিলেন?",
                    optEn = listOf("40 years", "309 years", "950 years", "120 years"),
                    optBn = listOf("৪০ বছর", "৩০৯ বছর", "৯৫০ বছর", "১২০ বছর"),
                    correctIndex = 2L,
                    expEn = "Surah Al-Ankabut (29:14) explicitly states that Nuh (AS) remained among his people for one thousand years less fifty (950 years).",
                    expBn = "সূরা আনকাবূতের ১৪নং আয়াতে বলা হয়েছে তিনি পঞ্চাশ বছর কম এক হাজার বছর অর্থাৎ ৯৫০ বছর অবস্থান করেছিলেন।",
                    ref = "Quran 29:14"
                ),
                mc(
                    id = "cur_q_p3", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 2L,
                    qEn = "What did Allah command the blazing fire to become when Prophet Ibrahim (AS) was thrown into it?",
                    qBn = "হযরত ইবরাহীম (আ.)-কে অগ্নিকুণ্ডে নিক্ষেপ করা হলে আল্লাহ আগুনকে কী হওয়ার আদেশ দিয়েছিলেন?",
                    optEn = listOf("Extinguished instantly", "Coolness and peace", "Rain and wind", "A stone wall"),
                    optBn = listOf("তাৎক্ষণিক নিভে যাওয়া", "শীতল ও নিরাপদ", "বৃষ্টি ও বাতাস", "পাথরের দেয়াল"),
                    correctIndex = 1L,
                    expEn = "Allah said: 'O fire, be coolness and peace upon Ibrahim!' (Quran 21:69).",
                    expBn = "আল্লাহ বলেছিলেন: 'হে আগুন, তুমি ইবরাহীমের জন্য শীতল ও শান্তিদায়ক হয়ে যাও!' (সূরা আম্বিয়া ২১:৬৯)।",
                    ref = "Quran 21:69"
                ),
                mc(
                    id = "cur_q_p4", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 3L,
                    qEn = "Which Dua did Prophet Yunus (AS) recite in the belly of the great fish?",
                    qBn = "হযরত ইউনুস (আ.) মাছের পেটে কোন তাসবীহ বা দোয়া পাঠ করেছিলেন?",
                    arabic = "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
                    optEn = listOf(
                        "La ilaha illa Anta Subhanaka inni kuntu minaz-zalimin",
                        "HasbunAllahu wa ni'mal Wakil",
                        "Rabbana atina fid-dunya hasanah",
                        "SubhanAllahi wa bihamdihi"
                    ),
                    optBn = listOf(
                        "লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নী কুনতু মিনায যালিমীন",
                        "হাসবুনাল্লাহু ওয়া নি'মাল ওয়াকীল",
                        "রাব্বানা আতিনা ফিদ্দুনিয়া হাসানাহ",
                        "সুবহানাল্লাহি ওয়া বিহামদিহি"
                    ),
                    correctIndex = 0L,
                    expEn = "Allah responded to Yunus (AS) and promised: 'And thus do We save the believers.'",
                    expBn = "আল্লাহ তাঁর দোয়া কবুল করে মুক্তি দেন এবং বলেন—এভাবেই তিনি মুমিনদের রক্ষা করেন।",
                    ref = "Quran 21:87-88"
                ),
                tf(
                    id = "cur_q_p5", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 4L,
                    qEn = "Prophet Musa (AS) is the Prophet mentioned by name most often in the Noble Quran.",
                    qBn = "পবিত্র কুরআনে নাম উল্লেখের দিক থেকে হযরত মূসা (আ.)-এর নামই সবচেয়ে বেশিবার এসেছে।",
                    isTrue = true,
                    expEn = "Prophet Musa (AS) is mentioned over 130 times across many Surahs, teaching lessons of trust in Allah.",
                    expBn = "হযরত মূসা (আ.)-এর নাম কুরআনে ১৩০ বারেরও বেশি এসেছে, যা ঈমান ও ধৈর্যের গভীর শিক্ষা দেয়।",
                    ref = "Noble Quran"
                ),
                mc(
                    id = "cur_q_p6", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 5L,
                    qEn = "Which two Prophets raised the foundations of the Sacred Ka'bah in Makkah?",
                    qBn = "পবিত্র মক্কায় কোন দুই নবী কাবা শরীফের ভিত্তি পুনর্নির্মাণ করেছিলেন?",
                    optEn = listOf(
                        "Musa & Harun (AS)",
                        "Ibrahim & Ismail (AS)",
                        "Dawud & Sulaiman (AS)",
                        "Adam & Idris (AS)"
                    ),
                    optBn = listOf(
                        "মূসা ও হারূন (আ.)",
                        "ইবরাহীম ও ইসমাঈল (আ.)",
                        "দাউদ ও সুলাইমান (আ.)",
                        "আদম ও ইদরীস (আ.)"
                    ),
                    correctIndex = 1L,
                    expEn = "Ibrahim and Ismail (AS) raised the foundations of the House while praying 'Rabbana taqabbal minna'.",
                    expBn = "ইবরাহীম (আ.) ও তাঁর পুত্র ইসমাঈল (আ.) 'রাব্বানা তাকাব্বাল মিন্না' দোয়া পড়তে পড়তে কাবা ঘর নির্মাণ করেন।",
                    ref = "Quran 2:127"
                )
            )
        ),

        // 2. Sahih Hadith & Sunnah
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_hadith",
                titleEn = "Sahih Hadith & Sunnah",
                titleBn = "সহীহ হাদীস ও সুন্নাহ",
                descriptionEn = "Authentic teachings of Prophet Muhammad ﷺ from Bukhari & Muslim",
                descriptionBn = "বুখারী ও মুসলিম শরীফ থেকে নবীজী ﷺ-এর প্রামাণিক শিক্ষা",
                iconName = "menu_book",
                orderIndex = 1L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_hadith",
                categoryId = "cur_cat_hadith",
                titleEn = "Sahih Hadith & Sunnah",
                titleBn = "সহীহ হাদীস ও সুন্নাহ",
                descriptionEn = "Core Prophetic traditions every Muslim should know and practice",
                descriptionBn = "প্রতিটি মুসলিমের জানা ও আমলযোগ্য মৌলিক হাদীসসমূহ",
                levelNumber = 1L,
                xpReward = 25L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_h1", lessonId = "cur_les_hadith", catId = "cur_cat_hadith", order = 0L,
                    qEn = "Which famous Hadith opens Sahih al-Bukhari as Hadith #1?",
                    qBn = "কোন প্রসিদ্ধ হাদীসটি সহীহ আল-বুখারীর ১ নম্বর হাদীস হিসেবে স্থান পেয়েছে?",
                    optEn = listOf(
                        "Actions are judged only by intentions",
                        "Cleanliness is half of faith",
                        "Do not get angry",
                        "A smile is charity"
                    ),
                    optBn = listOf(
                        "সকল আমল নিয়তের ওপর নির্ভরশীল",
                        "পবিত্রতা ঈমানের অর্ধেক",
                        "রাগ করো না",
                        "হাসিমুখ একটি সাদাকাহ"
                    ),
                    correctIndex = 0L,
                    expEn = "Imam al-Bukhari opened his Sahih with 'Innamal a'malu bin-niyyat' to remind seekers of sincerity.",
                    expBn = "ইমাম বুখারী (রহ.) নিয়তের বিশুদ্ধতা স্মরণ করিয়ে দিতে 'ইন্নামাল আ'মালু বিন-নিয়্যাত' দিয়ে গ্রন্থটি শুরু করেছেন।",
                    ref = "Sahih al-Bukhari #1"
                ),
                mc(
                    id = "cur_q_h2", lessonId = "cur_les_hadith", catId = "cur_cat_hadith", order = 1L,
                    qEn = "According to Sahih Muslim, what fills the Scale (Mizan) of good deeds?",
                    qBn = "সহীহ মুসলিমের হাদীস অনুযায়ী কোন জিকিরটি আমলের পাল্লা (মীযান) পূর্ণ করে দেয়?",
                    optEn = listOf("Alhamdulillah", "Astaghfirullah", "MashAllah", "Amin"),
                    optBn = listOf("আলহামদুলিল্লাহ", "আস্তাগফিরুল্লাহ", "মাশাআল্লাহ", "আমীন"),
                    correctIndex = 0L,
                    expEn = "The Prophet ﷺ said: 'Purity is half of faith, and Alhamdulillah fills the Scale.'",
                    expBn = "রাসূল ﷺ বলেছেন: 'পবিত্রতা ঈমানের অর্ধেক, আর আলহামদুলিল্লাহ মীযানের পাল্লা পূর্ণ করে দেয়।' ",
                    ref = "Sahih Muslim #223"
                ),
                mc(
                    id = "cur_q_h3", lessonId = "cur_les_hadith", catId = "cur_cat_hadith", order = 2L,
                    qEn = "When a person asked the Prophet ﷺ who is most deserving of good companionship, whom did he mention first three times?",
                    qBn = "সদ্ব্যবহার পাওয়ার সবচেয়ে বেশি হকদার কে—প্রশ্নের উত্তরে রাসূল ﷺ পরপর তিনবার কার কথা বলেছেন?",
                    optEn = listOf("Your father", "Your mother", "Your teacher", "Your neighbor"),
                    optBn = listOf("তোমার বাবা", "তোমার মা", "তোমার শিক্ষক", "তোমার প্রতিবেশী"),
                    correctIndex = 1L,
                    expEn = "He replied 'Your mother' three times before saying 'Then your father.'",
                    expBn = "তিনি তিনবার 'তোমার মা' বলার পর চতুর্থবারে 'তোমার বাবা' বলেছেন।",
                    ref = "Sahih al-Bukhari #5971"
                ),
                tf(
                    id = "cur_q_h4", lessonId = "cur_les_hadith", catId = "cur_cat_hadith", order = 3L,
                    qEn = "Giving charity in the path of Allah decreases a Muslim's true wealth.",
                    qBn = "আল্লাহর রাস্তায় দান-সাদাকাহ করলে মানুষের প্রকৃত সম্পদ কমে যায়।",
                    isTrue = false,
                    expEn = "In Sahih Muslim #2588, the Prophet ﷺ promised: 'Charity never decreases wealth.'",
                    expBn = "সহীহ মুসলিম (#২৫৮৮) অনুযায়ী নবীজী ﷺ বলেছেন: 'সাদাকাহ কখনো সম্পদ কমায় না।' ",
                    ref = "Sahih Muslim #2588"
                ),
                mc(
                    id = "cur_q_h5", lessonId = "cur_les_hadith", catId = "cur_cat_hadith", order = 4L,
                    qEn = "Which three deeds continue benefitting a person even after death?",
                    qBn = "মৃত্যুর পরও কোন তিনটি আমলের সওয়াব মানুষের কাছে পৌঁছাতে থাকে?",
                    optEn = listOf(
                        "Ongoing charity, beneficial knowledge, and a righteous child who prays for them",
                        "Gold, houses, and fame",
                        "Travel, trade, and poetry",
                        "Sleep, silence, and solitude"
                    ),
                    optBn = listOf(
                        "সাদাকায়ে জারিয়াহ, উপকারী ইলম এবং নেক সন্তান যে দোয়া করে",
                        "সোনা, বাড়ি ও খ্যাতি",
                        "ভ্রমণ, ব্যবসা ও কবিতা",
                        "ঘুম, নীরবতা ও নির্জনতা"
                    ),
                    correctIndex = 0L,
                    expEn = "Reported by Abu Hurayrah (RA) in Sahih Muslim #1631.",
                    expBn = "আবু হুরায়রা (রা.) বর্ণিত সহীহ মুসলিমের (#১৬৩১) প্রসিদ্ধ হাদীসে এই তিনটির কথা এসেছে।",
                    ref = "Sahih Muslim #1631"
                )
            )
        ),

        // 3. Noble Quran & Tafsir
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_quran",
                titleEn = "Noble Quran & Tafsir",
                titleBn = "পবিত্র কুরআন ও তাফসীর",
                descriptionEn = "Discover the Surahs, virtues, and timeless guidance of the Quran",
                descriptionBn = "পবিত্র কুরআনের সূরা, ফজিলত ও চিরন্তন হেদায়েত জানুন",
                iconName = "book",
                orderIndex = 2L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_quran",
                categoryId = "cur_cat_quran",
                titleEn = "Noble Quran & Tafsir",
                titleBn = "পবিত্র কুরআন ও তাফসীর",
                descriptionEn = "Key facts, great verses, and Surahs of Allah's Final Book",
                descriptionBn = "আল্লাহর সর্বশেষ কিতাবের গুরুত্বপূর্ণ আয়াত ও সূরার পরিচিতি",
                levelNumber = 1L,
                xpReward = 25L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_q1", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 0L,
                    qEn = "Which single verse of the Quran did the Prophet ﷺ identify as the greatest Ayah?",
                    qBn = "রাসূলুল্লাহ ﷺ পবিত্র কুরআনের কোন আয়াতটিকে সর্বশ্রেষ্ঠ আয়াত হিসেবে অভিহিত করেছেন?",
                    optEn = listOf("Ayat al-Kursi (2:255)", "Surah Al-Ikhlas", "Surah Al-Asr", "Bismillah"),
                    optBn = listOf("আয়াতুল কুরসী (২:২৫৫)", "সূরা আল-ইখলাস", "সূরা আল-আসর", "বিসমিল্লাহ"),
                    correctIndex = 0L,
                    expEn = "In Sahih Muslim #810, the Prophet ﷺ affirmed to Ubayy ibn Ka'b (RA) that Ayat al-Kursi is the greatest verse.",
                    expBn = "সহীহ মুসলিম (#৮১০) অনুযায়ী উবাই ইবনু কা'ব (রা.)-কে নবীজী ﷺ আয়াতুল কুরসীকে সর্বশ্রেষ্ঠ আয়াত বলেছেন।",
                    ref = "Sahih Muslim #810 / Quran 2:255"
                ),
                mc(
                    id = "cur_q_q2", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 1L,
                    qEn = "How many Surahs are in the Noble Quran?",
                    qBn = "পবিত্র কুরআনে মোট কয়টি সূরা রয়েছে?",
                    optEn = listOf("110", "114", "120", "99"),
                    optBn = listOf("১১০টি", "১১৪টি", "১২০টি", "৯৯টি"),
                    correctIndex = 1L,
                    expEn = "The Quran begins with Surah Al-Fatihah (1) and concludes with Surah An-Nas (114).",
                    expBn = "পবিত্র কুরআন সূরা ফাতিহা (১) দিয়ে শুরু হয়ে সূরা নাস (১১৪) দিয়ে শেষ হয়েছে।",
                    ref = "Noble Quran"
                ),
                mc(
                    id = "cur_q_q3", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 2L,
                    qEn = "Which Surah is equal to one-third of the Quran in reward?",
                    qBn = "সওয়াবের দিক থেকে কোন সূরাটি এক-তৃতীয়াংশ কুরআনের সমান?",
                    optEn = listOf("Surah Al-Ikhlas", "Surah Al-Kawthar", "Surah Al-Fil", "Surah Quraish"),
                    optBn = listOf("সূরা আল-ইখলাস", "সূরা আল-কাওসার", "সূরা আল-ফীল", "সূরা কুরাইশ"),
                    correctIndex = 0L,
                    expEn = "Surah Al-Ikhlas purely describes the Oneness of Allah (Tawhid), earning the reward of one-third of the Quran.",
                    expBn = "সূরা ইখলাসে আল্লাহর একত্ববাদের বিশুদ্ধ ঘোষণা থাকায় এর পাঠ এক-তৃতীয়াংশ কুরআনের সমান সওয়াব দেয়।",
                    ref = "Sahih al-Bukhari #5013"
                ),
                tf(
                    id = "cur_q_q4", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 3L,
                    qEn = "The very first word revealed to Prophet Muhammad ﷺ in Cave Hira was 'Iqra' (Read).",
                    qBn = "হেরা গুহায় হযরত মুহাম্মাদ ﷺ-এর ওপর নাযিল হওয়া প্রথম শব্দ ছিল 'ইকরা' (পড়ুন)।",
                    isTrue = true,
                    expEn = "Surah Al-Alaq (96:1) begins: 'Read in the name of your Lord who created.'",
                    expBn = "সূরা আলাকের (৯৬:১) প্রথম শব্দই ছিল 'ইকরা বিসমি রাব্বিকাল্লাযী খালাক'—পড়ুন আপনার রবের নামে।",
                    ref = "Quran 96:1 / Bukhari #3"
                ),
                mc(
                    id = "cur_q_q5", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 4L,
                    qEn = "Which Surah is the only Surah in the Quran that does not begin with Bismillah?",
                    qBn = "পবিত্র কুরআনের কোন একমাত্র সূরাটির শুরুতে 'বিসমিল্লাহ' নেই?",
                    optEn = listOf("Surah At-Tawbah", "Surah Yasin", "Surah Al-Mulk", "Surah Al-Anfal"),
                    optBn = listOf("সূরা আত-তাওবাহ", "সূরা ইয়াসীন", "সূরা আল-মুলক", "সূরা আল-আনফাল"),
                    correctIndex = 0L,
                    expEn = "Surah At-Tawbah (Surah 9) does not open with Bismillah, whereas Surah An-Naml (27:30) contains an extra Bismillah inside.",
                    expBn = "সূরা আত-তাওবাহ (৯ নং সূরা)-এর শুরুতে বিসমিল্লাহ নেই, তবে সূরা নামলে (২৭:৩০) ভেতরে আরেকটি বিসমিল্লাহ রয়েছে।",
                    ref = "Quran 9:1"
                )
            )
        ),

        // 4. Seerah of Prophet Muhammad SAW
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_seerah",
                titleEn = "Seerah of Prophet Muhammad ﷺ",
                titleBn = "নবীজী ﷺ-এর সীরাত",
                descriptionEn = "Journey through the blessed life of the Final Messenger ﷺ",
                descriptionBn = "শেষ নবী হযরত মুহাম্মাদ ﷺ-এর পবিত্র জীবনচরিত",
                iconName = "mosque",
                orderIndex = 3L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_seerah",
                categoryId = "cur_cat_seerah",
                titleEn = "Seerah of Prophet Muhammad (SAW)",
                titleBn = "রাসূলুল্লাহ ﷺ-এর সীরাত",
                descriptionEn = "From Makkah and Cave Hira to Madinah and the Farewell Sermon",
                descriptionBn = "মক্কা, হেরা গুহা, হিজরত ও মদীনার সোনালি অধ্যায়",
                levelNumber = 1L,
                xpReward = 25L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_s1", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 0L,
                    qEn = "By what noble title was Prophet Muhammad ﷺ known in Makkah even before prophethood?",
                    qBn = "নবুওয়ত লাভের পূর্বেই মক্কাবাসী হযরত মুহাম্মাদ ﷺ-কে কোন উপাধিতে ডাকত?",
                    optEn = listOf("Al-Amin (The Trustworthy)", "Al-Malik", "Al-Farooq", "Saifullah"),
                    optBn = listOf("আল-আমীন (বিশ্বস্ত)", "আল-মালিক", "আল-ফারুক", "সাইফুল্লাহ"),
                    correctIndex = 0L,
                    expEn = "His honesty was so renowned that even opponents entrusted him with their valuables.",
                    expBn = "তাঁর অতুলনীয় সততার কারণে শত্রুরাও তাঁর কাছে নিজেদের মূল্যবান আমানত গচ্ছিত রাখত।",
                    ref = "Sahih al-Bukhari #3850"
                ),
                mc(
                    id = "cur_q_s2", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 1L,
                    qEn = "Who was the very first person to believe in Prophet Muhammad ﷺ upon the first revelation?",
                    qBn = "প্রথম ওহী নাযিলের পর সর্বপ্রথম কে ইসলাম গ্রহণ করে নবীজী ﷺ-এর পাশে দাঁড়িয়েছিলেন?",
                    optEn = listOf(
                        "Sayyidah Khadijah (RA)",
                        "Abu Jahl",
                        "Bilal ibn Rabah (RA)",
                        "Khalid ibn al-Walid (RA)"
                    ),
                    optBn = listOf(
                        "উম্মুল মুমিনীন খাদিজা (রা.)",
                        "আবু জাহল",
                        "বিলাল ইবনু রাবাহ (রা.)",
                        "খালিদ ইবনুল ওয়ালীদ (রা.)"
                    ),
                    correctIndex = 0L,
                    expEn = "Sayyidah Khadijah (RA) immediately comforted him and affirmed Allah would never disgrace him.",
                    expBn = "হযরত খাদিজা (রা.) সাথে সাথেই নবীজীকে সান্ত্বনা দেন এবং সর্বপ্রথম ঈমান আনেন।",
                    ref = "Sahih al-Bukhari #3"
                ),
                mc(
                    id = "cur_q_s3", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 2L,
                    qEn = "Who accompanied the Prophet ﷺ inside Cave Thawr during the Hijrah to Madinah?",
                    qBn = "মদীনায় হিজরতের সময় সাওর গুহায় নবীজী ﷺ-এর সাথে কে ছিলেন?",
                    optEn = listOf("Abu Bakr as-Siddiq (RA)", "Umar (RA)", "Uthman (RA)", "Hamzah (RA)"),
                    optBn = listOf("আবু বকর সিদ্দীক (রা.)", "উমর (রা.)", "উসমান (রা.)", "হামযা (রা.)"),
                    correctIndex = 0L,
                    expEn = "In Cave Thawr, the Prophet ﷺ comforted Abu Bakr (RA): 'Do not grieve; indeed Allah is with us.'",
                    expBn = "সাওর গুহায় নবীজী ﷺ আবু বকর (রা.)-কে সান্ত্বনা দিয়ে বলেছিলেন: 'চিন্তা করো না, নিশ্চয়ই আল্লাহ আমাদের সাথে আছেন।' ",
                    ref = "Quran 9:40"
                ),
                tf(
                    id = "cur_q_s4", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 3L,
                    qEn = "At the Conquest of Makkah, the Prophet ﷺ forgave the Quraysh who had persecuted Muslims for years.",
                    qBn = "মক্কা বিজয়ের দিন নবীজী ﷺ বছরের পর বছর নির্যাতনকারী কুরাইশদের ক্ষমা করে দিয়েছিলেন।",
                    isTrue = true,
                    expEn = "He echoed Prophet Yusuf's words: 'No blame upon you today; go, for you are free.'",
                    expBn = "তিনি ইউসুফ (আ.)-এর কথার পুনরাবৃত্তি করে বলেছিলেন: 'আজ তোমাদের প্রতি কোনো অভিযোগ নেই, যাও তোমরা মুক্ত।' ",
                    ref = "Classical Seerah / Ibn Hisham"
                ),
                mc(
                    id = "cur_q_s5", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 4L,
                    qEn = "According to the Farewell Sermon, what is the only criterion of superiority before Allah?",
                    qBn = "বিদায় হজের ভাষণ অনুযায়ী আল্লাহর কাছে মানুষের মর্যাদার একমাত্র মাপকাঠি কী?",
                    optEn = listOf("Lineage", "Wealth", "Taqwa (God-consciousness)", "Language"),
                    optBn = listOf("বংশমর্যাদা", "ধন-সম্পদ", "তাকওয়া ও সৎকর্ম", "ভাষা"),
                    correctIndex = 2L,
                    expEn = "Aligned with Quran 49:13: 'Indeed, the most noble of you in the sight of Allah is the most righteous (Atqakum).' ",
                    expBn = "কুরআন (৪৯:১৩) ও বিদায় হজের ভাষণে ঘোষিত হয়েছে—আল্লাহর কাছে সেই সবচেয়ে সম্মানিত যে সবচেয়ে বেশি মুত্তাকী।",
                    ref = "Quran 49:13 & Musnad Ahmad #23489"
                )
            )
        ),

        // 5. Fiqh & Pillars of Islam
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_fiqh",
                titleEn = "Fiqh & Pillars of Islam",
                titleBn = "নামাজ, রোজা, যাকাত ও হজ",
                descriptionEn = "Essential rulings on Salah, Wudu, Fasting, Zakat & Hajj",
                descriptionBn = "পবিত্রতা, নামাজ, রোজা, যাকাত ও হজের প্রয়োজনীয় মাসআলা",
                iconName = "star",
                orderIndex = 4L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_fiqh",
                categoryId = "cur_cat_fiqh",
                titleEn = "Fiqh & Pillars of Islam",
                titleBn = "ইসলামের পঞ্চস্তম্ভ ও ফিকহ",
                descriptionEn = "Strengthen your daily worship according to authentic Sunnah",
                descriptionBn = "সুন্নাহর আলোকে দৈনন্দিন ইবাদত বিশুদ্ধ করার পাঠ",
                levelNumber = 1L,
                xpReward = 25L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_f1", lessonId = "cur_les_fiqh", catId = "cur_cat_fiqh", order = 0L,
                    qEn = "How many obligatory (Fard) daily prayers are prescribed upon every adult Muslim?",
                    qBn = "প্রাপ্তবয়স্ক প্রতিটি মুসলিমের ওপর প্রতিদিন কত ওয়াক্ত ফরয নামাজ নির্ধারিত?",
                    optEn = listOf("3", "5", "7", "2"),
                    optBn = listOf("৩ ওয়াক্ত", "৫ ওয়াক্ত", "৭ ওয়াক্ত", "২ ওয়াক্ত"),
                    correctIndex = 1L,
                    expEn = "Fajr, Dhuhr, Asr, Maghrib, and Isha were prescribed during Al-Isra wal-Mi'raj.",
                    expBn = "মিরাজের রাতে ফজর, জোহর, আসর, মাগরিব ও এশা—এই পাঁচ ওয়াক্ত ফরয নামাজ নির্ধারিত হয়।",
                    ref = "Sahih al-Bukhari #349"
                ),
                mc(
                    id = "cur_q_f2", lessonId = "cur_les_fiqh", catId = "cur_cat_fiqh", order = 1L,
                    qEn = "In which Islamic month is fasting obligatory for able adult Muslims?",
                    qBn = "কোন হিজরী মাসে সামর্থ্যবান মুসলিমদের ওপর রোজা রাখা ফরয?",
                    optEn = listOf("Sha'ban", "Muharram", "Ramadan", "Shawwal"),
                    optBn = listOf("শা'বান", "মুহাররম", "রমজান", "শাওয়াল"),
                    correctIndex = 2L,
                    expEn = "Ramadan is the month in which the Quran was revealed as guidance for mankind (Quran 2:185).",
                    expBn = "রমজান মাসেই মানবজাতির হেদায়েত হিসেবে পবিত্র কুরআন নাযিল হয়েছে (সূরা বাকারা ২:১৮৫)।",
                    ref = "Quran 2:185"
                ),
                mc(
                    id = "cur_q_f3", lessonId = "cur_les_fiqh", catId = "cur_cat_fiqh", order = 2L,
                    qEn = "What is the standard annual Zakat rate on qualifying savings held for a full lunar year?",
                    qBn = "নিসাব পরিমাণ সঞ্চিত সম্পদ এক বছর পূর্ণ হলে কত শতাংশ যাকাত আদায় করতে হয়?",
                    optEn = listOf("1%", "2.5%", "5%", "10%"),
                    optBn = listOf("১%", "২.৫%", "৫%", "১০%"),
                    correctIndex = 1L,
                    expEn = "One-fortieth (2.5%) of qualifying net wealth above Nisab is paid annually to purify wealth and aid the needy.",
                    expBn = "নিসাবের অতিরিক্ত সম্পদের চল্লিশ ভাগের এক ভাগ বা ২.৫% যাকাত দেওয়া ফরয, যা সম্পদকে পবিত্র করে।",
                    ref = "Sahih al-Bukhari #1454"
                ),
                tf(
                    id = "cur_q_f4", lessonId = "cur_les_fiqh", catId = "cur_cat_fiqh", order = 3L,
                    qEn = "Performing Wudu (ablution) is a required condition for the validity of Salah.",
                    qBn = "নামাজ সহীহ হওয়ার জন্য ওযু (পবিত্রতা অর্জন) অন্যতম আবশ্যিক শর্ত।",
                    isTrue = true,
                    expEn = "The Prophet ﷺ said: 'Allah does not accept the prayer of any of you if he is without Wudu until he performs Wudu.'",
                    expBn = "নবীজী ﷺ বলেছেন: 'ওযু ছাড়া কারো নামাজ কবুল হয় না যতক্ষণ না সে ওযু করে।' ",
                    ref = "Sahih al-Bukhari #135"
                )
            )
        ),

        // 6. Companions of the Prophet (Sahaba)
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_sahaba",
                titleEn = "Companions of the Prophet",
                titleBn = "সাহাবাদের জীবনী",
                descriptionEn = "Learn from the noble generation praised in the Quran",
                descriptionBn = "কুরআনে প্রশংসিত মহান সাহাবায়ে কিরাম (রা.)-এর আদর্শ",
                iconName = "school",
                orderIndex = 5L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_sahaba",
                categoryId = "cur_cat_sahaba",
                titleEn = "Companions of the Prophet (Sahaba)",
                titleBn = "মহান সাহাবাদের জীবনী",
                descriptionEn = "Abu Bakr, Umar, Uthman, Ali, Bilal, Salman & Aishah (RA)",
                descriptionBn = "আবু বকর, উমর, উসমান, আলী, বিলাল ও আয়েশা (রা.)-এর পরিচয়",
                levelNumber = 1L,
                xpReward = 25L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_c1", lessonId = "cur_les_sahaba", catId = "cur_cat_sahaba", order = 0L,
                    qEn = "Which Companion was given the title 'Al-Farooq' (the Distinguisher between truth and falsehood)?",
                    qBn = "কোন সাহাবীকে 'আল-ফারুক' (সত্য ও মিথ্যার মাঝে পার্থক্যকারী) উপাধি দেওয়া হয়েছিল?",
                    optEn = listOf("Umar ibn al-Khattab (RA)", "Uthman ibn Affan (RA)", "Zayd ibn Harithah (RA)", "Mu'adh ibn Jabal (RA)"),
                    optBn = listOf("উমর ইবনুল খাত্তাব (রা.)", "উসমান ইবনু আফফান (রা.)", "যায়দ ইবনু হারিসা (রা.)", "মুআয ইবনু জাবাল (রা.)"),
                    correctIndex = 0L,
                    expEn = "Umar (RA)'s conversion strengthened the early Muslims to pray openly at the Ka'bah.",
                    expBn = "হযরত উমর (রা.)-এর ইসলাম গ্রহণের মাধ্যমে মক্কায় প্রকাশ্যে কাবার সামনে নামাজ আদায়ের সূচনা হয়।",
                    ref = "Sahih al-Bukhari #3863"
                ),
                mc(
                    id = "cur_q_c2", lessonId = "cur_les_sahaba", catId = "cur_cat_sahaba", order = 1L,
                    qEn = "Who served as the first Mu'adhin (caller to prayer) of Islam?",
                    qBn = "ইসলামের ইতিহাসে সর্বপ্রথম মুয়াযযিন কে ছিলেন?",
                    optEn = listOf("Bilal ibn Rabah (RA)", "Salman al-Farsi (RA)", "Talhah (RA)", "Sa'd ibn Abi Waqqas (RA)"),
                    optBn = listOf("বিলাল ইবনু রাবাহ (রা.)", "সালমান আল-ফারসী (রা.)", "তালহা (রা.)", "সা'দ ইবনু আবী ওয়াক্কাস (রা.)"),
                    correctIndex = 0L,
                    expEn = "Despite harsh torture saying 'Ahadun Ahad', Bilal (RA) remained steadfast and called the Adhan atop the Ka'bah.",
                    expBn = "কঠোর নির্যাতনের মধ্যেও 'আহাদুন আহাদ' বলে অবিচল থাকা বিলাল (রা.) ইসলামের প্রথম মুয়াযযিন ছিলেন।",
                    ref = "Sahih al-Bukhari #3754"
                ),
                mc(
                    id = "cur_q_c3", lessonId = "cur_les_sahaba", catId = "cur_cat_sahaba", order = 2L,
                    qEn = "Which Caliph purchased the Well of Rumah in Madinah and dedicated it for all Muslims?",
                    qBn = "কোন খলীফা মদীনায় 'বীরে রূমাহ' কূপটি কিনে মুসলিমদের জন্য ওয়াকফ করে দিয়েছিলেন?",
                    optEn = listOf("Uthman ibn Affan (RA)", "Ali ibn Abi Talib (RA)", "Abu Ubaidah (RA)", "Zubayr (RA)"),
                    optBn = listOf("উসমান ইবনু আফফান (রা.)", "আলী ইবনু আবী তালিব (রা.)", "আবু উবাইদাহ (রা.)", "যুবাইর (রা.)"),
                    correctIndex = 0L,
                    expEn = "The Prophet ﷺ gave Uthman (RA) glad tidings of Paradise for equipping the needy and purchasing the well.",
                    expBn = "রূমাহ কূপ ক্রয় করে দান করার কারণে রাসূল ﷺ হযরত উসমান (রা.)-কে জান্নাতের সুসংবাদ দেন।",
                    ref = "Sahih al-Bukhari #2778"
                ),
                mc(
                    id = "cur_q_c4", lessonId = "cur_les_sahaba", catId = "cur_cat_sahaba", order = 3L,
                    qEn = "Who is known as 'As-Siddiq' and became the first Caliph after the Prophet ﷺ?",
                    qBn = "'আস-সিদ্দীক' উপাধিতে ভূষিত এবং রাসূল ﷺ-এর পর প্রথম খলীফা কে ছিলেন?",
                    optEn = listOf("Abu Bakr (RA)", "Ali (RA)", "Abdullah ibn Abbas (RA)", "Anas ibn Malik (RA)"),
                    optBn = listOf("আবু বকর সিদ্দীক (রা.)", "আলী (রা.)", "আব্দুল্লাহ ইবনু আব্বাস (রা.)", "আনাস ইবনু মালিক (রা.)"),
                    correctIndex = 0L,
                    expEn = "Abu Bakr (RA) immediately believed the Prophet ﷺ on the night of Al-Isra wal-Mi'raj without hesitation.",
                    expBn = "মিরাজের ঘটনা শোনামাত্রই বিনা দ্বিধায় বিশ্বাস স্থাপন করায় তিনি 'আস-সিদ্দীক' উপাধি পান।",
                    ref = "Sahih al-Bukhari #3661"
                )
            )
        ),

        // 7. Daily Dua & Adhkar
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_dua",
                titleEn = "Daily Dua & Adhkar",
                titleBn = "দোয়া ও জিকির",
                descriptionEn = "Authentic prophetic supplications for peace, guidance & protection",
                descriptionBn = "শান্তি, হেদায়েত ও নিরাপত্তার জন্য মাসনূন দোয়া ও জিকির",
                iconName = "auto_awesome",
                orderIndex = 6L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_dua",
                categoryId = "cur_cat_dua",
                titleEn = "Daily Dua & Adhkar",
                titleBn = "প্রতিদিনের দোয়া ও জিকির",
                descriptionEn = "Essential Quranic and Sunnah Duas for every Muslim home",
                descriptionBn = "দৈনন্দিন জীবনে কুরআন ও সুন্নাহর গুরুত্বপূর্ণ দোয়াসমূহ",
                levelNumber = 1L,
                xpReward = 20L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_d1", lessonId = "cur_les_dua", catId = "cur_cat_dua", order = 0L,
                    qEn = "Which short phrase did the Prophet ﷺ say is the best Dhikr (remembrance of Allah)?",
                    qBn = "রাসূলুল্লাহ ﷺ-এর মতে সর্বোত্তম জিকির কোনটি?",
                    optEn = listOf("La ilaha illallah", "Alhamdulillah", "Allahu Akbar", "SubhanAllah"),
                    optBn = listOf("লা ইলাহা ইল্লাল্লাহ", "আলহামদুলিল্লাহ", "আল্লাহু আকবার", "সুবহানাল্লাহ"),
                    correctIndex = 0L,
                    expEn = "Reported in Jami at-Tirmidhi #3383: 'The best remembrance is La ilaha illallah, and the best Dua is Alhamdulillah.'",
                    expBn = "তিরমিযী (#৩৩৮৩) অনুযায়ী সর্বোত্তম জিকির 'লা ইলাহা ইল্লাল্লাহ' এবং সর্বোত্তম দোয়া 'আলহামদুলিল্লাহ।' ",
                    ref = "Jami at-Tirmidhi #3383"
                ),
                mc(
                    id = "cur_q_d2", lessonId = "cur_les_dua", catId = "cur_cat_dua", order = 1L,
                    qEn = "What Quranic Dua asks Allah for increased beneficial knowledge?",
                    qBn = "ইলম বা জ্ঞান বৃদ্ধির জন্য কুরআনে শেখানো দোয়া কোনটি?",
                    arabic = "رَّبِّ زِدْنِي عِلْمًا",
                    optEn = listOf("Rabbi zidni 'ilma", "Rabbana zalamna", "Bismillahi tawakkaltu", "HasbiAllahu"),
                    optBn = listOf("রাব্বি যিদনী ইলমা", "রাব্বানা জলামনা", "বিসমিল্লাহি তাওয়াক্কালতু", "হাসবিয়াল্লাহু"),
                    correctIndex = 0L,
                    expEn = "Surah Taha (20:114): 'Say: My Lord, increase me in knowledge.'",
                    expBn = "সূরা ত্বহা (২০:১১৪): 'বলুন, হে আমার রব! আমার জ্ঞান বৃদ্ধি করে দিন।' ",
                    ref = "Quran 20:114"
                ),
                tf(
                    id = "cur_q_d3", lessonId = "cur_les_dua", catId = "cur_cat_dua", order = 2L,
                    qEn = "During the last third of every night, Allah responds warmly to those who supplicate and seek forgiveness.",
                    qBn = "প্রতি রাতের শেষ তৃতীয়াংশে বান্দা দোয়া ও ক্ষমা প্রার্থনা করলে আল্লাহ তা কবুল করেন।",
                    isTrue = true,
                    expEn = "Sahih al-Bukhari #1145 highlights the special blessing of Tahajjud and pre-dawn Dua.",
                    expBn = "সহীহ বুখারীর (#১১৪৫) হাদীস অনুযায়ী শেষ রাতে তাহাজ্জুদ ও দোয়া কবুলের বিশেষ সময়।",
                    ref = "Sahih al-Bukhari #1145"
                ),
                mc(
                    id = "cur_q_d4", lessonId = "cur_les_dua", catId = "cur_cat_dua", order = 3L,
                    qEn = "Which verse is recommended before sleep for protection until morning?",
                    qBn = "ঘুমানোর আগে সকাল পর্যন্ত সুরক্ষার জন্য কোন আয়াতটি পাঠ করার নির্দেশ রয়েছে?",
                    optEn = listOf("Ayat al-Kursi", "Surah Al-Lahab", "Surah Al-Kawthar", "Surah At-Tin"),
                    optBn = listOf("আয়াতুল কুরসী", "সূরা লাহাব", "সূরা কাওসার", "সূরা তীন"),
                    correctIndex = 0L,
                    expEn = "In Sahih al-Bukhari #2311, the Prophet ﷺ confirmed reciting Ayat al-Kursi before sleep brings a guardian from Allah all night.",
                    expBn = "সহীহ বুখারী (#২৩১১) অনুযায়ী ঘুমানোর আগে আয়াতুল কুরসী পড়লে সারারাত আল্লাহর পক্ষ থেকে একজন রক্ষক নিযুক্ত থাকেন।",
                    ref = "Sahih al-Bukhari #2311"
                )
            )
        ),

        // 8. Islamic Moral Character (Akhlaq)
        CuratedCurriculumBundle(
            category = QuizCategory(
                id = "cur_cat_akhlaq",
                titleEn = "Islamic Moral Character",
                titleBn = "ইসলামিক আখলাক ও চরিত্র",
                descriptionEn = "Cultivate honesty, patience, gratitude, and compassion",
                descriptionBn = "সততা, ধৈর্য, কৃতজ্ঞতা ও দয়ার ইসলামিক আদর্শ গড়ে তুলুন",
                iconName = "favorite",
                orderIndex = 7L,
                active = true
            ),
            lesson = Lesson(
                id = "cur_les_akhlaq",
                categoryId = "cur_cat_akhlaq",
                titleEn = "Islamic Moral Character (Akhlaq)",
                titleBn = "উত্তম চরিত্র ও আখলাক",
                descriptionEn = "Manners taught by the Noble Quran and Sunnah",
                descriptionBn = "কুরআন ও সুন্নাহয় বর্ণিত উত্তম চারিত্রিক গুণাবলি",
                levelNumber = 1L,
                xpReward = 25L,
                orderIndex = 0L,
                published = true
            ),
            questions = listOf(
                mc(
                    id = "cur_q_a1", lessonId = "cur_les_akhlaq", catId = "cur_cat_akhlaq", order = 0L,
                    qEn = "Who is described in Sahih al-Bukhari #6114 as truly strong?",
                    qBn = "সহীহ বুখারী (#৬১১৪) অনুযায়ী প্রকৃত শক্তিশালী ব্যক্তি কে?",
                    optEn = listOf(
                        "One who controls himself during anger",
                        "One who wins wrestling matches",
                        "One who speaks loudest",
                        "One who owns the most gold"
                    ),
                    optBn = listOf(
                        "যে ব্যক্তি রাগের সময় নিজেকে নিয়ন্ত্রণ করতে পারে",
                        "যে কুস্তিতে অন্যকে হারিয়ে দেয়",
                        "যে সবচেয়ে জোরে কথা বলে",
                        "যার সবচেয়ে বেশি সোনা আছে"
                    ),
                    correctIndex = 0L,
                    expEn = "True strength is self-mastery and patience when provoked.",
                    expBn = "প্রকৃত শক্তি হলো রাগের মুহূর্তে নিজের ওপর নিয়ন্ত্রণ রাখা ও ধৈর্য ধরা।",
                    ref = "Sahih al-Bukhari #6114"
                ),
                mc(
                    id = "cur_q_a2", lessonId = "cur_les_akhlaq", catId = "cur_cat_akhlaq", order = 1L,
                    qEn = "According to Surah Al-Hujurat (49:12), backbiting (Ghibah) is compared to what grave act?",
                    qBn = "সূরা হুজুরাতের (৪৯:১২) আয়াত অনুযায়ী গীবত বা পরনিন্দাকে কিসের সাথে তুলনা করা হয়েছে?",
                    optEn = listOf(
                        "Eating the flesh of one's dead brother",
                        "Walking in the rain",
                        "Speaking loudly",
                        "Forgetting a name"
                    ),
                    optBn = listOf(
                        "মৃত ভাইয়ের গোশত ভক্ষণ করার সাথে",
                        "বৃষ্টিতে হাঁটার সাথে",
                        "উচ্চস্বরে কথা বলার সাথে",
                        "নাম ভুলে যাওয়ার সাথে"
                    ),
                    correctIndex = 0L,
                    expEn = "Allah vividly warns believers away from suspicion, spying, and backbiting to preserve community trust.",
                    expBn = "সমাজের সম্পর্ক অটুট রাখতে আল্লাহ অনুমান, গোয়েন্দাগিরি ও গীবতকে কঠোরভাবে নিষেধ করেছেন।",
                    ref = "Quran 49:12"
                ),
                tf(
                    id = "cur_q_a3", lessonId = "cur_les_akhlaq", catId = "cur_cat_akhlaq", order = 2L,
                    qEn = "Smiling warmly at a fellow believer is counted as an act of charity (Sadaqah).",
                    qBn = "অন্য মুসলিম ভাইয়ের মুখে হাসিমুখে তাকানোও সাদাকাহ হিসেবে গণ্য হয়।",
                    isTrue = true,
                    expEn = "Recorded in Jami at-Tirmidhi #1956: 'Your smiling in the face of your brother is charity for you.'",
                    expBn = "জামে তিরমিযী (#১৯৫৬) অনুযায়ী ভাইয়ের সামনে হাসিমুখ থাকাও একটি সাদাকাহ।",
                    ref = "Jami at-Tirmidhi #1956"
                ),
                mc(
                    id = "cur_q_a4", lessonId = "cur_les_akhlaq", catId = "cur_cat_akhlaq", order = 3L,
                    qEn = "What will be heaviest on the believer's Scale on the Day of Judgment?",
                    qBn = "কিয়ামতের দিন মুমিনের আমলের পাল্লায় সবচেয়ে ভারী জিনিস কী হবে?",
                    optEn = listOf("Good character (Husn al-Khuluq)", "Worldly wealth", "Long speeches", "Fast travel"),
                    optBn = listOf("উত্তম চরিত্র (হুসনুল খুলুক)", "দুনিয়ার সম্পদ", "দীর্ঘ বক্তৃতা", "দ্রুত ভ্রমণ"),
                    correctIndex = 0L,
                    expEn = "The Prophet ﷺ stated: 'Nothing is heavier on the Scale of a believer on the Day of Resurrection than good character.'",
                    expBn = "নবীজী ﷺ বলেছেন: 'কিয়ামতের দিন মুমিনের পাল্লায় উত্তম চরিত্রের চেয়ে ভারী আর কোনো জিনিস হবে না।' ",
                    ref = "Jami at-Tirmidhi #2002"
                )
            )
        )
    )

    private val extendedStoryQuestions: List<QuizQuestion> = listOf(
        mc(
            id = "cur_q_ext_kahf", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 10L,
            qEn = "In Surah Al-Kahf, why did the believing youths (Ashab al-Kahf) seek shelter inside the mountain cave?",
            qBn = "সূরা কাহাফে আসহাবে কাহাফ বা গুহাবাসী যুবকরা কেন পাহাড়ের গুহায় আশ্রয় নিয়েছিলেন?",
            optEn = listOf(
                "To protect their faith in Allah Alone from persecution",
                "To search for buried gold coins",
                "To escape winter storms during trade",
                "To build a desert fortress"
            ),
            optBn = listOf(
                "জুলুমের মুখে এক আল্লাহর প্রতি ঈমান রক্ষা করার জন্য",
                "গুপ্তধন খোঁজার জন্য",
                "বাণিজ্য সফরে শীতের ঝড় এড়াতে",
                "মরুভূমিতে দুর্গ বানাতে"
            ),
            correctIndex = 0L,
            expEn = "They refused to worship idols alongside Allah, praying 'Rabbana atina min ladunka rahmah' as Allah sheltered them safely for 309 years.",
            expBn = "তাঁরা শিরক প্রত্যাখ্যান করে আল্লাহর কাছে রহমতের দোয়া করেন এবং আল্লাহ তাঁদেরকে ৩০৯ বছর ঘুম পাড়িয়ে রক্ষা করেন।",
            ref = "Quran 18:10-25"
        ),
        mc(
            id = "cur_q_ext_luqman", lessonId = "cur_les_quran", catId = "cur_cat_quran", order = 11L,
            qEn = "What was the very first advice Luqman the Wise gave his son in Surah Luqman (31:13)?",
            qBn = "সূরা লুকমানে (৩১:১৩) হযরত লুকমান (আ.) তাঁর প্রিয় পুত্রকে সর্বপ্রথম কোন উপদেশ দিয়েছিলেন?",
            optEn = listOf(
                "Do not associate anything in worship with Allah (avoid Shirk)",
                "Seek leadership over your tribe",
                "Travel across seven seas",
                "Fast every single day of the year"
            ),
            optBn = listOf(
                "আল্লাহর সাথে কাউকে শরীক কোরো না (শিরক বর্জন করো)",
                "নিজ গোত্রের নেতৃত্ব অর্জন করো",
                "সাত সমুদ্র পাড়ি দিয়ে ভ্রমণ করো",
                "সারা বছর প্রতিদিন রোজা রাখো"
            ),
            correctIndex = 0L,
            expEn = "Luqman called Shirk 'a great injustice' before teaching kindness to parents, establishing Salah, humility, and lowering one's voice.",
            expBn = "তিনি শিরককে মহা অন্যায় আখ্যা দিয়ে এরপর মা-বাবার সেবা, নামাজ, বিনয় ও নম্র কণ্ঠস্বরের শিক্ষা দেন।",
            ref = "Quran 31:13-19"
        ),
        mc(
            id = "cur_q_ext_hijrah", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 10L,
            qEn = "Who slept safely in the Prophet's bed on Hijrah night and waited to return Makkans' entrusted valuables?",
            qBn = "হিজরতের রাতে কে নবীজীর ﷺ বিছানায় শুয়েছিলেন এবং মক্কাবাসীর গচ্ছিত আমানত ফিরিয়ে দেওয়ার দায়িত্ব পালন করেন?",
            optEn = listOf("Ali ibn Abi Talib (RA)", "Khalid ibn al-Walid (RA)", "Anas ibn Malik (RA)", "Salman al-Farsi (RA)"),
            optBn = listOf("আলী ইবনু আবী তালিব (রা.)", "খালিদ ইবনুল ওয়ালীদ (রা.)", "আনাস ইবনু মালিক (রা.)", "সালমান আল-ফারসী (রা.)"),
            correctIndex = 0L,
            expEn = "Despite hostility from Quraish, the Prophet ﷺ entrusted Ali (RA) to return every owner's valuables cleanly before migrating.",
            expBn = "শত্রুদের ষড়যন্ত্রের মধ্যেও নবী ﷺ-এর নির্দেশে আলী (রা.) প্রতিটি মালিকের আমানত ফেরত দিয়ে মদীনায় হিজরত করেন।",
            ref = "Seerah Ibn Hisham"
        ),
        mc(
            id = "cur_q_ext_hudaybiyyah", lessonId = "cur_les_seerah", catId = "cur_cat_seerah", order = 11L,
            qEn = "Which Surah did Allah reveal calling the Treaty of Hudaybiyyah 'Fathan Mubina' (A Clear Victory)?",
            qBn = "হুদায়বিয়ার সন্ধিকে 'ফাতহাম মুবীনা' (সুস্পষ্ট বিজয়) আখ্যা দিয়ে আল্লাহ কোন সূরা নাযিল করেছিলেন?",
            optEn = listOf("Surah Al-Fath (48)", "Surah Al-Kawthar (108)", "Surah Al-Fil (105)", "Surah Al-Qadr (97)"),
            optBn = listOf("সূরা আল-ফাতহ (৪৮)", "সূরা আল-কাওসার (১০৮)", "সূরা আল-ফীল (১০৫)", "সূরা আল-কদর (৯৭)"),
            correctIndex = 0L,
            expEn = "Ten years of peace allowed Makkah and Madinah to converse peacefully, bringing thousands into Islam voluntarily.",
            expBn = "শান্তি চুক্তির পরিবেশে মানুষ ইসলামের সৌন্দর্য কাছ থেকে দেখে দলে দলে ইসলাম গ্রহণ করেছিল।",
            ref = "Quran 48:1"
        ),
        mc(
            id = "cur_q_ext_asiyah", lessonId = "cur_les_prophets", catId = "cur_cat_prophets", order = 10L,
            qEn = "Whose heartfelt Dua in Surah At-Tahrim (66:11) asks Allah: 'Build for me near You a house in Paradise'?",
            qBn = "সূরা আত-তাহরীমে (৬৬:১১) 'হে রব, আপনার সান্নিধ্যে জান্নাতে আমার জন্য একটি ঘর নির্মাণ করুন'—এই দোয়া কে করেছিলেন?",
            optEn = listOf("Asiyah, wife of Pharaoh (RA)", "Hajar (AS)", "Bilqis of Sheba", "Sarah (AS)"),
            optBn = listOf("ফেরাউনের নেককার স্ত্রী আসিয়া (আ.)", "বিবি হাজেরা (আ.)", "সাবার রানী বিলকিস", "বিবি সারা (আ.)"),
            correctIndex = 0L,
            expEn = "Asiyah chose faith and eternal neighborhood with Allah over Pharaoh's golden palace.",
            expBn = "বিবি আসিয়া (আ.) দুনিয়ার রাজপ্রাসাদের চেয়ে আখিরাতে আল্লাহর সান্নিধ্যকে অগ্রাধিকার দিয়েছিলেন।",
            ref = "Quran 66:11"
        )
    )

    fun getQuestionsForTopic(topic: String, requestedCount: Int = 6): List<QuizQuestion> {
        val q = topic.lowercase()
        val matchedBundle = bundles.firstOrNull { bundle ->
            when {
                "prophet" in q || "qisas" in q || "nabi" in q || "নবী" in q ||
                    "adam" in q || "idris" in q || "nuh" in q || "hud" in q || "salih" in q ||
                    "ibrahim" in q || "lut" in q || "ismail" in q || "ishaq" in q || "yaqub" in q ||
                    "yusuf" in q || "ayyub" in q || "shuayb" in q || "shu'ayb" in q ||
                    "musa" in q || "harun" in q || "dhul-kifl" in q || "dawud" in q ||
                    "sulaiman" in q || "ilyas" in q || "yasa" in q || "yunus" in q ||
                    "zakariyya" in q || "yahya" in q || "isa" in q -> bundle.category.id == "cur_cat_prophets"
                "hadith" in q || "sunnah" in q || "bukhari" in q || "হাদীস" in q || "বুখারী" in q -> bundle.category.id == "cur_cat_hadith"
                "quran" in q || "tafsir" in q || "kahf" in q || "khidr" in q || "luqman" in q ||
                    "dhul-qarnayn" in q || "maryam" in q || "asiyah" in q || "ukhdud" in q ||
                    "owners" in q || "cave" in q || "কুরআন" in q || "কাহাফ" in q || "লুকমান" in q -> bundle.category.id == "cur_cat_quran"
                "seerah" in q || "muhammad" in q || "hijrah" in q || "badr" in q || "hudaybiyyah" in q ||
                    "makkah" in q || "thawr" in q || "সীরাত" in q || "মুহাম্মাদ" in q || "হিজরত" in q || "বদর" in q -> bundle.category.id == "cur_cat_seerah"
                "fiqh" in q || "salah" in q || "pillar" in q || "zakat" in q || "নামাজ" in q -> bundle.category.id == "cur_cat_fiqh"
                "sahaba" in q || "companion" in q || "abu bakr" in q || "umar" in q || "uthman" in q ||
                    "ali" in q || "khadijah" in q || "aisha" in q || "bilal" in q || "salman" in q ||
                    "khalid" in q || "fatimah" in q || "mu'akhah" in q || "সাহাবা" in q || "আবু বকর" in q || "উমর" in q -> bundle.category.id == "cur_cat_sahaba"
                "dua" in q || "adhkar" in q || "dhikr" in q || "দোয়া" in q -> bundle.category.id == "cur_cat_dua"
                "akhlaq" in q || "character" in q || "moral" in q || "আখলাক" in q -> bundle.category.id == "cur_cat_akhlaq"
                else -> false
            }
        }
        val pool = if (matchedBundle != null) {
            val priorityExtended = extendedStoryQuestions.filter { ext ->
                when (matchedBundle.category.id) {
                    "cur_cat_quran" -> ext.id in setOf("cur_q_ext_kahf", "cur_q_ext_luqman")
                    "cur_cat_seerah", "cur_cat_sahaba" -> ext.id in setOf("cur_q_ext_hijrah", "cur_q_ext_hudaybiyyah")
                    "cur_cat_prophets" -> ext.id == "cur_q_ext_asiyah"
                    else -> false
                }
            }
            val extra = bundles.filter { it.category.id != matchedBundle.category.id }.flatMap { it.questions }
            (priorityExtended + matchedBundle.questions + extendedStoryQuestions + extra).distinctBy { it.id }
        } else {
            (extendedStoryQuestions + bundles.flatMap { it.questions }).shuffled()
        }
        return pool.take(requestedCount.coerceIn(3, 30))
    }

    fun allCuratedFallbackQuestions(): List<QuizQuestion> =
        (bundles.flatMap { it.questions } + extendedStoryQuestions).distinctBy { it.id }
}
