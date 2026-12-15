package com.example.data.model

object UpBoardCurriculum {
    val boards = listOf(
        "UP_BOARD" to "UP Board (UPMSP)",
        "CBSE" to "CBSE (Coming Expansion)",
        "OTHER_STATE" to "Other State Boards (Roadmap)",
    )

    val classes = listOf(
        "CLASS_12" to "Class 12 Science (Primary)",
        "CLASS_11" to "Class 11 Science",
        "CLASS_10" to "Class 10 (UP Board)",
        "NEET" to "NEET Prep",
        "JEE" to "JEE Main Prep",
        "UPSC" to "UPSC Foundation",
        "BCOM" to "B.Com",
    )

    val streams = listOf(
        "SCIENCE_PCM" to "Science (PCM)",
        "SCIENCE_PCB" to "Science (PCB)",
        "SCIENCE_PCMB" to "Science (PCMB)",
        "GENERAL" to "General",
    )

    val allSubjects = listOf("Physics", "Chemistry", "Mathematics", "Biology", "English", "Hindi")

    val chaptersBySubject: Map<String, List<String>> = mapOf(
        "Physics" to listOf(
            "Electric Charges and Fields",
            "Electrostatic Potential and Capacitance",
            "Current Electricity",
            "Moving Charges and Magnetism",
            "Magnetism and Matter",
            "Electromagnetic Induction",
            "Alternating Current",
            "Electromagnetic Waves",
            "Ray Optics and Optical Instruments",
            "Wave Optics",
            "Dual Nature of Radiation and Matter",
            "Atoms and Nuclei",
            "Semiconductor Electronics",
        ),
        "Chemistry" to listOf(
            "Solutions",
            "Electrochemistry",
            "Chemical Kinetics",
            "d- and f-Block Elements",
            "Coordination Compounds",
            "Haloalkanes and Haloarenes",
            "Alcohols, Phenols and Ethers",
            "Aldehydes, Ketones and Carboxylic Acids",
            "Amines",
            "Biomolecules",
        ),
        "Mathematics" to listOf(
            "Relations and Functions",
            "Inverse Trigonometric Functions",
            "Matrices",
            "Determinants",
            "Continuity and Differentiability",
            "Application of Derivatives",
            "Integrals",
            "Application of Integrals",
            "Differential Equations",
            "Vector Algebra",
            "Three Dimensional Geometry",
            "Linear Programming",
            "Probability",
        ),
        "Biology" to listOf(
            "Sexual Reproduction in Flowering Plants",
            "Human Reproduction",
            "Reproductive Health",
            "Principles of Inheritance and Variation",
            "Molecular Basis of Inheritance",
            "Evolution",
            "Human Health and Disease",
            "Biotechnology: Principles and Processes",
            "Organisms and Populations",
            "Ecosystem and Biodiversity",
        ),
        "English" to listOf(
            "Flamingo Prose (The Last Lesson, Lost Spring, Deep Water)",
            "Flamingo Poetry (My Mother at Sixty-Six, Keeping Quiet)",
            "Vistas Supplementary Reader",
            "Unseen Passage & Comprehension",
            "Letter & Article Writing",
            "Grammar (Narration, Synthesis, Transformation, Syntax)",
        ),
        "Hindi" to listOf(
            "हिन्दी गद्य साहित्य का इतिहास एवं पाठ (राष्ट्र का स्वरूप, अशोक के फूल)",
            "हिन्दी काव्य साहित्य (पवन-दूतिका, कैकेयी का अनुताप, श्रद्धा मनु)",
            "संस्कृत दिग्दर्शिका (भोजस्यौदार्यम्, संस्कृतभाषायाः महत्त्वम्)",
            "काव्य सौन्दर्य के तत्त्व (रस, छन्द, अलंकार)",
            "पत्र लेखन एवं निबन्ध",
        ),
    )

    /**
     * Small curated bank of verified NCERT/UP Board Class 12 Science fundamentals
     * explicitly labeled VERIFIED_CURATED so students can practice offline too.
     */
    fun getVerifiedCuratedQuestions(subject: String, isHindi: Boolean): List<MockQuestion> {
        return when (subject) {
            "Physics" -> listOf(
                MockQuestion(
                    id = 1,
                    questionType = "MCQ",
                    questionText = if (isHindi) "वैद्युत फ्लक्स (Electric Flux) का SI मात्रक क्या है?" else "What is the SI unit of Electric Flux?",
                    options = listOf("N·m²/C", "N/C", "V/m", "J/C"),
                    correctOptionIndex = 0,
                    expectedKeywords = emptyList(),
                    modelAnswer = "N·m²/C (या V·m)",
                    explanation = if (isHindi) "फ्लक्स Φ = E · A, जहाँ E का मात्रक N/C और क्षेत्रफल A का मात्रक m² है। अतः मात्रक N·m²/C (या V·m) है।" else "Electric flux Φ = E · A, where E is in N/C and area A is in m², giving N·m²/C (equivalent to V·m).",
                    chapter = "Electric Charges and Fields",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 2,
                    questionType = "MCQ",
                    questionText = if (isHindi) "किरचॉफ का प्रथम नियम (संधि नियम) किसके संरक्षण पर आधारित है?" else "Kirchhoff's First Law (Junction Rule) is based on the conservation of:",
                    options = if (isHindi) listOf("ऊर्जा", "आवेश", "संवेग", "द्रव्यमान") else listOf("Energy", "Charge", "Momentum", "Mass"),
                    correctOptionIndex = 1,
                    expectedKeywords = emptyList(),
                    modelAnswer = if (isHindi) "आवेश (Charge)" else "Charge",
                    explanation = if (isHindi) "किसी संधि पर आने वाली कुल धारा जाने वाली कुल धारा के बराबर होती है, जो आवेश संरक्षण का परिणाम है।" else "The sum of currents entering a junction equals the sum leaving it, which follows directly from conservation of electric charge.",
                    chapter = "Current Electricity",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 3,
                    questionType = "MCQ",
                    questionText = if (isHindi) "लेंज़ का नियम (Lenz's Law) किस भौतिक राशि के संरक्षण के अनुरूप है?" else "Lenz's Law is a direct consequence of the law of conservation of:",
                    options = if (isHindi) listOf("आवेश", "चुंबकीय फ्लक्स", "ऊर्जा", "कोणीय संवेग") else listOf("Charge", "Magnetic flux", "Energy", "Angular momentum"),
                    correctOptionIndex = 2,
                    expectedKeywords = emptyList(),
                    modelAnswer = if (isHindi) "ऊर्जा (Energy)" else "Energy",
                    explanation = if (isHindi) "प्रेरित धारा सदैव उस कारण का विरोध करती है जिससे वह उत्पन्न होती है; इस विरोध के विरुद्ध किया गया कार्य वैद्युत ऊर्जा में परिवर्तित होता है।" else "Induced current opposes the change producing it; mechanical work done against this opposition converts into electrical energy.",
                    chapter = "Electromagnetic Induction",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 4,
                    questionType = "SHORT_ANSWER",
                    questionText = if (isHindi) "गॉस का प्रमेय (Gauss's Theorem) का कथन व सूत्र लिखिए।" else "State Gauss's Law in electrostatics and write its mathematical formula.",
                    options = emptyList(),
                    correctOptionIndex = -1,
                    expectedKeywords = listOf("flux", "closed", "charge", "epsilon", "फ्लक्स", "बंद", "आवेश", "q/"),
                    modelAnswer = if (isHindi) "किसी बंद पृष्ठ से गुजरने वाला कुल वैद्युत फ्लक्स उस पृष्ठ के भीतर परिबद्ध कुल आवेश (q) का 1/ε₀ गुना होता है: Φ = ∮ E·dA = q / ε₀" else "The total electric flux through any closed Gaussian surface equals 1/ε₀ times the net charge enclosed within it: Φ = ∮ E·dA = q_enclosed / ε₀.",
                    explanation = if (isHindi) "मुख्य बिंदु: बंद पृष्ठ, परिबद्ध आवेश q, और सूत्र Φ = q / ε₀।" else "Key scoring points for UP Board: closed surface, enclosed net charge q, and formula Φ = q / ε₀.",
                    chapter = "Electric Charges and Fields",
                    contentSource = "VERIFIED_CURATED",
                ),
            )
            "Chemistry" -> listOf(
                MockQuestion(
                    id = 1,
                    questionType = "MCQ",
                    questionText = if (isHindi) "प्रथम कोटि की अभिक्रिया (First Order Reaction) के वेग स्थिरांक k का मात्रक क्या है?" else "What is the unit of rate constant k for a first-order reaction?",
                    options = listOf("s⁻¹", "mol L⁻¹ s⁻¹", "L mol⁻¹ s⁻¹", "L² mol⁻² s⁻¹"),
                    correctOptionIndex = 0,
                    expectedKeywords = emptyList(),
                    modelAnswer = "s⁻¹",
                    explanation = if (isHindi) "n-वीं कोटि की अभिक्रिया के लिए मात्रक (mol L⁻¹)¹⁻ⁿ s⁻¹ होता है। n = 1 रखने पर s⁻¹ प्राप्त होता है।" else "For an nth-order reaction, units are (mol L⁻¹)^(1-n) s⁻¹. For n = 1, the concentration term cancels, leaving s⁻¹.",
                    chapter = "Chemical Kinetics",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 2,
                    questionType = "MCQ",
                    questionText = if (isHindi) "मोललता (Molality) की इकाई क्या होती है?" else "Which of the following is the unit of Molality (m)?",
                    options = listOf("mol / L", "mol / kg", "g / L", "Unitless"),
                    correctOptionIndex = 1,
                    expectedKeywords = emptyList(),
                    modelAnswer = "mol / kg",
                    explanation = if (isHindi) "मोललता = विलेय के मोल / विलायक का द्रव्यमान (kg में), और यह ताप पर निर्भर नहीं करती।" else "Molality = moles of solute per kilogram of solvent (mol/kg), and it is independent of temperature.",
                    chapter = "Solutions",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 3,
                    questionType = "SHORT_ANSWER",
                    questionText = if (isHindi) "राउल्ट का नियम (Raoult's Law) क्या है? सूत्र सहित लिखें।" else "State Raoult's Law for a solution of volatile liquids with its formula.",
                    options = emptyList(),
                    correctOptionIndex = -1,
                    expectedKeywords = listOf("vapor", "vapour", "pressure", "mole fraction", "वाष्प", "दाब", "मोल", "प्रभाज", "p ="),
                    modelAnswer = if (isHindi) "निश्चित ताप पर किसी वाष्पशील द्रव विलयन के प्रत्येक अवयव का आंशिक वाष्प दाब उसके मोल प्रभाज (x) के समानुपाती होता है: p₁ = p₁° · x₁" else "For a solution of volatile liquids at constant temperature, the partial vapour pressure of each component is directly proportional to its mole fraction in the solution: p₁ = p₁° · x₁.",
                    explanation = if (isHindi) "बोर्ड परीक्षा में आंशिक वाष्प दाब, मोल प्रभाज और p₁ = p₁° x₁ सूत्र लिखने पर पूर्ण अंक मिलते हैं।" else "Include partial vapour pressure, mole fraction proportionality, and formula p₁ = p₁° · x₁.",
                    chapter = "Solutions",
                    contentSource = "VERIFIED_CURATED",
                ),
            )
            "Mathematics" -> listOf(
                MockQuestion(
                    id = 1,
                    questionType = "MCQ",
                    questionText = if (isHindi) "∫ (1 / x) dx का मान क्या है (x ≠ 0)?" else "What is the value of ∫ (1 / x) dx for x ≠ 0?",
                    options = listOf("log|x| + C", "-1/x² + C", "x²/2 + C", "eˣ + C"),
                    correctOptionIndex = 0,
                    expectedKeywords = emptyList(),
                    modelAnswer = "log|x| + C",
                    explanation = if (isHindi) "क्योंकि d/dx (log|x|) = 1/x, अतः ∫(1/x) dx = log|x| + C।" else "Since d/dx (ln|x|) = 1/x, the antiderivative is log|x| + C (natural logarithm).",
                    chapter = "Integrals",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 2,
                    questionType = "MCQ",
                    questionText = if (isHindi) "यदि A एक 3×3 कोटि का वर्ग आव्यूह है, तो |kA| का मान क्या होगा?" else "If A is a square matrix of order 3×3, then |kA| equals:",
                    options = listOf("k|A|", "k²|A|", "k³|A|", "3k|A|"),
                    correctOptionIndex = 2,
                    expectedKeywords = emptyList(),
                    modelAnswer = "k³|A|",
                    explanation = if (isHindi) "n×n कोटि के आव्यूह के लिए |kA| = kⁿ|A| होता है। यहाँ n = 3 है, अतः |kA| = k³|A|।" else "For an n×n matrix, |kA| = kⁿ|A|. Since order n = 3, |kA| = k³|A|.",
                    chapter = "Determinants",
                    contentSource = "VERIFIED_CURATED",
                ),
                MockQuestion(
                    id = 3,
                    questionType = "SHORT_ANSWER",
                    questionText = if (isHindi) "अवकल समीकरण (d²y/dx²) + (dy/dx)³ = 0 की कोटि (Order) और घात (Degree) बताइए।" else "Find the order and degree of the differential equation (d²y/dx²) + (dy/dx)³ = 0.",
                    options = emptyList(),
                    correctOptionIndex = -1,
                    expectedKeywords = listOf("2", "1", "order", "degree", "कोटि", "घात"),
                    modelAnswer = if (isHindi) "उच्चतम अवकलज d²y/dx² है, अतः कोटि (Order) = 2 तथा इसकी घात (Degree) = 1 है।" else "The highest order derivative is d²y/dx², so Order = 2 and its power is 1, hence Degree = 1.",
                    explanation = if (isHindi) "घात हमेशा उच्चतम कोटि के अवकलज की घात होती है (न कि dy/dx की घात 3)।" else "Degree is the exponent of the highest-order derivative (d²y/dx² has power 1, not the power 3 on dy/dx).",
                    chapter = "Differential Equations",
                    contentSource = "VERIFIED_CURATED",
                ),
            )
            else -> listOf(
                MockQuestion(
                    id = 1,
                    questionType = "MCQ",
                    questionText = if (isHindi) "UP Board कक्षा 12 परीक्षा की बेहतर तैयारी के लिए सबसे प्रभावी तरीका क्या है?" else "Which strategy best improves retention for UP Board Class 12 exams?",
                    options = if (isHindi) listOf("केवल रटना", "सक्रिय पुनरावृत्ति व मिस्टेक नोटबुक", "अंतिम रात पढ़ना", "अभ्यास छोड़ना") else listOf("Rote memorization only", "Active recall + Mistake Notebook revision", "Cramming the night before", "Skipping numericals"),
                    correctOptionIndex = 1,
                    expectedKeywords = emptyList(),
                    modelAnswer = if (isHindi) "सक्रिय पुनरावृत्ति व मिस्टेक नोटबुक" else "Active recall + Mistake Notebook revision",
                    explanation = if (isHindi) "नियमित अभ्यास व अपनी गलतियों को दोहराने से बोर्ड परीक्षा में सटीकता बढ़ती है।" else "Spaced active recall and reviewing your Mistake Notebook steadily improve exam accuracy.",
                    chapter = "General Strategy",
                    contentSource = "VERIFIED_CURATED",
                ),
            )
        }
    }
}
