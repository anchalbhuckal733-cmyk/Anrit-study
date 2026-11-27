package com.example.data.content

enum class GovExam(val titleEn: String, val titleHi: String, val tag: String) {
    SSC("SSC (CGL / CHSL / GD)", "एसएससी (CGL / CHSL / GD)", "SSC"),
    HSSC_CET("HSSC CET (Group C & D)", "एचएसएससी CET (ग्रुप C & D)", "HSSC CET"),
    HARYANA_POLICE("Haryana Police (SI / Constable)", "हरियाणा पुलिस (SI / कांस्टेबल)", "Haryana Police"),
    RAILWAY("Railway (RRB NTPC / Group D)", "रेलवे (RRB NTPC / ग्रुप D)", "Railway"),
    BANKING("Banking (IBPS / SBI PO & Clerk)", "बैंकिंग (IBPS / SBI PO & क्लर्क)", "Banking"),
    UPSC("UPSC CSE (IAS / IPS)", "यूपीएससी CSE (IAS / IPS)", "UPSC")
}

data class ExamNote(
    val id: String,
    val exam: GovExam,
    val subject: String,
    val titleEn: String,
    val titleHi: String,
    val bodyEn: String,
    val bodyHi: String
)

data class ExamQuestion(
    val id: String,
    val exam: GovExam,
    val subject: String,
    val pyqLabel: String?,
    val questionEn: String,
    val questionHi: String,
    val optionsEn: List<String>,
    val optionsHi: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String
)

object ExamPrepRepository {

    val freeNotes: List<ExamNote> = listOf(
        ExamNote(
            id = "ssc_1",
            exam = GovExam.SSC,
            subject = "Polity & GS",
            titleEn = "Fundamental Rights (Articles 12–35) Quick Sheet",
            titleHi = "मौलिक अधिकार (अनुच्छेद 12–35) त्वरित नोट्स",
            bodyEn = """
                • Right to Equality (Art. 14–18): Art. 14 Equality before law; Art. 17 Abolition of Untouchability; Art. 18 Abolition of Titles.
                • Right to Freedom (Art. 19–22): Art. 19(1)(a) Speech & Expression; Art. 21 Life & Personal Liberty; Art. 21A Right to Education (86th Amendment, 2002).
                • Right against Exploitation (Art. 23–24): Prohibition of human trafficking & child labour below 14 years.
                • Right to Constitutional Remedies (Art. 32): Called "Heart & Soul of Constitution" by Dr. B.R. Ambedkar (5 Writs: Habeas Corpus, Mandamus, Prohibition, Certiorari, Quo Warranto).
            """.trimIndent(),
            bodyHi = """
                • समानता का अधिकार (अनु. 14–18): अनु. 14 विधि के समक्ष समता; अनु. 17 अस्पृश्यता का अंत; अनु. 18 उपाधियों का अंत।
                • स्वतंत्रता का अधिकार (अनु. 19–22): अनु. 19(1)(a) वाक् एवं अभिव्यक्ति की स्वतंत्रता; अनु. 21 प्राण एवं दैहिक स्वतंत्रता; अनु. 21A शिक्षा का अधिकार (86वाँ संशोधन, 2002)।
                • शोषण के विरुद्ध अधिकार (अनु. 23–24): मानव दुर्व्यापार एवं 14 वर्ष से कम आयु के बाल श्रम पर रोक।
                • संवैधानिक उपचारों का अधिकार (अनु. 32): डॉ. भीमराव अंबेडकर द्वारा "संविधान की आत्मा" कहा गया (5 रिट: बंदी प्रत्यक्षीकरण, परमादेश, प्रतिषेध, उत्प्रेषण, अधिकार पृच्छा)।
            """.trimIndent()
        ),
        ExamNote(
            id = "ssc_2",
            exam = GovExam.SSC,
            subject = "Quantitative Aptitude",
            titleEn = "Trigonometry, Algebra & Percentage Shortcuts",
            titleHi = "त्रिकोणमिति, बीजगणित व प्रतिशत शॉर्टकट सूत्र",
            bodyEn = """
                • Successive % change of x% and y%: Net = x + y + (xy / 100)%.
                • Algebra Identity: a³ + b³ + c³ - 3abc = (a + b + c)[(a-b)² + (b-c)² + (c-a)²]/2. If a+b+c = 0, then a³+b³+c³ = 3abc.
                • Trig Identities: sin²θ + cos²θ = 1; sec²θ - tan²θ = 1; cosec²θ - cot²θ = 1.
                • Max/Min of a·sinθ + b·cosθ = ±√(a² + b²).
            """.trimIndent(),
            bodyHi = """
                • क्रमिक % परिवर्तन (x% और y%): कुल = x + y + (xy / 100)%।
                • बीजगणित सूत्र: यदि a + b + c = 0, तो a³ + b³ + c³ = 3abc होता है।
                • त्रिकोणमिति सर्वसमिकाएँ: sin²θ + cos²θ = 1; sec²θ - tan²θ = 1; cosec²θ - cot²θ = 1।
                • a·sinθ + b·cosθ का अधिकतम/न्यूनतम मान = ±√(a² + b²)।
            """.trimIndent()
        ),
        ExamNote(
            id = "hssc_1",
            exam = GovExam.HSSC_CET,
            subject = "Haryana GK",
            titleEn = "Haryana Formation, Divisions & Key Facts (25% Weightage)",
            titleHi = "हरियाणा गठन, मंडल एवं प्रमुख तथ्य (25% वेटेज)",
            bodyEn = """
                • Formation: 1 November 1966 (17th State of India, carved from Punjab on Shah Commission recommendation, 18th Constitutional Amendment).
                • Total Districts: 22 (Newest: Charkhi Dadri, 2016). Administrative Divisions: 6 (Ambala, Rohtak, Gurugram, Hisar, Karnal, Faridabad).
                • State Symbols: Animal – Blackbuck; Bird – Black Francolin (Kala Teetar); Tree – Peepal; Flower – Lotus.
                • Major Rivers: Yamuna (eastern border), Ghaggar-Hakra, Markanda, Sahibi, Tangri.
                • Battlefields: Panipat (1526, 1556, 1761), Kurukshetra (Mahabharata), Tarain/Taraori (Karnal, 1191 & 1192).
            """.trimIndent(),
            bodyHi = """
                • गठन: 1 नवंबर 1966 (भारत का 17वाँ राज्य, शाह आयोग की सिफारिश व 18वें संविधान संशोधन द्वारा पंजाब से अलग)।
                • कुल जिले: 22 (नवीनतम: चरखी दादरी, 2016)। प्रशासनिक मंडल: 6 (अंबाला, रोहतक, गुरुग्राम, हिसार, करनाल, फरीदाबाद)।
                • राजकीय प्रतीक: पशु – काला हिरण; पक्षी – काला तीतर; वृक्ष – पीपल; पुष्प – कमल।
                • प्रमुख नदियाँ: यमुना (पूर्वी सीमा), घग्गर-हकरा, मारकंडा, साहिबी, टांगरी।
                • ऐतिहासिक युद्ध स्थल: पानीपत (1526, 1556, 1761), कुरुक्षेत्र (महाभारत), तराइन/तरावड़ी (करनाल, 1191 व 1192)।
            """.trimIndent()
        ),
        ExamNote(
            id = "hp_1",
            exam = GovExam.HARYANA_POLICE,
            subject = "Police & Agriculture GK",
            titleEn = "Haryana Police Structure, IPC/BNS & Agriculture Basics",
            titleHi = "हरियाणा पुलिस संरचना, BNS कानून एवं कृषि आधारभूत तथ्य",
            bodyEn = """
                • Haryana Police HQ: Sector 6, Panchkula. Police Commissionerates: Gurugram, Faridabad, Panchkula, Sonipat.
                • Emergency Helpline: Dial 112 (ERSS); Women Helpline 1091; Cyber Crime 1930.
                • New Criminal Laws (effective 1 July 2024): Bharatiya Nyaya Sanhita (BNS) replaced IPC; BNSS replaced CrPC; BSA replaced Evidence Act.
                • Agriculture Facts (Haryana Police syllabus): Haryana is called "Wheat Bowl" contribution state; CCS HAU (Hisar) founded in 1970; National Dairy Research Institute (NDRI) is in Karnal.
            """.trimIndent(),
            bodyHi = """
                • हरियाणा पुलिस मुख्यालय: सेक्टर 6, पंचकूला। पुलिस कमिश्नरेट: गुरुग्राम, फरीदाबाद, पंचकूला, सोनीपत।
                • आपातकालीन हेल्पलाइन: डायल 112 (ERSS); महिला हेल्पलाइन 1091; साइबर क्राइम 1930।
                • नए आपराधिक कानून (1 जुलाई 2024 से लागू): भारतीय न्याय संहिता (BNS) ने IPC का स्थान लिया; BNSS ने CrPC और BSA ने साक्ष्य अधिनियम का स्थान लिया।
                • कृषि व पशुपालन तथ्य: चौधरी चरण सिंह हरियाणा कृषि विश्वविद्यालय (HAU) हिसार (1970); राष्ट्रीय डेयरी अनुसंधान संस्थान (NDRI) करनाल में स्थित है।
            """.trimIndent()
        ),
        ExamNote(
            id = "rail_1",
            exam = GovExam.RAILWAY,
            subject = "General Science",
            titleEn = "Physics Units, Chemistry Formulas & Biology Vitamins",
            titleHi = "भौतिकी मात्रक, रासायनिक सूत्र एवं विटामिन चार्ट",
            bodyEn = """
                • SI Units: Force – Newton; Work/Energy – Joule; Power – Watt; Resistance – Ohm; Electric Current – Ampere; Frequency – Hertz.
                • Key Formulas: Baking Soda = NaHCO₃; Washing Soda = Na₂CO₃·10H₂O; Plaster of Paris = CaSO₄·½H₂O; Bleaching Powder = CaOCl₂.
                • Vitamins: A (Retinol – Night blindness), B1 (Thiamine – Beriberi), C (Ascorbic acid – Scurvy), D (Calciferol – Rickets), K (Phylloquinone – Blood clotting).
            """.trimIndent(),
            bodyHi = """
                • SI मात्रक: बल – न्यूटन; कार्य/ऊर्जा – जूल; शक्ति – वाट; प्रतिरोध – ओम; विद्युत धारा – एम्पीयर; आवृत्ति – हर्ट्ज़।
                • महत्वपूर्ण सूत्र: बेकिंग सोडा = NaHCO₃; धोवन सोडा = Na₂CO₃·10H₂O; प्लास्टर ऑफ पेरिस = CaSO₄·½H₂O; विरंजक चूर्ण = CaOCl₂।
                • विटामिन: A (रेटिनॉल – रतौंधी), B1 (थायमिन – बेरी-बेरी), C (एस्कॉर्बिक अम्ल – स्कर्वी), D (कैल्सीफेरॉल – रिकेट्स), K (रक्त का थक्का जमना)।
            """.trimIndent()
        ),
        ExamNote(
            id = "bank_1",
            exam = GovExam.BANKING,
            subject = "Banking Awareness",
            titleEn = "RBI Monetary Policy Tools, NPCI & Basel Norms",
            titleHi = "RBI मौद्रिक नीति उपकरण, NPCI एवं बेसल मानदंड",
            bodyEn = """
                • RBI Establishment: 1 April 1935 (Hilton Young Commission, RBI Act 1934); Nationalized on 1 Jan 1949.
                • Monetary Policy Tools: Repo Rate (RBI lends short-term to banks), Reverse Repo/SDF, CRR (Cash Reserve Ratio kept with RBI), SLR (Statutory Liquidity Ratio kept by bank itself).
                • Digital Payment Rails: NPCI (2008) operates UPI, RuPay, IMPS, AePS, FASTag (NETC).
                • Cheque Validity: 3 months from date of issue; MICR code has 9 digits; IFSC code has 11 alphanumeric characters.
            """.trimIndent(),
            bodyHi = """
                • RBI स्थापना: 1 अप्रैल 1935 (हिल्टन यंग आयोग, RBI अधिनियम 1934); राष्ट्रीयकरण 1 जनवरी 1949।
                • मौद्रिक नीति उपकरण: रेपो रेट (RBI बैंकों को अल्पकालिक ऋण देता है), SDF, CRR (RBI के पास नकद आरक्षित अनुपात), SLR (बैंक के पास स्वयं का अनुपात)।
                • डिजिटल भुगतान: NPCI (2008) द्वारा UPI, RuPay, IMPS, AePS, FASTag संचालित किए जाते हैं।
                • चेक वैधता: जारी तिथि से 3 माह; MICR कोड 9 अंकों का व IFSC कोड 11 अक्षरांकीय (alphanumeric) होता है।
            """.trimIndent()
        ),
        ExamNote(
            id = "upsc_1",
            exam = GovExam.UPSC,
            subject = "Polity & Modern History",
            titleEn = "Constitutional Bodies vs Statutory Bodies & 1857–1947 Timeline",
            titleHi = "संवैधानिक बनाम वैधानिक निकाय एवं 1857–1947 समयरेखा",
            bodyEn = """
                • Constitutional Bodies: Election Commission (Art. 324), UPSC (Art. 315), CAG (Art. 148), Finance Commission (Art. 280), GST Council (Art. 279A).
                • Statutory / Extra-Constitutional: NHRC (1993), SEBI (1992 Act), NITI Aayog (Cabinet Resolution 2015).
                • Freedom Timeline: 1885 INC founded; 1905 Swadeshi Movement; 1917 Champaran Satyagraha; 1920 Non-Cooperation; 1930 Dandi March (Civil Disobedience); 1942 Quit India Movement.
            """.trimIndent(),
            bodyHi = """
                • संवैधानिक निकाय: निर्वाचन आयोग (अनु. 324), UPSC (अनु. 315), CAG (अनु. 148), वित्त आयोग (अनु. 280), GST परिषद (अनु. 279A)।
                • वैधानिक / गैर-संवैधानिक निकाय: NHRC (1993), SEBI (1992 अधिनियम), नीति आयोग (कैबिनेट प्रस्ताव 2015)।
                • स्वतंत्रता संग्राम समयरेखा: 1885 कांग्रेस स्थापना; 1905 स्वदेशी आंदोलन; 1917 चंपारण; 1920 असहयोग; 1930 दांडी मार्च; 1942 भारत छोड़ो आंदोलन।
            """.trimIndent()
        )
    )

    val practiceQuestions: List<ExamQuestion> = listOf(
        ExamQuestion(
            id = "q_hssc_1",
            exam = GovExam.HSSC_CET,
            subject = "Haryana GK",
            pyqLabel = "HSSC CET PYQ",
            questionEn = "Which is the 22nd and newest district of Haryana, formed in 2016?",
            questionHi = "2016 में गठित हरियाणा का 22वाँ और सबसे नया जिला कौन-सा है?",
            optionsEn = listOf("Palwal", "Nuh", "Charkhi Dadri", "Panchkula"),
            optionsHi = listOf("पलवल", "नूंह", "चरखी दादरी", "पंचकूला"),
            correctIndex = 2,
            explanationEn = "Charkhi Dadri was carved out of Bhiwani district in late 2016 to become the 22nd district of Haryana.",
            explanationHi = "चरखी दादरी को 2016 के अंत में भिवानी जिले से अलग करके हरियाणा का 22वाँ जिला बनाया गया।"
        ),
        ExamQuestion(
            id = "q_hssc_2",
            exam = GovExam.HSSC_CET,
            subject = "Haryana GK",
            pyqLabel = "HSSC CET PYQ",
            questionEn = "On which date was Haryana carved out of Punjab as the 17th state of India?",
            questionHi = "हरियाणा का गठन पंजाब से अलग होकर भारत के 17वें राज्य के रूप में किस तिथि को हुआ?",
            optionsEn = listOf("15 August 1966", "1 November 1966", "26 January 1967", "1 November 1968"),
            optionsHi = listOf("15 अगस्त 1966", "1 नवंबर 1966", "26 जनवरी 1967", "1 नवंबर 1968"),
            correctIndex = 1,
            explanationEn = "Haryana was formed on 1 November 1966 based on the J.C. Shah Commission recommendations.",
            explanationHi = "जे.सी. शाह आयोग की सिफारिशों के आधार पर 1 नवंबर 1966 को हरियाणा राज्य का गठन हुआ।"
        ),
        ExamQuestion(
            id = "q_hp_1",
            exam = GovExam.HARYANA_POLICE,
            subject = "Haryana GK & Policing",
            pyqLabel = "Haryana Police PYQ",
            questionEn = "Where is the Headquarters of Haryana Police located?",
            questionHi = "हरियाणा पुलिस का मुख्यालय कहाँ स्थित है?",
            optionsEn = listOf("Gurugram", "Karnal", "Panchkula", "Rohtak"),
            optionsHi = listOf("गुरुग्राम", "करनाल", "पंचकूला", "रोहतक"),
            correctIndex = 2,
            explanationEn = "The Haryana Police Headquarters is located in Sector 6, Panchkula, while the Haryana Police Academy is at Madhuban (Karnal).",
            explanationHi = "हरियाणा पुलिस मुख्यालय सेक्टर-6, पंचकूला में है, जबकि पुलिस अकादमी मधुबन (करनाल) में स्थित है।"
        ),
        ExamQuestion(
            id = "q_hp_2",
            exam = GovExam.HARYANA_POLICE,
            subject = "Agriculture",
            pyqLabel = "Haryana Police PYQ",
            questionEn = "Where is the National Dairy Research Institute (NDRI) located in Haryana?",
            questionHi = "हरियाणा में राष्ट्रीय डेयरी अनुसंधान संस्थान (NDRI) कहाँ स्थित है?",
            optionsEn = listOf("Hisar", "Karnal", "Jhajjar", "Sirsa"),
            optionsHi = listOf("हिसार", "करनाल", "झज्जर", "सिरसा"),
            correctIndex = 1,
            explanationEn = "NDRI is located in Karnal (shifted there in 1955), while CIRB (Buffalo Research) and NRCE (Equines) are in Hisar.",
            explanationHi = "राष्ट्रीय डेयरी अनुसंधान संस्थान (NDRI) करनाल में स्थित है, जबकि भैंस अनुसंधान संस्थान (CIRB) हिसार में है।"
        ),
        ExamQuestion(
            id = "q_ssc_1",
            exam = GovExam.SSC,
            subject = "Polity",
            pyqLabel = "SSC CGL PYQ",
            questionEn = "Which Article of the Indian Constitution abolishes 'Untouchability'?",
            questionHi = "भारतीय संविधान का कौन-सा अनुच्छेद 'अस्पृश्यता' का अंत करता है?",
            optionsEn = listOf("Article 15", "Article 16", "Article 17", "Article 18"),
            optionsHi = listOf("अनुच्छेद 15", "अनुच्छेद 16", "अनुच्छेद 17", "अनुच्छेद 18"),
            correctIndex = 2,
            explanationEn = "Article 17 abolishes untouchability and forbids its practice in any form.",
            explanationHi = "अनुच्छेद 17 अस्पृश्यता का उन्मूलन करता है और किसी भी रूप में इसके आचरण को दंडनीय बनाता है।"
        ),
        ExamQuestion(
            id = "q_ssc_2",
            exam = GovExam.SSC,
            subject = "Maths",
            pyqLabel = "SSC CHSL PYQ",
            questionEn = "If the price of an item increases by 20% and then decreases by 20%, what is the net percentage change?",
            questionHi = "यदि किसी वस्तु का मूल्य 20% बढ़ाकर फिर 20% घटाया जाए, तो शुद्ध प्रतिशत परिवर्तन क्या होगा?",
            optionsEn = listOf("0% No change", "4% Increase", "4% Decrease", "2% Decrease"),
            optionsHi = listOf("0% कोई परिवर्तन नहीं", "4% वृद्धि", "4% कमी", "2% कमी"),
            correctIndex = 2,
            explanationEn = "Using x + y + xy/100 = +20 - 20 + (20 × -20)/100 = -4%, i.e., 4% decrease.",
            explanationHi = "सूत्र x + y + xy/100 = +20 - 20 - 400/100 = -4%, अर्थात् 4% की कमी।"
        ),
        ExamQuestion(
            id = "q_rail_1",
            exam = GovExam.RAILWAY,
            subject = "General Science",
            pyqLabel = "RRB NTPC PYQ",
            questionEn = "Which vitamin is essential for blood clotting in the human body?",
            questionHi = "मानव शरीर में रक्त का थक्का जमाने के लिए कौन-सा विटामिन आवश्यक है?",
            optionsEn = listOf("Vitamin A", "Vitamin C", "Vitamin D", "Vitamin K"),
            optionsHi = listOf("विटामिन A", "विटामिन C", "विटामिन D", "विटामिन K"),
            correctIndex = 3,
            explanationEn = "Vitamin K (Phylloquinone) helps synthesize prothrombin required for blood coagulation.",
            explanationHi = "विटामिन K (फिलोक्विनोन) रक्त के थक्के बनाने वाले प्रोथ्रॉम्बिन के निर्माण में सहायक होता है।"
        ),
        ExamQuestion(
            id = "q_rail_2",
            exam = GovExam.RAILWAY,
            subject = "Physics",
            pyqLabel = "RRB Group D PYQ",
            questionEn = "What is the SI unit of Electric Resistance?",
            questionHi = "विद्युत प्रतिरोध का SI मात्रक क्या है?",
            optionsEn = listOf("Ampere", "Volt", "Ohm", "Watt"),
            optionsHi = listOf("एम्पीयर", "वोल्ट", "ओम", "वाट"),
            correctIndex = 2,
            explanationEn = "Ohm (Ω) is the SI unit of electrical resistance (R = V / I).",
            explanationHi = "विद्युत प्रतिरोध (R = V / I) का SI मात्रक ओम (Ω) है।"
        ),
        ExamQuestion(
            id = "q_bank_1",
            exam = GovExam.BANKING,
            subject = "Banking Awareness",
            pyqLabel = "IBPS PO PYQ",
            questionEn = "How many alphanumeric characters are there in an IFSC code in India?",
            questionHi = "भारत में IFSC कोड में कुल कितने अक्षरांकीय (alphanumeric) वर्ण होते हैं?",
            optionsEn = listOf("9 characters", "10 characters", "11 characters", "12 characters"),
            optionsHi = listOf("9 वर्ण", "10 वर्ण", "11 वर्ण", "12 वर्ण"),
            correctIndex = 2,
            explanationEn = "An IFSC code is 11 characters long: first 4 represent the bank, 5th is '0', and last 6 identify the branch.",
            explanationHi = "IFSC कोड 11 वर्णों का होता है: पहले 4 बैंक को दर्शाते हैं, 5वाँ '0' होता है और अंतिम 6 शाखा कोड होते हैं।"
        ),
        ExamQuestion(
            id = "q_bank_2",
            exam = GovExam.BANKING,
            subject = "Banking Awareness",
            pyqLabel = "SBI Clerk PYQ",
            questionEn = "In which year was the Reserve Bank of India (RBI) nationalized?",
            questionHi = "भारतीय रिज़र्व बैंक (RBI) का राष्ट्रीयकरण किस वर्ष किया गया था?",
            optionsEn = listOf("1935", "1947", "1949", "1955"),
            optionsHi = listOf("1935", "1947", "1949", "1955"),
            correctIndex = 2,
            explanationEn = "RBI was established on 1 April 1935 and nationalized on 1 January 1949.",
            explanationHi = "RBI की स्थापना 1 अप्रैल 1935 को हुई तथा राष्ट्रीयकरण 1 जनवरी 1949 को हुआ।"
        ),
        ExamQuestion(
            id = "q_upsc_1",
            exam = GovExam.UPSC,
            subject = "Polity",
            pyqLabel = "UPSC Prelims PYQ",
            questionEn = "Which Constitutional Amendment introduced the Goods and Services Tax (GST) Council under Article 279A?",
            questionHi = "किस संविधान संशोधन द्वारा अनुच्छेद 279A के अंतर्गत GST परिषद की स्थापना की गई?",
            optionsEn = listOf("99th Amendment", "100th Amendment", "101st Amendment", "102nd Amendment"),
            optionsHi = listOf("99वाँ संशोधन", "100वाँ संशोधन", "101वाँ संशोधन", "102वाँ संशोधन"),
            correctIndex = 2,
            explanationEn = "The 101st Constitutional Amendment Act, 2016 inserted Article 279A empowering the President to constitute the GST Council.",
            explanationHi = "101वें संविधान संशोधन अधिनियम, 2016 द्वारा अनुच्छेद 279A जोड़ा गया जिसके तहत GST परिषद का गठन हुआ।"
        ),
        ExamQuestion(
            id = "q_upsc_2",
            exam = GovExam.UPSC,
            subject = "Modern History",
            pyqLabel = "UPSC Prelims PYQ",
            questionEn = "Who founded the 'Servants of India Society' in 1905?",
            questionHi = "1905 में 'सर्वेंट्स ऑफ इंडिया सोसाइटी' की स्थापना किसने की थी?",
            optionsEn = listOf("Bal Gangadhar Tilak", "Gopal Krishna Gokhale", "Lala Lajpat Rai", "Dadabhai Naoroji"),
            optionsHi = listOf("बाल गंगाधर तिलक", "गोपाल कृष्ण गोखले", "लाला लाजपत राय", "दादाभाई नौरोजी"),
            correctIndex = 1,
            explanationEn = "Gopal Krishna Gokhale founded the Servants of India Society in Pune in 1905 to unite and train Indians for service.",
            explanationHi = "गोपाल कृष्ण गोखले ने 1905 में पुणे में सर्वेंट्स ऑफ इंडिया सोसाइटी की स्थापना की थी।"
        )
    )

    val weeklyRevisionSummaryEn = listOf(
        "Polity Sprint: Articles 14–32, Constitutional Amendments (42nd, 44th, 73rd, 86th, 101st), and Election Commission.",
        "Haryana Capsule: 6 Divisions, 22 Districts, 3 Battles of Panipat, Sultanpur & Kalesar National Parks, Surajkund Mela.",
        "Science & Tech: SI Units, Chemical Compounds, Human Vitamins, ISRO Missions (Chandrayaan-3, Aditya-L1, Gaganyaan)."
    )

    val weeklyRevisionSummaryHi = listOf(
        "राजव्यवस्था त्वरित दोहराव: अनुच्छेद 14–32, प्रमुख संशोधन (42वाँ, 44वाँ, 73वाँ, 86वाँ, 101वाँ) और निर्वाचन आयोग।",
        "हरियाणा विशेष: 6 मंडल, 22 जिले, पानीपत के 3 युद्ध, सुल्तानपुर व कलेसर राष्ट्रीय उद्यान, सूरजकुंड मेला।",
        "विज्ञान व तकनीक: SI मात्रक, रासायनिक यौगिक, विटामिन, ISRO मिशन (चंद्रयान-3, आदित्य-L1, गगनयान)।"
    )

    val monthlyRevisionSummaryEn = listOf(
        "Economy & Banking: RBI Repo/CRR/SLR mechanics, Union Budget key schemes, GST Council structure, and NPCI digital rails.",
        "Modern History: 1857 Revolt centers, INC Sessions (1885–1947), Social Reformers, and Constitutional Acts (1909, 1919, 1935).",
        "Geography & Maps: Himalayan & Peninsular Rivers, 8 Indian states on Tropic of Cancer, Haryana's 22 districts & Yamuna basin."
    )

    val monthlyRevisionSummaryHi = listOf(
        "अर्थव्यवस्था व बैंकिंग: RBI रेपो/CRR/SLR, केंद्रीय बजट योजनाएँ, GST परिषद संरचना एवं NPCI डिजिटल भुगतान।",
        "आधुनिक इतिहास: 1857 की क्रांति, कांग्रेस अधिवेशन (1885–1947), समाज सुधारक व संवैधानिक अधिनियम (1909, 1919, 1935)।",
        "भूगोल व मानचित्र: हिमालयी व प्रायद्वीपीय नदियाँ, कर्क रेखा के 8 राज्य, हरियाणा के 22 जिले व यमुना बेसिन।"
    )
}
