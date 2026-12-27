package com.example.data

import com.example.model.ConceptDefinition
import com.example.model.QuestionType
import com.example.model.QuizAttempt
import com.example.model.QuizEvaluationItem
import com.example.model.QuizQuestion
import com.example.model.StudyNote

object PrototypeData {

    fun sampleNotes(now: Long = System.currentTimeMillis()): List<StudyNote> = listOf(
        StudyNote(
            title = "Molecular Biology: Cell Division",
            fileName = "biology_cell_division.pdf",
            fileType = "PDF",
            contentText = """
                Cell division is the process by which a parent cell divides into two or more daughter cells.
                Mitosis produces two genetically identical diploid daughter cells used for growth and tissue repair.
                The phases of mitosis follow the order Prophase, Metaphase, Anaphase, and Telophase (PMAT).
                During Prophase, chromatin condenses into visible chromosomes and the mitotic spindle begins forming.
                During Metaphase, chromosomes align along the cell's equator called the metaphase plate.
                During Anaphase, sister chromatids are pulled apart toward opposite poles by spindle fibers.
                During Telophase, nuclear envelopes re-form around the separated chromosome sets.
                Cytokinesis divides the cytoplasm to complete cell separation.
                Meiosis consists of two successive divisions producing four genetically unique haploid gametes.
                Crossing over occurs during Prophase I of meiosis and increases genetic variation.
                Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation).
            """.trimIndent(),
            summary = "Covers how cells reproduce via mitosis (growth and repair, two identical diploid cells) and meiosis (gametes, four unique haploid cells), including interphase stages and the PMAT sequence.",
            topics = listOf("Mitosis Phases", "Meiosis & Variation", "Interphase", "Cytokinesis"),
            concepts = listOf(
                ConceptDefinition("Mitosis", "Cell division yielding two genetically identical diploid daughter cells."),
                ConceptDefinition("Meiosis", "Two-round division yielding four genetically unique haploid gametes."),
                ConceptDefinition("Crossing Over", "Exchange of DNA segments between homologous chromosomes in Prophase I."),
                ConceptDefinition("Metaphase Plate", "Equatorial plane where chromosomes line up during Metaphase."),
                ConceptDefinition("Interphase", "Prep phase made of G1 growth, S DNA replication, and G2 readiness.")
            ),
            keyFacts = listOf(
                "PMAT stands for Prophase, Metaphase, Anaphase, and Telophase.",
                "DNA replication happens during the S phase of Interphase.",
                "Sister chromatids separate toward opposite poles during Anaphase.",
                "Cytokinesis splits the cytoplasm after nuclear division."
            ),
            createdAt = now - 86_400_000L * 2
        ),
        StudyNote(
            title = "Calculus: Integration Basics",
            fileName = "calculus_module4.txt",
            fileType = "TXT",
            contentText = """
                Integration is the inverse process of differentiation and computes the accumulation or signed area under a curve.
                An indefinite integral includes a constant of integration C because the derivative of any constant is zero.
                A definite integral evaluates the net signed area between a lower limit a and an upper limit b.
                The Fundamental Theorem of Calculus connects differentiation and integration: the integral of f'(x) from a to b equals f(b) - f(a).
                The Power Rule for integration states that the integral of x^n dx is x^(n+1)/(n+1) + C for n != -1.
                When n = -1, the integral of 1/x dx equals ln|x| + C.
                U-substitution reverses the Chain Rule by replacing a composite inner function with a variable u.
                Integration by Parts reverses the Product Rule using the formula integral(u dv) = uv - integral(v du).
                A helpful guide for choosing u in Integration by Parts is LIATE: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential.
            """.trimIndent(),
            summary = "Summarizes indefinite and definite integrals, the Fundamental Theorem of Calculus, the Power Rule, u-substitution, and Integration by Parts using the LIATE rule.",
            topics = listOf("Integration by Parts", "U-Substitution", "Fundamental Theorem", "Power Rule"),
            concepts = listOf(
                ConceptDefinition("Definite Integral", "Net signed area under a curve between bounds a and b."),
                ConceptDefinition("Constant of Integration (C)", "Added to indefinite integrals because constant derivatives vanish."),
                ConceptDefinition("U-Substitution", "Integration technique reversing the Chain Rule."),
                ConceptDefinition("Integration by Parts", "Formula integral(u dv) = uv - integral(v du) reversing the Product Rule."),
                ConceptDefinition("LIATE", "Priority order for selecting u: Log, Inverse trig, Algebraic, Trig, Exponential.")
            ),
            keyFacts = listOf(
                "The Power Rule works for all exponents except n = -1.",
                "The integral of 1/x dx is ln|x| + C.",
                "The Fundamental Theorem evaluates F(b) - F(a)."
            ),
            createdAt = now - 86_400_000L
        ),
        StudyNote(
            title = "World History: Renaissance Art",
            fileName = "renaissance_notes.docx",
            fileType = "DOCX",
            contentText = """
                The Renaissance began in northern Italian city-states such as Florence during the late 14th century.
                Humanism shifted intellectual focus toward classical Greek and Roman texts and individual human potential.
                Wealthy banking families like the Medici sponsored painters, sculptors, and architects through patronage.
                Filippo Brunelleschi pioneered linear perspective, creating realistic depth using a vanishing point.
                Leonardo da Vinci mastered sfumato, a soft smoky blending technique seen in the Mona Lisa.
                Michelangelo sculpted David and painted the ceiling frescoes of the Sistine Chapel in Vatican City.
                Raphael is celebrated for balanced composition and harmony, exemplified in The School of Athens.
                The printing press, introduced by Johannes Gutenberg around 1440, accelerated the spread of Renaissance ideas across Europe.
            """.trimIndent(),
            summary = "Explores the Italian Renaissance from Florence to print culture, covering humanism, Medici patronage, linear perspective, sfumato, and High Renaissance masters.",
            topics = listOf("Humanism & Patronage", "Art Techniques", "Renaissance Masters", "Printing Press"),
            concepts = listOf(
                ConceptDefinition("Humanism", "Movement reviving classical Greco-Roman learning and human achievement."),
                ConceptDefinition("Patronage", "Financial backing of artists by wealthy families like the Medici."),
                ConceptDefinition("Linear Perspective", "Geometric drawing system using a vanishing point to show depth."),
                ConceptDefinition("Sfumato", "Leonardo da Vinci's soft shading technique blending tones without harsh lines.")
            ),
            keyFacts = listOf(
                "Florence was a leading birthplace of early Renaissance art.",
                "Gutenberg's printing press accelerated idea distribution around 1440.",
                "Michelangelo painted the Sistine Chapel ceiling frescoes."
            ),
            createdAt = now - 3_600_000L * 5
        )
    )

    fun sampleAttempts(notes: List<StudyNote>, now: Long = System.currentTimeMillis()): List<QuizAttempt> {
        val calcNote = notes.firstOrNull { it.title.contains("Calculus") }
        val bioNote = notes.firstOrNull { it.title.contains("Biology") }
        val list = mutableListOf<QuizAttempt>()

        if (bioNote != null) {
            val bioResults = listOf(
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_b1",
                        topic = "Mitosis Phases",
                        difficulty = "Easy",
                        questionType = QuestionType.MCQ,
                        question = "During which phase of mitosis do chromosomes align at the cell's equator?",
                        options = listOf("Prophase", "Metaphase", "Anaphase", "Telophase"),
                        correctAnswer = "Metaphase",
                        explanation = "During Metaphase, chromosomes line up cleanly along the metaphase plate before separation.",
                        sourceReference = "During Metaphase, chromosomes align along the cell's equator called the metaphase plate."
                    ),
                    userAnswer = "Metaphase",
                    isCorrect = true,
                    mistakeExplanation = "Spot on! Chromosomes align along the equator during Metaphase."
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_b2",
                        topic = "Meiosis & Variation",
                        difficulty = "Medium",
                        questionType = QuestionType.TRUE_FALSE,
                        question = "Meiosis produces two genetically identical diploid daughter cells.",
                        options = listOf("True", "False"),
                        correctAnswer = "False",
                        explanation = "Mitosis creates two identical diploid cells. Meiosis produces four genetically unique haploid gametes.",
                        sourceReference = "Meiosis consists of two successive divisions producing four genetically unique haploid gametes."
                    ),
                    userAnswer = "False",
                    isCorrect = true,
                    mistakeExplanation = "Great job distinguishing mitosis from meiosis!"
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_b3",
                        topic = "Interphase",
                        difficulty = "Easy",
                        questionType = QuestionType.FILL_BLANK,
                        question = "DNA replication occurs during the ____ phase of Interphase.",
                        options = emptyList(),
                        correctAnswer = "S",
                        explanation = "Interphase consists of G1 (growth), S (DNA synthesis/replication), and G2 (preparation).",
                        sourceReference = "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)."
                    ),
                    userAnswer = "S",
                    isCorrect = true,
                    mistakeExplanation = "Correct! S stands for DNA synthesis."
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_b4",
                        topic = "Mitosis Phases",
                        difficulty = "Medium",
                        questionType = QuestionType.MCQ,
                        question = "Which phase immediately pulls sister chromatids toward opposite poles?",
                        options = listOf("Prophase", "Metaphase", "Anaphase", "Cytokinesis"),
                        correctAnswer = "Anaphase",
                        explanation = "Spindle fibers shorten during Anaphase to pull sister chromatids apart.",
                        sourceReference = "During Anaphase, sister chromatids are pulled apart toward opposite poles by spindle fibers."
                    ),
                    userAnswer = "Anaphase",
                    isCorrect = true,
                    mistakeExplanation = "Exact match!"
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_b5",
                        topic = "Meiosis & Variation",
                        difficulty = "Hard",
                        questionType = QuestionType.SHORT_ANSWER,
                        question = "What event in Prophase I of meiosis increases genetic variation?",
                        options = emptyList(),
                        correctAnswer = "Crossing over",
                        explanation = "Crossing over exchanges DNA between homologous chromosomes, boosting genetic diversity.",
                        sourceReference = "Crossing over occurs during Prophase I of meiosis and increases genetic variation."
                    ),
                    userAnswer = "Mitotic spindle formation",
                    isCorrect = false,
                    mistakeExplanation = "Spindle formation moves chromosomes, whereas crossing over during Prophase I swaps DNA to create genetic variation."
                )
            )
            list.add(
                QuizAttempt(
                    noteId = bioNote.id,
                    noteTitle = bioNote.title,
                    difficulty = "Mixed",
                    totalQuestions = 5,
                    correctCount = 4,
                    wrongCount = 1,
                    accuracyPercent = 80,
                    durationSeconds = 94,
                    results = bioResults,
                    completedAt = now - 86_400_000L
                )
            )
        }

        if (calcNote != null) {
            val calcResults = listOf(
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_c1",
                        topic = "Power Rule",
                        difficulty = "Easy",
                        questionType = QuestionType.MCQ,
                        question = "For which exponent n does the standard Power Rule for integration NOT apply?",
                        options = listOf("n = 0", "n = 1", "n = -1", "n = 2"),
                        correctAnswer = "n = -1",
                        explanation = "Dividing by n + 1 causes division by zero when n = -1, so 1/x integrates to ln|x| + C.",
                        sourceReference = "The Power Rule for integration states that the integral of x^n dx is x^(n+1)/(n+1) + C for n != -1."
                    ),
                    userAnswer = "n = -1",
                    isCorrect = true,
                    mistakeExplanation = "Correct! For n = -1 you use the natural logarithm rule."
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_c2",
                        topic = "Integration by Parts",
                        difficulty = "Medium",
                        questionType = QuestionType.MCQ,
                        question = "In the LIATE mnemonic for choosing u, what does the letter A stand for?",
                        options = listOf("Asymptotic", "Algebraic", "Absolute", "Arc-cosine"),
                        correctAnswer = "Algebraic",
                        explanation = "LIATE orders choices as Logarithmic, Inverse trig, Algebraic, Trigonometric, and Exponential.",
                        sourceReference = "LIATE: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential."
                    ),
                    userAnswer = "Asymptotic",
                    isCorrect = false,
                    mistakeExplanation = "Close guess, but A stands for Algebraic functions like x or x^2."
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_c3",
                        topic = "Integration by Parts",
                        difficulty = "Hard",
                        questionType = QuestionType.TRUE_FALSE,
                        question = "Integration by Parts reverses the Chain Rule.",
                        options = listOf("True", "False"),
                        correctAnswer = "False",
                        explanation = "U-substitution reverses the Chain Rule; Integration by Parts reverses the Product Rule.",
                        sourceReference = "Integration by Parts reverses the Product Rule using the formula integral(u dv) = uv - integral(v du)."
                    ),
                    userAnswer = "True",
                    isCorrect = false,
                    mistakeExplanation = "U-substitution reverses the Chain Rule. Integration by Parts reverses the Product Rule."
                ),
                QuizEvaluationItem(
                    question = QuizQuestion(
                        questionId = "seed_c4",
                        topic = "U-Substitution",
                        difficulty = "Medium",
                        questionType = QuestionType.SHORT_ANSWER,
                        question = "Why do indefinite integrals include a constant of integration C?",
                        options = emptyList(),
                        correctAnswer = "Because the derivative of any constant is zero",
                        explanation = "Multiple antiderivatives can differ by a constant since differentiating that constant gives zero.",
                        sourceReference = "An indefinite integral includes a constant of integration C because the derivative of any constant is zero."
                    ),
                    userAnswer = "Because constant derivative is 0",
                    isCorrect = true,
                    mistakeExplanation = "Great semantic explanation—the derivative of any constant vanishes!"
                )
            )
            list.add(
                QuizAttempt(
                    noteId = calcNote.id,
                    noteTitle = calcNote.title,
                    difficulty = "Medium",
                    totalQuestions = 4,
                    correctCount = 2,
                    wrongCount = 2,
                    accuracyPercent = 50,
                    durationSeconds = 112,
                    results = calcResults,
                    completedAt = now - 3_600_000L * 2
                )
            )
        }
        return list
    }
}
