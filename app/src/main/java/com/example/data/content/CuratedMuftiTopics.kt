package com.example.data.content

internal data class MuftiTopicEntry(
    val id: String,
    val keywords: List<String>,
    val answerEn: String,
    val answerBn: String,
    val followUpsEn: List<String>,
    val followUpsBn: List<String>
)

internal object CuratedMuftiTopics {

    val all: List<MuftiTopicEntry> = listOf(
        MuftiTopicEntry(
            id = "wudu_purification",
            keywords = listOf(
                "wudu", "wudhu", "ablution", "oju", "ozu", "tayammum", "masah", "socks", "khuff",
                "break wudu", "nullify", "purification", "taharah", "ওযু", "অযু", "তায়াম্মুম", "পবিত্রতা", "মাসেহ"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Wudu (ablution) is a mandatory condition (Shart) for the validity of Salah, Tawaf around the Ka'bah, and touching the Mushaf (copy of the Quran) according to the majority of classical scholars.

### Evidence from the Noble Quran
يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ
"O you who believe! When you rise for prayer, wash your faces and your forearms up to the elbows, wipe over your heads, and wash your feet up to the ankles." — **Surah Al-Ma'idah (5:6)**

### Evidence from Sahih Hadith
- The Prophet ﷺ said: **"Allah does not accept the prayer of any one of you if he breaks his Wudu, until he performs Wudu again."** *(Sahih al-Bukhari #135; Sahih Muslim #225)*
- He ﷺ also taught: **"Purity is half of faith."** *(Sahih Muslim #223)*

### Essential Fard Steps of Wudu
- **Wash the entire face** once (from hairline to chin, ear to ear).
- **Wash both arms** including the elbows.
- **Wipe over the head** (Masah).
- **Wash both feet** including the ankles.

### Scholarly / Madhhab Nuance
- **Hanafi school**: The 4 Quranic acts above are Fard; rinsing the mouth and nose, intention (Niyyah), and sequence (Tartib) are emphasized Sunnah. Bleeding that flows beyond the wound breaks Wudu in Hanafi Fiqh.
- **Shafi'i & Hanbali schools**: Intention (Niyyah) and strict sequence (Tartib) are also obligatory (Fard), while minor bleeding does not break Wudu.
- **Tayammum**: If water is unavailable or genuinely harmful due to illness, perform Tayammum with clean earth/dust by striking once and wiping the face and hands *(Surah An-Nisa 4:43)*.

### Practical Advice & Dua After Wudu
Begin with **Bismillah**, wash each limb three times mindfully without wasting water, and recite after finishing:
أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ
*(Sahih Muslim #234 — the eight gates of Paradise are opened for the one who recites this.)*

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
নামাজ শুদ্ধ হওয়া, কাবা শরীফ তাওয়াফ করা এবং অধিকাংশ ফুকাহার মতে পবিত্র কুরআন (মুসহাফ) স্পর্শ করার জন্য ওযু করা ফরজ ও পূর্বশর্ত।

### পবিত্র কুরআনের দলিল
يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ
"হে ঈমানদারগণ! যখন তোমরা নামাজের জন্য দাঁড়াবে, তখন তোমাদের মুখমণ্ডল ও কনুই পর্যন্ত হাত ধৌত করো, মাথা মাসেহ করো এবং টাখনু পর্যন্ত পা ধৌত করো।" — **সূরা আল-মায়িদাহ (৫:৬)**

### সহীহ হাদীসের দলিল
- রাসূলুল্লাহ ﷺ বলেছেন: **"তোমাদের কারো ওযু ভেঙে গেলে পুনরায় ওযু করা ছাড়া আল্লাহ তার নামাজ কবুল করেন না।"** *(সহীহ বুখারী #১৩৫; সহীহ মুসলিম #২২৫)*
- তিনি ﷺ আরও বলেন: **"পবিত্রতা ঈমানের অর্ধেক।"** *(সহীহ মুসলিম #২২৩)*

### ওযুর ৪টি মূল ফরজ
- **সমস্ত মুখমণ্ডল ধৌত করা** (কপালের চুলের গোড়া থেকে থুতনির নিচ এবং এক কানের লতি থেকে অপর কানের লতি পর্যন্ত)।
- **দুই হাত কনুইসহ ধৌত করা**।
- **মাথা মাসেহ করা**।
- **দুই পা টাখনুসহ ধৌত করা**।

### মাজহাব ও ফিকহী দৃষ্টিভঙ্গি
- **হানাফী মাজহাব**: কুরআনে বর্ণিত উক্ত ৪টি কাজ ফরজ; নিয়ত করা, ধারাবাহিকতা রক্ষা করা ও কুলি/নাকে পানি দেওয়া সুন্নতে মুয়াক্কাদাহ। ক্ষতস্থান থেকে রক্ত গড়িয়ে পড়লে ওযু ভেঙে যায়।
- **শাফেয়ী ও হাম্বলী মাজহাব**: নিয়ত ও ধারাবাহিকতা (তারতীব) ফরজ, আর সাধারণ রক্তপাতে ওযু ভাঙে না।
- **তায়াম্মুম**: পানি না থাকলে বা অসুস্থতার কারণে পানি ব্যবহার ক্ষতিকর হলে পবিত্র মাটিতে হাত মেরে মুখ ও হাত মাসেহ করে তায়াম্মুম করা বৈধ *(সূরা আন-নিসা ৪:৪৩)*।

### আমলী পরামর্শ ও ওযুর পরের দোয়া
**বিসমিল্লাহ** বলে ওযু শুরু করুন, পানির অপচয় করবেন না এবং ওযু শেষে পড়ুন:
أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ
*(সহীহ মুসলিম #২৩৪ — এর ফজিলতে জান্নাতের আটটি দরজাই খুলে দেওয়া হয়।)*

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "What things break Wudu?",
                "How do I perform Ghusl properly?",
                "What are the pillars of Salah?"
            ),
            followUpsBn = listOf(
                "কোন কোন কারণে ওযু ভেঙে যায়?",
                "ফরজ গোসলের সঠিক নিয়ম কী?",
                "নামাজের ফরজ কয়টি ও কী কী?"
            )
        ),

        MuftiTopicEntry(
            id = "ghusl",
            keywords = listOf(
                "ghusl", "gosol", "bath", "janabah", "junub", "haid", "hayd", "nifas", "menstruation",
                "period", "impurity", "গোসল", "ফরজ গোসল", "নাপাক", "হায়েজ", "নেফাস"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Ghusl (ritual purification bath) becomes obligatory after major ritual impurity (Janabah), completion of menstruation (Hayd), or postnatal bleeding (Nifas). It is also a strongly recommended Sunnah before Jumu'ah and Eid prayers.

### Evidence from the Noble Quran
وَإِن كُنتُمْ جُنُبًا فَاطَّهَّرُوا
"And if you are in a state of major impurity (Janabah), then purify yourselves completely." — **Surah Al-Ma'idah (5:6)**

### Evidence from Sahih Hadith
- Sayyidah Aishah (RA) narrated the Sunnah Ghusl of the Prophet ﷺ: **he washed his hands, cleaned any impurity, performed a complete Wudu, poured water over his head three times ensuring it reached the roots of the hair, and then washed his entire body starting with the right side.** *(Sahih al-Bukhari #248; Sahih Muslim #316)*

### Obligatory Acts (Fard) & Scholarly Nuance
- **Hanafi school (3 Fard acts)**: (1) Thoroughly rinsing the mouth (Madmadah), (2) Rinsing inside the nose (Istinshaq), and (3) Washing the entire body so not a single hair-breadth remains dry.
- **Shafi'i & Maliki schools**: Making the intention (Niyyah) and washing the entire outer body including all hair roots are obligatory; rinsing mouth and nose are emphasized Sunnah.
- Performing both the Niyyah and thorough rinsing of mouth, nose, and whole body fulfills Ghusl validly across **all four Sunni Madhahib**.

### Practical Step-by-Step Method
- Begin with **Niyyah** in your heart and say **Bismillah**.
- Wash both hands, clean the private parts, and perform a complete **Wudu**.
- Rinse the mouth and nose thoroughly.
- Pour water over the head (3x), right side (3x), then left side (3x), ensuring water reaches every fold of skin.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
জানাবাত (বড় নাপাকী), হায়েজ (ঋতুস্রাব) বা নেফাস শেষ হলে ফরজ গোসল করা আবশ্যক। এছাড়া জুমার দিন ও ঈদের নামাজের আগে গোসল করা উত্তম সুন্নত।

### পবিত্র কুরআনের দলিল
وَإِن كُنتُمْ جُنُبًا فَاطَّهَّرُوا
"আর যদি তোমরা অপবিত্র (জুনুব) অবস্থায় থাকো, তবে বিশেষভাবে পবিত্রতা (গোসল) অর্জন করো।" — **সূরা আল-মায়িদাহ (৫:৬)**

### সহীহ হাদীসের দলিল
- হযরত আয়েশা (রা.) বর্ণনা করেন: **রাসূলুল্লাহ ﷺ ফরজ গোসলের সময় প্রথমে দুই হাত ধুতেন, নাপাকী পরিষ্কার করতেন, নামাজের মতো পূর্ণ ওযু করতেন, এরপর মাথার চুলের গোড়ায় পানি পৌঁছিয়ে তিনবার পানি ঢালতেন এবং ডান দিক থেকে শুরু করে সারা শরীর ধৌত করতেন।** *(সহীহ বুখারী #২৪৮; সহীহ মুসলিম #৩১৬)*

### ফরজ গোসলের ৩টি মূল ফরজ ও ফিকহী দৃষ্টিভঙ্গি
- **হানাফী মাজহাব (৩টি ফরজ)**: (১) গড়গড়াসহ ভালোভাবে কুলি করা, (২) নাকের নরম হাড় পর্যন্ত পানি পৌঁছানো এবং (৩) সারা শরীরে এমনভাবে পানি ঢালা যেন একটি পশমের গোড়াও শুকনো না থাকে।
- **শাফেয়ী ও মালেকী মাজহাব**: নিয়ত করা ও সারা শরীর ধোয়া ফরজ; কুলি ও নাকে পানি দেওয়া সুন্নতে মুয়াক্কাদাহ।
- অন্তরে নিয়তসহ কুলি, নাকে পানি ও সারা শরীর ধৌত করলে **চার মাজহাব মতেই** গোসল পরিপূর্ণ শুদ্ধ হয়ে যায়।

### সুন্নত পদ্ধতিতে ধাপে ধাপে গোসল
- মনে মনে পবিত্রতার **নিয়ত** করে **বিসমিল্লাহ** বলুন।
- দুই হাত ধুয়ে লজ্জাস্থান পরিষ্কার করুন এবং পূর্ণ **ওযু** করুন।
- ভালোভাবে কুলি করুন ও নাকে পানি দিন।
- প্রথমে মাথায় ৩ বার, তারপর ডান কাঁধে ৩ বার এবং বাম কাঁধে ৩ বার পানি ঢেলে পুরো শরীর উত্তমরূপে ধৌত করুন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I perform Wudu correctly?",
                "Do I need a new Wudu after Ghusl?",
                "How do I pray missed (Qada) prayers?"
            ),
            followUpsBn = listOf(
                "ওযুর ফরজ ও সুন্নত কী কী?",
                "ফরজ গোসলের পর কি আলাদা ওযু করতে হয়?",
                "কাজা নামাজ কীভাবে আদায় করতে হয়?"
            )
        ),

        MuftiTopicEntry(
            id = "salah_prayer",
            keywords = listOf(
                "salah", "salat", "namaz", "namaj", "prayer", "fajr", "zuhr", "dhuhr", "asr", "maghrib", "isha",
                "qada", "qaza", "missed prayer", "jumuah", "jummah", "friday", "witr", "tahajjud", "khushu",
                "rakah", "rakat", "sujood", "sajdah", "ruku", "qasr", "traveler", "jamaah", "congregation",
                "নামাজ", "সালাত", "ফজর", "যোহর", "আসর", "মাগরিব", "এশা", "কাজা", "জুমা", "বিতর", "তাহাজ্জুদ", "খুশু", "সিজদা", "রুকু"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Establishing the five daily prayers (Fajr, Dhuhr, Asr, Maghrib, Isha) at their prescribed times is the greatest practical pillar of Islam after the Shahadah. Every prayer requires inner presence (Khushu'), physical purity, facing the Qiblah, and fulfilling its essential pillars (Arkan).

### Evidence from the Noble Quran
إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا
"Indeed, prayer has been decreed upon the believers at specific appointed times." — **Surah An-Nisa (4:103)**

وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ وَارْكَعُوا مَعَ الرَّاكِعِينَ
"Establish prayer, pay Zakat, and bow with those who bow." — **Surah Al-Baqarah (2:43)**

### Evidence from Sahih Hadith
- The Prophet ﷺ said: **"The five daily prayers are like a fresh river flowing at your door in which you bathe five times a day — no spiritual dirt remains."** *(Sahih al-Bukhari #528)*
- He ﷺ said: **"The closest a servant is to his Lord is while in Sujood (prostration), so increase your Dua therein."** *(Sahih Muslim #482)*
- Regarding missed prayers: **"Whoever forgets a prayer or sleeps through it, its expiation is to pray it as soon as he remembers."** *(Sahih al-Bukhari #597; Sahih Muslim #684)*

### Core Pillars of Salah & Scholarly Nuance
- **Core Pillars**: Takbirat al-Ihram (*Allahu Akbar*), Standing (Qiyam) if able, Recitation of Quran (Al-Fatihah), Ruku' (bowing), rising straight, Sujood (prostration) twice with calmness, final sitting (Tashahhud), and Salam.
- **Al-Fatihah behind an Imam**: In **Shafi'i** Fiqh, the follower recites Al-Fatihah in every rak'ah; in **Hanafi** Fiqh, the Imam's recitation suffices for the follower, who listens attentively. Both positions are grounded in valid Prophetic evidence.
- **Witr Prayer**: Considered **Wajib** (necessary) in the Hanafi school and **Sunnah Mu'akkadah** (highly emphasized) in the Shafi'i, Maliki, and Hanbali schools — never abandon it!
- **Tahajjud**: Prayed in the last third of the night in sets of 2 rak'ahs; Allah descends to the lowest heaven asking who is calling upon Him so He may answer *(Sahih al-Bukhari #1145)*.

### Practical Advice for Khushu' (Focus)
- Pray right at the beginning of each time window and silence your phone.
- Pause calmly in every Ruku' and Sujood *(Tuma'ninah)* and reflect on the meaning of Al-Fatihah.
- If you have past missed (Qada) prayers, make sincere Tawbah and steadily make up Fard rak'ahs alongside each daily prayer.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
কালিমা শাহাদাতের পর ইসলামের সবচেয়ে বড় আমলী স্তম্ভ হলো সময়মতো পাঁচ ওয়াক্ত নামাজ (ফজর, যোহর, আসর, মাগরিব, এশা) কায়েম করা। পবিত্রতা, কিবলামুখী হওয়া, ফরজ রুকনসমূহ আদায় করা এবং একাগ্রতা (খুশু) বজায় রাখা নামাজের প্রাণ।

### পবিত্র কুরআনের দলিল
إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا
"নিশ্চয়ই নির্ধারিত সময়ে নামাজ আদায় করা মুমিনদের ওপর ফরজ।" — **সূরা আন-নিসা (৪:১০৩)**

وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ وَارْكَعُوا مَعَ الرَّاكِعِينَ
"তোমরা নামাজ কায়েম করো, যাকাত দাও এবং রুকুকারীদের সাথে রুকু করো।" — **সূরা আল-বাকারা (২:৪৩)**

### সহীহ হাদীসের দলিল
- রাসূলুল্লাহ ﷺ বলেছেন: **"পাঁচ ওয়াক্ত নামাজ তোমাদের বাড়ির দরজায় প্রবাহিত নদীর মতো, যাতে কেউ দিনে পাঁচবার গোসল করলে তার শরীরে কোনো ময়লা থাকে না।"** *(সহীহ বুখারী #৫২৮)*
- তিনি ﷺ বলেছেন: **"বান্দা তার রবের সবচেয়ে নিকটবর্তী হয় সিজদারত অবস্থায়; তাই সিজদায় বেশি বেশি দোয়া করো।"** *(সহীহ মুসলিম #৪৮২)*
- কাজা নামাজ প্রসঙ্গে: **"কেউ নামাজ ভুলে গেলে বা ঘুমিয়ে পড়লে স্মরণ হওয়া মাত্র তা আদায় করাই তার কাফফারা।"** *(সহীহ বুখারী #৫৯৭; সহীহ মুসলিম #৬৮৪)*

### নামাজের মূল রুকন ও মাজহাবী আলোচনা
- **মূল ফরজসমূহ**: তাকবীরে তাহরীমা (*আল্লাহু আকবার*), সক্ষম ব্যক্তির জন্য কিয়াম (দাঁড়ানো), কুরআন তিলাওয়াত (সূরা ফাতিহা), রুকু, ধীরস্থিরভাবে সিজদা করা এবং শেষ বৈঠক (তাশাহহুদ)।
- **ইমামের পেছনে সূরা ফাতিহা**: **হানাফী** মাজহাবে ইমামের কিরাতই মুক্তাদির জন্য যথেষ্ট, তাই মুক্তাদি চুপ করে শুনবে; **শাফেয়ী** মাজহাবে মুক্তাদিও সূরা ফাতিহা পাঠ করবে। উভয় মতেরই প্রামাণ্য দলিল রয়েছে।
- **বিতর নামাজ**: হানাফী মাজহাবে বিতর **ওয়াজিব**, আর শাফেয়ী, মালেকী ও হাম্বলী মাজহাবে অত্যন্ত গুরুত্বপূর্ণ **সুন্নতে মুয়াক্কাদাহ** — তাই বিতর কখনো ছাড়া উচিত নয়।
- **তাহাজ্জুদ**: রাতের শেষ তৃতীয়াংশে দুই রাকাত করে পড়া হয়; এ সময় আল্লাহ বান্দার দোয়া বিশেষভাবে কবুল করেন *(সহীহ বুখারী #১১৪৫)*।

### নামাজে মনোযোগ (খুশু) বাড়ানোর আমলী উপায়
- ওয়াক্ত হওয়ার সাথে সাথেই জামাতে বা একাকী ধীরস্থিরভাবে নামাজ আদায় করুন।
- রুকু ও সিজদায় তাড়াহুড়া না করে তাসবীহগুলো অর্থ বুঝে পড়ুন।
- অতীতের কাজা নামাজ থাকলে খাঁটি তাওবা করে প্রতি ওয়াক্তের সাথে আগের কাজা ফরজগুলো ধীরে ধীরে আদায় করে নিন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I pray Istikhara?",
                "How do I perform Wudu properly?",
                "What should I recite in Sujood?"
            ),
            followUpsBn = listOf(
                "ইস্তিখারা নামাজের নিয়ম ও দোয়া কী?",
                "ওযু করার সঠিক নিয়ম কী?",
                "সিজদায় কোন দোয়া পড়া উত্তম?"
            )
        ),

        MuftiTopicEntry(
            id = "fasting_ramadan",
            keywords = listOf(
                "fast", "fasting", "sawm", "siyam", "roza", "roja", "ramadan", "ramazan", "suhoor", "sehri",
                "iftar", "laylatul qadr", "shab e qadr", "taraweeh", "tarawih", "fidyah", "kaffarah",
                "break fast", "রোজা", "সিয়াম", "রমজান", "সেহরি", "ইফতার", "তারাবীহ", "লাইলাতুল কদর", "শবে কদর", "ফিদইয়া"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Fasting the month of Ramadan from dawn (Fajr) until sunset (Maghrib) is one of the five pillars of Islam, obligatory upon every sane, adult, able Muslim. Its ultimate purpose is developing **Taqwa** (God-consciousness).

### Evidence from the Noble Quran
يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ كَمَا كُتِبَ عَلَى الَّذِينَ مِن قَبْلِكُمْ لَعَلَّكُمْ تَتَّقُونَ
"O you who believe! Fasting is prescribed for you as it was prescribed for those before you, so that you may attain Taqwa." — **Surah Al-Baqarah (2:183)**

### Evidence from Sahih Hadith
- **"Whoever fasts Ramadan out of sincere faith and hoping for reward from Allah, all of his previous minor sins will be forgiven."** *(Sahih al-Bukhari #38; Sahih Muslim #760)*
- **"Eat Suhoor (pre-dawn meal), for indeed there is blessing (Barakah) in Suhoor."** *(Sahih al-Bukhari #1923)*
- Regarding forgetting: **"Whoever forgets that he is fasting and eats or drinks should complete his fast, for it is Allah who has fed him and given him drink."** *(Sahih al-Bukhari #1933)*

### Key Rules & Scholarly Nuance
- **What breaks the fast**: Deliberate eating, drinking, marital relations during fasting hours, or intentional vomiting.
- **What does NOT break the fast**: Eating/drinking out of genuine forgetfulness, using Miswak (or careful toothbrushing without swallowing paste), swallowing one's own saliva, or waking up in Janabah before Fajr.
- **Travelers & the Sick**: Permitted to break the fast and make up the missed days (Qada) later *(Surah Al-Baqarah 2:185)*. Those with chronic, permanent inability pay **Fidyah** (feeding one poor person per missed day).
- **Laylatul Qadr**: Seek it in the odd nights of the last ten nights of Ramadan with the Prophetic Dua:
اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي
*(Jami' at-Tirmidhi #3513 — Sahih)*

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
সুবহে সাদিক থেকে সূর্যাস্ত পর্যন্ত পানাহার ও দাম্পত্য সম্পর্ক থেকে বিরত থেকে রমজান মাসের রোজা রাখা ইসলামের অন্যতম ফরজ স্তম্ভ। রোজার মূল উদ্দেশ্য হলো **তাকওয়া** (আল্লাহভীতি) অর্জন করা।

### পবিত্র কুরআনের দলিল
يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ كَمَا كُتِبَ عَلَى الَّذِينَ مِن قَبْلِكُمْ لَعَلَّكُمْ تَتَّقُونَ
"হে মুমিনগণ! তোমাদের ওপর রোজা ফরজ করা হয়েছে, যেমন ফরজ করা হয়েছিল তোমাদের পূর্ববর্তীদের ওপর; যাতে তোমরা তাকওয়া অর্জন করতে পারো।" — **সূরা আল-বাকারা (২:১৮৩)**

### সহীহ হাদীসের দলিল
- **"যে ব্যক্তি ঈমান ও সওয়াবের আশায় রমজানের রোজা রাখে, তার পূর্ববর্তী গুনাহসমূহ ক্ষমা করে দেওয়া হয়।"** *(সহীহ বুখারী #৩৮; সহীহ মুসলিম #৭৬০)*
- **"তোমরা সেহরি খাও, কেননা সেহরিতে বরকত রয়েছে।"** *(সহীহ বুখারী #১৯২৩)*
- ভুলে খেয়ে ফেললে: **"কেউ রোজা অবস্থায় ভুলে কিছু খেয়ে বা পান করে ফেললে সে যেন তার রোজা পূর্ণ করে; কেননা আল্লাহই তাকে খাইয়েছেন ও পান করিয়েছেন।"** *(সহীহ বুখারী #১৯৩৩)*

### রোজার জরুরি মাসআলা ও ফিকহী দৃষ্টিভঙ্গি
- **যেসব কাজে রোজা ভাঙে**: ইচ্ছাকৃতভাবে পানাহার করা, দিনের বেলায় স্ত্রী সহবাস করা বা ইচ্ছাকৃতভাবে মুখ ভরে বমি করা।
- **যেসব কাজে রোজা ভাঙে না**: ভুলে কিছু খেয়ে ফেলা, মিসওয়াক করা, নিজের থুথু গিলা, আতর বা সুগন্ধি ব্যবহার করা, অথবা নাপাক অবস্থায় সুবহে সাদিক হয়ে যাওয়া (তাড়াতাড়ি গোসল করে ফজর পড়ে নেবে)।
- **অসুস্থ ও মুসাফির**: কষ্ট হলে রোজা না রেখে পরবর্তীতে কাজা আদায় করার অনুমতি রয়েছে *(সূরা আল-বাকারা ২:১৮৫)*। স্থায়ীভাবে অক্ষম বৃদ্ধ বা দুরারোগ্য রোগী প্রতিটি রোজার বদলে একজন মিসকিনকে খাবার (ফিদইয়া) দেবেন।
- **লাইলাতুল কদরের দোয়া**: শেষ দশকের বেজোড় রাতগুলোতে বেশি বেশি পড়ুন:
اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي
*(জামে তিরমিযী #৩৫১৩ — সহীহ)*

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I calculate Zakat?",
                "What are the best Duas for forgiveness?",
                "Tell me about Surah Al-Qadr and Laylatul Qadr"
            ),
            followUpsBn = listOf(
                "যাকাতের হিসাব ও নিসাব কত?",
                "ক্ষমা চাওয়ার শ্রেষ্ঠ দোয়া কী?",
                "তাহাজ্জুদ নামাজের ফজিলত কী?"
            )
        ),

        MuftiTopicEntry(
            id = "zakat_charity",
            keywords = listOf(
                "zakat", "zakah", "jakat", "nisab", "sadaqah", "sadaka", "charity", "fitr", "fitrah",
                "gold", "silver", "wealth", "donation", "যাকাত", "নিসাব", "সাদাকাহ", "দান", "ফিতরা"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Zakat is the third pillar of Islam: an obligatory annual **2.5%** charity upon surplus zakatable wealth (cash, savings, gold, silver, business inventory, and qualifying investments) held at or above the **Nisab** threshold for one full lunar year (Hawl).

### Evidence from the Noble Quran
خُذْ مِنْ أَمْوَالِهِمْ صَدَقَةً تُطَهِّرُهُمْ وَتُزَكِّيهِم بِهَا
"Take from their wealth a charity by which you purify them and cause them to increase." — **Surah At-Tawbah (9:103)**

### Eight Eligible Recipients (Surah At-Tawbah 9:60)
Zakat may only be given to the eight categories specified by Allah: (1) The poor (*Fuqara'*), (2) The needy (*Masakin*), (3) Zakat administrators, (4) Reconciling hearts, (5) Freeing captives, (6) Those burdened by debt, (7) In the cause of Allah, and (8) Stranded travelers. It cannot be given to one's parents, grandparents, children, grandchildren, or spouse.

### Evidence from Sahih Hadith
- **"Charity (Sadaqah) never decreases wealth."** *(Sahih Muslim #2588)*
- **"When a person dies, their deeds end except for three: ongoing charity (Sadaqah Jariyah), beneficial knowledge, or a righteous child who prays for them."** *(Sahih Muslim #1631)*

### Scholarly / Madhhab Nuance on Nisab & Jewelry
- **Nisab**: Equal to **87.48 grams of gold** (7.5 tola) or **612.36 grams of silver** (52.5 tola). In the **Hanafi** school, when combining cash/gold/silver, using the silver Nisab is preferred because it is safer for the poor; many **Shafi'i/Maliki/Hanbali** scholars use the gold Nisab for cash.
- **Worn gold/silver jewelry**: Zakatable in the **Hanafi** school; exempt if worn regularly in the **Shafi'i/Maliki/Hanbali** schools.

### Practical Calculation Formula
Add **(Cash + Bank Savings + Gold/Silver Market Value + Business Goods)** minus **(Immediate Due Debts)**, then multiply by **0.025 (2.5%)**.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
যাকাত ইসলামের তৃতীয় স্তম্ভ। কোনো প্রাপ্তবয়স্ক মুসলিমের নিকট প্রয়োজনের অতিরিক্ত নিসাব পরিমাণ সম্পদ (নগদ টাকা, ব্যাংক ব্যালেন্স, স্বর্ণ-রূপা, ব্যবসায়িক পণ্য) পূর্ণ এক চান্দ্র বছর থাকলে তার মোট মূল্যের **২.৫% (চল্লিশ ভাগের এক ভাগ)** যাকাত আদায় করা ফরজ।

### পবিত্র কুরআনের দলিল
خُذْ مِنْ أَمْوَالِهِمْ صَدَقَةً تُطَهِّرُهُمْ وَتُزَكِّيهِم بِهَا
"তাদের সম্পদ থেকে সাদাকাহ (যাকাত) গ্রহণ করো, এর মাধ্যমে তুমি তাদের পবিত্র ও পরিশুদ্ধ করবে।" — **সূরা আত-তাওবাহ (৯:১০৩)**

### যাকাতের ৮টি খাত (সূরা আত-তাওবাহ ৯:৬০)
ফকির, মিসকিন, যাকাত আদায়কারী কর্মচারী, নওমুসলিম/অন্তর আকৃষ্টকরণ, দাসমুক্তি, ঋণগ্রস্ত ব্যক্তি, আল্লাহর পথে এবং বিপদগ্রস্ত মুসাফির। পিতামাতা, দাদা-দাদি, সন্তান, নাতি-নাতনি ও স্বামী-স্ত্রীকে যাকাত দেওয়া যায় না।

### সহীহ হাদীসের দলিল
- **"দান-সাদাকাহ কখনো সম্পদ কমায় না।"** *(সহীহ মুসলিম #২৫৮৮)*
- **"মানুষ মারা গেলে তিনটি আমল ব্যতীত সব আমল বন্ধ হয়ে যায়: সাদাকায়ে জারিয়াহ, উপকারী ইলম এবং নেক সন্তান যে তার জন্য দোয়া করে।"** *(সহীহ মুসলিম #১৬৩১)*

### নিসাব ও মাজহাবী আলোচনা
- **নিসাবের পরিমাণ**: সাড়ে ৭ ভরি (**৮৭.৪৮ গ্রাম**) স্বর্ণ অথবা সাড়ে ৫২ ভরি (**৬১২.৩৬ গ্রাম**) রূপার বাজারমূল্য। **হানাফী** মাজহাবে নগদ টাকা ও স্বর্ণ-রূপা একত্র থাকলে দরিদ্রদের কল্যাণে রূপার নিসাব হিসাব করা হয়।
- **ব্যবহৃত গহনা**: হানাফী মাজহাবে ব্যবহৃত স্বর্ণ-রূপার গহনাতেও যাকাত ফরজ; শাফেয়ী ও হাম্বলী মাজহাবে নিয়মিত ব্যবহৃত গহনায় যাকাত ফরজ নয়।

### সহজ হিসাবের নিয়ম
**(নগদ টাকা + ব্যাংক জমা + স্বর্ণ/রূপার মূল্য + ব্যবসার মাল)** থেকে **(তাৎক্ষণিক পরিশোধযোগ্য ঋণ)** বাদ দিয়ে বাকি সম্পদের **২.৫%** (৪০ দিয়ে ভাগ) বের করুন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "What is the ruling on Riba (bank interest)?",
                "What are examples of Sadaqah Jariyah?",
                "Who are the 8 recipients of Zakat?"
            ),
            followUpsBn = listOf(
                "সুদ (রিবা) সম্পর্কে ইসলামের বিধান কী?",
                "সাদাকায়ে জারিয়াহ কী কী?",
                "আত্মীয়দের কি যাকাত দেওয়া যাবে?"
            )
        ),

        MuftiTopicEntry(
            id = "tawbah_forgiveness",
            keywords = listOf(
                "tawbah", "taubah", "tawba", "repent", "repentance", "sin", "sins", "forgive", "forgiveness",
                "istighfar", "gunah", "guilt", "mercy", "shame", "major sin", "তাওবা", "তওবা", "গুনাহ", "ক্ষমা", "ইস্তিগফার", "মাফ"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Never despair of Allah's mercy — no matter how heavy or repeated a sin feels. Sincere repentance (**Tawbah Nasuhah**) wipes away every sin completely, and Allah rejoices over the return of His servant.

### Evidence from the Noble Quran
قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ
"Say: O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins. Indeed, it is He who is the Forgiving, the Merciful." — **Surah Az-Zumar (39:53)**

### Evidence from Sahih Hadith
- **"The one who repents sincerely from sin is like the one who has no sin at all."** *(Sunan Ibn Majah #4250 — Hasan)*
- **"By Him in Whose hand is my soul, Allah is more pleased with the repentance of His servant than a man who lost his camel in the desert and suddenly found it again."** *(Sahih Muslim #2747)*

### Conditions of Sincere Tawbah (Consensus of Scholars)
- **Stop** the sin immediately.
- **Feel genuine remorse** in the heart for disobeying Allah.
- **Resolve firmly** not to return to it (even if you later slip, repent again immediately — never give up!).
- **Restore rights** if another human was wronged (return stolen wealth, apologize, or make Dua for them if apologizing would cause greater harm).

### Practical Step-by-Step Advice & Master Dua of Forgiveness
Pray **2 rak'ahs of Salat al-Tawbah**, follow your sin with a good deed (charity or helping someone), and recite **Sayyid al-Istighfar** morning and evening *(Sahih al-Bukhari #6306)*:
اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
গুনাহ যত বড় বা যত বেশিই হোক না কেন, আল্লাহর রহমত থেকে কখনো নিরাশ হবেন না। খাঁটি অন্তরে তাওবা (**তাওবাতান নাসূহাহ**) করলে আল্লাহ সকল গুনাহ সম্পূর্ণ ক্ষমা করে দেন এবং বান্দার ফিরে আসায় অত্যন্ত আনন্দিত হন।

### পবিত্র কুরআনের দলিল
قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ
"বলুন, হে আমার বান্দাগণ! তোমরা যারা নিজেদের প্রতি অবিচার করেছ, আল্লাহর রহমত থেকে নিরাশ হয়ো না। নিশ্চয়ই আল্লাহ সমস্ত গুনাহ ক্ষমা করে দেবেন। তিনি তো ক্ষমাশীল, পরম দয়ালু।" — **সূরা আয-যুমার (৩৯:৫৩)**

### সহীহ হাদীসের দলিল
- **"গুনাহ থেকে খাঁটি তাওবাকারী সেই ব্যক্তির মতো, যার কোনো গুনাহই নেই।"** *(সুনানে ইবনে মাজাহ #৪২৫০ — হাসান)*
- **"বান্দা তাওবা করলে আল্লাহ সেই ব্যক্তির চেয়েও বেশি খুশি হন, যে মরুভূমিতে হারানো উট হঠাৎ ফিরে পায়।"** *(সহীহ মুসলিম #২৭৪৭)*

### খাঁটি তাওবার শর্তসমূহ (সকল আলেমের ঐকমত্য)
- **গুনাহ অবিলম্বে ছেড়ে দেওয়া**।
- **অতীতের ভুলের জন্য অন্তর থেকে অনুতপ্ত হওয়া**।
- **ভবিষ্যতে আর না করার দৃঢ় সংকল্প করা** (যদি কখনো দুর্বলতাবশত আবার ভুল হয়ে যায়, সঙ্গে সঙ্গে আবার তাওবা করুন — শয়তানের প্ররোচনায় তাওবা ছাড়বেন না)।
- **বান্দার হক নষ্ট করে থাকলে তা ফিরিয়ে দেওয়া বা ক্ষমা চেয়ে নেওয়া**।

### আমলী পরামর্শ ও সাইয়্যিদুল ইস্তিগফার
ওযু করে **২ রাকাত সালাতুত তাওবাহ** আদায় করুন, কিছু সাদাকাহ দিন এবং সকাল-সন্ধ্যায় **সাইয়্যিদুল ইস্তিগফার** পড়ুন *(সহীহ বুখারী #৬৩০৬)*:
اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I find peace during anxiety and stress?",
                "How do I build consistency in my 5 daily prayers?",
                "How should I make Dua for my parents?"
            ),
            followUpsBn = listOf(
                "দুশ্চিন্তা ও মানসিক অশান্তি দূর করার দোয়া কী?",
                "পাঁচ ওয়াক্ত নামাজে নিয়মিত হওয়ার উপায় কী?",
                "পিতামাতার জন্য শ্রেষ্ঠ দোয়া কী?"
            )
        ),

        MuftiTopicEntry(
            id = "anxiety_dua_sabr",
            keywords = listOf(
                "anxiety", "stress", "depress", "depression", "sad", "sadness", "worry", "fear", "panic",
                "heart", "peace", "sabr", "patience", "tawakkul", "hardship", "test", "trial", "dua",
                "দুশ্চিন্তা", "অশান্তি", "হতাশা", "কষ্ট", "বিপদ", "ভয়", "সবর", "ধৈর্য", "দোয়া", "মন খারাপ", "তাওয়াক্কুল"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Guidance & Comfort
Allah never burdens a soul beyond its capacity, and feeling sadness or heaviness is **not** a sign of weak faith — even Prophet Ya'qub (AS) wept from grief and Prophet Muhammad ﷺ experienced deep sorrow. Turn your heart to Allah through Dhikr, Sabr, and authentic Prophetic Duas, while also taking healthy practical steps (rest, support, or counseling if needed).

### Evidence from the Noble Quran
أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ
"Verily, in the remembrance of Allah do hearts find tranquility." — **Surah Ar-Ra'd (13:28)**

فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا
"Indeed, with every hardship comes ease. Indeed, with every hardship comes ease." — **Surah Ash-Sharh (94:5–6)**

### Evidence from Sahih Hadith
- **"No fatigue, illness, anxiety, sorrow, harm, or sadness afflicts a Muslim — even the prick of a thorn — except that Allah expiates some of his sins because of it."** *(Sahih al-Bukhari #5641; Sahih Muslim #2573)*
- **"How wondrous is the affair of the believer: everything is good for him! If ease comes, he is grateful; if hardship comes, he is patient — and both are good for him."** *(Sahih Muslim #2999)*

### Authentic Prophetic Duas for Anxiety & Relief
- **Dua of Prophet Yunus (AS)** *(Surah Al-Anbiya 21:87; Jami' at-Tirmidhi #3505 — Sahih)*:
لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ
*"There is no deity worthy of worship except You; exalted are You. Indeed, I have been of the wrongdoers."*
- **Dua against Worry & Grief** *(Sahih al-Bukhari #6369)*:
اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ
- **Remembrance of Sufficiency** *(Surah Ali 'Imran 3:173)*:
حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ

### Practical Steps Today
- Make fresh Wudu, pray **2 rak'ahs of Hajah**, and pour out every worry in Sujood.
- Recite **Surah Ash-Sharh (94)** and **Ayat al-Kursi (2:255)** slowly.
- Seek caring human support too — Islam encourages combining **Dua + practical means (Asbab)**.

May Allah grant your heart serenity and relief. And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### আন্তরিক সান্ত্বনা ও দিকনির্দেশনা
আল্লাহ কোনো বান্দার ওপর তার সাধ্যের বাইরে বোঝা চাপিয়ে দেন না। মন খারাপ হওয়া বা দুশ্চিন্তা আসা ঈমান দুর্বল হওয়ার লক্ষণ নয় — হযরত ইয়াকুব (আ.) ও আমাদের প্রিয় নবী ﷺ-ও গভীর কষ্ট অনুভব করেছেন। আল্লাহর জিকির, সবর ও সহীহ দোয়ার পাশাপাশি প্রয়োজনীয় বাস্তব পদক্ষেপ (বিশ্রাম, আপনজনের সাথে কথা বলা বা চিকিৎসকের পরামর্শ) গ্রহণ করুন।

### পবিত্র কুরআনের দলিল
أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ
"জেনে রাখো, আল্লাহর স্মরণেই অন্তরসমূহ প্রশান্তি লাভ করে।" — **সূরা আর-রা'দ (১৩:২৮)**

فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا
"নিশ্চয়ই কষ্টের সাথেই স্বস্তি রয়েছে। নিশ্চয়ই কষ্টের সাথেই স্বস্তি রয়েছে।" — **সূরা আশ-শারহ (৯৪:৫–৬)**

### সহীহ হাদীসের দলিল
- **"কোনো মুসলিমের ওপর যে ক্লান্তি, রোগ, দুশ্চিন্তা, দুঃখ বা কষ্ট আসে — এমনকি একটি কাঁটা ফুটলেও — এর বিনিময়ে আল্লাহ তার গুনাহসমূহ মাফ করে দেন।"** *(সহীহ বুখারী #৫৬৪১; সহীহ মুসলিম #২৫৭৩)*
- **"মুমিনের বিষয়টি কতই না বিস্ময়কর! তার প্রতিটি অবস্থাই কল্যাণকর: সুখ এলে শোকর করে, বিপদ এলে সবর করে।"** *(সহীহ মুসলিম #২৯৯৯)*

### দুশ্চিন্তা ও পেরেশানি দূর করার সহীহ দোয়াসমূহ
- **দোয়ায়ে ইউনুস** *(সূরা আল-আম্বিয়া ২১:৮৭; তিরমিযী #৩৫০৫ — সহীহ)*:
لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ
- **দুশ্চিন্তা ও হতাশা থেকে মুক্তির নববী দোয়া** *(সহীহ বুখারী #৬৩৬৯)*:
اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ
- **আল্লাহর ওপর পূর্ণ ভরসার দোয়া** *(সূরা আলে ইমরান ৩:১৭৩)*:
حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ

### আজকের জন্য আমলী পরামর্শ
- নতুন করে ওযু করে **২ রাকাত সালাতুল হাজত** পড়ুন এবং সিজদায় গিয়ে মনের সব কথা আল্লাহকে বলুন।
- প্রতিদিন সকাল-সন্ধ্যায় **আয়াতুল কুরসী** ও **সূরা আশ-শারহ** তিলাওয়াত করুন।

আল্লাহ আপনার অন্তরে প্রশান্তি ও স্বস্তি দান করুন। আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I pray Salat al-Istikhara?",
                "What are the morning and evening Adhkar?",
                "How do I make sincere Tawbah?"
            ),
            followUpsBn = listOf(
                "ইস্তিখারা নামাজের নিয়ম ও দোয়া কী?",
                "সকাল-সন্ধ্যার মাসনূন জিকির কী কী?",
                "খাঁটি তাওবা করার নিয়ম কী?"
            )
        ),

        MuftiTopicEntry(
            id = "parents_family",
            keywords = listOf(
                "parent", "parents", "mother", "mom", "father", "dad", "maa", "baba", "family", "kinship",
                "relatives", "silat", "disobey", "birr", "পিতামাতা", "মা", "বাবা", "আত্মীয়", "পরিবার"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Kindness, respect, and dutifulness to parents (**Birr al-Walidayn**) is the highest duty after worshipping Allah alone. Disobedience or harshness toward them is among the gravest major sins, while serving them is a direct door to Jannah.

### Evidence from the Noble Quran
وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا ۚ إِمَّا يَبْلُغَنَّ عِندَكَ الْكِبَرَ أَحَدُهُمَا أَوْ كِلَاهُمَا فَلَا تَقُل لَّهُمَا أُفٍّ وَلَا تَنْهَرْهُمَا وَقُل لَّهُمَا قَوْلًا كَرِيمًا
"Your Lord has decreed that you worship none but Him, and be dutiful and kind to parents. If one or both reach old age with you, do not say even 'Uff' to them nor repel them, but speak to them with noble words." — **Surah Al-Isra (17:23)**

### Evidence from Sahih Hadith
- A man asked: **"Who is most deserving of my good companionship?"** The Prophet ﷺ replied: **"Your mother."** He asked: "Then who?" He replied: **"Your mother."** "Then who?" **"Your mother."** "Then who?" **"Your father."** *(Sahih al-Bukhari #5971; Sahih Muslim #2548)*
- **"The pleasure of the Lord lies in the pleasure of the parent, and the anger of the Lord lies in the anger of the parent."** *(Jami' at-Tirmidhi #1899 — Sahih)*

### Important Balance in Shariah
- Obedience to parents is obligatory in all permissible matters; however, if anyone ever asks for something clearly Haram, one politely declines **while still maintaining full gentleness and respect** *(Surah Luqman 31:15)*.

### Quranic Dua for Parents (Living or Deceased)
رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا
*"My Lord, have mercy upon them as they brought me up when I was small."* — **Surah Al-Isra (17:24)**

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
একমাত্র আল্লাহর ইবাদতের পর ইসলামের সর্বোচ্চ কর্তব্য হলো পিতামাতার প্রতি সদ্ব্যবহার ও সম্মান প্রদর্শন করা (**বিররুল ওয়ালিদাইন**)। তাঁদের অবাধ্যতা বা মনে কষ্ট দেওয়া কবিরা গুনাহ, আর তাঁদের খেদমত জান্নাতের সোজা পথ।

### পবিত্র কুরআনের দলিল
وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا ۚ إِمَّا يَبْلُغَنَّ عِندَكَ الْكِبَرَ أَحَدُهُمَا أَوْ كِلَاهُمَا فَلَا تَقُل لَّهُمَا أُفٍّ وَلَا تَنْهَرْهُمَا وَقُل لَّهُمَا قَوْلًا كَرِيمًا
"তোমার রব নির্দেশ দিয়েছেন যে, তোমরা তিনি ব্যতীত অন্য কারো ইবাদত করবে না এবং পিতামাতার সাথে সদ্ব্যবহার করবে। তাঁদের একজন বা উভয়ে বার্ধক্যে উপনীত হলে তাঁদের 'উফ' পর্যন্ত বলবে না এবং ধমক দেবে না; বরং তাঁদের সাথে সম্মানজনক কথা বলবে।" — **সূরা আল-ইসরা (১৭:২৩)**

### সহীহ হাদীসের দলিল
- এক সাহাবী জিজ্ঞেস করলেন: **"আমার উত্তম আচরণের সবচেয়ে বেশি হকদার কে?"** রাসূলুল্লাহ ﷺ বললেন: **"তোমার মা।"** আবার জিজ্ঞেস করলেন, "এরপর কে?" বললেন: **"তোমার মা।"** তৃতীয়বারও বললেন: **"তোমার মা।"** চতুর্থবার বললেন: **"তোমার বাবা।"** *(সহীহ বুখারী #৫৯৭১; সহীহ মুসলিম #২৫৪৮)*
- **"পিতামাতার সন্তুষ্টিতেই আল্লাহর সন্তুষ্টি এবং তাঁদের অসন্তুষ্টিতেই আল্লাহর অসন্তুষ্টি।"** *(তিরমিযী #১৮৯৯ — সহীহ)*

### শরীয়তের ভারসাম্য
- সকল বৈধ বিষয়ে পিতামাতার আনুগত্য ওয়াজিব। তবে কেউ যদি কখনো আল্লাহর অবাধ্য কোনো কাজের আদেশ করেন, তখন বিনয়ের সাথে তা এড়িয়ে চলবে — তবুও তাঁদের সাথে কোমল ও সম্মানজনক আচরণ বজায় রাখবে *(সূরা লুকমান ৩১:১৫)*।

### পিতামাতার জন্য কুরআনের দোয়া (জীবিত বা মৃত)
رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا
*"হে আমার রব! তাঁদের উভয়ের প্রতি দয়া করুন, যেভাবে শৈশবে তাঁরা আমাকে লালন-পালন করেছেন।"* — **সূরা আল-ইসরা (১৭:২৪)**

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How can I benefit deceased parents?",
                "What are the rights of husband and wife in Islam?",
                "How did Prophet Muhammad ﷺ teach good character?"
            ),
            followUpsBn = listOf(
                "মৃত পিতামাতার জন্য কী আমল করা যায়?",
                "ইসলামে স্বামী-স্ত্রীর অধিকার কী কী?",
                "উত্তম চরিত্র (আখলাক) সম্পর্কে হাদীস কী?"
            )
        ),

        MuftiTopicEntry(
            id = "halal_riba_finance",
            keywords = listOf(
                "halal", "haram", "riba", "interest", "usury", "bank", "loan", "mortgage", "business", "trade",
                "rizq", "income", "food", "meat", "zabihah", "alcohol", "music", "gambling", "sud",
                "হালাল", "হারাম", "সুদ", "রিবা", "ব্যাংক", "ঋণ", "ব্যবসা", "রিজিক", "উপার্জন", "খাবার"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Seeking pure **Halal** livelihood and avoiding **Riba** (interest/usury), deception, and Haram consumption is an obligation upon every Muslim. Pure earnings bring Barakah and are a key reason for Duas being accepted.

### Evidence from the Noble Quran
وَأَحَلَّ اللَّهُ الْبَيْعَ وَحَرَّمَ الرِّبَا
"Allah has permitted trade and has forbidden Riba (interest/usury)." — **Surah Al-Baqarah (2:275)**

يَا أَيُّهَا النَّاسُ كُلُوا مِمَّا فِي الْأَرْضِ حَلَالًا طَيِّبًا
"O mankind, eat from whatever is on earth that is lawful (Halal) and pure (Tayyib)." — **Surah Al-Baqarah (2:168)**

### Evidence from Sahih Hadith
- **"Allah is Pure (Tayyib) and accepts only what is pure."** *(Sahih Muslim #1015)*
- **"The truthful and trustworthy merchant will be with the Prophets, the truthful, and the martyrs."** *(Jami' at-Tirmidhi #1209 — Hasan)*
- **"What is Halal is clear and what is Haram is clear, and between them are doubtful matters; whoever avoids the doubtful protects his religion and honor."** *(Sahih al-Bukhari #52; Sahih Muslim #1599)*

### Practical Guidance on Finance & Riba
- Avoid interest-bearing loans, credit card interest, and conventional interest savings.
- If a bank account automatically credits interest that cannot be disabled, do **not** use it for personal benefit — give it away to charity with the intention of ridding yourself of Haram (without expecting charity reward), as advised by contemporary Fiqh councils.
- For complex contracts, mortgages, or investments, consult a qualified local Islamic finance scholar (Mufti) who can review the exact contract terms.

### Authentic Dua for Pure Halal Rizq
اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ
*(Jami' at-Tirmidhi #3563 — Hasan)*

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
হালাল উপার্জন অন্বেষণ করা এবং **সুদ (রিবা)**, প্রতারণা ও হারাম ভক্ষণ থেকে বেঁচে থাকা প্রত্যেক মুসলিমের ওপর ফরজ। হালাল রিজিকে বরকত আসে এবং দোয়া কবুলের পথ প্রশস্ত হয়।

### পবিত্র কুরআনের দলিল
وَأَحَلَّ اللَّهُ الْبَيْعَ وَحَرَّمَ الرِّبَا
"আল্লাহ ক্রয়-বিক্রয় (ব্যবসা)-কে হালাল করেছেন এবং সুদকে হারাম করেছেন।" — **সূরা আল-বাকারা (২:২৭৫)**

يَا أَيُّهَا النَّاسُ كُلُوا مِمَّا فِي الْأَرْضِ حَلَالًا طَيِّبًا
"হে মানুষ! পৃথিবীতে যা কিছু হালাল ও পবিত্র রয়েছে, তা থেকে আহার করো।" — **সূরা আল-বাকারা (২:১৬৮)**

### সহীহ হাদীসের দলিল
- **"নিশ্চয়ই আল্লাহ পবিত্র এবং তিনি পবিত্র বস্তু ছাড়া কিছুই কবুল করেন না।"** *(সহীহ মুসলিম #১০১৫)*
- **"সত্যবাদী ও আমানতদার ব্যবসায়ী কিয়ামতের দিন নবী, সিদ্দীক ও শহীদদের সাথে থাকবেন।"** *(তিরমিযী #১২০৯ — হাসান)*
- **"হালাল স্পষ্ট এবং হারামও স্পষ্ট; আর এতদুভয়ের মাঝে কিছু সন্দেহজনক বিষয় রয়েছে। যে ব্যক্তি সন্দেহজনক বিষয় থেকে বেঁচে থাকবে, সে তার দ্বীন ও সম্মানকে নিরাপদ রাখবে।"** *(সহীহ বুখারী #৫২; সহীহ মুসলিম #১৫৯৯)*

### অর্থনৈতিক ও ব্যাংকিং বিষয়ে আমলী পরামর্শ
- সুদভিত্তিক ঋণ, ক্রেডিট কার্ডের সুদ ও সুদী সঞ্চয়পত্র বর্জন করুন।
- বাধ্যতামূলক ব্যাংক অ্যাকাউন্টে অনিচ্ছাকৃতভাবে সুদ যুক্ত হলে তা নিজের কাজে ব্যবহার না করে সওয়াবের নিয়ত ছাড়াই দরিদ্রদের মাঝে বিলিয়ে দায়মুক্ত হবেন।
- জটিল ব্যবসায়িক চুক্তি বা বিনিয়োগের ক্ষেত্রে সরাসরি কোনো যোগ্য মুফতির নিকট চুক্তির শর্তাবলি যাচাই করিয়ে নেবেন।

### হালাল রিজিকের মাসনূন দোয়া
اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ
*(জামে তিরমিযী #৩৫৬৩ — হাসান)*

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I calculate Zakat on savings and gold?",
                "How do I repent from past mistakes?",
                "What are the virtues of Sadaqah?"
            ),
            followUpsBn = listOf(
                "নগদ টাকা ও স্বর্ণের যাকাত কীভাবে হিসাব করব?",
                "অতীতের গুনাহ থেকে খাঁটি তাওবা করার নিয়ম কী?",
                "দান-সাদাকাহর ফজিলত কী?"
            )
        ),

        MuftiTopicEntry(
            id = "marriage_nikah_family",
            keywords = listOf(
                "marriage", "nikah", "wedding", "wife", "husband", "spouse", "mahr", "dowry", "divorce",
                "talaq", "hijab", "modesty", "haya", "biye", "bibaho", "বিয়ে", "নিকাহ", "স্বামী", "স্ত্রী", "মোহরানা", "তালাক", "পর্দা", "হিজাব"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Marriage (**Nikah**) in Islam is a sacred covenant built upon tranquility (*Sakinah*), love (*Mawaddah*), and mercy (*Rahmah*). A valid Nikah requires mutual consent, proposal and acceptance (*Ijab & Qabul*), a **Mahr** (bridal gift) for the wife, two trustworthy witnesses, and (according to the majority) the bride's guardian (*Wali*).

### Evidence from the Noble Quran
وَمِنْ آيَاتِهِ أَنْ خَلَقَ لَكُم مِّنْ أَنفُسِكُمْ أَزْوَاجًا لِّتَسْكُنُوا إِلَيْهَا وَجَعَلَ بَيْنَكُم مَّوَدَّةً وَرَحْمَةً
"And among His signs is that He created for you spouses from among yourselves so that you may find tranquility in them, and He placed between you affection and mercy." — **Surah Ar-Rum (30:21)**

### Evidence from Sahih Hadith
- **"The best of you are those who are best to their wives, and I am the best of you to my family."** *(Jami' at-Tirmidhi #3895 — Sahih)*
- **"A woman is sought for four reasons: wealth, lineage, beauty, and religion; choose the one with religion, and your hands will be blessed."** *(Sahih al-Bukhari #5090)*

### Scholarly Nuance & Important Note
- **Wali (Guardian)**: Required for the validity of Nikah in the **Shafi'i, Maliki, and Hanbali** schools; in the **Hanafi** school, an adult woman's consent can establish Nikah, though involving the Wali is strongly recommended for blessing and family protection.
- **Mahr vs. Dowry**: Paying **Mahr** to the bride is a Quranic obligation *(4:4)*; demanding a dowry (*Jautuk*) from the bride's family is **un-Islamic and oppressive**.
- **Divorce (Talaq) / Marital Disputes**: Because rulings on Talaq, Khula, and Iddah depend strictly on exact words and circumstances, **always consult a qualified local Mufti or Shariah council in person** for binding personal rulings.

### Quranic Dua for a Blessed Family
رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا
*(Surah Al-Furqan 25:74)*

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
ইসলামে বিবাহ (**নিকাহ**) হলো প্রশান্তি (*সাকীনাহ*), ভালোবাসা (*মাওয়াদ্দাহ*) ও দয়ার (*রাহমাহ*) একটি পবিত্র বন্ধন। বিবাহ শুদ্ধ হওয়ার জন্য উভয়ের সম্মতি, ইজাব-কবুল, স্ত্রীর হক **মোহরানা**, দুজন সাক্ষী এবং অধিকাংশ আলেমের মতে কনের অভিভাবকের (*অলী*) উপস্থিতি প্রয়োজন।

### পবিত্র কুরআনের দলিল
وَمِنْ آيَاتِهِ أَنْ خَلَقَ لَكُم مِّنْ أَنفُسِكُمْ أَزْوَاجًا لِّتَسْكُنُوا إِلَيْهَا وَجَعَلَ بَيْنَكُم مَّوَدَّةً وَرَحْمَةً
"আর তাঁর নিদর্শনাবলির মধ্যে রয়েছে যে, তিনি তোমাদের নিজেদের মধ্য থেকে তোমাদের জন্য জীবনসঙ্গী সৃষ্টি করেছেন যেন তোমরা তাদের কাছে প্রশান্তি লাভ করো, এবং তোমাদের মধ্যে ভালোবাসা ও দয়া সৃষ্টি করেছেন।" — **সূরা আর-রূম (৩০:২১)**

### সহীহ হাদীসের দলিল
- **"তোমাদের মধ্যে সেই ব্যক্তিই সর্বোত্তম, যে তার স্ত্রীর কাছে উত্তম; আর আমি আমার পরিবারের কাছে তোমাদের সবার চেয়ে উত্তম।"** *(তিরমিযী #৩৮৯৫ — সহীহ)*
- **"দ্বীনদার পাত্র/পাত্রীকে অগ্রাধিকার দাও, তবেই তুমি সফল হবে।"** *(সহীহ বুখারী #৫০৯০)*

### ফিকহী আলোচনা ও জরুরি সতর্কতা
- **অভিভাবক (অলী)**: শাফেয়ী, মালেকী ও হাম্বলী মাজহাবে অলী ছাড়া বিবাহ শুদ্ধ হয় না; হানাফী মাজহাবে প্রাপ্তবয়স্ক নারীর সম্মতিতে বিবাহ হলেও অলীর উপস্থিতি ও পরামর্শ নেওয়া অত্যন্ত কল্যাণকর ও সুন্নতসম্মত।
- **মোহরানা বনাম যৌতুক**: স্ত্রীকে **মোহরানা** প্রদান করা কুরআনের ফরজ বিধান *(সূরা নিসা ৪:৪)*; পক্ষান্তরে কনের পরিবার থেকে যৌতুক দাবি করা সম্পূর্ণ **হারাম ও জুলুম**।
- **তালাক / খোলা / দাম্পত্য বিরোধ**: এসব বিষয়ের ফয়সালা সুনির্দিষ্ট শব্দ ও পরিস্থিতির ওপর নির্ভর করে; তাই ব্যক্তিগত ফতোয়ার জন্য সরাসরি যোগ্য স্থানীয় মুফতির শরণাপন্ন হবেন।

### নেক জীবনসঙ্গী ও পরিবারের জন্য কুরআনের দোয়া
رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا
*(সূরা আল-ফুরকান ২৫:৭৪)*

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I pray Salat al-Istikhara before big decisions?",
                "What are the rights of parents in Islam?",
                "How does Islam teach anger management?"
            ),
            followUpsBn = listOf(
                "বড় সিদ্ধান্তের আগে ইস্তিখারা কীভাবে পড়ব?",
                "পিতামাতার প্রতি সন্তানের দায়িত্ব কী?",
                "রাগ নিয়ন্ত্রণে ইসলামের শিক্ষা কী?"
            )
        ),

        MuftiTopicEntry(
            id = "character_akhlaq_anger_backbiting",
            keywords = listOf(
                "akhlaq", "character", "manners", "anger", "angry", "backbiting", "ghibah", "gossip",
                "lying", "honesty", "truth", "envy", "hasad", "pride", "arrogance", "humility", "forgiving",
                "আখলাক", "চরিত্র", "রাগ", "গীবত", "পরনিন্দা", "মিথ্যা", "সততা", "হিংসা", "অহংকার", "নম্রতা"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Good character (**Husn al-Khuluq**) is one of the heaviest deeds on the Scale of the Day of Judgment. Islam commands truthfulness, gentleness, humility, restraining anger, and strictly forbids backbiting (**Ghibah**), mockery, and arrogance.

### Evidence from the Noble Quran
وَإِنَّكَ لَعَلَىٰ خُلُقٍ عَظِيمٍ
"And indeed, you [O Muhammad ﷺ] are of a tremendous moral character." — **Surah Al-Qalam (68:4)**

وَلَا يَغْتَب بَّعْضُكُم بَعْضًا
"And do not backbite one another." — **Surah Al-Hujurat (49:12)**

### Evidence from Sahih Hadith
- **"Nothing is heavier on the believer's scale on the Day of Resurrection than good character."** *(Jami' at-Tirmidhi #2002 — Sahih)*
- **"The strong person is not the one who overcomes others by physical strength; rather, the strong person is the one who controls himself in anger."** *(Sahih al-Bukhari #6114; Sahih Muslim #2609)*
- **"Guard your tongue — whoever believes in Allah and the Last Day should speak good or remain silent."** *(Sahih al-Bukhari #6018)*

### Prophetic Remedy for Anger
- Say **A'udhu billahi minash-shaytanir-rajim** *(I seek refuge in Allah from Shaytan)*.
- Stay silent until the wave of anger passes.
- Change posture: if standing, sit down; if sitting, lie down *(Sunan Abi Dawud #4782 — Sahih)*.
- Perform **Wudu** with cool water to extinguish the heat of anger.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
উত্তম চরিত্র (**হুসনুল খুলুক**) কিয়ামতের দিন আমলনামার পাল্লায় সবচেয়ে ভারী আমলগুলোর একটি। ইসলাম সত্যবাদিতা, কোমলতা, বিনয় ও রাগ নিয়ন্ত্রণের নির্দেশ দেয় এবং **গীবত (পরনিন্দা)**, অহংকার ও কটূক্তি কঠোরভাবে নিষেধ করে।

### পবিত্র কুরআনের দলিল
وَإِنَّكَ لَعَلَىٰ خُلُقٍ عَظِيمٍ
"নিশ্চয়ই আপনি [হে মুহাম্মাদ ﷺ] মহান চরিত্রের ওপর অধিষ্ঠিত।" — **সূরা আল-কলম (৬৮:৪)**

وَلَا يَغْتَب بَّعْضُكُم بَعْضًا
"আর তোমাদের কেউ যেন কারো গীবত (পরনিন্দা) না করে।" — **সূরা আল-হুজুরাত (৪৯:১২)**

### সহীহ হাদীসের দলিল
- **"কিয়ামতের দিন মুমিনের মীযানের পাল্লায় উত্তম চরিত্রের চেয়ে ভারী আর কোনো জিনিস হবে না।"** *(তিরমিযী #২০০২ — সহীহ)*
- **"প্রকৃত বীর সেই নয় যে কুস্তিতে অন্যকে হারিয়ে দেয়; বরং প্রকৃত বীর সেই ব্যক্তি যে রাগের সময় নিজেকে নিয়ন্ত্রণ করতে পারে।"** *(সহীহ বুখারী #৬১১৪; সহীহ মুসলিম #২৬০৯)*
- **"যে ব্যক্তি আল্লাহ ও আখিরাতে বিশ্বাস করে, সে যেন ভালো কথা বলে অথবা চুপ থাকে।"** *(সহীহ বুখারী #৬০১৮)*

### রাগ দমনের নববী চিকিৎসা
- **আউযু বিল্লাহি মিনাশ শাইতানির রাজীম** পাঠ করুন।
- রাগ না কমা পর্যন্ত চুপ থাকুন।
- দাঁড়ানো থাকলে বসে পড়ুন, বসে থাকলে শুয়ে পড়ুন *(আবু দাউদ #৪৭৮২ — সহীহ)*।
- ঠান্ডা পানি দিয়ে **ওযু** করুন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I repent if I backbited someone?",
                "Tell me about the life of Prophet Muhammad ﷺ",
                "What are the virtues of seeking Islamic knowledge?"
            ),
            followUpsBn = listOf(
                "কারো গীবত করে ফেললে তাওবা করার উপায় কী?",
                "রাসূলুল্লাহ ﷺ-এর জীবনী সম্পর্কে বলুন",
                "ইলম অর্জনের ফজিলত কী?"
            )
        ),

        MuftiTopicEntry(
            id = "quran_surahs_ruqyah",
            keywords = listOf(
                "quran", "qur'an", "surah", "ayah", "ayat", "kursi", "fatihah", "mulk", "kahf", "yasin",
                "ikhlas", "falaq", "nas", "ruqyah", "evil eye", "nazar", "hasad", "protection", "recite",
                "কুরআন", "সূরা", "আয়াতুল কুরসী", "ফাতিহা", "মুলক", "কাহফ", "ইখলাস", "রুকইয়াহ", "বদনজর", "তিলাওয়াত"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Virtues
Reciting, reflecting upon, and acting by the Noble Quran is a tremendous source of light, healing, and intercession on the Day of Judgment. Every single letter brings ten rewards!

### Evidence from the Noble Quran
وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ
"And We send down of the Quran that which is healing and mercy for the believers." — **Surah Al-Isra (17:82)**

### Authentic Virtues of Key Surahs & Ayahs
- **Every Letter = 10 Rewards**: *"I do not say Alif-Lam-Mim is one letter, rather Alif is a letter, Lam is a letter, and Mim is a letter."* *(Jami' at-Tirmidhi #2910 — Sahih)*
- **Ayat al-Kursi (2:255)**: Reciting it after every Fard prayer leaves nothing between you and Paradise except death *(Sunan an-Nasa'i al-Kubra)*, and reciting it before sleep appoints an angel to protect you until morning *(Sahih al-Bukhari #2311)*.
- **Surah Al-Mulk (67)**: Reciting it nightly intercedes and protects from the punishment of the grave *(Jami' at-Tirmidhi #2891 — Hasan)*.
- **Surah Al-Kahf (18)**: Reciting it on Friday illuminates the believer with light until the next Friday *(Al-Mustadrak — Sahih)*.
- **Authentic Ruqyah for Protection (Evil Eye / Harm)**: Recite **Surah Al-Fatihah**, **Ayat al-Kursi**, the last two verses of **Surah Al-Baqarah (2:285–286)**, and **Surahs Al-Ikhlas, Al-Falaq, and An-Nas** (3 times morning, evening, and before sleep).

### Daily Practical Routine
Even **10–15 minutes** of daily Quran recitation with translation transforms the heart. If you struggle with reading Arabic fluently, remember the Prophet ﷺ promised **double reward** for the one who recites with effort *(Sahih Muslim #798)*.

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও ফজিলত
পবিত্র কুরআন তিলাওয়াত, অর্থ অনুধাবন ও আমল করা মুমিনের জন্য নূর, শিফা (আরোগ্য) এবং কিয়ামতের দিন সুপারিশকারী। কুরআনের প্রতিটি অক্ষর পাঠে ১০টি করে নেকি পাওয়া যায়।

### পবিত্র কুরআনের দলিল
وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ
"আমি কুরআনে এমন বিষয় নাজিল করি যা মুমিনদের জন্য আরোগ্য ও রহমত।" — **সূরা আল-ইসরা (১৭:৮২)**

### বিশেষ সূরা ও আয়াতের সহীহ ফজিলত
- **প্রতি অক্ষরে ১০ নেকি**: *"আমি বলছি না আলিফ-লাম-মীম একটি অক্ষর; বরং আলিফ একটি অক্ষর, লাম একটি অক্ষর ও মীম একটি অক্ষর।"* *(তিরমিযী #২৯১০ — সহীহ)*
- **আয়াতুল কুরসী (২:২৫৫)**: প্রতি ফরজ নামাজের পর পাঠ করলে জান্নাতে প্রবেশে মৃত্যু ছাড়া আর কোনো বাধা থাকে না *(নাসায়ী)*; আর রাতে ঘুমানোর আগে পড়লে ফজর পর্যন্ত আল্লাহর পক্ষ থেকে একজন ফেরেশতা হেফাজত করেন *(সহীহ বুখারী #২৩১১)*।
- **সূরা আল-মুলক (৬৭)**: প্রতিদিন রাতে তিলাওয়াত করলে কবরের আজাব থেকে রক্ষা ও সুপারিশ করে *(তিরমিযী #২৮৯১ — হাসান)*।
- **সূরা আল-কাহফ (১৮)**: শুক্রবারে পাঠ করলে পরবর্তী জুমা পর্যন্ত নূরে আলোকিত রাখে *(মুস্তাদরাকে হাকিম — সহীহ)*।
- **মাসনূন রুকইয়াহ ও বদনজর থেকে হেফাজত**: **সূরা ফাতিহা**, **আয়াতুল কুরসী**, **সূরা বাকারার শেষ ২ আয়াত** এবং **তিন কুল (ইখলাস, ফালাক, নাস)** সকাল-সন্ধ্যা ও ঘুমানোর আগে ৩ বার করে পড়ে শরীরে ফুঁ দিন।

### দৈনিক আমলী পরামর্শ
প্রতিদিন অন্তত ১০-১৫ মিনিট অর্থসহ কুরআন তিলাওয়াত করুন। যাঁরা কষ্ট করে আটকে আটকে আরবি পড়েন, রাসূলুল্লাহ ﷺ তাঁদের জন্য **দ্বিগুণ সওয়াবের** সুসংবাদ দিয়েছেন *(সহীহ মুসলিম #৭৯৮)*।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "What are the morning and evening Adhkar?",
                "How do I pray Salat al-Istikhara?",
                "What are the virtues of seeking Islamic knowledge?"
            ),
            followUpsBn = listOf(
                "সকাল-সন্ধ্যার মাসনূন জিকির কী কী?",
                "ইস্তিখারা নামাজের নিয়ম কী?",
                "কবরের আজাব থেকে বাঁচার আমল কী?"
            )
        ),

        MuftiTopicEntry(
            id = "istikhara_adhkar_durood",
            keywords = listOf(
                "istikhara", "istikharaah", "decision", "adhkar", "dhikr", "zikir", "zikr", "morning", "evening",
                "durood", "salawat", "tasbih", "subhanallah", "alhamdulillah", "istighfar",
                "ইস্তিখারা", "সিদ্ধান্ত", "জিকির", "আযকার", "সকাল সন্ধ্যা", "দরূদ", "তাসবীহ"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Salat al-Istikhara (Seeking Allah's Guidance)
Whenever you face an important permissible decision (marriage, career, study, travel), the Prophet ﷺ taught his companions **Istikhara** with the same care as a Surah of the Quran *(Sahih al-Bukhari #1162)*:
- Pray **2 voluntary (Nafl) rak'ahs** outside prohibited prayer times.
- After Salam, praise Allah, send **Durood/Salawat** upon the Prophet ﷺ, and recite the **Dua of Istikhara** *(mentioning your matter where indicated)*.
- **Important clarification**: You do **not** need to see a dream! After Istikhara and wise consultation (*Shura*), proceed with what your heart inclines toward — if it is good, Allah will ease it; if not, He will gracefully turn it away and bring better.

### Essential Morning & Evening Adhkar
- **Ayat al-Kursi (2:255)** once + **Surahs Ikhlas, Falaq, Nas** (3x each).
- **Sayyid al-Istighfar** *(Sahih al-Bukhari #6306)*.
- **SubhanAllahi wa bihamdihi** 100x — sins are forgiven even if like sea foam *(Sahih al-Bukhari #6405)*.
- **Bismillahilladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim** (3x) for complete protection *(Sunan Abi Dawud #5088 — Sahih)*.

### Virtues of Durood (Salawat)
إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ۚ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا
*(Surah Al-Ahzab 33:56)* — The Prophet ﷺ said: **"Whoever sends one blessing upon me, Allah sends ten blessings upon him."** *(Sahih Muslim #408)*

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সালাতুল ইস্তিখারা (কল্যাণ কামনার নামাজ)
বিয়ে, চাকরি, পড়াশোনা বা যেকোনো গুরুত্বপূর্ণ বৈধ সিদ্ধান্তের আগে রাসূলুল্লাহ ﷺ সাহাবীদের কুরআনের সূরার মতো গুরুত্ব দিয়ে ইস্তিখারা শেখাতেন *(সহীহ বুখারী #১১৬২)*:
- নিষিদ্ধ সময় ছাড়া যেকোনো সময় **২ রাকাত নফল নামাজ** আদায় করুন।
- সালাম ফিরিয়ে আল্লাহর প্রশংসা ও **দরূদ শরীফ** পড়ে **ইস্তিখারার মাসনূন দোয়া** পাঠ করুন এবং মনে মনে নিজের প্রয়োজনটি উল্লেখ করুন।
- **জরুরি সংশোধনী**: ইস্তিখারার জন্য **স্বপ্ন দেখা জরুরি নয়**! ইস্তিখারা ও অভিজ্ঞদের পরামর্শ (*মাশওয়ারা*) নেওয়ার পর যেদিকে মন ঝুঁকে সেদিকে অগ্রসর হোন — তাতে কল্যাণ থাকলে আল্লাহ পথ সহজ করে দেবেন, নতুবা তা সরিয়ে উত্তম বিকল্প দেবেন।

### সকাল-সন্ধ্যার শ্রেষ্ঠ মাসনূন জিকির
- **আয়াতুল কুরসী** (১ বার) এবং **সূরা ইখলাস, ফালাক, নাস** (৩ বার করে)।
- **সাইয়্যিদুল ইস্তিগফার** *(সহীহ বুখারী #৬৩০৬)*।
- **সুবহানাল্লাহি ওয়া বিহামদিহি** ১০০ বার — সমুদ্রের ফেনা পরিমাণ গুনাহও মাফ হয় *(সহীহ বুখারী #৬৪০৫)*।
- **বিসমিল্লাহিল্লাযী লা ইয়াদুররু মা'আসমিহী শাইউন ফিল আরদি ওয়া লা ফিস সামা-ই ওয়া হুওয়াস সামীউল আলীম** (৩ বার) — সকল অনিষ্ট থেকে সুরক্ষা *(আবু দাউদ #৫০৮৮ — সহীহ)*।

### দরূদ শরীফের ফজিলত
إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ۚ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا
*(সূরা আল-আহযাব ৩৩:৫৬)* — রাসূলুল্লাহ ﷺ বলেছেন: **"যে ব্যক্তি আমার ওপর একবার দরূদ পাঠ করে, আল্লাহ তার ওপর দশবার রহমত নাজিল করেন।"** *(সহীহ মুসলিম #৪০৮)*

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "What are the best Duas for anxiety and peace?",
                "What are the virtues of Ayat al-Kursi and Surah Al-Mulk?",
                "How do I increase Khushu in Salah?"
            ),
            followUpsBn = listOf(
                "দুশ্চিন্তা দূর করার সহীহ দোয়া কী?",
                "আয়াতুল কুরসী ও সূরা মুলকের ফজিলত কী?",
                "নামাজে মনোযোগ বাড়ানোর উপায় কী?"
            )
        ),

        MuftiTopicEntry(
            id = "iman_tawhid_qadr_pillars",
            keywords = listOf(
                "iman", "faith", "tawhid", "tawheed", "aqeedah", "aqidah", "shahadah", "pillars", "shirk",
                "qadr", "qadar", "destiny", "fate", "angels", "books", "prophets", "day of judgment", "akhirah",
                "ঈমান", "তাওহীদ", "আকীদা", "কালিমা", "স্তম্ভ", "শিরক", "তাকদীর", "ভাগ্য", "আখিরাত", "কিয়ামত"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Summary: Pillars of Islam & Pillars of Iman
Islam stands on **5 Pillars of Worship** and **6 Pillars of Faith (Iman)**, anchored in pure **Tawhid** (worshipping Allah alone without any partner).

### Evidence from the Noble Quran
آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ
"The Messenger has believed in what was revealed to him from his Lord, and so have the believers. All of them have believed in Allah, His angels, His books, and His messengers." — **Surah Al-Baqarah (2:285)**

### Evidence from Sahih Hadith (Hadith of Jibril — Sahih Muslim #8)
- **5 Pillars of Islam**: (1) Shahadah, (2) Salah, (3) Zakat, (4) Fasting Ramadan, (5) Hajj for those able.
- **6 Pillars of Iman**: Belief in (1) **Allah**, (2) His **Angels**, (3) His **Revealed Books**, (4) His **Messengers**, (5) the **Last Day**, and (6) **Al-Qadr** (Divine Decree, both its sweet and difficult tests).
- **Ihsan (Excellence)**: *"To worship Allah as though you see Him; and though you do not see Him, know that He surely sees you."*

### Understanding Al-Qadr (Destiny) Clearly
Belief in Qadr does **not** mean passivity. Allah has complete knowledge and decree over everything, while granting humans genuine choice and responsibility — so we strive with our best effort, make sincere Dua, and trust Allah with the outcome.

### Dua for Steadfastness of Heart
يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ
*"O Turner of hearts, keep my heart firm upon Your religion."* *(Jami' at-Tirmidhi #2140 — Sahih)*

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর: ইসলামের ৫ স্তম্ভ ও ঈমানের ৬ মূলনীতি
ইসলামের ভিত্তি হলো বিশুদ্ধ **তাওহীদ** (এক আল্লাহর ইবাদত এবং শিরক বর্জন), **ইসলামের ৫টি স্তম্ভ** এবং **ঈমানের ৬টি রুকন**।

### পবিত্র কুরআনের দলিল
آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ
"রাসূল তাঁর রবের পক্ষ থেকে তাঁর প্রতি যা নাজিল হয়েছে তাতে ঈমান এনেছেন এবং মুমিনগণও। প্রত্যেকেই ঈমান এনেছে আল্লাহ, তাঁর ফেরেশতাগণ, তাঁর কিতাবসমূহ এবং তাঁর রাসূলগণের প্রতি।" — **সূরা আল-বাকারা (২:২৮৫)**

### সহীহ হাদীসের দলিল (হাদীসে জিবরীল — সহীহ মুসলিম #৮)
- **ইসলামের ৫ স্তম্ভ**: (১) কালিমা শাহাদাত, (২) নামাজ, (৩) যাকাত, (৪) রমজানের রোজা, (৫) সামর্থ্যবানের হজ।
- **ঈমানের ৬ রুকন**: (১) **আল্লাহ**, (২) **ফেরেশতা**, (৩) **আসমানী কিতাব**, (৪) **নবী-রাসূল**, (৫) **আখিরাত (কিয়ামত)** এবং (৬) **তাকদীরের ভালো-মন্দের** প্রতি বিশ্বাস।
- **ইহসান**: *"এমনভাবে আল্লাহর ইবাদত করা যেন তুমি তাঁকে দেখছ; আর তুমি তাঁকে না দেখলেও নিশ্চিত জানো যে তিনি তোমাকে দেখছেন।"*

### তাকদীর (ভাগ্য) সম্পর্কে সঠিক ধারণা
তাকদীরে বিশ্বাস মানে হাত-পা গুটিয়ে বসে থাকা নয়। আল্লাহ সবকিছু জানেন ও নির্ধারণ করেছেন, পাশাপাশি মানুষকে চেষ্টা ও পছন্দের ক্ষমতা দিয়েছেন — তাই আমরা সাধ্যমতো চেষ্টা করব, দোয়া করব এবং ফলাফল আল্লাহর ওপর ছেড়ে দেব।

### ঈমানের ওপর অবিচল থাকার দোয়া
يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ
*"হে অন্তরসমূহের পরিবর্তনকারী! আমার অন্তরকে আপনার দ্বীনের ওপর অবিচল রাখুন।"* *(তিরমিযী #২১৪০ — সহীহ)*

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "What are the virtues of seeking Islamic knowledge?",
                "How do I protect myself from Shirk?",
                "Explain the pillars of Salah"
            ),
            followUpsBn = listOf(
                "ইলম অর্জনের ফজিলত কী?",
                "কীভাবে ঈমানকে আরও মজবুত করব?",
                "নামাজের ফরজ ও শর্তগুলো কী কী?"
            )
        ),

        MuftiTopicEntry(
            id = "hajj_umrah",
            keywords = listOf(
                "hajj", "haj", "umrah", "omrah", "ihram", "tawaf", "sai", "arafah", "kaaba", "makkah", "madinah",
                "হজ", "হজ্জ", "উমরাহ", "ইহরাম", "তাওয়াফ", "সাঈ", "আরাফা", "কাবা", "মক্কা", "মদীনা"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Hajj is the fifth pillar of Islam, obligatory **once in a lifetime** upon every adult, sane Muslim who is physically and financially able to make the journey safely. Umrah is a deeply rewarding pilgrimage performed any time of the year.

### Evidence from the Noble Quran
وَلِلَّهِ عَلَى النَّاسِ حِجُّ الْبَيْتِ مَنِ اسْتَطَاعَ إِلَيْهِ سَبِيلًا
"And pilgrimage to the House is a duty owed to Allah by mankind — for those who are able to find a way thereto." — **Surah Ali 'Imran (3:97)**

### Evidence from Sahih Hadith
- **"An accepted Hajj (Hajj Mabrur) has no reward other than Paradise."** *(Sahih al-Bukhari #1773; Sahih Muslim #1349)*
- **"From one Umrah to the next is an expiation for the sins committed between them."** *(Sahih al-Bukhari #1773)*

### Core Steps of Umrah & Hajj
- **Umrah**: Enter **Ihram** at the Miqat with Talbiyah (*Labbayk Allahumma Labbayk*) -> **Tawaf** (7 circuits around Ka'bah) -> 2 rak'ahs near Maqam Ibrahim -> **Sa'i** (7 laps between Safa & Marwah) -> Shave/trim hair (*Halq/Taqsir*).
- **Hajj Pillars**: Ihram, **Standing at Arafah** on 9th Dhul-Hijjah (*"Hajj is Arafah"*), **Tawaf al-Ifadah**, and **Sa'i** (along with Mina, Muzdalifah, and Jamarat rites).

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
দৈহিক ও আর্থিকভাবে সামর্থ্যবান প্রত্যেক প্রাপ্তবয়স্ক মুসলিমের ওপর জীবনে **একবার হজ আদায় করা ফরজ**। আর উমরাহ বছরের যেকোনো সময় আদায় করা যায়, যা অত্যন্ত ফজিলতপূর্ণ ইবাদত।

### পবিত্র কুরআনের দলিল
وَلِلَّهِ عَلَى النَّاسِ حِجُّ الْبَيْتِ مَنِ اسْتَطَاعَ إِلَيْهِ سَبِيلًا
"আল্লাহর উদ্দেশ্যে বায়তুল্লাহর হজ করা মানুষের ওপর ফরজ, যাদের সেখানে যাওয়ার সামর্থ্য রয়েছে।" — **সূরা আলে ইমরান (৩:৯৭)**

### সহীহ হাদীসের দলিল
- **"মাকবুল হজের প্রতিদান জান্নাত ছাড়া আর কিছুই নয়।"** *(সহীহ বুখারী #১৭৭৩; সহীহ মুসলিম #১৩৪৯)*
- **"এক উমরাহ থেকে পরবর্তী উমরাহ মধ্যবর্তী গুনাহসমূহের কাফফারা।"** *(সহীহ বুখারী #১৭৭৩)*

### উমরাহ ও হজের মূল ধাপসমূহ
- **উমরাহ**: মীকাত থেকে তালবিয়াহ (*লাব্বাইক আল্লাহুম্মা লাব্বাইক*) সহ **ইহরাম** -> কাবা শরীফের ৭ চক্কর **তাওয়াফ** -> মাকামে ইবরাহীমে ২ রাকাত নামাজ -> সাফা-মারওয়া ৭ বার **সাঈ** -> চুল মুণ্ডন বা ছাঁটা।
- **হজের মূল ফরজ**: ইহরাম, ৯ জিলহজ **আরাফাতের ময়দানে অবস্থান** (*"আরাফায় অবস্থানই মূল হজ"*), **তাওয়াফে যিয়ারত (ইফাদা)** এবং সাঈ (পাশাপাশি মিনা, মুযদালিফা ও জামারাতে কঙ্কর নিক্ষেপ)।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "Tell me the story of Prophet Ibrahim (AS) and the Ka'bah",
                "What are the 5 pillars of Islam?",
                "How do I calculate Zakat?"
            ),
            followUpsBn = listOf(
                "হযরত ইবরাহীম (আ.) ও কাবা নির্মাণের কাহিনী বলুন",
                "ইসলামের ৫টি স্তম্ভ কী কী?",
                "যাকাতের নিসাব কত?"
            )
        ),

        MuftiTopicEntry(
            id = "knowledge_sunnah_madhhab",
            keywords = listOf(
                "knowledge", "ilm", "learn", "study", "sunnah", "madhhab", "madhab", "hanafi", "shafi", "maliki", "hanbali",
                "scholar", "mufti", "fatwa", "bidah", "ইলম", "জ্ঞান", "সুন্নাহ", "মাজহাব", "হানাফী", "শাফেয়ী", "আলেম", "ফতোয়া"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Ruling & Summary
Seeking authentic Islamic knowledge (**Ilm**) necessary for one's worship, belief, and daily dealings is an obligation (*Fard 'Ayn*) upon every Muslim man and woman.

### Evidence from the Noble Quran
وَقُل رَّبِّ زِدْنِي عِلْمًا
"And say: My Lord, increase me in knowledge." — **Surah Taha (20:114)**

### Evidence from Sahih Hadith
- **"Whoever Allah intends goodness for, He grants him deep understanding (Fiqh) of the religion."** *(Sahih al-Bukhari #71; Sahih Muslim #1037)*
- **"Whoever treads a path seeking knowledge, Allah will make easy for him a path to Paradise."** *(Sahih Muslim #2699)*

### Respecting the Four Classical Sunni Madhahib
The four recognized Sunni legal schools (**Hanafi, Maliki, Shafi'i, and Hanbali**) are all faithful methodologies derived from the Noble Quran and authentic Sunnah. Differences among them on minor Fiqh details are a mercy and scholarly discipline — never a reason for division or hostility among Muslims.

### Practical Study Tip
Start with: (1) **Aqeedah** (pure Tawhid), (2) **Fiqh of daily worship** (Wudu, Salah, Fasting), (3) **Daily Quran reflection**, and (4) **Prophetic Seerah & Akhlaq** — and always pair knowledge with sincere action!

And Allah knows best — **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও হুকুম
বিশুদ্ধ আকীদা, দৈনন্দিন ইবাদত (ওযু, নামাজ, রোজা) ও হালাল-হারাম জানার মতো প্রয়োজনীয় দ্বীনি **ইলম** অর্জন করা প্রত্যেক মুসলিম নর-নারীর ওপর ফরজ (*ফরজে আইন*)।

### পবিত্র কুরআনের দলিল
وَقُل رَّبِّ زِدْنِي عِلْمًا
"এবং বলো: হে আমার রব! আমার জ্ঞান বৃদ্ধি করে দিন।" — **সূরা ত্বাহা (২০:১১৪)**

### সহীহ হাদীসের দলিল
- **"আল্লাহ যার কল্যাণ চান, তাকে দ্বীনের গভীর জ্ঞান (ফিকহ) দান করেন।"** *(সহীহ বুখারী #৭১; সহীহ মুসলিম #১০৩৭)*
- **"যে ব্যক্তি ইলম অর্জনের পথ অবলম্বন করে, আল্লাহ তার জন্য জান্নাতের পথ সহজ করে দেন।"** *(সহীহ মুসলিম #২৬৯৯)*

### চার মাজহাবের প্রতি শ্রদ্ধা
আহলে সুন্নাহর চারটি স্বীকৃত ফিকহী মাজহাব (**হানাফী, মালেকী, শাফেয়ী ও হাম্বলী**) সবই কুরআন ও সহীহ সুন্নাহর ওপর প্রতিষ্ঠিত। শাখাগত মাসআলায় ইমামদের মতপার্থক্য উম্মাহর জন্য প্রশস্ততা — এ নিয়ে বিদ্বেষ বা বিভক্তি সৃষ্টি করা কখনোই কাম্য নয়।

### ইলম শেখার ধাপ
প্রথমে (১) বিশুদ্ধ **আকীদা**, (২) দৈনন্দিন **ওযু ও নামাজের মাসআলা**, (৩) অর্থসহ **কুরআন তিলাওয়াত** এবং (৪) **সীরাত ও আখলাক** শিখুন এবং প্রতিটি শিক্ষার ওপর আমল করুন।

আল্লাহই সর্বাধিক জ্ঞাত — **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "Explain the 5 pillars of Islam and 6 pillars of Iman",
                "How do I perform Wudu and Salah properly?",
                "What are the virtues of Surah Al-Fatihah and Ayat al-Kursi?"
            ),
            followUpsBn = listOf(
                "ইসলামের ৫ স্তম্ভ ও ঈমানের ৬ রুকন কী কী?",
                "সঠিকভাবে ওযু ও নামাজ আদায়ের নিয়ম কী?",
                "আয়াতুল কুরসীর ফজিলত কী?"
            )
        ),

        MuftiTopicEntry(
            id = "death_janazah_deceased",
            keywords = listOf(
                "death", "die", "died", "deceased", "grave", "janazah", "janaza", "funeral", "jannah", "paradise",
                "hell", "jahannam", "barzakh", "afterlife", "মৃত্যু", "মৃত", "কবর", "জানাজা", "জান্নাত", "জাহান্নাম", "পরকাল"
            ),
            answerEn = """
Bismillahir Rahmanir Rahim. Assalamu Alaikum wa Rahmatullahi wa Barakatuh.

### Direct Guidance & Summary
Remembering death softens the heart, keeps us humble, and motivates righteous deeds. For our loved ones who have passed away, the greatest gifts we can send them are **sincere Dua, Istighfar, and Sadaqah Jariyah** on their behalf.

### Evidence from the Noble Quran
كُلُّ نَفْسٍ ذَائِقَةُ الْمَوْتِ ۗ وَإِنَّمَا تُوَفَّوْنَ أُجُورَكُمْ يَوْمَ الْقِيَامَةِ
"Every soul will taste death, and you will only be given your full compensation on the Day of Resurrection." — **Surah Ali 'Imran (3:185)**

### Evidence from Sahih Hadith
- **"When a person dies, all deeds cease except three: ongoing charity (Sadaqah Jariyah), beneficial knowledge, or a righteous child who prays for them."** *(Sahih Muslim #1631)*
- **Salat al-Janazah** is a communal obligation (*Fard Kifayah*) consisting of **4 Takbirs** while standing (no Ruku' or Sujood): (1) Al-Fatihah / Thana, (2) Durood Ibrahimi, (3) Dua for the deceased, (4) final Dua & Salam.

### Authentic Dua for the Deceased
اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ، وَعَافِهِ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهُ، وَوَسِّعْ مُدْخَلَهُ
*"O Allah, forgive them and have mercy on them, pardon them, honor their abode, and widen their grave."* *(Sahih Muslim #963)*

May Allah grant us all a good ending (**Husn al-Khatimah**) and reunite us with our loved ones in Jannat al-Firdaws. **Wallahu A'lam (والله أعلم)**.
            """.trimIndent(),
            answerBn = """
বিসমিল্লাহির রাহমানির রাহীম। আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহ।

### সংক্ষিপ্ত উত্তর ও দিকনির্দেশনা
মৃত্যুর স্মরণ অন্তরকে নরম করে এবং নেক আমলের আগ্রহ বাড়ায়। আমাদের মৃত আপনজন ও পিতামাতার জন্য সবচেয়ে বড় উপহার হলো তাঁদের জন্য **আন্তরিক দোয়া, ইস্তিগফার এবং সাদাকায়ে জারিয়াহ** (যেমন নলকূপ, গাছ লাগানো, কুরআন বিতরণ বা দরিদ্রকে খাওয়ানো)।

### পবিত্র কুরআনের দলিল
كُلُّ نَفْسٍ ذَائِقَةُ الْمَوْتِ ۗ وَإِنَّمَا تُوَفَّوْنَ أُجُورَكُمْ يَوْمَ الْقِيَامَةِ
"প্রত্যেক প্রাণীকে মৃত্যুর স্বাদ গ্রহণ করতে হবে এবং কিয়ামতের দিন তোমাদের কর্মফল পরিপূর্ণভাবে দেওয়া হবে।" — **সূরা আলে ইমরান (৩:১৮৫)**

### সহীহ হাদীসের দলিল
- **"মানুষ মারা গেলে তিনটি আমল ছাড়া তার সব আমল বন্ধ হয়ে যায়: সাদাকায়ে জারিয়াহ, উপকারী ইলম এবং নেক সন্তান যে তার জন্য দোয়া করে।"** *(সহীহ মুসলিম #১৬৩১)*
- **জানাজার নামাজ** ফরজে কিফায়াহ — এতে কোনো রুকু বা সিজদা নেই, দাঁড়িয়ে **৪ তাকবীরে** আদায় করা হয়: (১) সানা / সূরা ফাতিহা, (২) দরূদে ইবরাহীম, (৩) মৃতের জন্য দোয়া, (৪) সালাম।

### মৃত ব্যক্তির জন্য মাসনূন দোয়া
اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ، وَعَافِهِ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهُ، وَوَسِّعْ مُدْخَلَهُ
*"হে আল্লাহ! তাঁকে ক্ষমা করুন, তাঁর ওপর রহম করুন, তাঁকে মাফ করে দিন, তাঁর কবরকে প্রশস্ত ও আলোকিত করে দিন।"* *(সহীহ মুসলিম #৯৬৩)*

আল্লাহ আমাদের সকলকে উত্তম মৃত্যু (**হুসনুল খাতিমাহ**) এবং জান্নাতুল ফিরদাউস দান করুন। **ওয়াল্লাহু আ'লাম (والله أعلم)**।
            """.trimIndent(),
            followUpsEn = listOf(
                "How do I make sincere Tawbah?",
                "What are the virtues of Surah Al-Mulk?",
                "What are the rights of parents in Islam?"
            ),
            followUpsBn = listOf(
                "খাঁটি তাওবা করার নিয়ম কী?",
                "সূরা মুলক তিলাওয়াতের ফজিলত কী?",
                "পিতামাতার জন্য কুরআনের দোয়া কী?"
            )
        )
    )
}
