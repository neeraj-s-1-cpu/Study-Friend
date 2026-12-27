/* AI Study Buddy — PC Web Prototype & Simulation Engine
 * Supports REAL extraction for PDF (via PDF.js + local stream fallback),
 * DOCX (native browser ZIP + word/document.xml parser), TXT/MD/CSV, and pasted text.
 * Dynamically generates grounded quizzes, evaluations, explanations, and tutor replies
 * strictly from the content of whichever file or note is selected.
 */

const STORAGE_KEY = "ai_study_buddy_pc_proto_v2";
const PDFJS_CDN = "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js";
const PDFJS_WORKER_CDN = "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js";

const STOP_WORDS = new Set([
  "the","and","for","that","this","with","from","are","was","were","have","has","had","not",
  "but","what","all","can","will","just","should","now","also","into","than","then","them",
  "they","their","there","these","those","been","being","its","such","only","very","more",
  "most","some","many","each","both","about","after","before","between","through","during",
  "while","where","when","which","who","whom","whose","because","could","would","shall",
  "might","may","must","does","did","done","using","used","uses","make","makes","made",
  "called","known","like","over","under","other","another","same","different","within",
  "without","across","along","around","toward","towards","well","even","here","one","two",
  "three","first","second","third","how","why","our","your","his","her","out","off","per",
  "via","etc","page","notes","chapter","section","figure","table"
]);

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
      topics: ["Mitosis", "Meiosis", "Crossing Over", "Interphase", "Cytokinesis"],
      concepts: [
        { term: "Mitosis", definition: "Mitosis produces two genetically identical diploid daughter cells used for growth and tissue repair." },
        { term: "Meiosis", definition: "Meiosis consists of two successive divisions producing four genetically unique haploid gametes." },
        { term: "Crossing Over", definition: "Crossing over occurs during Prophase I of meiosis and increases genetic variation." },
        { term: "Metaphase Plate", definition: "During Metaphase, chromosomes align along the cell's equator called the metaphase plate." },
        { term: "Interphase", definition: "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)." }
      ],
      keyFacts: [
        "The phases of mitosis follow the order Prophase, Metaphase, Anaphase, and Telophase (PMAT).",
        "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation).",
        "During Anaphase, sister chromatids are pulled apart toward opposite poles by spindle fibers.",
        "Cytokinesis divides the cytoplasm to complete cell separation."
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
      topics: ["Integration by Parts", "U-Substitution", "Fundamental Theorem", "Power Rule", "LIATE"],
      concepts: [
        { term: "Integration", definition: "Integration is the inverse process of differentiation and computes accumulation or signed area under a curve." },
        { term: "U-substitution", definition: "U-substitution reverses the Chain Rule by replacing a composite inner function with a variable u." },
        { term: "Integration by Parts", definition: "Integration by Parts reverses the Product Rule using integral(u dv) = uv - integral(v du)." },
        { term: "LIATE", definition: "LIATE orders choices for u: Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential." }
      ],
      keyFacts: [
        "The Power Rule for integration states that integral x^n dx = x^(n+1)/(n+1) + C for n != -1.",
        "When n = -1, the integral of 1/x dx equals ln|x| + C.",
        "The Fundamental Theorem of Calculus evaluates the integral of f'(x) from a to b as f(b) - f(a)."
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
      topics: ["Humanism", "Patronage", "Linear Perspective", "Sfumato", "Printing Press"],
      concepts: [
        { term: "Humanism", definition: "Humanism shifted intellectual focus toward classical Greek and Roman texts and individual human potential." },
        { term: "Patronage", definition: "Wealthy banking families like the Medici sponsored painters, sculptors, and architects through patronage." },
        { term: "Linear Perspective", definition: "Filippo Brunelleschi pioneered linear perspective, creating realistic depth using a vanishing point." },
        { term: "Sfumato", definition: "Leonardo da Vinci mastered sfumato, a soft smoky blending technique seen in the Mona Lisa." }
      ],
      keyFacts: [
        "The Renaissance began in northern Italian city-states such as Florence during the late 14th century.",
        "The printing press, introduced by Johannes Gutenberg around 1440, accelerated the spread of Renaissance ideas.",
        "Michelangelo sculpted David and painted the ceiling frescoes of the Sistine Chapel in Vatican City."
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
        { question: { questionId: "sb1", topic: "Mitosis", difficulty: "Easy", questionType: "MCQ", question: "During which phase of mitosis do chromosomes align at the cell's equator?", options: ["Prophase","Metaphase","Anaphase","Telophase"], correctAnswer: "Metaphase", explanation: "During Metaphase, chromosomes line up cleanly along the metaphase plate.", sourceReference: "During Metaphase, chromosomes align along the cell's equator called the metaphase plate." }, userAnswer: "Metaphase", isCorrect: true, mistakeExplanation: "Spot on!" },
        { question: { questionId: "sb2", topic: "Meiosis", difficulty: "Medium", questionType: "TRUE_FALSE", question: "Meiosis produces two genetically identical diploid daughter cells.", options: ["True","False"], correctAnswer: "False", explanation: "Mitosis produces two identical diploid cells; meiosis yields four unique haploid gametes.", sourceReference: "Meiosis consists of two successive divisions producing four genetically unique haploid gametes." }, userAnswer: "False", isCorrect: true, mistakeExplanation: "Correct!" },
        { question: { questionId: "sb3", topic: "Interphase", difficulty: "Easy", questionType: "FILL_BLANK", question: "DNA replication occurs during the ____ phase of Interphase.", options: [], correctAnswer: "S", explanation: "S stands for DNA synthesis.", sourceReference: "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)." }, userAnswer: "S", isCorrect: true, mistakeExplanation: "Exact match!" },
        { question: { questionId: "sb4", topic: "Mitosis", difficulty: "Medium", questionType: "MCQ", question: "Which phase pulls sister chromatids toward opposite poles?", options: ["Prophase","Metaphase","Anaphase","Cytokinesis"], correctAnswer: "Anaphase", explanation: "Spindle fibers shorten during Anaphase.", sourceReference: "During Anaphase, sister chromatids are pulled apart toward opposite poles by spindle fibers." }, userAnswer: "Anaphase", isCorrect: true, mistakeExplanation: "Correct!" },
        { question: { questionId: "sb5", topic: "Crossing Over", difficulty: "Hard", questionType: "SHORT_ANSWER", question: "What event in Prophase I of meiosis increases genetic variation?", options: [], correctAnswer: "Crossing over", explanation: "Crossing over exchanges DNA segments between homologous chromosomes.", sourceReference: "Crossing over occurs during Prophase I of meiosis and increases genetic variation." }, userAnswer: "Spindle fibers", isCorrect: false, mistakeExplanation: "Spindle fibers move chromosomes; crossing over creates variation." }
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
let uploadStatus = null; // { kind: "loading"|"error"|"success", message: string }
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
  toast._t = setTimeout(() => el.classList.add("hidden"), 2800);
}

function formatDate(ts) {
  return new Date(ts).toLocaleDateString(undefined, { month: "short", day: "numeric" });
}

function normalize(s) {
  return String(s || "").trim().toLowerCase().replace(/[^a-z0-9 ]/g, "").replace(/\s+/g, " ");
}

function escapeRegex(s) {
  return String(s).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

function cleanText(raw) {
  return String(raw || "")
    .replace(/\r\n/g, "\n")
    .replace(/[\t ]+/g, " ")
    .replace(/\n{3,}/g, "\n\n")
    .trim();
}

function splitSentences(text) {
  return cleanText(text)
    .split(/(?<=[.!?])\s+|\n+/)
    .map(s => s.trim().replace(/^[•\-*]\s*/, ""))
    .filter(s => s.length >= 18 && (s.match(/[A-Za-z]/g) || []).length >= 10)
    .filter((s, idx, arr) => arr.indexOf(s) === idx);
}

/* ===========================
   REAL FILE EXTRACTION (PDF + DOCX + TXT/MD/CSV)
   =========================== */

let pdfjsPromise = null;
function loadPdfJs() {
  if (window.pdfjsLib) return Promise.resolve(window.pdfjsLib);
  if (pdfjsPromise) return pdfjsPromise;
  pdfjsPromise = new Promise((resolve, reject) => {
    const s = document.createElement("script");
    s.src = PDFJS_CDN;
    s.onload = () => {
      if (window.pdfjsLib) {
        window.pdfjsLib.GlobalWorkerOptions.workerSrc = PDFJS_WORKER_CDN;
        resolve(window.pdfjsLib);
      } else {
        reject(new Error("PDF.js failed to initialize"));
      }
    };
    s.onerror = () => reject(new Error("Could not load PDF reader library."));
    document.head.appendChild(s);
  });
  return pdfjsPromise;
}

async function extractPdfFromBuffer(arrayBuffer) {
  // Primary: real PDF.js extraction across every page
  try {
    const pdfjs = await loadPdfJs();
    const doc = await pdfjs.getDocument({ data: arrayBuffer }).promise;
    const pages = [];
    for (let p = 1; p <= Math.min(doc.numPages, 60); p++) {
      const page = await doc.getPage(p);
      const tc = await page.getTextContent();
      const line = tc.items.map(item => item.str).join(" ").replace(/\s{2,}/g, " ").trim();
      if (line) pages.push(line);
    }
    const text = cleanText(pages.join("\n\n"));
    if (text.length >= 25) return text;
  } catch (err) {
    console.warn("PDF.js extraction failed, trying local stream fallback:", err);
  }

  // Fallback: pure-JS PDF BT/ET literal text stream parser (works offline for uncompressed PDFs)
  try {
    const bytes = new Uint8Array(arrayBuffer);
    const latin = new TextDecoder("latin1").decode(bytes);
    const parts = [];
    const regex = /stream\r?\n([\s\S]*?)\r?\nendstream/g;
    let m;
    while ((m = regex.exec(latin)) !== null) {
      const chunk = m[1];
      if (chunk.includes("BT") && chunk.includes("ET")) {
        const strRx = /\(([^()\\]*(?:\\.[^()\\]*)*)\)/g;
        let sm;
        while ((sm = strRx.exec(chunk)) !== null) {
          const val = sm[1]
            .replace(/\\n/g, "\n").replace(/\\r/g, " ").replace(/\\t/g, " ")
            .replace(/\\\(/g, "(").replace(/\\\)/g, ")").replace(/\\\\/g, "\\");
          if (/[A-Za-z0-9]/.test(val)) parts.push(val);
        }
      }
    }
    const out = cleanText(parts.join(" "));
    if (out.length >= 25) return out;
  } catch {}

  throw new Error("Could not read selectable text from this PDF. If it is a scanned image PDF or password-protected, please copy/paste the text into the editor below.");
}

async function inflateRawBytes(compressedBytes) {
  if (typeof DecompressionStream === "undefined") {
    throw new Error("Your browser does not support built-in DOCX decompression. Please save as .txt or paste your notes.");
  }
  const ds = new DecompressionStream("deflate-raw");
  const writer = ds.writable.getWriter();
  writer.write(compressedBytes);
  writer.close();
  const res = new Response(ds.readable);
  return new Uint8Array(await res.arrayBuffer());
}

async function extractDocxFromBuffer(arrayBuffer) {
  const bytes = new Uint8Array(arrayBuffer);
  const view = new DataView(arrayBuffer);
  let pos = 0;

  // Walk ZIP local file headers to find word/document.xml
  while (pos + 30 < bytes.length) {
    const sig = view.getUint32(pos, true);
    if (sig !== 0x04034b50) break; // End of local file headers
    const flags = view.getUint16(pos + 6, true);
    const method = view.getUint16(pos + 8, true);
    const compSize = view.getUint32(pos + 18, true);
    const nameLen = view.getUint16(pos + 26, true);
    const extraLen = view.getUint16(pos + 28, true);
    const nameBytes = bytes.slice(pos + 30, pos + 30 + nameLen);
    const entryName = new TextDecoder("utf-8").decode(nameBytes);
    const dataStart = pos + 30 + nameLen + extraLen;

    // Handle streaming data descriptor if bit 3 set & compSize == 0
    let entryCompSize = compSize;
    if ((flags & 0x08) && compSize === 0) {
      // Search for next local header signature or central directory signature
      let scan = dataStart;
      while (scan + 4 < bytes.length) {
        const s = view.getUint32(scan, true);
        if (s === 0x04034b50 || s === 0x02014b50) break;
        if (s === 0x08074b50) { entryCompSize = scan - dataStart; scan += 16; break; }
        scan++;
      }
      if (entryCompSize === 0) entryCompSize = scan - dataStart;
    }

    if (entryName.toLowerCase() === "word/document.xml") {
      const slice = bytes.slice(dataStart, dataStart + entryCompSize);
      const xmlBytes = method === 0 ? slice : method === 8 ? await inflateRawBytes(slice) : null;
      if (!xmlBytes) throw new Error("Unsupported DOCX compression method.");
      const xmlStr = new TextDecoder("utf-8").decode(xmlBytes);
      const xmlDoc = new DOMParser().parseFromString(xmlStr, "application/xml");
      const paragraphs = xmlDoc.getElementsByTagName("w:p");
      const lines = [];
      for (let i = 0; i < paragraphs.length; i++) {
        const texts = paragraphs[i].getElementsByTagName("w:t");
        let line = "";
        for (let j = 0; j < texts.length; j++) line += texts[j].textContent || "";
        if (line.trim()) lines.push(line.trim());
      }
      const result = cleanText(lines.join("\n"));
      if (!result) throw new Error("No readable text found inside this DOCX file.");
      return result;
    }
    pos = dataStart + entryCompSize;
    if (flags & 0x08 && view.getUint32(pos, true) === 0x08074b50) pos += 16;
  }

  // Fallback via Central Directory lookup (more reliable for Word-exported files using data descriptors)
  const eocdOffset = findEocdOffset(bytes, view);
  if (eocdOffset >= 0) {
    const cdOffset = view.getUint32(eocdOffset + 16, true);
    const totalEntries = view.getUint16(eocdOffset + 10, true);
    let cp = cdOffset;
    for (let i = 0; i < totalEntries && cp + 46 <= bytes.length; i++) {
      if (view.getUint32(cp, true) !== 0x02014b50) break;
      const method = view.getUint16(cp + 10, true);
      const compSize = view.getUint32(cp + 20, true);
      const nameLen = view.getUint16(cp + 28, true);
      const extraLen = view.getUint16(cp + 30, true);
      const commentLen = view.getUint16(cp + 32, true);
      const localOffset = view.getUint32(cp + 42, true);
      const entryName = new TextDecoder("utf-8").decode(bytes.slice(cp + 46, cp + 46 + nameLen));
      if (entryName.toLowerCase() === "word/document.xml") {
        const lnLen = view.getUint16(localOffset + 26, true);
        const leLen = view.getUint16(localOffset + 28, true);
        const ds = localOffset + 30 + lnLen + leLen;
        const slice = bytes.slice(ds, ds + compSize);
        const xmlBytes = method === 0 ? slice : await inflateRawBytes(slice);
        const xmlStr = new TextDecoder("utf-8").decode(xmlBytes);
        const xmlDoc = new DOMParser().parseFromString(xmlStr, "application/xml");
        const paragraphs = xmlDoc.getElementsByTagName("w:p");
        const lines = [];
        for (let p = 0; p < paragraphs.length; p++) {
          const texts = paragraphs[p].getElementsByTagName("w:t");
          let line = "";
          for (let j = 0; j < texts.length; j++) line += texts[j].textContent || "";
          if (line.trim()) lines.push(line.trim());
        }
        const out = cleanText(lines.join("\n"));
        if (out) return out;
      }
      cp += 46 + nameLen + extraLen + commentLen;
    }
  }

  throw new Error("Could not find document text inside this DOCX archive.");
}

function findEocdOffset(bytes, view) {
  const start = Math.max(0, bytes.length - 65558);
  for (let i = bytes.length - 22; i >= start; i--) {
    if (view.getUint32(i, true) === 0x06054b50) return i;
  }
  return -1;
}

async function handlePickedFile(file) {
  if (file.size > 15 * 1024 * 1024) {
    uploadStatus = { kind: "error", message: "File exceeds the 15 MB limit. Please upload a smaller file." };
    render();
    return;
  }
  const ext = (file.name.split(".").pop() || "").toLowerCase();
  const baseTitle = file.name.replace(/\.[^.]+$/, "").replace(/[_-]+/g, " ").trim() || "Uploaded Notes";
  uploadStage.fileName = file.name;
  uploadStage.title = baseTitle;
  uploadStage.fileType = ext === "pdf" ? "PDF" : ext === "docx" ? "DOCX" : "TXT";
  uploadStatus = { kind: "loading", message: `Extracting real text from "${file.name}"…` };
  render();

  try {
    let extracted = "";
    if (ext === "pdf") {
      const buf = await file.arrayBuffer();
      extracted = await extractPdfFromBuffer(buf);
    } else if (ext === "docx") {
      const buf = await file.arrayBuffer();
      extracted = await extractDocxFromBuffer(buf);
    } else if (["txt", "md", "csv", "log", "json"].includes(ext) || file.type.startsWith("text/")) {
      extracted = cleanText(await file.text());
    } else {
      throw new Error(`Unsupported file format (.${ext || "unknown"}). Please upload PDF, TXT, MD, CSV, or DOCX.`);
    }

    if (extracted.length < 20) {
      throw new Error(`"${file.name}" did not contain enough readable text to analyze.`);
    }

    uploadStage.text = extracted;
    uploadStatus = { kind: "success", message: `Extracted ${extracted.length.toLocaleString()} characters from "${file.name}". Review below and click Analyze & Save!` };
    toast(`Loaded real text from ${file.name}`);
  } catch (err) {
    uploadStage.text = "";
    uploadStatus = { kind: "error", message: err.message || "Failed to read the uploaded file." };
  }
  render();
}

/* ===========================
   REAL NLP ANALYSIS & DYNAMIC QUIZ GENERATOR (Works on ANY Uploaded File!)
   =========================== */

function extractTopKeywords(text, limit = 20) {
  const freq = {};
  const proper = {};
  const matches = text.match(/\b[A-Za-z0-9][A-Za-z0-9\-]{2,}\b/g) || [];
  for (const raw of matches) {
    const low = raw.toLowerCase();
    if (STOP_WORDS.has(low) || raw.length < 3 || (/^\d+$/.test(raw) && raw.length < 4)) continue;
    const boost = /\d/.test(raw) ? 3 : (raw === raw.toUpperCase() && raw.length <= 6 ? 3 : /^[A-Z]/.test(raw) ? 2 : 1);
    freq[low] = (freq[low] || 0) + boost;
    if (!proper[low] || /^[A-Z]/.test(raw)) proper[low] = raw;
  }
  return Object.entries(freq)
    .sort((a, b) => b[1] - a[1])
    .slice(0, limit)
    .map(([k]) => proper[k] || k);
}

function extractDefinitions(sentences) {
  const defs = [];
  const p1 = /^([A-Za-z][A-Za-z0-9\s\-/()]{2,38})\s+(?:is|are|refers to|means|represents|describes)\s+(.{14,})$/i;
  const p2 = /^([A-Za-z][A-Za-z0-9\s\-/()]{2,36}):\s+(.{14,})$/;
  const badStart = new Set(["this","that","it","there","here","these","those","he","she","we","they","which","when"]);
  for (const s of sentences) {
    const m = s.match(p1) || s.match(p2);
    if (!m) continue;
    const term = m[1].trim();
    if (badStart.has(term.split(" ")[0].toLowerCase())) continue;
    if (!defs.some(d => d.term.toLowerCase() === term.toLowerCase())) {
      defs.push({ term, definition: s });
    }
  }
  return defs;
}

function pickKeyTerm(sentence, keywords) {
  const num = sentence.match(/\b\d{4}\b|\b\d+(?:\.\d+)?%\b/);
  if (num) return num[0];
  for (const kw of keywords) {
    const rx = new RegExp(`\\b${escapeRegex(kw)}\\b`, "i");
    const found = sentence.match(rx);
    if (found) return found[0];
  }
  const longWords = (sentence.match(/\b[A-Za-z]{6,}\b/g) || []).filter(w => !STOP_WORDS.has(w.toLowerCase()));
  return longWords[0] || null;
}

function analyzeNotesLocal(rawText, suggestedTitle) {
  const clean = cleanText(rawText);
  const sentences = splitSentences(clean);
  const keywords = extractTopKeywords(clean, 16);
  const definitions = extractDefinitions(sentences);

  const concepts = definitions.length ? definitions.slice(0, 10) : sentences.slice(0, 8).map(s => {
    const kw = pickKeyTerm(s, keywords);
    return kw ? { term: kw.charAt(0).toUpperCase() + kw.slice(1), definition: s } : null;
  }).filter(Boolean);

  const topics = [];
  for (const item of [...concepts.map(c => c.term), ...keywords.map(k => k.charAt(0).toUpperCase() + k.slice(1))]) {
    if (item.length >= 3 && item.length <= 34 && !topics.some(t => t.toLowerCase() === item.toLowerCase())) {
      topics.push(item);
    }
    if (topics.length >= 6) break;
  }

  const scored = sentences.map(s => ({
    s,
    score: keywords.slice(0, 10).filter(k => s.toLowerCase().includes(k.toLowerCase())).length + (/\d/.test(s) ? 2 : 0)
  })).sort((a, b) => b.score - a.score);

  return {
    title: suggestedTitle || (topics[0] ? `Notes: ${topics[0]}` : "Uploaded Study Notes"),
    contentText: clean,
    summary: scored.slice(0, 2).map(x => x.s).join(" ") || clean.slice(0, 220),
    topics: topics.length ? topics : ["Core Concepts"],
    concepts,
    keyFacts: scored.slice(0, 8).map(x => x.s)
  };
}

function pickDistractors(answer, bank, count = 3) {
  const ansLow = answer.toLowerCase();
  const candidates = bank
    .filter(x => {
      const l = x.toLowerCase();
      return l !== ansLow && !l.includes(ansLow) && !ansLow.includes(l) && l.length >= 2;
    })
    .sort(() => Math.random() - 0.5)
    .slice(0, count);
  const fallbacks = ["Unrelated factor", "Opposite process", "External assumption", "Secondary condition"];
  let idx = 0;
  while (candidates.length < count && idx < fallbacks.length) {
    const fb = fallbacks[idx++];
    if (fb.toLowerCase() !== ansLow && !candidates.includes(fb)) candidates.push(fb);
  }
  return candidates.slice(0, count);
}

function extractDefBody(sentence, term) {
  const idx = sentence.toLowerCase().indexOf(term.toLowerCase());
  if (idx >= 0) {
    const after = sentence.slice(idx + term.length)
      .replace(/^[\s:–-]+/, "")
      .replace(/^(is|are|refers to|means|represents|describes)\s+/i, "")
      .trim();
    if (after.length >= 10) return after;
  }
  return sentence;
}

function buildQuestionPool(note) {
  const clean = cleanText(note.contentText);
  const sentences = splitSentences(clean);
  const keywords = extractTopKeywords(clean, 24);
  const definitions = extractDefinitions(sentences);
  const usedDefs = definitions.length ? definitions : (note.concepts || []);
  const topicPool = note.topics?.length ? note.topics : keywords.slice(0, 4);
  const bank = [...new Set([...usedDefs.map(d => d.term), ...keywords.map(k => k.charAt(0).toUpperCase() + k.slice(1))])];

  const pool = [];
  usedDefs.forEach((d, idx) => {
    const topic = topicPool[idx % topicPool.length] || note.title;
    const body = extractDefBody(d.definition, d.term);
    const distractors = pickDistractors(d.term, bank, 3);
    if (distractors.length === 3 && body.length >= 12) {
      pool.push({
        topic, questionType: "MCQ",
        question: `According to your notes, which term matches: "${body.slice(0, 125)}"?`,
        options: [d.term, ...distractors].sort(() => Math.random() - 0.5),
        correctAnswer: d.term,
        explanation: d.definition,
        sourceReference: d.definition
      });
    }
    const blanked = d.definition.replace(new RegExp(`\\b${escapeRegex(d.term)}\\b`, "i"), "____");
    if (blanked !== d.definition) {
      pool.push({
        topic, questionType: "FILL_BLANK",
        question: blanked, options: [],
        correctAnswer: d.term, explanation: d.definition, sourceReference: d.definition
      });
    }
    if (body.length >= 12) {
      pool.push({
        topic, questionType: "SHORT_ANSWER",
        question: `Based on your notes, briefly explain "${d.term}".`,
        options: [], correctAnswer: body, explanation: d.definition, sourceReference: d.definition
      });
    }
  });

  sentences.filter(s => s.length >= 30 && s.length <= 220).slice(0, 26).forEach((s, idx) => {
    const topic = topicPool[idx % topicPool.length] || note.title;
    const kw = pickKeyTerm(s, keywords);
    if (!kw) return;
    const rx = new RegExp(`\\b${escapeRegex(kw)}\\b`, "i");
    const blanked = s.replace(rx, "____");
    if (blanked !== s) {
      const distractors = pickDistractors(kw, bank, 3);
      pool.push({
        topic, questionType: "MCQ",
        question: `Complete this statement from your notes: ${blanked}`,
        options: [kw, ...distractors].sort(() => Math.random() - 0.5),
        correctAnswer: kw, explanation: `Your notes state: "${s}"`, sourceReference: s
      });
      pool.push({
        topic, questionType: "FILL_BLANK",
        question: blanked, options: [],
        correctAnswer: kw, explanation: s, sourceReference: s
      });
    }
    const makeFalse = idx % 2 === 1;
    const swap = makeFalse ? pickDistractors(kw, bank, 1)[0] : null;
    if (makeFalse && swap && blanked !== s) {
      pool.push({
        topic, questionType: "TRUE_FALSE",
        question: `True or False: ${s.replace(rx, swap)}`,
        options: ["True", "False"],
        correctAnswer: "False",
        explanation: `False — your notes state "${kw}", not "${swap}".`,
        sourceReference: s
      });
    } else {
      pool.push({
        topic, questionType: "TRUE_FALSE",
        question: `True or False: ${s}`,
        options: ["True", "False"],
        correctAnswer: "True",
        explanation: "True — this matches your uploaded study material.",
        sourceReference: s
      });
    }
  });

  const seen = new Set();
  return pool.filter(q => {
    const key = normalize(q.question);
    if (seen.has(key)) return false;
    seen.add(key);
    return true;
  });
}

/* ===========================
   METRICS & NAVIGATION
   =========================== */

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
  const topics = Object.values(topicMap).map(t => ({ ...t, accuracy: Math.round((t.correct / t.attempted) * 100) }));
  const strong = topics.filter(t => t.accuracy >= 70).sort((a, b) => b.accuracy - a.accuracy);
  const weak = topics.filter(t => t.accuracy < 70).sort((a, b) => a.accuracy - b.accuracy);

  const daySet = new Set([...db.attempts.map(a => a.completedAt), ...db.notes.map(n => n.createdAt)].map(ts => new Date(ts).toISOString().slice(0, 10)));
  let streak = 0;
  const cursor = new Date();
  if (!daySet.has(cursor.toISOString().slice(0, 10))) cursor.setDate(cursor.getDate() - 1);
  while (daySet.has(cursor.toISOString().slice(0, 10))) { streak++; cursor.setDate(cursor.getDate() - 1); }

  return { totalNotes, totalAttempted, totalCorrect, totalWrong, accuracy, streak, strong, weak };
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

function navigate(route) {
  currentRoute = route;
  document.getElementById("sidebar").classList.remove("open");
  document.querySelectorAll(".nav-item").forEach(btn => btn.classList.toggle("active", btn.dataset.route === route));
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

/* 1. Dashboard */
function renderDashboard(el, m) {
  const weakTopic = m.weak[0]?.topic;
  el.innerHTML = `
    <div class="row-between" style="flex-wrap:wrap;gap:12px;">
      <div>
        <h1 class="hero-heading">Welcome back!</h1>
        <p class="hero-sub">Upload any PDF, DOCX, or TXT file — quizzes and tutor replies adapt directly to your content.</p>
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
            ${db.notes.length === 0 ? `<p class="muted">No study notes yet. Click Upload Notes to add your first file.</p>` : db.notes.slice(0, 5).map(n => `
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
              <p class="tiny" style="color:var(--emerald);font-weight:600;">Searches Your Selected Notes</p>
            </div>
          </div>
          <p class="muted small" style="line-height:1.55;margin-bottom:16px;">
            ${weakTopic
              ? `I noticed you missed questions on <strong>${esc(weakTopic)}</strong>. Want a quick refresher from your notes?`
              : `Upload any document and ask me questions—I answer directly from the real sentences inside your file!`}
          </p>
          <button class="btn btn-primary btn-block" onclick="navigate('tutor')">Start AI Session →</button>
        </div>

        <div class="card-soft">
          <h3>Quick Links</h3>
          <div class="quick-grid">
            <button class="quick-tile" onclick="navigate('notes')"><span style="font-size:20px;">📄</span><span>Upload Notes</span></button>
            <button class="quick-tile" onclick="navigate('quiz-config')"><span style="font-size:20px;">❓</span><span>Quiz Gen</span></button>
            <button class="quick-tile" onclick="openExplainModal()"><span style="font-size:20px;">💡</span><span>Explain Topic</span></button>
            <button class="quick-tile" onclick="openRevisionModal()"><span style="font-size:20px;">✨</span><span>Smart Revision</span></button>
          </div>
        </div>
      </div>
    </div>
  `;
}

/* 2. Upload Notes */
function renderNotes(el) {
  const statusBanner = uploadStatus ? `
    <div style="margin-top:12px;padding:12px 14px;border-radius:12px;font-size:13.5px;font-weight:600;display:flex;align-items:center;gap:10px;
      background:${uploadStatus.kind === 'error' ? 'var(--coral-soft)' : uploadStatus.kind === 'success' ? 'var(--emerald-soft)' : 'var(--primary-soft)'};
      color:${uploadStatus.kind === 'error' ? 'var(--coral)' : uploadStatus.kind === 'success' ? 'var(--emerald)' : 'var(--primary)'};">
      ${uploadStatus.kind === "loading" ? `<span class="spinner dark"></span>` : ""}
      <span>${esc(uploadStatus.message)}</span>
    </div>
  ` : "";

  el.innerHTML = `
    <div class="upload-split">
      <div class="card">
        <div class="row-between" style="margin-bottom:14px;">
          <h3>Your Documents</h3>
          <span class="pill pill-indigo">${db.notes.length} saved</span>
        </div>
        <div class="stack" style="gap:10px;max-height:660px;overflow-y:auto;">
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
                  <div class="tiny" style="background:var(--surface-variant);padding:8px 10px;border-radius:10px;max-height:110px;overflow-y:auto;margin-bottom:10px;white-space:pre-wrap;">
                    ${esc(n.contentText.slice(0, 600))}${n.contentText.length > 600 ? "…" : ""}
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
            <p class="muted small">Real text extraction for PDF, DOCX, TXT, MD &amp; CSV files — or paste your notes directly.</p>
          </div>
          <button class="btn btn-soft" onclick="loadSampleIntoEditor()">Load Sample Note</button>
        </div>

        <div class="dropzone" id="dropzone">
          <input type="file" id="file-input" accept=".pdf,.txt,.md,.csv,.docx" class="hidden" />
          <div class="dropzone-icon">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
          </div>
          <div style="font-weight:700;font-size:16px;">${uploadStage.fileName ? esc(uploadStage.fileName) : "Drag & Drop Any Study File"}</div>
          <p class="tiny" style="margin:6px 0 14px;">Supported: PDF (selectable text), DOCX, TXT, MD, CSV (max 15 MB)</p>
          <button class="btn btn-primary" type="button" onclick="event.stopPropagation();document.getElementById('file-input').click();">Browse Files</button>
        </div>

        ${statusBanner}

        <label class="field-label" for="note-title-input">Note Title</label>
        <input class="input" id="note-title-input" placeholder="e.g. Computer Networks Chapter 3" value="${esc(uploadStage.title)}" />

        <label class="field-label" for="note-body-input">Extracted Preview / Paste Study Notes</label>
        <textarea class="textarea" id="note-body-input" placeholder="Upload a file above or paste lecture notes, definitions, and key facts here...">${esc(uploadStage.text)}</textarea>

        <div class="row-between" style="margin-top:14px;">
          <span class="tiny" id="char-count">${uploadStage.text.length.toLocaleString()} characters</span>
          <button class="btn btn-primary" id="analyze-btn" ${uploadStatus?.kind === "loading" ? "disabled" : ""} onclick="analyzeAndSave()">✨ Analyze &amp; Save Notes</button>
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
    document.getElementById("char-count").textContent = `${e.target.value.length.toLocaleString()} characters`;
  };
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
      "Acceleration increases when net force increases and decreases when mass increases.",
      "Newton's Third Law states that for every action force there is an equal and opposite reaction force."
    ].join("\n")
  };
  uploadStatus = { kind: "success", message: "Sample physics notes loaded — click Analyze & Save Notes!" };
  render();
}

function analyzeAndSave() {
  if (uploadStage.text.trim().length < 25) {
    uploadStatus = { kind: "error", message: "Please upload a file with readable text or paste at least a couple sentences." };
    render();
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
      fileName: uploadStage.fileName || `${analysis.title.toLowerCase().replace(/[^a-z0-9]+/g, "_")}.txt`,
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
    tutorMessages = [];
    uploadStage = { fileName: null, fileType: "PASTE", title: "", text: "" };
    uploadStatus = { kind: "success", message: `Saved "${newNote.title}" (${newNote.topics.length} topics extracted). Click Configure Quiz to test it!` };
    toast(`Saved "${newNote.title}"!`);
    render();
  }, 380);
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
        <p class="muted small">Every question is built strictly from the sentences, terms, and facts inside your selected note.</p>
      </div>

      ${db.notes.length === 0 ? `
        <div class="card" style="text-align:center;padding:38px;">
          <h3>Upload Notes First</h3>
          <p class="muted" style="margin:8px 0 18px;">Add a PDF, DOCX, TXT file or paste notes to build a custom quiz.</p>
          <button class="btn btn-primary" onclick="navigate('notes')">Upload Study Notes</button>
        </div>
      ` : `
        <div class="card stack" style="gap:12px;">
          <h3>1. Select Study Material</h3>
          ${db.notes.map(n => `
            <div class="note-row" style="${n.id === activeId ? 'border:2px solid var(--primary);background:var(--primary-soft);' : ''}" onclick="quizConfig.noteId='${n.id}';selectedNoteId='${n.id}';render();">
              <div class="icon-badge" style="background:var(--surface);color:var(--primary);font-size:11px;font-weight:800;">${esc(n.fileType)}</div>
              <div class="note-meta">
                <div class="note-title">${esc(n.title)}</div>
                <div class="note-sub">${n.topics.length} topics • ${n.concepts.length} definitions • ${n.contentText.length.toLocaleString()} chars</div>
              </div>
              <span class="pill ${n.id === activeId ? 'pill-indigo' : 'pill-blue'}">${n.id === activeId ? "Selected" : "Choose"}</span>
            </div>
          `).join("")}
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
              ${[["MCQ","Multiple Choice"],["TRUE_FALSE","True or False"],["FILL_BLANK","Fill in the Blanks"],["SHORT_ANSWER","Short Answer"]]
                .map(([k, lbl]) => `<button class="chip-btn ${quizConfig.types.includes(k) ? 'soft-active' : ''}" onclick="toggleQuizType('${k}')">${quizConfig.types.includes(k) ? "✓ " : ""}${lbl}</button>`).join("")}
            </div>
          </div>
          <div>
            <div class="switch-row">
              <div><strong>Countdown Timer</strong><div class="tiny">${Math.floor(quizConfig.count * 45 / 60)}m ${(quizConfig.count * 45) % 60}s exam pacing</div></div>
              <input type="checkbox" style="width:20px;height:20px;accent-color:var(--emerald);" ${quizConfig.enableTimer ? "checked" : ""} onchange="quizConfig.enableTimer=this.checked;render();" />
            </div>
            <div class="switch-row">
              <div><strong>Adaptive Difficulty</strong><div class="tiny">${m.totalAttempted >= 5 ? `Calibrating with your ${m.accuracy}% overall accuracy` : "Activates after 5 attempted questions"}</div></div>
              <input type="checkbox" style="width:20px;height:20px;accent-color:var(--primary);" ${quizConfig.adaptive ? "checked" : ""} onchange="quizConfig.adaptive=this.checked;render();" />
            </div>
          </div>
          <button class="btn btn-primary btn-block" id="start-quiz-btn" style="font-size:16px;min-height:52px;" onclick="startQuiz()">✨ Generate Quiz From This File</button>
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
  btn.innerHTML = `<span class="spinner"></span> Building questions from "${esc(note.title)}"…`;

  setTimeout(() => {
    const pool = buildQuestionPool(note);
    if (!pool.length) {
      toast("Not enough readable facts in this note to build a quiz.");
      btn.disabled = false;
      btn.textContent = "✨ Generate Quiz From This File";
      return;
    }
    const filtered = pool.filter(q => quizConfig.types.includes(q.questionType));
    const usable = filtered.length ? filtered : pool;

    // Distribute fairly across selected question types
    const byType = {};
    for (const q of usable) {
      if (!byType[q.questionType]) byType[q.questionType] = [];
      byType[q.questionType].push(q);
    }
    Object.values(byType).forEach(arr => arr.sort(() => Math.random() - 0.5));
    const orderedTypes = quizConfig.types.filter(t => byType[t]?.length);
    const activeTypes = orderedTypes.length ? orderedTypes : Object.keys(byType);

    const questions = [];
    let step = 0;
    while (questions.length < quizConfig.count && step < quizConfig.count * 4) {
      const t = activeTypes[step % activeTypes.length];
      const arr = byType[t];
      const base = arr[Math.floor(step / activeTypes.length) % arr.length];
      const isRepeat = questions.some(q => q.question === base.question);
      questions.push({
        ...base,
        questionId: `q_${Date.now()}_${questions.length}`,
        difficulty: quizConfig.difficulty === "Mixed" ? ["Easy", "Medium", "Hard"][questions.length % 3] : quizConfig.difficulty,
        question: isRepeat ? `[Review] ${base.question}` : base.question
      });
      step++;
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
  }, 400);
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

function stopQuizTimer() { clearInterval(quizTimerHandle); quizTimerHandle = null; }

/* 4. Active Quiz */
function renderActiveQuiz(el) {
  if (!activeQuiz || !activeQuiz.questions.length) { navigate("quiz-config"); return; }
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
                <button class="option-btn ${isSel ? 'selected' : ''}" data-opt-idx="${idx}">
                  <span class="opt-badge">${badge}</span>
                  <span style="flex:1;">${esc(opt)}</span>
                </button>
              `;
            }).join("")}
          </div>
        ` : `
          <textarea class="textarea" id="open-ans-input" placeholder="${q.questionType === 'FILL_BLANK' ? 'Enter the missing word or phrase…' : 'Explain in your own words…'}">${esc(selected)}</textarea>
          <p class="tiny" style="margin-top:8px;">Exact wording is not required — answers are graded semantically against your note.</p>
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
        ` : `<div class="card" style="text-align:center;"><strong>Untimed Practice</strong><p class="tiny">Review carefully at your own pace.</p></div>`}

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

  document.querySelectorAll("[data-opt-idx]").forEach(btn => {
    btn.onclick = () => {
      const idx = Number(btn.getAttribute("data-opt-idx"));
      setQuizAnswer(q.questionId, q.options[idx]);
    };
  });
  const openEl = document.getElementById("open-ans-input");
  if (openEl) openEl.oninput = e => { activeQuiz.answers[q.questionId] = e.target.value; };
}

function setQuizAnswer(qid, value) { activeQuiz.answers[qid] = value; render(); }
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

function submitActiveQuiz() {
  if (!activeQuiz || activeQuiz.submitting) return;
  activeQuiz.submitting = true;
  stopQuizTimer();

  const results = activeQuiz.questions.map(q => {
    const userAns = (activeQuiz.answers[q.questionId] || "").trim();
    if (!userAns) return { question: q, userAnswer: "Not answered", isCorrect: false, mistakeExplanation: "You skipped this question. Review the note excerpt below." };
    const uNorm = normalize(userAns);
    const tNorm = normalize(q.correctAnswer);
    let isCorrect = uNorm === tNorm;
    if (!isCorrect && (q.questionType === "SHORT_ANSWER" || q.questionType === "FILL_BLANK")) {
      const tokens = tNorm.split(" ").filter(t => t.length >= 2 && !STOP_WORDS.has(t));
      const uTokens = uNorm.split(" ");
      const hit = tokens.filter(t => uTokens.some(u => u === t || (u.length >= 4 && t.length >= 4 && (u.includes(t) || t.includes(u))))).length;
      isCorrect = uNorm.includes(tNorm) || (tokens.length > 0 && hit / tokens.length >= 0.45);
    }
    return {
      question: q,
      userAnswer: userAns,
      isCorrect,
      mistakeExplanation: isCorrect ? "Great job! Your answer matches your uploaded notes." : `You answered "${userAns}", while your notes support "${q.correctAnswer}".`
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
    note, difficulty: "Weak Focus", questions: weakQs, currentIndex: 0, answers: {}, bookmarks: [],
    timerEnabled: true, totalSeconds: weakQs.length * 45, remainingSeconds: weakQs.length * 45, elapsedSeconds: 0, submitting: false
  };
  startQuizTimer();
  navigate("active-quiz");
}

/* 5. Results */
function renderResults(el) {
  const att = currentAttempt || db.attempts[0];
  if (!att) { el.innerHTML = `<div class="card"><p class="muted">Complete a quiz first.</p></div>`; return; }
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
          <h3>Learning Hub</h3>
          <p class="muted small" style="margin-top:4px;">Tools built directly from your quiz results and uploaded file.</p>
          <div class="hub-grid">
            <button class="hub-card" onclick="openRevisionModal('${att.id}')"><div style="margin-bottom:8px;"><span class="pill pill-amber">RECOMMENDED</span></div><strong>Smart Revision Sheet</strong><p class="tiny">Focused summary of missed topics.</p></button>
            <button class="hub-card" onclick="openExplainModal('${att.noteId}')"><div style="margin-bottom:8px;"><span class="pill pill-emerald">RECOMMENDED</span></div><strong>Explain Weak Topic</strong><p class="tiny">Beginner-friendly breakdown.</p></button>
            <button class="hub-card" onclick="navigate('tutor')"><div style="margin-bottom:8px;"><span class="pill pill-blue">POPULAR</span></div><strong>Ask AI Tutor</strong><p class="tiny">Search answers inside your notes.</p></button>
            <button class="hub-card" onclick="navigate('analytics')"><div style="margin-bottom:8px;"><span class="pill pill-indigo">POPULAR</span></div><strong>Performance Analytics</strong><p class="tiny">Strong &amp; weak topic trends.</p></button>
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
                From your file (${esc(r.question.topic)}): "${esc(r.question.sourceReference)}"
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
    `Duration: ${att.durationSeconds}s`, "",
    ...att.results.map((r, i) => `Q${i + 1} [${r.isCorrect ? "CORRECT" : "WRONG"}]: ${r.question.question}\n  Your answer: ${r.userAnswer}\n  Correct: ${r.question.correctAnswer}\n  Source: ${r.question.sourceReference}\n`)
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
      <div><h2>Learning Analytics</h2><p class="muted small">Calculated directly from your saved quiz attempts.</p></div>
      <div class="kpi-row" style="grid-template-columns:repeat(auto-fit,minmax(190px,1fr));">
        <div class="card"><div class="kpi-label">Total Attempted</div><div class="kpi-value" style="color:var(--primary);">${m.totalAttempted}</div></div>
        <div class="card"><div class="kpi-label">Accuracy</div><div class="kpi-value" style="color:var(--emerald);">${m.accuracy}%</div></div>
        <div class="card"><div class="kpi-label">Correct</div><div class="kpi-value" style="color:var(--emerald);">${m.totalCorrect}</div></div>
        <div class="card"><div class="kpi-label">Incorrect</div><div class="kpi-value" style="color:var(--coral);">${m.totalWrong}</div></div>
      </div>
      <div class="dash-grid" style="margin-top:0;">
        <div class="card stack" style="gap:12px;">
          <h3>Strong Topics (≥ 70%)</h3>
          ${m.strong.length ? m.strong.map(t => `<div><div class="row-between small" style="margin-bottom:4px;"><strong>${esc(t.topic)}</strong><span style="color:var(--emerald);">${t.accuracy}% (${t.correct}/${t.attempted})</span></div><div class="progress-track"><div class="progress-fill emerald" style="width:${t.accuracy}%"></div></div></div>`).join("") : `<p class="muted small">Complete more quizzes to see strong topics.</p>`}
        </div>
        <div class="card stack" style="gap:12px;">
          <div class="row-between"><h3>Weak Topics (&lt; 70%)</h3><button class="btn btn-soft" style="min-height:36px;padding:6px 12px;" onclick="openRevisionModal()">Revise</button></div>
          ${m.weak.length ? m.weak.map(t => `<div><div class="row-between small" style="margin-bottom:4px;"><strong>${esc(t.topic)}</strong><span style="color:var(--coral);">${t.accuracy}% (${t.correct}/${t.attempted})</span></div><div class="progress-track"><div class="progress-fill coral" style="width:${t.accuracy}%"></div></div></div>`).join("") : `<p class="muted small">No weak topics detected yet!</p>`}
        </div>
      </div>
      <div class="card stack" style="gap:10px;">
        <h3>Recent Quiz Attempts</h3>
        ${db.attempts.map(a => `<div class="note-row" onclick="currentAttempt=db.attempts.find(x=>x.id==='${a.id}');navigate('results');"><div class="note-meta"><div class="note-title">${esc(a.noteTitle)}</div><div class="note-sub">${formatDate(a.completedAt)} • ${a.correctCount}/${a.totalQuestions} correct • ${a.difficulty}</div></div><span class="pill ${a.accuracyPercent >= 75 ? 'pill-emerald' : a.accuracyPercent >= 50 ? 'pill-amber' : 'pill-coral'}">${a.accuracyPercent}%</span></div>`).join("")}
      </div>
    </div>
  `;
}

/* 7. AI Tutor (Real content search across uploaded file!) */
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
          ${db.notes.map(n => `<button class="chip-btn ${note?.id === n.id ? 'soft-active' : ''}" style="min-height:36px;padding:6px 12px;font-size:12.5px;" onclick="selectedNoteId='${n.id}';tutorMessages=[];render();">${esc(n.title.slice(0, 20))}</button>`).join("")}
        </div>
      </div>

      <div class="chat-messages" id="chat-messages">
        ${tutorMessages.length === 0 ? `
          <div style="padding:18px 4px;">
            <p class="muted small" style="margin-bottom:12px;">Ask anything about <strong>${esc(note?.title || "your notes")}</strong>:</p>
            <div class="stack" style="gap:8px;max-width:520px;">
              <button class="note-row" style="text-align:left;" onclick="sendTutor('Summarize the key facts from this file')">Summarize the key facts from this file</button>
              <button class="note-row" style="text-align:left;" onclick="sendTutor('List the important definitions')">List the important definitions</button>
              <button class="note-row" style="text-align:left;" onclick="sendTutor('Give me a quick verbal quiz question')">Give me a quick verbal quiz question</button>
            </div>
          </div>
        ` : tutorMessages.map(m => `<div class="bubble ${m.isUser ? 'user' : 'ai'}">${esc(m.text)}</div>`).join("")}
      </div>

      <form class="chat-composer" onsubmit="event.preventDefault();const inp=document.getElementById('tutor-inp');sendTutor(inp.value);inp.value='';">
        <input class="input" id="tutor-inp" placeholder="Ask any question from your selected file…" ${tutorBusy ? "disabled" : ""} />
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

  const sentences = splitSentences(note.contentText);
  const lower = q.toLowerCase();
  const qTokens = normalize(q).split(" ").filter(t => t.length >= 3 && !STOP_WORDS.has(t));

  let reply = "";
  if (lower.includes("summar") || lower.includes("overview") || lower.includes("key fact")) {
    reply = `Summary of "${note.title}":\n\n${note.summary}\n\nKey facts from your file:\n` + (note.keyFacts.length ? note.keyFacts : sentences).slice(0, 5).map(f => `• ${f}`).join("\n");
  } else if (lower.includes("definition") || lower.includes("define") || lower.includes("term")) {
    reply = note.concepts.length
      ? `Definitions from "${note.title}":\n\n` + note.concepts.slice(0, 6).map(c => `• ${c.term}: ${c.definition}`).join("\n")
      : `Key lines from "${note.title}":\n\n` + sentences.slice(0, 5).map(s => `• ${s}`).join("\n");
  } else if (lower.includes("quiz") || lower.includes("verbal")) {
    reply = `Quick check from "${note.title}":\n\nExplain this excerpt in your own words:\n"${(note.keyFacts[0] || sentences[0] || note.summary)}"`;
  } else {
    const scored = sentences.map(s => {
      const sNorm = normalize(s).split(" ");
      const hits = qTokens.filter(qt => sNorm.some(st => st === qt || (qt.length >= 4 && st.includes(qt)))).length;
      return { s, hits };
    }).filter(x => x.hits > 0).sort((a, b) => b.hits - a.hits);

    reply = scored.length
      ? `Matching passages from "${note.title}":\n\n` + scored.slice(0, 3).map(x => `• ${x.s}`).join("\n\n")
      : `I didn't find an exact mention of that inside "${note.title}". Topics covered in this file: ${note.topics.join(", ")}.\n\nSummary: ${note.summary}`;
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
    if (i >= words.length) { clearInterval(iv); if (onDone) onDone(); }
  }, 24);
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
  const facts = (note.keyFacts.length ? note.keyFacts : splitSentences(note.contentText)).slice(0, 4);
  const text = `1. Simple Meaning\n${c ? `${c.term}: ${c.definition}` : note.summary}\n\n2. Key Points From "${note.title}"\n${facts.map(f => "• " + f).join("\n")}\n\n3. Quick Study Tip\nCover these lines and summarize "${topic}" out loud, then test yourself in Quiz Gen.`;
  openAssistantModal("Explain Simply", `${note.title} — ${topic}`, text);
}

function openRevisionModal(attemptId) {
  const att = db.attempts.find(a => a.id === attemptId) || currentAttempt || db.attempts[0];
  const note = db.notes.find(n => n.id === att?.noteId) || db.notes[0];
  if (!note) { toast("Upload notes first."); return; }
  const missed = att ? att.results.filter(r => !r.isCorrect) : [];
  const facts = (note.keyFacts.length ? note.keyFacts : splitSentences(note.contentText)).slice(0, 5);
  const text = `Smart Revision Sheet — ${note.title}\n\n` +
    (missed.length ? `Focus on Missed Questions:\n` + missed.map(m => `• [${m.question.topic}] Correct: ${m.question.correctAnswer}\n  Excerpt: ${m.question.sourceReference}`).join("\n") + "\n\n" : "") +
    `Core Facts From Your File:\n${facts.map(f => "• " + f).join("\n")}\n\nNext step: Retry your weak questions to lock these concepts in.`;
  openAssistantModal("Smart Revision Summary", note.title, text);
}

/* Wire Listeners */
document.querySelectorAll(".nav-item").forEach(btn => { btn.onclick = () => navigate(btn.dataset.route); });
document.getElementById("sidebar-new-notes").onclick = () => navigate("notes");
document.getElementById("mobile-menu-btn").onclick = () => document.getElementById("sidebar").classList.toggle("open");
document.getElementById("reset-demo-btn").onclick = () => {
  db = createSeedState();
  saveDB();
  selectedNoteId = db.notes[0].id;
  expandedNoteId = db.notes[0].id;
  currentAttempt = db.attempts[0];
  tutorMessages = [];
  uploadStatus = null;
  toast("Sample prototype data restored!");
  render();
};
document.getElementById("modal-close-btn").onclick = () => document.getElementById("assistant-modal").classList.add("hidden");
document.getElementById("modal-done-btn").onclick = () => document.getElementById("assistant-modal").classList.add("hidden");
document.getElementById("confirm-cancel-btn").onclick = () => document.getElementById("confirm-modal").classList.add("hidden");

render();
