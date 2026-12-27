/* AI Study Buddy — PC Web Prototype & Simulation Engine (Zero-Build Static SPA) */

const STORAGE_KEY = "ai_study_buddy_pc_proto_v1";

function createSeedState() {
  const now = Date.now();
  const notes = [
    {
      id: "note_bio",
      title: "Molecular Biology: Cell Division",
      fileName: "biology_cell_division.pdf",
      fileType: "PDF",
      createdAt: now - 86400000 * 2,
      contentText: [
        "Cell division is the process by which a parent cell divides into two or more daughter cells.",
        "Mitosis produces two genetically identical diploid daughter cells used for growth and tissue repair.",
        "The phases of mitosis follow the order Prophase, Metaphase, Anaphase, and Telophase (PMAT).",
        "During Metaphase, chromosomes align along the cell's equator called the metaphase plate.",
        "During Anaphase, sister chromatids are pulled apart toward opposite poles by spindle fibers.",
        "Cytokinesis divides the cytoplasm to complete cell separation.",
        "Meiosis consists of two successive divisions producing four genetically unique haploid gametes.",
        "Crossing over occurs during Prophase I of meiosis and increases genetic variation.",
        "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)."
      ].join("\n"),
      summary: "Covers how cells reproduce via mitosis (two identical diploid cells) and meiosis (four unique haploid gametes), including interphase and the PMAT sequence.",
      topics: ["Mitosis Phases", "Meiosis & Variation", "Interphase", "Cytokinesis"],
      concepts: [
        { term: "Mitosis", definition: "Cell division yielding two genetically identical diploid daughter cells." },
        { term: "Meiosis", definition: "Two-round division yielding four genetically unique haploid gametes." },
        { term: "Crossing Over", definition: "Exchange of DNA segments between homologous chromosomes in Prophase I." },
        { term: "Metaphase Plate", definition: "Equatorial plane where chromosomes line up during Metaphase." },
        { term: "Interphase", definition: "Prep phase made of G1 growth, S DNA replication, and G2 readiness." }
      ],
      keyFacts: [
        "PMAT stands for Prophase, Metaphase, Anaphase, and Telophase.",
        "DNA replication occurs during the S phase of Interphase.",
        "Sister chromatids separate toward opposite poles during Anaphase.",
        "Cytokinesis splits the cytoplasm after nuclear division."
      ]
    },
    {
      id: "note_calc",
      title: "Calculus: Integration Basics",
      fileName: "calculus_module4.txt",
      fileType: "TXT",
      createdAt: now - 86400000,
      contentText: [
        "Integration is the inverse process of differentiation and computes accumulation or signed area under a curve.",
        "An indefinite integral includes a constant of integration C because the derivative of any constant is zero.",
        "The Fundamental Theorem of Calculus evaluates the integral of f'(x) from a to b as f(b) - f(a).",
        "The Power Rule for integration states that integral x^n dx = x^(n+1)/(n+1) + C for n != -1.",
        "When n = -1, the integral of 1/x dx equals ln|x| + C.",
        "U-substitution reverses the Chain Rule by replacing a composite inner function with a variable u.",
        "Integration by Parts reverses the Product Rule using integral(u dv) = uv - integral(v du).",
        "LIATE orders choices for u: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential."
      ].join("\n"),
      summary: "Summarizes indefinite and definite integrals, the Fundamental Theorem of Calculus, Power Rule, u-substitution, and Integration by Parts using LIATE.",
      topics: ["Integration by Parts", "U-Substitution", "Fundamental Theorem", "Power Rule"],
      concepts: [
        { term: "Definite Integral", definition: "Net signed area under a curve between bounds a and b." },
        { term: "Constant of Integration (C)", definition: "Added to indefinite integrals because constant derivatives vanish." },
        { term: "U-Substitution", definition: "Integration technique reversing the Chain Rule." },
        { term: "Integration by Parts", definition: "Formula integral(u dv) = uv - integral(v du) reversing the Product Rule." },
        { term: "LIATE", definition: "Priority order for choosing u: Log, Inverse trig, Algebraic, Trig, Exponential." }
      ],
      keyFacts: [
        "The Power Rule works for all exponents except n = -1.",
        "The integral of 1/x dx is ln|x| + C.",
        "The Fundamental Theorem evaluates F(b) - F(a)."
      ]
    },
    {
      id: "note_ren",
      title: "World History: Renaissance Art",
      fileName: "renaissance_notes.docx",
      fileType: "DOCX",
      createdAt: now - 3600000 * 6,
      contentText: [
        "The Renaissance began in northern Italian city-states such as Florence during the late 14th century.",
        "Humanism shifted intellectual focus toward classical Greek and Roman texts and individual human potential.",
        "Wealthy banking families like the Medici sponsored painters, sculptors, and architects through patronage.",
        "Filippo Brunelleschi pioneered linear perspective, creating realistic depth using a vanishing point.",
        "Leonardo da Vinci mastered sfumato, a soft smoky blending technique seen in the Mona Lisa.",
        "Michelangelo sculpted David and painted the ceiling frescoes of the Sistine Chapel in Vatican City.",
        "The printing press, introduced by Johannes Gutenberg around 1440, accelerated the spread of Renaissance ideas."
      ].join("\n"),
      summary: "Explores the Italian Renaissance from Florence to print culture, covering humanism, Medici patronage, linear perspective, sfumato, and High Renaissance masters.",
      topics: ["Humanism & Patronage", "Art Techniques", "Renaissance Masters", "Printing Press"],
      concepts: [
        { term: "Humanism", definition: "Movement reviving classical Greco-Roman learning and human achievement." },
        { term: "Patronage", definition: "Financial backing of artists by wealthy families like the Medici." },
        { term: "Linear Perspective", definition: "Geometric drawing system using a vanishing point to show depth." },
        { term: "Sfumato", definition: "Leonardo da Vinci's soft shading technique blending tones without harsh lines." }
      ],
      keyFacts: [
        "Florence was a leading birthplace of early Renaissance art.",
        "Gutenberg's printing press spread ideas rapidly around 1440.",
        "Michelangelo painted the Sistine Chapel ceiling frescoes."
      ]
    }
  ];

  const attempts = [
    {
      id: "att_1",
      noteId: "note_bio",
      noteTitle: "Molecular Biology: Cell Division",
      difficulty: "Mixed",
      totalQuestions: 5,
      correctCount: 4,
      wrongCount: 1,
      accuracyPercent: 80,
      durationSeconds: 92,
      completedAt: now - 86400000,
      results: [
        {
          question: {
            questionId: "sb1",
            topic: "Mitosis Phases",
            difficulty: "Easy",
            questionType: "MCQ",
            question: "During which phase of mitosis do chromosomes align at the cell's equator?",
            options: ["Prophase", "Metaphase", "Anaphase", "Telophase"],
            correctAnswer: "Metaphase",
            explanation: "During Metaphase, chromosomes line up cleanly along the metaphase plate.",
            sourceReference: "During Metaphase, chromosomes align along the cell's equator called the metaphase plate."
          },
          userAnswer: "Metaphase",
          isCorrect: true,
          mistakeExplanation: "Spot on! Chromosomes align along the equator during Metaphase."
        },
        {
          question: {
            questionId: "sb2",
            topic: "Meiosis & Variation",
            difficulty: "Medium",
            questionType: "TRUE_FALSE",
            question: "Meiosis produces two genetically identical diploid daughter cells.",
            options: ["True", "False"],
            correctAnswer: "False",
            explanation: "Mitosis produces two identical diploid cells; meiosis yields four unique haploid gametes.",
            sourceReference: "Meiosis consists of two successive divisions producing four genetically unique haploid gametes."
          },
          userAnswer: "False",
          isCorrect: true,
          mistakeExplanation: "Great job distinguishing mitosis from meiosis!"
        },
        {
          question: {
            questionId: "sb3",
            topic: "Interphase",
            difficulty: "Easy",
            questionType: "FILL_BLANK",
            question: "DNA replication occurs during the ____ phase of Interphase.",
            options: [],
            correctAnswer: "S",
            explanation: "Interphase includes G1 (growth), S (DNA replication), and G2 (preparation).",
            sourceReference: "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)."
          },
          userAnswer: "S",
          isCorrect: true,
          mistakeExplanation: "Correct! S stands for synthesis (DNA replication)."
        },
        {
          question: {
            questionId: "sb4",
            topic: "Mitosis Phases",
            difficulty: "Medium",
            questionType: "MCQ",
            question: "Which phase pulls sister chromatids toward opposite poles?",
            options: ["Prophase", "Metaphase", "Anaphase", "Cytokinesis"],
            correctAnswer: "Anaphase",
            explanation: "Spindle fibers shorten during Anaphase to separate sister chromatids.",
            sourceReference: "During Anaphase, sister chromatids are pulled apart toward opposite poles by spindle fibers."
          },
          userAnswer: "Anaphase",
          isCorrect: true,
          mistakeExplanation: "Exact match!"
        },
        {
          question: {
            questionId: "sb5",
            topic: "Meiosis & Variation",
            difficulty: "Hard",
            questionType: "SHORT_ANSWER",
            question: "What event in Prophase I of meiosis increases genetic variation?",
            options: [],
            correctAnswer: "Crossing over",
            explanation: "Crossing over exchanges DNA segments between homologous chromosomes.",
            sourceReference: "Crossing over occurs during Prophase I of meiosis and increases genetic variation."
          },
          userAnswer: "Spindle fibers",
          isCorrect: false,
          mistakeExplanation: "Spindle fibers pull chromosomes apart, whereas crossing over in Prophase I creates genetic variation."
        }
      ]
    },
    {
      id: "att_2",
      noteId: "note_calc",
      noteTitle: "Calculus: Integration Basics",
      difficulty: "Medium",
      totalQuestions: 4,
      correctCount: 2,
      wrongCount: 2,
      accuracyPercent: 50,
      durationSeconds: 108,
      completedAt: now - 3600000 * 3,
      results: [
        {
          question: {
            questionId: "sc1",
            topic: "Power Rule",
            difficulty: "Easy",
            questionType: "MCQ",
            question: "For which exponent n does the standard Power Rule NOT apply?",
            options: ["n = 0", "n = 1", "n = -1", "n = 2"],
            correctAnswer: "n = -1",
            explanation: "Dividing by n + 1 is undefined for n = -1; use ln|x| + C instead.",
            sourceReference: "The Power Rule for integration states that integral x^n dx = x^(n+1)/(n+1) + C for n != -1."
          },
          userAnswer: "n = -1",
          isCorrect: true,
          mistakeExplanation: "Correct!"
        },
        {
          question: {
            questionId: "sc2",
            topic: "Integration by Parts",
            difficulty: "Medium",
            questionType: "MCQ",
            question: "In the LIATE rule for choosing u, what does A stand for?",
            options: ["Asymptotic", "Algebraic", "Absolute", "Arc-cosine"],
            correctAnswer: "Algebraic",
            explanation: "LIATE: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential.",
            sourceReference: "LIATE orders choices for u: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential."
          },
          userAnswer: "Asymptotic",
          isCorrect: false,
          mistakeExplanation: "A stands for Algebraic functions like x or x^2."
        },
        {
          question: {
            questionId: "sc3",
            topic: "Integration by Parts",
            difficulty: "Hard",
            questionType: "TRUE_FALSE",
            question: "Integration by Parts reverses the Chain Rule.",
            options: ["True", "False"],
            correctAnswer: "False",
            explanation: "U-substitution reverses the Chain Rule; Integration by Parts reverses the Product Rule.",
            sourceReference: "Integration by Parts reverses the Product Rule using integral(u dv) = uv - integral(v du)."
          },
          userAnswer: "True",
          isCorrect: false,
          mistakeExplanation: "Remember: U-sub reverses Chain Rule; Parts reverses Product Rule."
        },
        {
          question: {
            questionId: "sc4",
            topic: "U-Substitution",
            difficulty: "Medium",
            questionType: "SHORT_ANSWER",
            question: "Why do indefinite integrals include a constant of integration C?",
            options: [],
            correctAnswer: "Because the derivative of any constant is zero",
            explanation: "Antiderivatives can differ by any constant without changing their derivative.",
            sourceReference: "An indefinite integral includes a constant of integration C because the derivative of any constant is zero."
          },
          userAnswer: "Because constant derivative is 0",
          isCorrect: true,
          mistakeExplanation: "Great semantic explanation!"
        }
      ]
    }
  ];

  return { notes, attempts };
}

let db = loadDB();
let currentRoute = "dashboard";
let selectedNoteId = db.notes[0]?.id || null;
let expandedNoteId = db.notes[0]?.id || null;
let uploadStage = { fileName: null, fileType: "PASTE", title: "", text: "" };
let quizConfig = {
  noteId: selectedNoteId,
  count: 5,
  difficulty: "Mixed",
  types: ["MCQ", "TRUE_FALSE", "FILL_BLANK", "SHORT_ANSWER"],
  enableTimer: true,
  adaptive: true
};
let activeQuiz = null;
let quizTimerHandle = null;
let quizFilter = "ALL";
let currentAttempt = db.attempts[0] || null;
let tutorMessages = [];
let tutorBusy = false;

function loadDB() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch {}
  const seeded = createSeedState();
  saveDB(seeded);
  return seeded;
}

function saveDB(state = db) {
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch {}
}

function esc(str = "") {
  return String(str)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function toast(msg) {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.classList.remove("hidden");
  clearTimeout(toast._t);
  toast._t = setTimeout(() => el.classList.add("hidden"), 2600);
}

function computeMetrics() {
  const totalNotes = db.notes.length;
  const totalAttempted = db.attempts.reduce((s, a) => s + a.totalQuestions, 0);
  const totalCorrect = db.attempts.reduce((s, a) => s + a.correctCount, 0);
  const totalWrong = db.attempts.reduce((s, a) => s + a.wrongCount, 0);
  const accuracy = totalAttempted ? Math.round((totalCorrect / totalAttempted) * 100) : 0;

  const topicMap = {};
  for (const a of db.attempts) {
    for (const r of a.results) {
      const t = r.question.topic || "General";
      if (!topicMap[t]) topicMap[t] = { topic: t, attempted: 0, correct: 0 };
      topicMap[t].attempted++;
      if (r.isCorrect) topicMap[t].correct++;
    }
  }
  const topics = Object.values(topicMap).map(t => ({
    ...t,
    accuracy: Math.round((t.correct / t.attempted) * 100)
  }));
  const strong = topics.filter(t => t.accuracy >= 70).sort((a, b) => b.accuracy - a.accuracy);
  const weak = topics.filter(t => t.accuracy < 70).sort((a, b) => a.accuracy - b.accuracy);

  const daySet = new Set(
    [...db.attempts.map(a => a.completedAt), ...db.notes.map(n => n.createdAt)]
      .map(ts => new Date(ts).toISOString().slice(0, 10))
  );
  let streak = 0;
  const cursor = new Date();
  const todayStr = cursor.toISOString().slice(0, 10);
  if (!daySet.has(todayStr)) cursor.setDate(cursor.getDate() - 1);
  while (daySet.has(cursor.toISOString().slice(0, 10))) {
    streak++;
    cursor.setDate(cursor.getDate() - 1);
  }

  return { totalNotes, totalAttempted, totalCorrect, totalWrong, accuracy, streak, strong, weak };
}

function formatDate(ts) {
  return new Date(ts).toLocaleDateString(undefined, { month: "short", day: "numeric" });
}

function svgGauge(percent, color, label, sublabel = "", size = 140, stroke = 11) {
  const r = (size - stroke) / 2;
  const c = 2 * Math.PI * r;
  const dash = Math.max(0, Math.min(1, percent / 100)) * c;
  return `
    <svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
      <circle cx="${size/2}" cy="${size/2}" r="${r}" fill="none" stroke="#f1effa" stroke-width="${stroke}"/>
      <circle cx="${size/2}" cy="${size/2}" r="${r}" fill="none" stroke="${color}" stroke-width="${stroke}"
        stroke-linecap="round" stroke-dasharray="${dash} ${c}" transform="rotate(-90 ${size/2} ${size/2})"/>
      <text x="50%" y="${sublabel ? '47%' : '54%'}" text-anchor="middle" fill="${color}" font-family="Outfit, sans-serif" font-size="${size > 100 ? 32 : 22}" font-weight="800">${esc(label)}</text>
      ${sublabel ? `<text x="50%" y="64%" text-anchor="middle" fill="#615f78" font-size="12" font-weight="600">${esc(sublabel)}</text>` : ""}
    </svg>
  `;
}

function analyzeNotesLocal(rawText, suggestedTitle) {
  const clean = rawText.trim();
  const sentences = clean.split(/(?<=[.!?])\s+|\n+/).map(s => s.trim()).filter(s => s.length >= 16);
  const concepts = sentences.slice(0, 5).map((s, idx) => {
    let term = `Concept ${idx + 1}`;
    if (s.includes(" is ")) term = s.split(" is ")[0].trim().slice(0, 36);
    else if (s.includes(":")) term = s.split(":")[0].trim().slice(0, 36);
    else term = s.split(/\s+/).slice(0, 2).join(" ").replace(/[,.;:]/g, "");
    return { term, definition: s };
  });
  const topics = [...new Set(concepts.map(c => c.term.charAt(0).toUpperCase() + c.term.slice(1)))].slice(0, 4);
  return {
    title: suggestedTitle || "My Study Notes",
    contentText: clean,
    summary: sentences.slice(0, 2).join(" ") || clean.slice(0, 180),
    topics: topics.length ? topics : ["Core Concepts", "Key Facts"],
    concepts,
    keyFacts: sentences.slice(0, 5)
  };
}

function buildQuestionPool(note) {
  if (/biology/i.test(note.title)) {
    return [
      { topic: "Mitosis Phases", questionType: "MCQ", question: "Which acronym orders the phases of mitosis?", options: ["PMAT", "PAMT", "MPAT", "TAMG"], correctAnswer: "PMAT", explanation: "Prophase, Metaphase, Anaphase, Telophase.", sourceReference: "The phases of mitosis follow the order Prophase, Metaphase, Anaphase, and Telophase (PMAT)." },
      { topic: "Mitosis Phases", questionType: "TRUE_FALSE", question: "Mitosis produces four genetically unique haploid cells.", options: ["True", "False"], correctAnswer: "False", explanation: "Mitosis produces two identical diploid cells; meiosis makes four unique haploid gametes.", sourceReference: "Mitosis produces two genetically identical diploid daughter cells used for growth and tissue repair." },
      { topic: "Interphase", questionType: "FILL_BLANK", question: "During Interphase, DNA replication happens in the ____ phase.", options: [], correctAnswer: "S", explanation: "G1 is growth, S is DNA replication, G2 is prep.", sourceReference: "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)." },
      { topic: "Cytokinesis", questionType: "SHORT_ANSWER", question: "What does cytokinesis divide to finish cell separation?", options: [], correctAnswer: "The cytoplasm", explanation: "Cytokinesis splits the cytoplasm after nuclear division.", sourceReference: "Cytokinesis divides the cytoplasm to complete cell separation." },
      { topic: "Meiosis & Variation", questionType: "MCQ", question: "When does crossing over occur to boost genetic variation?", options: ["Prophase I of meiosis", "Metaphase of mitosis", "Anaphase", "G1 phase"], correctAnswer: "Prophase I of meiosis", explanation: "Crossing over swaps DNA segments during Prophase I of meiosis.", sourceReference: "Crossing over occurs during Prophase I of meiosis and increases genetic variation." }
    ];
  }
  if (/calculus/i.test(note.title)) {
    return [
      { topic: "Fundamental Theorem", questionType: "MCQ", question: "What is the integral of 1/x dx?", options: ["ln|x| + C", "x^0 + C", "1/x^2 + C", "e^x + C"], correctAnswer: "ln|x| + C", explanation: "For n = -1, the Power Rule does not apply.", sourceReference: "When n = -1, the integral of 1/x dx equals ln|x| + C." },
      { topic: "U-Substitution", questionType: "TRUE_FALSE", question: "U-substitution reverses the Chain Rule.", options: ["True", "False"], correctAnswer: "True", explanation: "Replacing the composite inner function with u undoes the Chain Rule.", sourceReference: "U-substitution reverses the Chain Rule by replacing a composite inner function with a variable u." },
      { topic: "Integration by Parts", questionType: "FILL_BLANK", question: "The mnemonic used for choosing u in Integration by Parts is ____.", options: [], correctAnswer: "LIATE", explanation: "Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential.", sourceReference: "LIATE orders choices for u: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential." },
      { topic: "Fundamental Theorem", questionType: "SHORT_ANSWER", question: "Why do indefinite integrals include a constant C?", options: [], correctAnswer: "Because the derivative of any constant is zero", explanation: "Any constant differentiates to zero.", sourceReference: "An indefinite integral includes a constant of integration C because the derivative of any constant is zero." },
      { topic: "Integration by Parts", questionType: "MCQ", question: "Which rule does Integration by Parts reverse?", options: ["Product Rule", "Chain Rule", "Quotient Rule", "Power Rule"], correctAnswer: "Product Rule", explanation: "Parts reverses the Product Rule.", sourceReference: "Integration by Parts reverses the Product Rule using integral(u dv) = uv - integral(v du)." }
    ];
  }
  if (/renaissance/i.test(note.title)) {
    return [
      { topic: "Humanism & Patronage", questionType: "MCQ", question: "Which Florentine family sponsored Renaissance artists?", options: ["The Medici", "The Tudors", "The Bourbons", "The Habsburgs"], correctAnswer: "The Medici", explanation: "Medici patronage drove Renaissance art in Florence.", sourceReference: "Wealthy banking families like the Medici sponsored painters, sculptors, and architects through patronage." },
      { topic: "Art Techniques", questionType: "TRUE_FALSE", question: "Sfumato relies on sharp dark outlines around figures.", options: ["True", "False"], correctAnswer: "False", explanation: "Sfumato blends tones softly without harsh edges.", sourceReference: "Leonardo da Vinci mastered sfumato, a soft smoky blending technique seen in the Mona Lisa." },
      { topic: "Art Techniques", questionType: "FILL_BLANK", question: "Filippo Brunelleschi pioneered linear ____.", options: [], correctAnswer: "perspective", explanation: "Linear perspective creates realistic depth.", sourceReference: "Filippo Brunelleschi pioneered linear perspective, creating realistic depth using a vanishing point." },
      { topic: "Printing Press", questionType: "SHORT_ANSWER", question: "Who introduced the printing press around 1440?", options: [], correctAnswer: "Johannes Gutenberg", explanation: "Gutenberg's press rapidly spread Renaissance texts.", sourceReference: "The printing press, introduced by Johannes Gutenberg around 1440, accelerated the spread of Renaissance ideas." },
      { topic: "Renaissance Masters", questionType: "MCQ", question: "Who painted the Sistine Chapel ceiling frescoes?", options: ["Michelangelo", "Raphael", "Brunelleschi", "Gutenberg"], correctAnswer: "Michelangelo", explanation: "Michelangelo sculpted David and painted the Sistine Chapel.", sourceReference: "Michelangelo sculpted David and painted the ceiling frescoes of the Sistine Chapel in Vatican City." }
    ];
  }
  const pool = [];
  const terms = note.concepts.map(c => c.term);
  note.concepts.forEach((c, idx) => {
    const distractors = terms.filter(t => t !== c.term).slice(0, 3);
    while (distractors.length < 3) distractors.push(["Passive Reading", "External Hypothesis", "Secondary Theory"][distractors.length]);
    const options = [c.term, ...distractors].sort(() => Math.random() - 0.5);
    pool.push(
      { topic: note.topics[idx % note.topics.length] || "Core", questionType: "MCQ", question: `Which term from your notes matches: "${c.definition.slice(0, 100)}"?`, options, correctAnswer: c.term, explanation: c.definition, sourceReference: c.definition },
      { topic: note.topics[idx % note.topics.length] || "Core", questionType: "TRUE_FALSE", question: `True or False: ${c.definition}`, options: ["True", "False"], correctAnswer: "True", explanation: "Directly stated in your notes.", sourceReference: c.definition },
      { topic: note.topics[idx % note.topics.length] || "Core", questionType: "FILL_BLANK", question: `In your notes, "${c.definition.slice(0, 80)}" refers to ____.`, options: [], correctAnswer: c.term, explanation: `${c.term}: ${c.definition}`, sourceReference: c.definition },
      { topic: note.topics[idx % note.topics.length] || "Core", questionType: "SHORT_ANSWER", question: `Explain "${c.term}" based strictly on your notes.`, options: [], correctAnswer: c.definition, explanation: c.definition, sourceReference: c.definition }
    );
  });
  return pool;
}

function navigate(route) {
  currentRoute = route;
  document.getElementById("sidebar").classList.remove("open");
  document.querySelectorAll(".nav-item").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.route === route);
  });
  const titles = {
    dashboard: "Dashboard",
    notes: "Upload & My Notes",
    "quiz-config": "Smart Quiz Generator",
    "active-quiz": "Active Quiz",
    results: "Quiz Results & Learning Hub",
    analytics: "Learning Analytics",
    tutor: "AI Study Tutor"
  };
  document.getElementById("topbar-title").textContent = titles[route] || "AI Study Buddy";
  render();
}

function render() {
  const m = computeMetrics();
  document.getElementById("streak-badge").textContent = m.streak === 1 ? "1 Day Streak" : `${m.streak} Day Streak`;
  const container = document.getElementById("app-content");

  switch (currentRoute) {
    case "dashboard": renderDashboard(container, m); break;
    case "notes": renderNotes(container); break;
    case "quiz-config": renderQuizConfig(container, m); break;
    case "active-quiz": renderActiveQuiz(container); break;
    case "results": renderResults(container); break;
    case "analytics": renderAnalytics(container, m); break;
    case "tutor": renderTutor(container); break;
  }
}

/* 1. Dashboard (EduFlow desktop layout) */
function renderDashboard(el, m) {
  const weakTopic = m.weak[0]?.topic;
  el.innerHTML = `
    <div class="row-between" style="flex-wrap:wrap;gap:12px;">
      <div>
        <h1 class="hero-heading">Welcome back!</h1>
        <p class="hero-sub">You have <strong>${m.totalNotes} study ${m.totalNotes === 1 ? "deck" : "decks"}</strong> ready in Prototype Simulation mode.</p>
      </div>
      <div class="row-gap">
        <button class="btn btn-outline" onclick="navigate('notes')">Upload Notes</button>
        <button class="btn btn-primary" onclick="navigate('quiz-config')">Start New Quiz →</button>
      </div>
    </div>

    <div class="dash-grid">
      <div class="stack">
        <div class="kpi-row">
          <div class="card">
            <div class="kpi-top">
              <div class="icon-badge" style="background:var(--primary-soft);color:var(--primary);">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 11 12 14 22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
              </div>
              <span class="tiny">${m.totalNotes} Decks</span>
            </div>
            <div class="kpi-label">Questions Attempted</div>
            <div class="kpi-value">${m.totalAttempted}</div>
            <div class="progress-track"><div class="progress-fill" style="width:${Math.min(100, m.totalAttempted * 2)}%"></div></div>
          </div>
          <div class="card">
            <div class="kpi-top">
              <div class="icon-badge" style="background:var(--emerald-soft);color:var(--emerald);">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
              </div>
              <span class="tiny">Average Accuracy</span>
            </div>
            <div class="kpi-label">Mastery Level</div>
            <div class="kpi-value">${m.totalAttempted ? m.accuracy + "%" : "—"}</div>
            <div class="progress-track"><div class="progress-fill emerald" style="width:${m.accuracy}%"></div></div>
          </div>
        </div>

        <div class="card">
          <div class="row-between" style="margin-bottom:14px;">
            <h3>Active Study Notes</h3>
            <button class="btn btn-soft" style="padding:7px 14px;min-height:36px;" onclick="navigate('notes')">View All</button>
          </div>
          <div class="stack" style="gap:10px;">
            ${db.notes.length === 0 ? `<p class="muted">No study notes yet. Click Upload Notes to add your first deck.</p>` : db.notes.slice(0, 4).map(n => `
              <div class="note-row" onclick="openQuizForNote('${n.id}')">
                <div class="icon-badge" style="background:${n.fileType === 'PDF' ? 'var(--blue-soft)' : n.fileType === 'DOCX' ? 'var(--primary-soft)' : 'var(--emerald-soft)'};color:${n.fileType === 'PDF' ? 'var(--blue)' : n.fileType === 'DOCX' ? 'var(--primary)' : 'var(--emerald)'};font-size:11px;font-weight:800;">
                  ${esc(n.fileType)}
                </div>
                <div class="note-meta">
                  <div class="note-title">${esc(n.title)}</div>
                  <div class="note-sub">${esc(n.fileName)} • ${n.topics.length} topics • ${formatDate(n.createdAt)}</div>
                </div>
                <span class="pill pill-indigo">Quiz →</span>
              </div>
            `).join("")}
          </div>
        </div>
      </div>

      <div class="stack">
        <div class="card">
          <div class="row-gap" style="margin-bottom:12px;">
            <div class="icon-badge" style="background:var(--primary);color:#fff;border-radius:50%;">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="8" width="18" height="12" rx="4"/><line x1="12" y1="2" x2="12" y2="8"/><circle cx="9" cy="14" r="1"/><circle cx="15" cy="14" r="1"/></svg>
            </div>
            <div>
              <h3>Your AI Tutor</h3>
              <p class="tiny" style="color:var(--emerald);font-weight:600;">Online • Simulation Mode</p>
            </div>
          </div>
          <p class="muted small" style="line-height:1.55;margin-bottom:16px;">
            ${weakTopic
              ? `"I noticed you missed questions on <strong>${esc(weakTopic)}</strong>. Want a quick refresher straight from your notes?"`
              : `"Upload notes or jump into a quiz—I'll explain answers and build smart revision summaries!"`}
          </p>
          <button class="btn btn-primary btn-block" onclick="navigate('tutor')">Start AI Session →</button>
        </div>

        <div class="card-soft">
          <h3>Quick Links</h3>
          <div class="quick-grid">
            <button class="quick-tile" onclick="navigate('notes')">
              <span style="color:var(--primary);font-size:20px;">📄</span>
              <span>Upload Notes</span>
            </button>
            <button class="quick-tile" onclick="navigate('quiz-config')">
              <span style="color:var(--blue);font-size:20px;">❓</span>
              <span>Quiz Gen</span>
            </button>
            <button class="quick-tile" onclick="openExplainModal()">
              <span style="color:var(--amber);font-size:20px;">💡</span>
              <span>Explain Topic</span>
            </button>
            <button class="quick-tile" onclick="openRevisionModal()">
              <span style="color:var(--emerald);font-size:20px;">✨</span>
              <span>Smart Revision</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  `;
}

/* 2. Upload Notes (Notate 2-column desktop split) */
function renderNotes(el) {
  el.innerHTML = `
    <div class="upload-split">
      <div class="card">
        <div class="row-between" style="margin-bottom:14px;">
          <h3>Your Documents</h3>
          <span class="pill pill-indigo">${db.notes.length} saved</span>
        </div>
        <div class="stack" style="gap:10px;max-height:640px;overflow-y:auto;">
          ${db.notes.map(n => `
            <div class="doc-item ${expandedNoteId === n.id ? 'selected' : ''}" onclick="expandedNoteId='${n.id}';render();">
              <div class="row-between">
                <div style="min-width:0;">
                  <div class="note-title">${esc(n.title)}</div>
                  <div class="tiny">${esc(n.fileName)} • ${formatDate(n.createdAt)}</div>
                </div>
                <span class="pill ${n.fileType === 'PDF' ? 'pill-blue' : 'pill-indigo'}">${esc(n.fileType)}</span>
              </div>
              ${expandedNoteId === n.id ? `
                <div style="margin-top:10px;padding-top:10px;border-top:1px solid var(--outline);">
                  <p class="small muted" style="line-height:1.5;margin-bottom:8px;">${esc(n.summary)}</p>
                  <div class="chip-row" style="margin-bottom:10px;">
                    ${n.topics.map(t => `<span class="pill pill-emerald">${esc(t)}</span>`).join("")}
                  </div>
                  <div class="tiny" style="background:var(--surface-variant);padding:8px 10px;border-radius:10px;max-height:95px;overflow-y:auto;margin-bottom:10px;">
                    ${esc(n.contentText)}
                  </div>
                  <div class="row-gap">
                    <button class="btn btn-primary" style="flex:1;padding:8px 12px;min-height:38px;" onclick="event.stopPropagation();openQuizForNote('${n.id}')">Configure Quiz</button>
                    <button class="btn btn-soft" style="padding:8px 12px;min-height:38px;" onclick="event.stopPropagation();openExplainModal('${n.id}')">Explain</button>
                    <button class="btn btn-danger-ghost" style="min-height:38px;" onclick="event.stopPropagation();deleteNote('${n.id}')">Delete</button>
                  </div>
                </div>
              ` : ""}
            </div>
          `).join("")}
        </div>
      </div>

      <div class="card">
        <div class="row-between" style="flex-wrap:wrap;gap:8px;margin-bottom:14px;">
          <div>
            <h2>Upload Your Materials</h2>
            <p class="muted small">Upload PDF, TXT, or DOCX files—or paste notes directly for simulated AI analysis.</p>
          </div>
          <button class="btn btn-soft" onclick="loadSampleIntoEditor()">Load Sample Note</button>
        </div>

        <div class="dropzone" id="dropzone">
          <input type="file" id="file-input" accept=".pdf,.txt,.md,.docx" class="hidden" />
          <div class="dropzone-icon">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
          </div>
          <div style="font-weight:700;font-size:16px;">${uploadStage.fileName ? esc(uploadStage.fileName) : "Drag & Drop Study Notes"}</div>
          <p class="tiny" style="margin:6px 0 14px;">Supported formats: PDF, TXT, MD, DOCX</p>
          <button class="btn btn-primary" type="button" onclick="event.stopPropagation();document.getElementById('file-input').click();">Browse Files</button>
        </div>

        <label class="field-label" for="note-title-input">Note Title</label>
        <input class="input" id="note-title-input" placeholder="e.g. Physics: Newton's Laws of Motion" value="${esc(uploadStage.title)}" />

        <label class="field-label" for="note-body-input">Extracted Preview / Paste Study Notes</label>
        <textarea class="textarea" id="note-body-input" placeholder="Paste your lecture notes, definitions, or key concepts here...">${esc(uploadStage.text)}</textarea>

        <div class="row-between" style="margin-top:14px;">
          <span class="tiny" id="char-count">${uploadStage.text.length} characters</span>
          <button class="btn btn-primary" id="analyze-btn" onclick="analyzeAndSave()">✨ Analyze &amp; Save Notes</button>
        </div>
      </div>
    </div>
  `;

  const dz = document.getElementById("dropzone");
  const fi = document.getElementById("file-input");
  dz.onclick = () => fi.click();
  dz.ondragover = e => { e.preventDefault(); dz.classList.add("dragover"); };
  dz.ondragleave = () => dz.classList.remove("dragover");
  dz.ondrop = e => {
    e.preventDefault();
    dz.classList.remove("dragover");
    if (e.dataTransfer.files?.[0]) handlePickedFile(e.dataTransfer.files[0]);
  };
  fi.onchange = e => { if (e.target.files?.[0]) handlePickedFile(e.target.files[0]); };

  document.getElementById("note-title-input").oninput = e => { uploadStage.title = e.target.value; };
  document.getElementById("note-body-input").oninput = e => {
    uploadStage.text = e.target.value;
    document.getElementById("char-count").textContent = `${e.target.value.length} characters`;
  };
}

function handlePickedFile(file) {
  if (file.size > 15 * 1024 * 1024) {
    toast("File exceeds the 15 MB limit.");
    return;
  }
  const ext = file.name.split(".").pop().toUpperCase();
  uploadStage.fileName = file.name;
  uploadStage.fileType = ["PDF", "DOCX", "TXT", "MD"].includes(ext) ? (ext === "MD" ? "TXT" : ext) : "TXT";
  uploadStage.title = file.name.replace(/\.[^.]+$/, "").replace(/[_-]/g, " ");

  if (uploadStage.fileType === "TXT") {
    const reader = new FileReader();
    reader.onload = () => {
      uploadStage.text = String(reader.result || "").trim();
      toast(`Loaded ${file.name}`);
      render();
    };
    reader.readAsText(file);
  } else {
    uploadStage.text = `[Simulated ${uploadStage.fileType} preview for "${file.name}"]\n${uploadStage.title} outlines key concepts, definitions, and exam-ready principles.\nActive recall strengthens long-term memory better than passive re-reading.\nSpaced repetition schedules reviews at expanding intervals to beat forgetting.\nSelf-testing exposes weak subtopics early so study sessions stay focused.`;
    toast(`Simulated extraction for ${file.name}`);
    render();
  }
}

function loadSampleIntoEditor() {
  uploadStage = {
    fileName: "newton_laws_demo.txt",
    fileType: "TXT",
    title: "Physics: Newton's Laws of Motion",
    text: [
      "Newton's First Law (Inertia) states that an object remains at rest or in uniform motion unless acted on by an external net force.",
      "Inertia is directly proportional to mass: heavier objects resist changes in motion more strongly.",
      "Newton's Second Law states that force equals mass times acceleration (F = ma).",
      "Newton's Third Law states that for every action force there is an equal and opposite reaction force."
    ].join("\n")
  };
  render();
}

function analyzeAndSave() {
  if (uploadStage.text.trim().length < 25) {
    toast("Please upload a file or paste at least a couple sentences of notes.");
    return;
  }
  const btn = document.getElementById("analyze-btn");
  btn.disabled = true;
  btn.innerHTML = `<span class="spinner"></span> Analyzing…`;
  setTimeout(() => {
    const analysis = analyzeNotesLocal(uploadStage.text, uploadStage.title.trim());
    const newNote = {
      id: "note_" + Date.now(),
      title: analysis.title,
      fileName: uploadStage.fileName || `${analysis.title.toLowerCase().replace(/\s+/g, "_")}.txt`,
      fileType: uploadStage.fileType,
      contentText: analysis.contentText,
      summary: analysis.summary,
      topics: analysis.topics,
      concepts: analysis.concepts,
      keyFacts: analysis.keyFacts,
      createdAt: Date.now()
    };
    db.notes.unshift(newNote);
    saveDB();
    selectedNoteId = newNote.id;
    expandedNoteId = newNote.id;
    quizConfig.noteId = newNote.id;
    uploadStage = { fileName: null, fileType: "PASTE", title: "", text: "" };
    toast("Notes analyzed & saved!");
    render();
  }, 550);
}

function deleteNote(id) {
  db.notes = db.notes.filter(n => n.id !== id);
  saveDB();
  if (selectedNoteId === id) selectedNoteId = db.notes[0]?.id || null;
  if (expandedNoteId === id) expandedNoteId = db.notes[0]?.id || null;
  toast("Note deleted.");
  render();
}

/* 3. Quiz Config */
function openQuizForNote(noteId) {
  quizConfig.noteId = noteId;
  selectedNoteId = noteId;
  navigate("quiz-config");
}

function renderQuizConfig(el, m) {
  const activeId = db.notes.some(n => n.id === quizConfig.noteId) ? quizConfig.noteId : db.notes[0]?.id;
  quizConfig.noteId = activeId;

  el.innerHTML = `
    <div style="max-width:820px;margin:0 auto;" class="stack">
      <div>
        <h2>Smart Quiz Generator</h2>
        <p class="muted small">Customize question count, difficulty, question types, and exam timer.</p>
      </div>

      ${db.notes.length === 0 ? `
        <div class="card" style="text-align:center;padding:38px;">
          <h3>Upload Notes First</h3>
          <p class="muted" style="margin:8px 0 18px;">Add study notes to generate a grounded quiz.</p>
          <button class="btn btn-primary" onclick="navigate('notes')">Upload Study Notes</button>
        </div>
      ` : `
        <div class="card stack" style="gap:16px;">
          <h3>1. Select Study Material</h3>
          <div class="stack" style="gap:8px;">
            ${db.notes.map(n => `
              <div class="note-row" style="${n.id === activeId ? 'border:2px solid var(--primary);background:var(--primary-soft);' : ''}" onclick="quizConfig.noteId='${n.id}';selectedNoteId='${n.id}';render();">
                <div class="icon-badge" style="background:var(--surface);color:var(--primary);font-size:11px;font-weight:800;">${esc(n.fileType)}</div>
                <div class="note-meta">
                  <div class="note-title">${esc(n.title)}</div>
                  <div class="note-sub">${n.topics.length} topics • ${n.concepts.length} definitions</div>
                </div>
                <span class="pill ${n.id === activeId ? 'pill-indigo' : 'pill-blue'}">${n.id === activeId ? "Selected" : "Choose"}</span>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="card stack" style="gap:16px;">
          <div>
            <h3 style="margin-bottom:10px;">2. Number of Questions</h3>
            <div class="chip-row">
              ${[5, 10, 15, 20].map(c => `<button class="chip-btn ${quizConfig.count === c ? 'active' : ''}" onclick="quizConfig.count=${c};render();">${c} Questions</button>`).join("")}
            </div>
          </div>

          <div>
            <h3 style="margin-bottom:10px;">3. Difficulty Level</h3>
            <div class="chip-row">
              ${["Easy", "Medium", "Hard", "Mixed"].map(d => `<button class="chip-btn ${quizConfig.difficulty === d ? 'active' : ''}" onclick="quizConfig.difficulty='${d}';render();">${d}</button>`).join("")}
            </div>
          </div>

          <div>
            <h3 style="margin-bottom:10px;">4. Question Types</h3>
            <div class="chip-row">
              ${[
                ["MCQ", "Multiple Choice"],
                ["TRUE_FALSE", "True or False"],
                ["FILL_BLANK", "Fill in the Blanks"],
                ["SHORT_ANSWER", "Short Answer"]
              ].map(([k, lbl]) => `
                <button class="chip-btn ${quizConfig.types.includes(k) ? 'soft-active' : ''}" onclick="toggleQuizType('${k}')">
                  ${quizConfig.types.includes(k) ? "✓ " : ""}${lbl}
                </button>
              `).join("")}
            </div>
          </div>

          <div>
            <div class="switch-row">
              <div>
                <strong>Countdown Timer</strong>
                <div class="tiny">${Math.floor(quizConfig.count * 45 / 60)}m ${(quizConfig.count * 45) % 60}s exam pacing</div>
              </div>
              <input type="checkbox" style="width:20px;height:20px;accent-color:var(--emerald);" ${quizConfig.enableTimer ? "checked" : ""} onchange="quizConfig.enableTimer=this.checked;render();" />
            </div>
            <div class="switch-row">
              <div>
                <strong>Adaptive Difficulty</strong>
                <div class="tiny">${m.totalAttempted >= 5 ? `Calibrating with your ${m.accuracy}% overall accuracy` : "Activates after 5 attempted questions"}</div>
              </div>
              <input type="checkbox" style="width:20px;height:20px;accent-color:var(--primary);" ${quizConfig.adaptive ? "checked" : ""} onchange="quizConfig.adaptive=this.checked;render();" />
            </div>
          </div>

          <button class="btn btn-primary btn-block" id="start-quiz-btn" style="font-size:16px;min-height:52px;" onclick="startQuiz()">✨ Generate Quiz</button>
        </div>
      `}
    </div>
  `;
}

function toggleQuizType(type) {
  if (quizConfig.types.includes(type)) {
    if (quizConfig.types.length > 1) quizConfig.types = quizConfig.types.filter(t => t !== type);
  } else {
    quizConfig.types.push(type);
  }
  render();
}

function startQuiz() {
  const note = db.notes.find(n => n.id === quizConfig.noteId);
  if (!note) return;
  const btn = document.getElementById("start-quiz-btn");
  btn.disabled = true;
  btn.innerHTML = `<span class="spinner"></span> Crafting quiz from notes…`;

  setTimeout(() => {
    const pool = buildQuestionPool(note);
    const filtered = pool.filter(q => quizConfig.types.includes(q.questionType));
    const source = filtered.length ? filtered : pool;
    const questions = [];
    for (let i = 0; i < quizConfig.count; i++) {
      const b = source[i % source.length];
      const pass = Math.floor(i / source.length);
      questions.push({
        ...b,
        questionId: `q_${Date.now()}_${i}`,
        difficulty: quizConfig.difficulty === "Mixed" ? ["Easy", "Medium", "Hard"][i % 3] : quizConfig.difficulty,
        question: pass === 0 ? b.question : `[Review] ${b.question}`
      });
    }
    const totalSeconds = questions.length * 45;
    activeQuiz = {
      note,
      difficulty: quizConfig.difficulty,
      questions,
      currentIndex: 0,
      answers: {},
      bookmarks: [],
      timerEnabled: quizConfig.enableTimer,
      totalSeconds,
      remainingSeconds: totalSeconds,
      elapsedSeconds: 0,
      submitting: false
    };
    quizFilter = "ALL";
    startQuizTimer();
    navigate("active-quiz");
  }, 550);
}

function startQuizTimer() {
  stopQuizTimer();
  quizTimerHandle = setInterval(() => {
    if (!activeQuiz || activeQuiz.submitting || currentRoute !== "active-quiz") return;
    activeQuiz.elapsedSeconds++;
    if (activeQuiz.timerEnabled) {
      activeQuiz.remainingSeconds = Math.max(0, activeQuiz.remainingSeconds - 1);
      const tEl = document.getElementById("timer-svg-wrap");
      if (tEl) {
        const mins = Math.floor(activeQuiz.remainingSeconds / 60);
        const secs = String(activeQuiz.remainingSeconds % 60).padStart(2, "0");
        const pct = (activeQuiz.remainingSeconds / activeQuiz.totalSeconds) * 100;
        const color = activeQuiz.remainingSeconds <= 20 ? "#ef4444" : activeQuiz.remainingSeconds <= 60 ? "#f59e0b" : "#139a79";
        tEl.innerHTML = svgGauge(pct, color, `${mins}:${secs}`, "", 116, 9);
      }
      if (activeQuiz.remainingSeconds === 0) submitActiveQuiz();
    }
  }, 1000);
}

function stopQuizTimer() {
  clearInterval(quizTimerHandle);
  quizTimerHandle = null;
}

/* 4. Active Quiz (Quizbot 2-column desktop layout) */
function renderActiveQuiz(el) {
  if (!activeQuiz || !activeQuiz.questions.length) {
    navigate("quiz-config");
    return;
  }
  const q = activeQuiz.questions[activeQuiz.currentIndex];
  const answeredCount = Object.values(activeQuiz.answers).filter(v => v && v.trim()).length;
  const pct = Math.round((answeredCount / activeQuiz.questions.length) * 100);
  const selected = activeQuiz.answers[q.questionId] || "";
  const isBm = activeQuiz.bookmarks.includes(q.questionId);
  const mins = Math.floor(activeQuiz.remainingSeconds / 60);
  const secs = String(activeQuiz.remainingSeconds % 60).padStart(2, "0");
  const timerColor = activeQuiz.remainingSeconds <= 20 ? "#ef4444" : activeQuiz.remainingSeconds <= 60 ? "#f59e0b" : "#139a79";

  el.innerHTML = `
    <div class="card quiz-topbar">
      <div class="row-gap" style="flex:1;min-width:260px;">
        <div>
          <div class="tiny">Study Material</div>
          <div style="font-weight:700;font-size:15px;">${esc(activeQuiz.note.title)}</div>
        </div>
        <div style="flex:1;min-width:160px;max-width:300px;margin-left:16px;">
          <div class="row-between tiny" style="margin-bottom:4px;">
            <span>Completed (${answeredCount}/${activeQuiz.questions.length})</span>
            <strong style="color:var(--emerald);">${pct}%</strong>
          </div>
          <div class="progress-track"><div class="progress-fill emerald" style="width:${pct}%"></div></div>
        </div>
      </div>
      <button class="btn btn-emerald" style="border-radius:999px;padding:12px 26px;" onclick="promptSubmitQuiz()">Submit Quiz</button>
    </div>

    <div class="quiz-layout">
      <div class="card">
        <div class="row-between">
          <div class="row-gap">
            <span class="pill" style="background:var(--surface-variant);">Question ${activeQuiz.currentIndex + 1}</span>
            <span class="pill pill-indigo">${esc(q.questionType.replace("_", " "))}</span>
            <span class="pill pill-amber">${esc(q.difficulty)}</span>
          </div>
          <button class="icon-btn" style="${isBm ? 'background:var(--primary);color:#fff;' : ''}" title="Bookmark question" onclick="toggleBookmark('${q.questionId}')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="${isBm ? 'currentColor' : 'none'}" stroke="currentColor" stroke-width="2"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>
          </button>
        </div>

        <div class="quiz-question-text">${esc(q.question)}</div>

        ${(q.questionType === "MCQ" || q.questionType === "TRUE_FALSE") ? `
          <div class="option-list">
            ${q.options.map((opt, idx) => {
              const badge = q.questionType === "TRUE_FALSE" ? (idx === 0 ? "T" : "F") : String.fromCharCode(65 + idx);
              const isSel = selected === opt;
              return `
                <button class="option-btn ${isSel ? 'selected' : ''}" onclick="setQuizAnswer('${q.questionId}', ${JSON.stringify(opt).replaceAll('"', '&quot;')})">
                  <span class="opt-badge">${badge}</span>
                  <span style="flex:1;">${esc(opt)}</span>
                </button>
              `;
            }).join("")}
          </div>
        ` : `
          <textarea class="textarea" id="open-ans-input" placeholder="${q.questionType === 'FILL_BLANK' ? 'Enter the missing word or phrase…' : 'Explain in your own words (simulated semantic grading)…'}">${esc(selected)}</textarea>
          <p class="tiny" style="margin-top:8px;">Exact wording is not required for short answers.</p>
        `}

        <div class="row-between" style="margin-top:24px;flex-wrap:wrap;gap:10px;">
          <div class="row-gap">
            <button class="btn btn-outline" ${activeQuiz.currentIndex === 0 ? "disabled" : ""} onclick="goQuiz(0)">First</button>
            <button class="btn btn-outline" ${activeQuiz.currentIndex === 0 ? "disabled" : ""} onclick="goQuiz(${activeQuiz.currentIndex - 1})">Previous</button>
            <span class="pill pill-indigo" style="padding:10px 16px;">${activeQuiz.currentIndex + 1} / ${activeQuiz.questions.length}</span>
            ${activeQuiz.currentIndex < activeQuiz.questions.length - 1
              ? `<button class="btn btn-primary" onclick="goQuiz(${activeQuiz.currentIndex + 1})">Next →</button>`
              : `<button class="btn btn-emerald" onclick="promptSubmitQuiz()">Finish &amp; Submit</button>`}
          </div>
        </div>
      </div>

      <div class="stack">
        ${activeQuiz.timerEnabled ? `
          <div class="card gauge-wrap">
            <div id="timer-svg-wrap">${svgGauge((activeQuiz.remainingSeconds / activeQuiz.totalSeconds) * 100, timerColor, `${mins}:${secs}`, "", 116, 9)}</div>
            <div class="small muted" style="font-weight:600;">Timer Remaining</div>
          </div>
        ` : `<div class="card" style="text-align:center;"><strong>Untimed Practice</strong><p class="tiny">Take your time reviewing notes.</p></div>`}

        <div class="card stack" style="gap:10px;">
          <button class="btn ${quizFilter === 'BOOKMARKED' ? 'btn-primary' : 'btn-soft'} btn-block" onclick="quizFilter = quizFilter==='BOOKMARKED'?'ALL':'BOOKMARKED';render();">View Bookmarked (${activeQuiz.bookmarks.length})</button>
          <button class="btn ${quizFilter === 'UNANSWERED' ? 'btn-primary' : 'btn-outline'} btn-block" onclick="quizFilter = quizFilter==='UNANSWERED'?'ALL':'UNANSWERED';render();">View Unanswered (${activeQuiz.questions.length - answeredCount})</button>
          <div class="quiz-nav-grid">
            ${activeQuiz.questions.map((item, i) => {
              const ans = !!(activeQuiz.answers[item.questionId] || "").trim();
              const bm = activeQuiz.bookmarks.includes(item.questionId);
              if (quizFilter === "BOOKMARKED" && !bm) return "";
              if (quizFilter === "UNANSWERED" && ans) return "";
              return `<button class="qnum-btn ${i === activeQuiz.currentIndex ? 'current' : ans ? 'answered' : ''} ${bm ? 'bookmarked' : ''}" onclick="goQuiz(${i})">${i + 1}</button>`;
            }).join("")}
          </div>
        </div>
      </div>
    </div>
  `;

  const openEl = document.getElementById("open-ans-input");
  if (openEl) {
    openEl.oninput = e => { activeQuiz.answers[q.questionId] = e.target.value; };
  }
}

function setQuizAnswer(qid, value) {
  activeQuiz.answers[qid] = value;
  render();
}
function toggleBookmark(qid) {
  if (activeQuiz.bookmarks.includes(qid)) activeQuiz.bookmarks = activeQuiz.bookmarks.filter(x => x !== qid);
  else activeQuiz.bookmarks.push(qid);
  render();
}
function goQuiz(idx) {
  activeQuiz.currentIndex = Math.max(0, Math.min(activeQuiz.questions.length - 1, idx));
  render();
}

function promptSubmitQuiz() {
  if (!activeQuiz || activeQuiz.submitting) return;
  const answered = Object.values(activeQuiz.answers).filter(v => v && v.trim()).length;
  document.getElementById("confirm-title").textContent = "Submit Quiz?";
  document.getElementById("confirm-message").textContent = `You have answered ${answered} of ${activeQuiz.questions.length} questions. Submit now to see explanations and analytics?`;
  document.getElementById("confirm-modal").classList.remove("hidden");
  document.getElementById("confirm-ok-btn").onclick = () => {
    document.getElementById("confirm-modal").classList.add("hidden");
    submitActiveQuiz();
  };
}

function normalize(s) {
  return String(s || "").trim().toLowerCase().replace(/[^a-z0-9 ]/g, "").replace(/\s+/g, " ");
}

function submitActiveQuiz() {
  if (!activeQuiz || activeQuiz.submitting) return;
  activeQuiz.submitting = true;
  stopQuizTimer();

  const results = activeQuiz.questions.map(q => {
    const userAns = (activeQuiz.answers[q.questionId] || "").trim();
    if (!userAns) {
      return { question: q, userAnswer: "Not answered", isCorrect: false, mistakeExplanation: "You skipped this question. Review the note excerpt below." };
    }
    const uNorm = normalize(userAns);
    const tNorm = normalize(q.correctAnswer);
    let isCorrect = uNorm === tNorm;
    if (!isCorrect && (q.questionType === "SHORT_ANSWER" || q.questionType === "FILL_BLANK")) {
      const tokens = tNorm.split(" ").filter(t => t.length >= 2);
      const uTokens = uNorm.split(" ");
      const hit = tokens.filter(t => uTokens.some(u => u === t || u.includes(t) || t.includes(u))).length;
      isCorrect = uNorm.includes(tNorm) || (tokens.length > 0 && hit / tokens.length >= 0.45);
    }
    return {
      question: q,
      userAnswer: userAns,
      isCorrect,
      mistakeExplanation: isCorrect
        ? "Great job! Your answer aligns closely with your study notes."
        : `You answered "${userAns}", while your notes support "${q.correctAnswer}".`
    };
  });

  const correctCount = results.filter(r => r.isCorrect).length;
  const attempt = {
    id: "att_" + Date.now(),
    noteId: activeQuiz.note.id,
    noteTitle: activeQuiz.note.title,
    difficulty: activeQuiz.difficulty,
    totalQuestions: results.length,
    correctCount,
    wrongCount: results.length - correctCount,
    accuracyPercent: Math.round((correctCount / results.length) * 100),
    durationSeconds: Math.max(1, activeQuiz.elapsedSeconds),
    results,
    completedAt: Date.now()
  };

  db.attempts.unshift(attempt);
  saveDB();
  currentAttempt = attempt;
  activeQuiz = null;
  navigate("results");
}

function retryWeak(attemptId) {
  const att = db.attempts.find(a => a.id === attemptId);
  if (!att) return;
  const weakQs = att.results.filter(r => !r.isCorrect).map(r => r.question);
  if (!weakQs.length) return;
  const note = db.notes.find(n => n.id === att.noteId) || { id: att.noteId, title: att.noteTitle };
  activeQuiz = {
    note,
    difficulty: "Weak Focus",
    questions: weakQs,
    currentIndex: 0,
    answers: {},
    bookmarks: [],
    timerEnabled: true,
    totalSeconds: weakQs.length * 45,
    remainingSeconds: weakQs.length * 45,
    elapsedSeconds: 0,
    submitting: false
  };
  startQuizTimer();
  navigate("active-quiz");
}

/* 5. Results & Learning Hub (Screenshot 4 layout) */
function renderResults(el) {
  const att = currentAttempt || db.attempts[0];
  if (!att) {
    el.innerHTML = `<div class="card"><p class="muted">Complete a quiz first to view results.</p></div>`;
    return;
  }
  const color = att.accuracyPercent >= 80 ? "#139a79" : att.accuracyPercent >= 50 ? "#f59e0b" : "#ef4444";
  const headline = att.accuracyPercent >= 85 ? "Outstanding Mastery!" : att.accuracyPercent >= 65 ? "Great Progress!" : att.accuracyPercent >= 45 ? "Good Effort!" : "Keep Practicing!";
  const avg = Math.max(1, Math.round(att.durationSeconds / att.totalQuestions));

  el.innerHTML = `
    <div class="results-grid">
      <div class="card" style="display:flex;flex-direction:column;align-items:center;text-align:center;">
        <div class="tiny" style="font-weight:800;letter-spacing:0.08em;margin-bottom:10px;">YOUR SCORE</div>
        ${svgGauge(att.accuracyPercent, color, `${att.accuracyPercent}`, "/ 100", 148, 12)}
        <h2 style="margin-top:12px;">${headline}</h2>
        <p class="tiny" style="margin-top:4px;">${esc(att.noteTitle)} • ${formatDate(att.completedAt)}</p>

        <div class="metric-2x3" style="text-align:left;">
          <div class="metric-tile"><div class="metric-tile-label">QUESTIONS</div><div class="metric-tile-val">${att.totalQuestions}</div></div>
          <div class="metric-tile"><div class="metric-tile-label">TIME</div><div class="metric-tile-val">${att.durationSeconds}s</div></div>
          <div class="metric-tile"><div class="metric-tile-label">CORRECT</div><div class="metric-tile-val" style="color:var(--emerald);">${att.correctCount} ✓</div></div>
          <div class="metric-tile"><div class="metric-tile-label">WRONG</div><div class="metric-tile-val" style="color:var(--coral);">${att.wrongCount} ✗</div></div>
          <div class="metric-tile"><div class="metric-tile-label">ACCURACY</div><div class="metric-tile-val" style="color:${color};">${att.accuracyPercent}%</div></div>
          <div class="metric-tile"><div class="metric-tile-label">AVG / Q</div><div class="metric-tile-val">${avg}s</div></div>
        </div>

        <div class="stack" style="width:100%;gap:8px;">
          ${att.wrongCount > 0 ? `<button class="btn btn-primary btn-block" onclick="retryWeak('${att.id}')">Retry ${att.wrongCount} Weak Questions</button>` : ""}
          <button class="btn btn-soft btn-block" onclick="downloadReport('${att.id}')">Download Questions Report</button>
          <button class="btn btn-outline btn-block" onclick="openQuizForNote('${att.noteId}')">New Quiz From Notes</button>
        </div>
      </div>

      <div class="stack">
        <div class="card">
          <h3>Quizbot Learning Hub</h3>
          <p class="muted small" style="margin-top:4px;">Use these study tools to understand your performance and close weak spots.</p>
          <div class="hub-grid">
            <button class="hub-card" onclick="openRevisionModal('${att.id}')">
              <div class="row-between" style="margin-bottom:10px;"><span class="pill pill-amber">RECOMMENDED</span></div>
              <div style="font-weight:700;margin-bottom:4px;">Smart Revision Sheet</div>
              <p class="tiny">High-impact summary focused strictly on missed topics.</p>
            </button>
            <button class="hub-card" onclick="openExplainModal('${att.noteId}')">
              <div class="row-between" style="margin-bottom:10px;"><span class="pill pill-emerald">RECOMMENDED</span></div>
              <div style="font-weight:700;margin-bottom:4px;">Explain Weak Topic</div>
              <p class="tiny">Beginner-friendly breakdown with memory tips.</p>
            </button>
            <button class="hub-card" onclick="navigate('tutor')">
              <div class="row-between" style="margin-bottom:10px;"><span class="pill pill-blue">POPULAR</span></div>
              <div style="font-weight:700;margin-bottom:4px;">Ask AI Tutor</div>
              <p class="tiny">Interactive Q&amp;A grounded in your uploaded notes.</p>
            </button>
            <button class="hub-card" onclick="navigate('analytics')">
              <div class="row-between" style="margin-bottom:10px;"><span class="pill pill-indigo">POPULAR</span></div>
              <div style="font-weight:700;margin-bottom:4px;">Performance Analytics</div>
              <p class="tiny">See strong &amp; weak topic trends across quizzes.</p>
            </button>
          </div>
        </div>

        <div class="card stack" style="gap:12px;">
          <h3>Answer Review &amp; Explanations</h3>
          ${att.results.map((r, i) => `
            <div class="review-card ${r.isCorrect ? 'ok' : 'bad'}">
              <div class="row-between" style="margin-bottom:8px;">
                <strong>Q${i + 1}. ${esc(r.question.question)}</strong>
                <span class="pill ${r.isCorrect ? 'pill-emerald' : 'pill-coral'}">${r.isCorrect ? "Correct" : "Incorrect"}</span>
              </div>
              <div class="small" style="margin-bottom:6px;">
                <span class="muted">Your answer:</span> <strong>${esc(r.userAnswer)}</strong>
                ${!r.isCorrect ? ` &nbsp;•&nbsp; <span style="color:var(--emerald);">Correct: <strong>${esc(r.question.correctAnswer)}</strong></span>` : ""}
              </div>
              <p class="small muted" style="margin-bottom:6px;">${esc(r.mistakeExplanation)}</p>
              <div class="tiny" style="background:var(--surface-variant);padding:8px 10px;border-radius:9px;">
                From your notes (${esc(r.question.topic)}): "${esc(r.question.sourceReference)}"
              </div>
            </div>
          `).join("")}
        </div>
      </div>
    </div>
  `;
}

function downloadReport(attemptId) {
  const att = db.attempts.find(a => a.id === attemptId);
  if (!att) return;
  const lines = [
    `AI Study Buddy — Quiz Report`,
    `Deck: ${att.noteTitle}`,
    `Score: ${att.correctCount}/${att.totalQuestions} (${att.accuracyPercent}%)`,
    `Duration: ${att.durationSeconds}s`,
    "",
    ...att.results.map((r, i) =>
      `Q${i + 1} [${r.isCorrect ? "CORRECT" : "WRONG"}]: ${r.question.question}\n  Your answer: ${r.userAnswer}\n  Correct: ${r.question.correctAnswer}\n  Explanation: ${r.question.explanation}\n`
    )
  ];
  const blob = new Blob([lines.join("\n")], { type: "text/plain" });
  const a = document.createElement("a");
  a.href = URL.createObjectURL(blob);
  a.download = `study-buddy-report-${Date.now()}.txt`;
  a.click();
  toast("Downloaded report!");
}

/* 6. Analytics */
function renderAnalytics(el, m) {
  el.innerHTML = `
    <div class="stack">
      <div>
        <h2>Learning Analytics</h2>
        <p class="muted small">Calculated directly from your saved quiz attempts in browser local storage.</p>
      </div>

      <div class="kpi-row" style="grid-template-columns:repeat(auto-fit,minmax(190px,1fr));">
        <div class="card"><div class="kpi-label">Total Attempted</div><div class="kpi-value" style="color:var(--primary);">${m.totalAttempted}</div></div>
        <div class="card"><div class="kpi-label">Accuracy</div><div class="kpi-value" style="color:var(--emerald);">${m.accuracy}%</div></div>
        <div class="card"><div class="kpi-label">Correct</div><div class="kpi-value" style="color:var(--emerald);">${m.totalCorrect}</div></div>
        <div class="card"><div class="kpi-label">Incorrect</div><div class="kpi-value" style="color:var(--coral);">${m.totalWrong}</div></div>
      </div>

      <div class="dash-grid" style="margin-top:0;">
        <div class="card stack" style="gap:12px;">
          <h3>Strong Topics (≥ 70%)</h3>
          ${m.strong.length ? m.strong.map(t => `
            <div>
              <div class="row-between small" style="margin-bottom:4px;"><strong>${esc(t.topic)}</strong><span style="color:var(--emerald);">${t.accuracy}% (${t.correct}/${t.attempted})</span></div>
              <div class="progress-track"><div class="progress-fill emerald" style="width:${t.accuracy}%"></div></div>
            </div>
          `).join("") : `<p class="muted small">Keep practicing to build strong topics.</p>`}
        </div>
        <div class="card stack" style="gap:12px;">
          <div class="row-between">
            <h3>Weak Topics (&lt; 70%)</h3>
            <button class="btn btn-soft" style="min-height:36px;padding:6px 12px;" onclick="openRevisionModal()">Revise</button>
          </div>
          ${m.weak.length ? m.weak.map(t => `
            <div>
              <div class="row-between small" style="margin-bottom:4px;"><strong>${esc(t.topic)}</strong><span style="color:var(--coral);">${t.accuracy}% (${t.correct}/${t.attempted})</span></div>
              <div class="progress-track"><div class="progress-fill coral" style="width:${t.accuracy}%"></div></div>
            </div>
          `).join("") : `<p class="muted small">No weak topics detected—great job!</p>`}
        </div>
      </div>

      <div class="card stack" style="gap:10px;">
        <h3>Recent Quiz Attempts</h3>
        ${db.attempts.map(a => `
          <div class="note-row" onclick="currentAttempt=db.attempts.find(x=>x.id==='${a.id}');navigate('results');">
            <div class="note-meta">
              <div class="note-title">${esc(a.noteTitle)}</div>
              <div class="note-sub">${formatDate(a.completedAt)} • ${a.correctCount}/${a.totalQuestions} correct • ${a.difficulty}</div>
            </div>
            <span class="pill ${a.accuracyPercent >= 75 ? 'pill-emerald' : a.accuracyPercent >= 50 ? 'pill-amber' : 'pill-coral'}">${a.accuracyPercent}%</span>
          </div>
        `).join("")}
      </div>
    </div>
  `;
}

/* 7. AI Tutor */
function renderTutor(el) {
  const note = db.notes.find(n => n.id === selectedNoteId) || db.notes[0];
  if (note) selectedNoteId = note.id;

  el.innerHTML = `
    <div class="card chat-shell" style="padding:0;overflow:hidden;">
      <div style="padding:16px 20px;border-bottom:1px solid var(--outline);display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:12px;">
        <div>
          <h3>AI Study Tutor</h3>
          <p class="tiny" style="color:var(--emerald);font-weight:600;">${note ? `Using: ${esc(note.title)}` : "Add notes first"}</p>
        </div>
        <div class="chip-row">
          ${db.notes.map(n => `<button class="chip-btn ${note?.id === n.id ? 'soft-active' : ''}" style="min-height:36px;padding:6px 12px;font-size:12.5px;" onclick="selectedNoteId='${n.id}';tutorMessages=[];render();">${esc(n.title.split(":")[0])}</button>`).join("")}
        </div>
      </div>

      <div class="chat-messages" id="chat-messages">
        ${tutorMessages.length === 0 ? `
          <div style="padding:18px 4px;">
            <p class="muted small" style="margin-bottom:12px;">Try asking a question grounded strictly in your selected notes:</p>
            <div class="stack" style="gap:8px;max-width:520px;">
              <button class="note-row" style="text-align:left;" onclick="sendTutor('Summarize the key definitions in simple words')">Summarize the key definitions in simple words</button>
              <button class="note-row" style="text-align:left;" onclick="sendTutor('Give me 3 memory tips to remember these notes')">Give me 3 memory tips to remember these notes</button>
              <button class="note-row" style="text-align:left;" onclick="sendTutor('Quiz me with a quick verbal check')">Quiz me with a quick verbal check</button>
            </div>
          </div>
        ` : tutorMessages.map(m => `<div class="bubble ${m.isUser ? 'user' : 'ai'}">${esc(m.text)}</div>`).join("")}
      </div>

      <form class="chat-composer" onsubmit="event.preventDefault();const inp=document.getElementById('tutor-inp');sendTutor(inp.value);inp.value='';">
        <input class="input" id="tutor-inp" placeholder="Ask anything strictly from your notes…" ${tutorBusy ? "disabled" : ""} />
        <button class="btn btn-primary" type="submit" ${tutorBusy ? "disabled" : ""}>Send</button>
      </form>
    </div>
  `;
  const box = document.getElementById("chat-messages");
  if (box) box.scrollTop = box.scrollHeight;
}

function sendTutor(raw) {
  const q = String(raw || "").trim();
  const note = db.notes.find(n => n.id === selectedNoteId) || db.notes[0];
  if (!q || !note || tutorBusy) return;
  tutorMessages.push({ isUser: true, text: q });
  const aiMsg = { isUser: false, text: "…" };
  tutorMessages.push(aiMsg);
  tutorBusy = true;
  render();

  const lower = q.toLowerCase();
  let reply = "";
  if (lower.includes("summar") || lower.includes("definition")) {
    reply = `Based on "${note.title}":\n\n${note.summary}\n\nKey definitions:\n` +
      note.concepts.map(c => `• ${c.term}: ${c.definition}`).join("\n");
  } else if (lower.includes("memory") || lower.includes("tip")) {
    reply = `3 quick memory tips for "${note.title}":\n\n` +
      note.keyFacts.slice(0, 3).map((f, i) => `${i + 1}. ${f}`).join("\n") +
      `\n\nTry a 5-question mixed quiz right after reviewing these!`;
  } else if (lower.includes("quiz") || lower.includes("verbal")) {
    reply = `Quick verbal check (${note.topics[0] || note.title}):\n\nExplain this fact from your notes in your own words:\n"${note.keyFacts[0] || note.summary}"`;
  } else {
    const match = note.concepts.find(c => lower.includes(c.term.toLowerCase().split(" ")[0]));
    reply = match
      ? `From "${note.title}":\n\n${match.term} — ${match.definition}\n\nRelated topics: ${note.topics.join(", ")}.`
      : `Here's what your notes on "${note.title}" cover:\n\n${note.summary}\n\nAvailable topics: ${note.topics.join(", ")}.`;
  }

  streamInto(reply, chunk => { aiMsg.text = chunk; renderTutorText(); }, () => { tutorBusy = false; render(); });
}

function renderTutorText() {
  const nodes = document.querySelectorAll("#chat-messages .bubble.ai");
  const last = nodes[nodes.length - 1];
  if (last && tutorMessages.length) {
    last.textContent = tutorMessages[tutorMessages.length - 1].text;
    const box = document.getElementById("chat-messages");
    if (box) box.scrollTop = box.scrollHeight;
  }
}

function streamInto(fullText, onChunk, onDone) {
  const words = fullText.split(" ");
  let i = 0;
  const iv = setInterval(() => {
    i = Math.min(words.length, i + 4);
    onChunk(words.slice(0, i).join(" "));
    if (i >= words.length) {
      clearInterval(iv);
      if (onDone) onDone();
    }
  }, 32);
}

/* Modals */
function openAssistantModal(title, topic, content) {
  document.getElementById("modal-title").textContent = title;
  document.getElementById("modal-topic").textContent = topic;
  document.getElementById("modal-body").textContent = "";
  document.getElementById("assistant-modal").classList.remove("hidden");
  streamInto(content, txt => { document.getElementById("modal-body").textContent = txt; });
}

function openExplainModal(noteId) {
  const note = db.notes.find(n => n.id === noteId) || db.notes[0];
  if (!note) { toast("Upload notes first."); return; }
  const topic = note.topics[0] || note.title;
  const c = note.concepts[0];
  const text = `1. Simple Meaning\n${c ? `${c.term}: ${c.definition}` : note.summary}\n\n2. Key Points From Your Notes\n${note.keyFacts.map(f => "• " + f).join("\n")}\n\n3. Quick Memory Tip\nTry explaining "${topic}" out loud in one sentence, then test yourself in Quiz Gen.`;
  openAssistantModal("Explain Simply (Simulation)", `${note.title} — ${topic}`, text);
}

function openRevisionModal(attemptId) {
  const att = db.attempts.find(a => a.id === attemptId) || currentAttempt || db.attempts[0];
  const note = db.notes.find(n => n.id === att?.noteId) || db.notes[0];
  if (!note) { toast("Upload notes first."); return; }
  const missed = att ? att.results.filter(r => !r.isCorrect) : [];
  const text = `Smart Revision Sheet — ${note.title}\n\n` +
    (missed.length
      ? `Focus on Missed Questions:\n` + missed.map(m => `• [${m.question.topic}] Correct: ${m.question.correctAnswer}\n  Why: ${m.question.explanation}`).join("\n") + "\n\n"
      : "") +
    `Core Facts:\n${note.keyFacts.map(f => "• " + f).join("\n")}\n\nNext step: Retry your weak questions to lock these concepts in.`;
  openAssistantModal("Smart Revision Summary", note.title, text);
}

/* Wire Global Listeners */
document.querySelectorAll(".nav-item").forEach(btn => {
  btn.onclick = () => navigate(btn.dataset.route);
});
document.getElementById("sidebar-new-notes").onclick = () => navigate("notes");
document.getElementById("mobile-menu-btn").onclick = () => {
  document.getElementById("sidebar").classList.toggle("open");
};
document.getElementById("reset-demo-btn").onclick = () => {
  db = createSeedState();
  saveDB();
  selectedNoteId = db.notes[0].id;
  expandedNoteId = db.notes[0].id;
  currentAttempt = db.attempts[0];
  tutorMessages = [];
  toast("Sample prototype data restored!");
  render();
};
document.getElementById("modal-close-btn").onclick = () => document.getElementById("assistant-modal").classList.add("hidden");
document.getElementById("modal-done-btn").onclick = () => document.getElementById("assistant-modal").classList.add("hidden");
document.getElementById("confirm-cancel-btn").onclick = () => document.getElementById("confirm-modal").classList.add("hidden");

// Initial boot
render();
