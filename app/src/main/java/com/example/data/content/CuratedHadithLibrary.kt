package com.example.data.content

import com.example.data.model.DailyHadith

internal object CuratedHadithLibrary {

    private fun h(
        id: String,
        topicKey: String,
        arabic: String,
        textEn: String,
        textBn: String,
        expEn: String,
        expBn: String,
        ref: String
    ): Pair<String, DailyHadith> = topicKey to DailyHadith(
        id = id,
        type = "HADITH",
        arabicText = arabic,
        textEn = textEn,
        textBn = textBn,
        explanationEn = expEn,
        explanationBn = expBn,
        referenceSource = ref,
        active = true
    )

    val byTopic: List<Pair<String, DailyHadith>> = listOf(
        // 1. Iman & Faith
        h(
            id = "cur_iman_1",
            topicKey = "iman",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            textEn = "Actions are judged only by intentions, and every person will have only what they intended.",
            textBn = "নিশ্চয়ই সকল আমল নিয়তের ওপর নির্ভরশীল, এবং প্রত্যেক ব্যক্তি তাই পাবে যা সে নিয়ত করবে।",
            expEn = "Sincere intention (Ikhlas) for the sake of Allah transforms ordinary daily deeds into acts of worship.",
            expBn = "আল্লাহর সন্তুষ্টির জন্য বিশুদ্ধ নিয়ত দৈনন্দিন সাধারণ কাজকেও ইবাদতে পরিণত করে।",
            ref = "Sahih al-Bukhari #1"
        ),
        h(
            id = "cur_iman_2",
            topicKey = "iman",
            arabic = "بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالْحَجِّ، وَصَوْمِ رَمَضَانَ",
            textEn = "Islam is built upon five pillars: testifying that none has the right to be worshipped except Allah and Muhammad is His Messenger, establishing prayer, paying Zakat, Hajj, and fasting Ramadan.",
            textBn = "ইসলাম পাঁচটি স্তম্ভের ওপর প্রতিষ্ঠিত: এই সাক্ষ্য দেওয়া যে আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই এবং মুহাম্মাদ ﷺ আল্লাহর রাসূল, নামাজ কায়েম করা, যাকাত দেওয়া, হজ করা এবং রমজানের রোজা রাখা।",
            expEn = "These five foundational pillars hold together a believer's faith and worship throughout life.",
            expBn = "এই পাঁচটি মৌলিক স্তম্ভ মুমিনের ইমান ও ইবাদতের কাঠামোকে সুদৃঢ় রাখে।",
            ref = "Sahih al-Bukhari #8"
        ),
        h(
            id = "cur_iman_3",
            topicKey = "iman",
            arabic = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            textEn = "None of you truly believes until he loves for his brother what he loves for himself.",
            textBn = "তোমাদের কেউ প্রকৃত মুমিন হতে পারবে না, যতক্ষণ না সে নিজের জন্য যা পছন্দ করে তার ভাইয়ের জন্যও তা-ই পছন্দ করে।",
            expEn = "True faith removes jealousy and replaces it with genuine goodwill and care for the Muslim community.",
            expBn = "সত্যিকারের ইমান হিংসা দূর করে এবং মুসলিম উম্মাহর প্রতি আন্তরিক ভালোবাসা ও কল্যাণকামিতা সৃষ্টি করে।",
            ref = "Sahih al-Bukhari #13"
        ),
        h(
            id = "cur_iman_4",
            topicKey = "iman",
            arabic = "قُلْ آمَنْتُ بِاللَّهِ ثُمَّ اسْتَقِمْ",
            textEn = "Say: I believe in Allah, and then remain steadfast upon the straight path.",
            textBn = "বলো: আমি আল্লাহর প্রতি ঈমান এনেছি, অতঃপর এর ওপর অবিচল থাকো।",
            expEn = "This concise Prophetic counsel to Sufyan ibn Abdullah summarizes the entire religion: firm faith followed by consistent obedience.",
            expBn = "সুফিয়ান ইবনু আব্দুল্লাহ (রা.)-কে দেওয়া এই সংক্ষিপ্ত নসিহতটি পূর্ণ দ্বীনের সারসংক্ষেপ: দৃঢ় ঈমান ও তার ওপর অবিচল আমল।",
            ref = "Sahih Muslim #38"
        ),
        h(
            id = "cur_iman_5",
            topicKey = "iman",
            arabic = "الإِيمَانُ بِضْعٌ وَسَبْعُونَ أَوْ بِضْعٌ وَسِتُّونَ شُعْبَةً، فَأَفْضَلُهَا قَوْلُ لاَ إِلَهَ إِلاَّ اللَّهُ، وَأَدْنَاهَا إِمَاطَةُ الأَذَى عَنِ الطَّرِيقِ",
            textEn = "Faith has over seventy branches; the highest is saying 'La ilaha illallah', and the lowest is removing something harmful from the road.",
            textBn = "ঈমানের সত্তরেরও বেশি শাখা রয়েছে; এর সর্বোত্তম শাখা হলো 'লা ইলাহা ইল্লাল্লাহ' বলা এবং সর্বনিম্ন শাখা হলো রাস্তা থেকে কষ্টদায়ক বস্তু সরিয়ে দেওয়া।",
            expEn = "Faith encompasses heart beliefs, words of Tawhid, and everyday civic kindness.",
            expBn = "ঈমান কেবল অন্তরের বিশ্বাস নয়; বরং তাওহীদের ঘোষণা ও সমাজকল্যাণমূলক প্রতিটি সৎকাজই ঈমানের অংশ।",
            ref = "Sahih Muslim #35"
        ),

        // 2. Salah & Prayer
        h(
            id = "cur_salah_1",
            topicKey = "salah",
            arabic = "أَرَأَيْتُمْ لَوْ أَنَّ نَهْرًا بِبَابِ أَحَدِكُمْ يَغْتَسِلُ فِيهِ كُلَّ يَوْمٍ خَمْسَ مَرَّاتٍ هَلْ يَبْقَى مِنْ دَرَنِهِ شَيْءٌ",
            textEn = "If there were a river at the door of one of you in which he bathed five times a day, would any dirt remain on him? That is the likeness of the five daily prayers by which Allah erases sins.",
            textBn = "বলো তো, যদি তোমাদের কারো বাড়ির দরজায় একটি নদী থাকে এবং সে তাতে প্রতিদিন পাঁচবার গোসল করে, তবে কি তার শরীরে কোনো ময়লা থাকবে? পাঁচ ওয়াক্ত নামাজও অনুরূপ, যার মাধ্যমে আল্লাহ গুনাহসমূহ মুছে দেন।",
            expEn = "Consistent five daily prayers spiritually cleanse the heart and wipe away minor sins.",
            expBn = "নিয়মিত পাঁচ ওয়াক্ত নামাজ আত্মাকে পবিত্র করে এবং ছোট গুনাহসমূহ মোচন করে।",
            ref = "Sahih al-Bukhari #528"
        ),
        h(
            id = "cur_salah_2",
            topicKey = "salah",
            arabic = "الطُّهُورُ شَطْرُ الإِيمَانِ وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ",
            textEn = "Purity is half of faith, and 'Alhamdulillah' (all praise is for Allah) fills the scale of good deeds.",
            textBn = "পবিত্রতা ঈমানের অর্ধেক, এবং 'আলহামদুলিল্লাহ' মীযানের পাল্লাকে পূর্ণ করে দেয়।",
            expEn = "Physical purity through Wudu and spiritual purity of the heart prepare a believer to stand before Allah.",
            expBn = "ওযুর মাধ্যমে বাহ্যিক পবিত্রতা এবং অন্তরের পরিচ্ছন্নতা মুমিনকে আল্লাহর সামনে দাঁড়ানোর উপযুক্ত করে তোলে।",
            ref = "Sahih Muslim #223"
        ),
        h(
            id = "cur_salah_3",
            topicKey = "salah",
            arabic = "أَقْرَبُ مَا يَكُونُ الْعَبْدُ مِنْ رَبِّهِ وَهُوَ سَاجِدٌ فَأَكْثِرُوا الدُّعَاءَ",
            textEn = "The closest a servant comes to his Lord is while prostrating (in Sujood), so increase your supplication therein.",
            textBn = "বান্দা তার রবের সবচেয়ে নিকটবর্তী হয় যখন সে সিজদারত থাকে; সুতরাং তোমরা সিজদায় বেশি বেশি দোয়া করো।",
            expEn = "Sujood represents complete humility before Allah, making it the finest moment for heartfelt Dua.",
            expBn = "সিজদা হলো আল্লাহর সামনে পূর্ণ বিনয়ের প্রতীক, যা অন্তর থেকে দোয়া করার সর্বোত্তম মুহূর্ত।",
            ref = "Sahih Muslim #482"
        ),
        h(
            id = "cur_salah_4",
            topicKey = "salah",
            arabic = "صَلاَةُ الْجَمَاعَةِ تَفْضُلُ صَلاَةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً",
            textEn = "Prayer offered in congregation is twenty-seven degrees superior to prayer offered alone.",
            textBn = "জামাতে আদায়কৃত নামাজ একা আদায়কৃত নামাজের চেয়ে সাতাশ গুণ বেশি মর্যাদাসম্পন্ন।",
            expEn = "Praying together in the masjid builds brotherhood, discipline, and immense multiplied reward.",
            expBn = "মসজিদে জামাতের সাথে নামাজ আদায় ভ্রাতৃত্ব, শৃঙ্খলা এবং বহুগুণ সওয়াব এনে দেয়।",
            ref = "Sahih al-Bukhari #645"
        ),

        // 3. Good Character & Akhlaq
        h(
            id = "cur_akhlaq_1",
            topicKey = "akhlaq",
            arabic = "إِنَّ مِنْ خِيَارِكُمْ أَحْسَنَكُمْ أَخْلاَقًا",
            textEn = "Indeed, the best among you are those who have the best manners and character.",
            textBn = "নিশ্চয়ই তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি, যার চরিত্র ও আখলাক সবচেয়ে সুন্দর।",
            expEn = "High Islamic character—honesty, gentleness, humility, and patience—is the hallmark of Prophetic guidance.",
            expBn = "সততা, নম্রতা, বিনয় ও ধৈর্য—এই উত্তম চরিত্রই নববী আদর্শের প্রকৃত পরিচয়।",
            ref = "Sahih al-Bukhari #3559"
        ),
        h(
            id = "cur_akhlaq_2",
            topicKey = "akhlaq",
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            textEn = "Whoever believes in Allah and the Last Day should speak what is good or remain silent.",
            textBn = "যে ব্যক্তি আল্লাহ ও শেষ দিবসের প্রতি ঈমান রাখে, সে যেন ভালো কথা বলে অথবা চুপ থাকে।",
            expEn = "Guarding the tongue from gossip, harshness, and falsehood protects one's deeds and relationships.",
            expBn = "গীবত, কটুকথা ও মিথ্যা থেকে জিহ্বাকে সংযত রাখা আমল ও সম্পর্ক উভয়কে সুরক্ষিত রাখে।",
            ref = "Sahih al-Bukhari #6018"
        ),
        h(
            id = "cur_akhlaq_3",
            topicKey = "akhlaq",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            textEn = "Your smiling in the face of your brother is an act of charity for you.",
            textBn = "তোমার ভাইয়ের মুখে হাসিমুখে তাকানোও তোমার জন্য একটি সাদাকাহ।",
            expEn = "Warmth and kindness cost nothing yet earn continuous reward from Allah.",
            expBn = "ভালো ব্যবহার ও হাসিমুখের কোনো খরচ নেই, অথচ এর মাধ্যমে আল্লাহর কাছে সাদাকাহর সওয়াব পাওয়া যায়।",
            ref = "Jami at-Tirmidhi #1956"
        ),
        h(
            id = "cur_akhlaq_4",
            topicKey = "akhlaq",
            arabic = "لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ",
            textEn = "The strong person is not the one who throws others down; rather, the strong person is the one who controls himself when angry.",
            textBn = "প্রকৃত শক্তিশালী সে নয় যে কুস্তিতে অন্যকে হারিয়ে দেয়; বরং প্রকৃত শক্তিশালী সেই যে রাগের সময় নিজেকে নিয়ন্ত্রণ করতে পারে।",
            expEn = "Self-restraint during moments of anger demonstrates spiritual strength and maturity.",
            expBn = "রাগের মুহূর্তে নিজেকে সংযত রাখাই প্রকৃত আধ্যাত্মিক শক্তি ও পরিপক্বতার প্রমাণ।",
            ref = "Sahih al-Bukhari #6114"
        ),
        h(
            id = "cur_akhlaq_5",
            topicKey = "akhlaq",
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            textEn = "The merciful will be shown mercy by the Most Merciful. Show mercy to those on earth, and the One in the heavens will show mercy to you.",
            textBn = "দয়ালুদের প্রতি পরম দয়ালু আল্লাহ দয়া করেন। তোমরা পৃথিবীবাসীর প্রতি দয়া করো, তবে আসমানের অধিপতি তোমাদের প্রতি দয়া করবেন।",
            expEn = "Compassion toward family, neighbors, orphans, and even animals draws Allah's mercy.",
            expBn = "পরিবার, প্রতিবেশী, এতিম এমনকি প্রাণীদের প্রতিও দয়া দেখালে আল্লাহর রহমত লাভ হয়।",
            ref = "Jami at-Tirmidhi #1924"
        ),

        // 4. Parents & Family
        h(
            id = "cur_parents_1",
            topicKey = "parents",
            arabic = "أُمُّكَ، ثُمَّ أُمُّكَ، ثُمَّ أُمُّكَ، ثُمَّ أَبُوكَ",
            textEn = "A man asked: 'Who has the greatest right to my good companionship?' The Prophet ﷺ said: 'Your mother.' He asked 'Then who?' He said: 'Your mother.' He asked 'Then who?' He said: 'Your mother.' He asked 'Then who?' He said: 'Your father.'",
            textBn = "এক ব্যক্তি জিজ্ঞেস করলেন: 'আমার উত্তম আচরণের সবচেয়ে বেশি হকদার কে?' রাসূল ﷺ বললেন: 'তোমার মা।' তারপর? 'তোমার মা।' তারপর? 'তোমার মা।' তারপর? 'তোমার বাবা।' ",
            expEn = "Because of the hardship of pregnancy, childbirth, and nurturing, the mother holds a uniquely honored station alongside the father.",
            expBn = "গর্ভধারণ, প্রসব ও লালন-পালনের ত্যাগের কারণে ইসলাম পিতার পাশাপাশি মাকে বিশেষ মর্যাদা দিয়েছে।",
            ref = "Sahih al-Bukhari #5971"
        ),
        h(
            id = "cur_parents_2",
            topicKey = "parents",
            arabic = "رِضَا الرَّبِّ فِي رِضَا الْوَالِدِ، وَسَخَطُ الرَّبِّ فِي سَخَطِ الْوَالِدِ",
            textEn = "The pleasure of the Lord lies in the pleasure of the parents, and the displeasure of the Lord lies in the displeasure of the parents.",
            textBn = "রবের সন্তুষ্টি পিতামাতার সন্তুষ্টিতে এবং রবের অসন্তুষ্টি পিতামাতার অসন্তুষ্টিতে নিহিত।",
            expEn = "Serving parents humbly and speaking gently to them is among the fastest paths to Allah's pleasure.",
            expBn = "পিতামাতার সেবা ও তাঁদের সাথে বিনয়ী আচরণ আল্লাহর সন্তুষ্টি অর্জনের অন্যতম শ্রেষ্ঠ মাধ্যম।",
            ref = "Jami at-Tirmidhi #1899"
        ),
        h(
            id = "cur_parents_3",
            topicKey = "parents",
            arabic = "خَيْرُكُمْ خَيْرُكُمْ لأَهْلِهِ وَأَنَا خَيْرُكُمْ لأَهْلِي",
            textEn = "The best of you are those who are best to their families, and I am the best of you to my family.",
            textBn = "তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি যে তার পরিবারের কাছে উত্তম, আর আমি আমার পরিবারের কাছে তোমাদের মধ্যে সর্বোত্তম।",
            expEn = "True righteousness begins inside one's own home with gentleness, patience, and care.",
            expBn = "প্রকৃত তাকওয়া ও সুন্দর চরিত্র নিজ ঘর থেকেই শুরু হয়—পরিবারের সাথে নম্রতা ও ভালোবাসার মাধ্যমে।",
            ref = "Jami at-Tirmidhi #3895"
        ),
        h(
            id = "cur_parents_4",
            topicKey = "parents",
            arabic = "مَنْ أَحَبَّ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ، وَيُنْسَأَ لَهُ فِي أَثَرِهِ، فَلْيَصِلْ رَحِمَهُ",
            textEn = "Whoever wishes that his provision be expanded and his lifespan blessed, let him maintain the ties of kinship.",
            textBn = "যে চায় তার রিজিক প্রশস্ত হোক এবং আয়ুতে বরকত দান করা হোক, সে যেন আত্মীয়তার সম্পর্ক বজায় রাখে।",
            expEn = "Checking on relatives, forgiving minor hurts, and helping kin brings Barakah in sustenance and life.",
            expBn = "আত্মীয়স্বজনের খোঁজখবর নেওয়া ও সুসম্পর্ক বজায় রাখা রিজিক ও জীবনে বরকত নিয়ে আসে।",
            ref = "Sahih al-Bukhari #5986"
        ),

        // 5. Charity & Zakat
        h(
            id = "cur_charity_1",
            topicKey = "charity",
            arabic = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
            textEn = "Charity never decreases wealth; rather, Allah increases the honor of one who forgives, and whoever humbles himself for Allah is elevated by Allah.",
            textBn = "সাদাকাহ কখনো সম্পদ কমায় না; ক্ষমা করলে আল্লাহ সম্মান বাড়িয়ে দেন এবং আল্লাহর জন্য বিনয়ী হলে আল্লাহ তাকে উঁচু মর্যাদা দান করেন।",
            expEn = "What you spend for Allah's sake returns with Barakah in this world and eternal reward in the Hereafter.",
            expBn = "আল্লাহর রাস্তায় ব্যয় করলে সম্পদ কমে না, বরং দুনিয়াতে বরকত ও আখিরাতে চিরস্থায়ী সওয়াব পাওয়া যায়।",
            ref = "Sahih Muslim #2588"
        ),
        h(
            id = "cur_charity_2",
            topicKey = "charity",
            arabic = "اتَّقُوا النَّارَ وَلَوْ بِشِقِّ تَمْرَةٍ، فَإِنْ لَمْ تَجِدْ فَبِكَلِمَةٍ طَيِّبَةٍ",
            textEn = "Protect yourselves from the Hellfire even with half a date given in charity; and if you cannot find even that, then with a kind word.",
            textBn = "অর্ধেক খেজুর দান করে হলেও নিজেকে জাহান্নামের আগুন থেকে বাঁচাও; যদি তাও না পাও, তবে একটি সুন্দর কথার মাধ্যমেই তা করো।",
            expEn = "No act of generosity is too small when offered sincerely for Allah's pleasure.",
            expBn = "আল্লাহর সন্তুষ্টির জন্য করা কোনো ছোট দান বা মিষ্টি কথাও তুচ্ছ নয়।",
            ref = "Sahih al-Bukhari #1417"
        ),
        h(
            id = "cur_charity_3",
            topicKey = "charity",
            arabic = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            textEn = "The most beloved deeds to Allah are those done consistently, even if they are small.",
            textBn = "আল্লাহর কাছে সবচেয়ে প্রিয় আমল হলো যা নিয়মিত করা হয়, যদিও তা পরিমাণে অল্প হয়।",
            expEn = "Consistency in small daily charity, prayer, and Dhikr builds lasting spiritual strength.",
            expBn = "প্রতিদিনের ছোট ছোট দান, নামাজ ও জিকিরে ধারাবাহিকতা বজায় রাখাই আল্লাহর কাছে সবচেয়ে প্রিয়।",
            ref = "Sahih al-Bukhari #6464"
        ),

        // 6. Dua & Dhikr
        h(
            id = "cur_dua_1",
            topicKey = "dua",
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            textEn = "Two phrases are light on the tongue, heavy on the Scale of deeds, and beloved to the Most Merciful: 'SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.'",
            textBn = "দুটি বাক্য জিহ্বায় উচ্চারণে খুবই সহজ, মীযানের পাল্লায় অত্যন্ত ভারী এবং পরম দয়ালু আল্লাহর কাছে অতি প্রিয়: 'সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আজীম।' ",
            expEn = "Remembering Allah often with SubhanAllah fills the day with tranquility and immense reward.",
            expBn = "বেশি বেশি তাসবীহ পাঠ অন্তরে প্রশান্তি আনে এবং নেকির পাল্লাকে ভারী করে।",
            ref = "Sahih al-Bukhari #6406"
        ),
        h(
            id = "cur_dua_2",
            topicKey = "dua",
            arabic = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            textEn = "Supplication (Dua) is the very essence of worship.",
            textBn = "দোয়া-ই হলো ইবাদত।",
            expEn = "Turning directly to Allah in every need expresses pure reliance (Tawakkul) and Tawhid.",
            expBn = "প্রতিটি প্রয়োজনে সরাসরি আল্লাহর কাছে হাত তোলা তাওহীদ ও তাওয়াক্কুলের প্রকৃত প্রকাশ।",
            ref = "Jami at-Tirmidhi #3372"
        ),
        h(
            id = "cur_dua_3",
            topicKey = "dua",
            arabic = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لاَ يَذْكُرُ رَبَّهُ مَثَلُ الْحَيِّ وَالْمَيِّتِ",
            textEn = "The example of the one who remembers his Lord and the one who does not remember his Lord is like the living and the dead.",
            textBn = "যে ব্যক্তি তার রবকে স্মরণ করে এবং যে করে না—তাদের উপমা হলো জীবিত ও মৃত ব্যক্তির মতো।",
            expEn = "Remembrance of Allah keeps the spiritual heart alive, alert, and anchored in peace.",
            expBn = "আল্লাহর জিকির মানুষের আত্মাকে জীবন্ত, সচেতন ও প্রশান্ত রাখে।",
            ref = "Sahih al-Bukhari #6407"
        ),

        // 7. Patience & Gratitude
        h(
            id = "cur_patience_1",
            topicKey = "patience",
            arabic = "عَجَبًا لأَمْرِ الْمُؤْمِنِ إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، وَلَيْسَ ذَاكَ لأَحَدٍ إِلاَّ لِلْمُؤْمِنِ، إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ",
            textEn = "Wondrous is the affair of the believer, for all of his affairs are good—and that is for no one except the believer: if ease reaches him he gives thanks and it is good for him, and if hardship afflicts him he is patient and it is good for him.",
            textBn = "মুমিনের ব্যাপারটি বড়ই বিস্ময়কর! তার প্রতিটি অবস্থাই কল্যাণকর, আর এটি কেবল মুমিনের জন্যই: সুখের সময় সে কৃতজ্ঞতা প্রকাশ করে, যা তার জন্য কল্যাণকর; আর দুঃখের সময় সে ধৈর্য ধারণ করে, তাও তার জন্য কল্যাণকর।",
            expEn = "Shukr in ease and Sabr in hardship turn every season of life into spiritual victory.",
            expBn = "সুখে শোকর আর দুঃখে সবর—এই দুই গুণ জীবনের প্রতিটি মুহূর্তকে মুমিনের জন্য কল্যাণময় করে তোলে।",
            ref = "Sahih Muslim #2999"
        ),
        h(
            id = "cur_patience_2",
            topicKey = "patience",
            arabic = "مَا يُصِيبُ الْمُسْلِمَ مِنْ نَصَبٍ وَلاَ وَصَبٍ وَلاَ هَمٍّ وَلاَ حُزْنٍ وَلاَ أَذًى وَلاَ غَمٍّ حَتَّى الشَّوْكَةِ يُشَاكُهَا، إِلاَّ كَفَّرَ اللَّهُ بِهَا مِنْ خَطَايَاهُ",
            textEn = "No fatigue, illness, anxiety, sorrow, harm, or grief afflicts a Muslim—not even the prick of a thorn—except that Allah expiates some of his sins because of it.",
            textBn = "মুসলিমের ওপর যেকোনো ক্লান্তি, রোগ, দুশ্চিন্তা, দুঃখ, কষ্ট বা বিষণ্ণতা আসে—এমনকি পায়ে একটি কাঁটাও যদি বিঁধে—তা দিয়েও আল্লাহ তার গুনাহসমূহ মাফ করে দেন।",
            expEn = "Remembering that Allah sees every silent struggle brings comfort and hope during trials.",
            expBn = "আল্লাহ বান্দার প্রতিটি নীরব কষ্ট দেখেন—এই বিশ্বাস পরীক্ষার সময়ে অন্তরে প্রশান্তি ও আশা জোগায়।",
            ref = "Sahih al-Bukhari #5641"
        ),
        h(
            id = "cur_patience_3",
            topicKey = "patience",
            arabic = "لَيْسَ الْغِنَى عَنْ كَثْرَةِ الْعَرَضِ، وَلَكِنَّ الْغِنَى غِنَى النَّفْسِ",
            textEn = "True richness does not come from having many possessions; rather, true richness is the contentment of the soul.",
            textBn = "সম্পদের আধিক্যে প্রকৃত সচ্ছলতা নয়; বরং প্রকৃত সচ্ছলতা হলো মনের প্রশান্তি ও সন্তুষ্টি।",
            expEn = "Contentment (Qana'ah) frees the heart from endless comparison and fills life with gratitude.",
            expBn = "অল্পে তুষ্টি (কানাআত) অন্তরকে অস্থিরতা থেকে মুক্ত করে এবং কৃতজ্ঞতায় ভরিয়ে দেয়।",
            ref = "Sahih al-Bukhari #6446"
        ),

        // 8. Seeking Knowledge
        h(
            id = "cur_knowledge_1",
            topicKey = "knowledge",
            arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            textEn = "Whoever treads a path in search of knowledge, Allah will make easy for him a path to Paradise.",
            textBn = "যে ব্যক্তি ইলম (জ্ঞান) অন্বেষণের পথে চলে, আল্লাহ তার জন্য জান্নাতের পথ সহজ করে দেন।",
            expEn = "Every moment spent learning Quran, Hadith, and beneficial Islamic knowledge is a step toward Jannah.",
            expBn = "কুরআন, হাদীস ও উপকারী ইসলামী জ্ঞান অর্জনে ব্যয় করা প্রতিটি মুহূর্ত জান্নাতের পথে এগিয়ে দেয়।",
            ref = "Sahih Muslim #2699"
        ),
        h(
            id = "cur_knowledge_2",
            topicKey = "knowledge",
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            textEn = "The best among you are those who learn the Quran and teach it.",
            textBn = "তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি যে কুরআন শেখে এবং তা অন্যকে শেখায়।",
            expEn = "Connecting deeply with the Book of Allah—reciting, understanding, living, and sharing it—elevates a believer.",
            expBn = "আল্লাহর কিতাব তিলাওয়াত, অনুধাবন, আমল ও প্রচারের মাধ্যমে মুমিন সর্বোচ্চ মর্যাদা লাভ করে।",
            ref = "Sahih al-Bukhari #5027"
        ),
        h(
            id = "cur_knowledge_3",
            topicKey = "knowledge",
            arabic = "إِذَا مَاتَ الإِنْسَانُ انْقَطَعَ عَمَلُهُ إِلاَّ مِنْ ثَلاَثٍ: صَدَقَةٍ جَارِيَةٍ، أَوْ عِلْمٍ يُنْتَفَعُ بِهِ، أَوْ وَلَدٍ صَالِحٍ يَدْعُو لَهُ",
            textEn = "When a person dies, their deeds come to an end except for three: ongoing charity (Sadaqah Jariyah), knowledge from which people benefit, or a righteous child who prays for them.",
            textBn = "মানুষ মৃত্যুবরণ করলে তার সকল আমল বন্ধ হয়ে যায়, কেবল তিনটি ছাড়া: সাদাকায়ে জারিয়াহ, এমন জ্ঞান যা দ্বারা মানুষ উপকৃত হয় এবং নেক সন্তান যে তার জন্য দোয়া করে।",
            expEn = "Teaching and sharing authentic Islamic knowledge continues rewarding a person long after leaving this world.",
            expBn = "উপকারী ইসলামী জ্ঞান বিতরণ মানুষের মৃত্যুর পরও অনবরত সওয়াব পৌঁছে দিতে থাকে।",
            ref = "Sahih Muslim #1631"
        ),
        h(
            id = "cur_knowledge_4",
            topicKey = "knowledge",
            arabic = "مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ",
            textEn = "Whomever Allah intends good for, He grants him deep understanding of the religion.",
            textBn = "আল্লাহ যার কল্যাণ চান, তাকে দ্বীনের গভীর জ্ঞান দান করেন।",
            expEn = "Understanding Islam clearly according to Quran and Sunnah is a special gift from Allah.",
            expBn = "কুরআন ও সুন্নাহর আলোকে দ্বীনের সঠিক বুঝ লাভ করা আল্লাহর বিশেষ অনুগ্রহ।",
            ref = "Sahih al-Bukhari #71"
        )
    )

    fun resolveTopicKey(query: String): String {
        val q = query.lowercase()
        return when {
            "iman" in q || "faith" in q || "tawhid" in q || "ঈমান" in q -> "iman"
            "salah" in q || "prayer" in q || "namaz" in q || "নামাজ" in q -> "salah"
            "akhlaq" in q || "character" in q || "manner" in q || "চরিত্র" in q -> "akhlaq"
            "parent" in q || "family" in q || "mother" in q || "পিতামাতা" in q -> "parents"
            "charity" in q || "zakat" in q || "sadaqah" in q || "দান" in q -> "charity"
            "dua" in q || "dhikr" in q || "জিকির" in q || "দোয়া" in q -> "dua"
            "patience" in q || "sabr" in q || "shukr" in q || "সবর" in q -> "patience"
            "knowledge" in q || "ilm" in q || "quran" in q || "ইলম" in q -> "knowledge"
            else -> "all"
        }
    }

    fun getHadiths(topic: String, excludeRefs: List<String> = emptyList()): List<DailyHadith> {
        val key = resolveTopicKey(topic)
        val matching = if (key == "all") {
            byTopic.map { it.second }
        } else {
            byTopic.filter { it.first == key }.map { it.second }
        }
        val excluded = excludeRefs.toSet()
        val fresh = matching.filter { it.referenceSource !in excluded }
        if (fresh.isNotEmpty()) return fresh
        // On "Load More" after exhausting one topic, return unseen Hadiths from other topics too
        val otherFresh = byTopic.map { it.second }.filter { it.referenceSource !in excluded }
        return if (otherFresh.isNotEmpty()) otherFresh.take(5) else matching
    }

    fun allDailyHadiths(): List<DailyHadith> = byTopic.map { it.second }
}
