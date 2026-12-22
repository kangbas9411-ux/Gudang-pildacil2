const STORAGE_KEY = "gudang_pidato_anak_prefs_v1";

const MUQADDIMAH_STYLES = {
  LENGKAP: {
    id: "LENGKAP",
    label: "Lengkap (Standar)",
    subtitle: "Alhamdulillahi rabbil 'alamin wa bihi nasta'in…",
    arabic:
      "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَبِهِ نَسْتَعِيْنُ عَلَى أُمُوْرِ الدُّنْيَا وَالدِّيْنِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى أَشْرَفِ الْأَنْبِيَاءِ وَالْمُرْسَلِيْنَ، سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ، أَمَّا بَعْدُ.",
    latin:
      "Alhamdulillahi rabbil 'alamin, wa bihi nasta'inu 'ala umurid-dunya wad-din, wash-shalatu was-salamu 'ala asyrafil anbiya-i wal mursalin, sayyidina Muhammadin wa 'ala alihi wa shahbihi ajma'in. Amma ba'du.",
    translation:
      "Segala puji bagi Allah Tuhan semesta alam, kepada-Nya kami memohon pertolongan atas urusan dunia dan agama. Shalawat serta salam semoga tercurah kepada semulia-mulia nabi dan rasul, junjungan kita Nabi Muhammad SAW beserta keluarga dan seluruh sahabatnya. Adapun setelah itu…",
  },
  RINGKAS: {
    id: "RINGKAS",
    label: "Ringkas (Anak Pemula)",
    subtitle: "Cocok untuk anak TK / SD kelas awal",
    arabic:
      "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُوْلِ اللّٰهِ، أَمَّا بَعْدُ.",
    latin:
      "Alhamdulillahi rabbil 'alamin, wash-shalatu was-salamu 'ala rasulillah, sayyidina Muhammadin wa 'ala alihi wa shahbihi ajma'in. Amma ba'du.",
    translation:
      "Segala puji bagi Allah Tuhan seluruh alam, shalawat dan salam semoga tercurah kepada Rasulullah SAW, keluarga, dan sahabatnya. Adapun setelah itu…",
  },
  PILDACIL: {
    id: "PILDACIL",
    label: "Pildacil (Resmi Lomba)",
    subtitle: "Pembukaan lengkap disertai syahadat & shalawat",
    arabic:
      "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ، اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَبِهِ نَسْتَعِيْنُ عَلَى أُمُوْرِ الدُّنْيَا وَالدِّيْنِ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا رَسُوْلُ اللّٰهِ، اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ، أَمَّا بَعْدُ.",
    latin:
      "Bismillahirrahmanirrahim. Alhamdulillahi rabbil 'alamin, wa bihi nasta'inu 'ala umurid-dunya wad-din. Asyhadu alla ilaha illallah, wa asyhadu anna Muhammadar-rasulullah. Allahumma shalli 'ala sayyidina Muhammad wa 'ala alihi wa shahbihi ajma'in. Amma ba'du.",
    translation:
      "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam, kepada-Nya kami memohon pertolongan dalam urusan dunia dan agama. Aku bersaksi tiada Tuhan selain Allah dan Nabi Muhammad utusan Allah. Ya Allah limpahkan shalawat kepada junjungan kami Nabi Muhammad beserta keluarga dan sahabatnya. Adapun setelah itu…",
  },
};

const LEVELS = ["Semua Tingkat", "Pemula", "Menengah", "Lomba Pildacil"];
const CUE_REGEX = /^\[([^\]]+)]\s*/;

const defaultPrefs = () => ({
  speakerName: "",
  kiaiName: "Bapak Kiai Fulan",
  eventName: "",
  includeUstaz: true,
  includeJuri: true,
  includeHadirin: true,
  includeTeman: true,
  muqaddimahStyle: "LENGKAP",
  favoriteIds: [],
  practicedIds: [],
  fontSizePx: 17,
  showArabic: true,
  showStageCues: true,
  lastReadId: null,
});

function loadPrefs() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultPrefs();
    return { ...defaultPrefs(), ...JSON.parse(raw) };
  } catch {
    return defaultPrefs();
  }
}

function savePrefs() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state.prefs));
  } catch {
    // Ignore storage quota errors
  }
}

const state = {
  speeches: [],
  categories: ["Semua"],
  activeTab: "home",
  favSubTab: "favorites",
  searchQuery: "",
  selectedCategory: "Semua",
  selectedLevel: "Semua Tingkat",
  selectedSpeechId: 1,
  showMeaning: false,
  showTimer: false,
  timerRunning: false,
  elapsedSeconds: 0,
  timerHandle: null,
  prefs: loadPrefs(),
  draftSambutan: null,
};

function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === "className") node.className = v;
    else if (k === "text") node.textContent = v;
    else if (k === "onClick") node.addEventListener("click", v);
    else if (k === "style") node.setAttribute("style", v);
    else if (v !== null && v !== undefined && v !== false) node.setAttribute(k, v === true ? "" : String(v));
  }
  for (const child of children) {
    if (child === null || child === undefined || child === false) continue;
    node.appendChild(typeof child === "string" ? document.createTextNode(child) : child);
  }
  return node;
}

function splitStageCue(paragraph) {
  const match = paragraph.match(CUE_REGEX);
  if (!match) return { cue: null, body: paragraph };
  return { cue: match[1], body: paragraph.slice(match[0].length).trimStart() };
}

function getMuqaddimah(styleId) {
  return MUQADDIMAH_STYLES[styleId] || MUQADDIMAH_STYLES.LENGKAP;
}

function buildSambutanLines(cfg, speechTitle) {
  const lines = [];
  const kiaiDisplay = (cfg.kiaiName || "").trim() || "Bapak Kiai Fulan";

  if (cfg.includeUstaz) {
    lines.push(
      `Yang kami hormati dan muliakan, Al-Mukarrom ${kiaiDisplay}, beserta para alim ulama, kiai, ustaz dan ustazah yang kami ta'dzimi.`,
    );
  }
  if (cfg.includeJuri) {
    lines.push(
      "Yang terhormat Dewan Juri yang arif dan bijaksana, Bapak/Ibu Kepala Sekolah, Bapak dan Ibu Guru, serta segenap panitia pelaksana yang kami hormati.",
    );
  }
  if (cfg.includeHadirin) {
    lines.push(
      "Yang terhormat Bapak-bapak, Ibu-ibu, para orang tua wali santri, serta segenap hadirin wal hadirat rahimakumullah.",
    );
  }
  if (cfg.includeTeman) {
    lines.push(
      "Serta tidak ketinggalan, teman-teman, kakak-kakak, dan adik-adikku yang sholeh dan sholehah yang saya cintai dan banggakan karena Allah.",
    );
  }
  if (lines.length === 0) {
    lines.push(
      `Yang terhormat Al-Mukarrom ${kiaiDisplay}, Bapak-bapak, Ibu-ibu, serta seluruh hadirin wal hadirat rahimakumullah.`,
    );
  }

  const cleanSpeaker = (cfg.speakerName || "").trim();
  const cleanEvent = (cfg.eventName || "").trim();
  let intro =
    "Pertama-tama, marilah kita panjatkan puji dan syukur ke hadirat Allah SWT yang telah melimpahkan rahmat, taufik, dan kesehatan sehingga kita dapat berkumpul";
  if (cleanEvent) intro += ` dalam acara ${cleanEvent}`;
  intro +=
    " dalam keadaan sehat wal 'afiat. Shalawat serta salam semoga senantiasa tercurah kepada baginda Nabi Muhammad SAW, yang syafaatnya kita nantikan di hari kiamat kelak. ";
  if (cleanSpeaker) intro += `Perkenalkan, nama saya ${cleanSpeaker}. `;
  intro += `Pada kesempatan yang berbahagia ini, izinkan saya menyampaikan pidato singkat berjudul "${speechTitle}".`;

  lines.push(intro);
  return lines;
}

function buildFullSpeechText(speech) {
  const muq = getMuqaddimah(state.prefs.muqaddimahStyle);
  const lines = [
    `GUDANG PIDATO ISLAMI ANAK #${speech.number}`,
    speech.title.toUpperCase(),
    `Kategori: ${speech.category} • ${speech.level} (~${speech.durationMinutes} menit)`,
    "=".repeat(36),
    "",
    "Assalamu'alaikum warahmatullahi wabarakatuh.",
    "",
  ];
  if (state.prefs.showArabic) {
    lines.push(muq.arabic, "");
  }
  lines.push(muq.latin, "", "--- SAMBUTAN HADIRIN ---");
  for (const s of buildSambutanLines(state.prefs, speech.title)) lines.push(s);
  lines.push("", "--- ISI PIDATO ---");
  speech.paragraphs.forEach((raw, idx) => {
    const { cue, body } = splitStageCue(raw);
    if (state.prefs.showStageCues && cue) lines.push(`[${cue}]`);
    lines.push(body, "");
    if (idx === 0) {
      lines.push("Dalil:");
      if (state.prefs.showArabic) lines.push(speech.dalilArabic);
      lines.push(speech.dalilLatin, `Artinya: ${speech.dalilTranslation}`, "");
    }
  });
  lines.push(
    "--- PENUTUP ---",
    speech.closingPantun,
    "",
    "Demikian pidato yang dapat saya sampaikan. Mohon maaf apabila ada tutur kata yang kurang berkenan. Billahit-taufiq wal-hidayah, war-ridha wal-'inayah.",
    "Wassalamu'alaikum warahmatullahi wabarakatuh.",
  );
  return lines.join("\n").trim();
}

let toastTimer = null;
function showToast(message) {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.classList.remove("hidden");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.add("hidden"), 2600);
}

function isFavorite(id) {
  return state.prefs.favoriteIds.includes(id);
}

function isPracticed(id) {
  return state.prefs.practicedIds.includes(id);
}

function toggleFavorite(id) {
  const set = new Set(state.prefs.favoriteIds);
  if (set.has(id)) set.delete(id);
  else set.add(id);
  state.prefs.favoriteIds = [...set];
  savePrefs();
  updateStats();
  renderList();
  renderDetailTopbar();
}

function togglePracticed(id) {
  const set = new Set(state.prefs.practicedIds);
  if (set.has(id)) set.delete(id);
  else set.add(id);
  state.prefs.practicedIds = [...set];
  savePrefs();
  updateStats();
  renderList();
  renderDetail();
}

function getFilteredSpeeches() {
  if (state.activeTab === "favorites") {
    const ids = state.favSubTab === "favorites" ? state.prefs.favoriteIds : state.prefs.practicedIds;
    return state.speeches.filter((s) => ids.includes(s.id));
  }
  const q = state.searchQuery.trim().toLowerCase();
  return state.speeches.filter((speech) => {
    const okCat = state.selectedCategory === "Semua" || speech.category === state.selectedCategory;
    const okLvl = state.selectedLevel === "Semua Tingkat" || speech.level === state.selectedLevel;
    const okQ =
      !q ||
      speech.title.toLowerCase().includes(q) ||
      speech.category.toLowerCase().includes(q) ||
      String(speech.number) === q ||
      speech.dalilTranslation.toLowerCase().includes(q) ||
      speech.paragraphs.some((p) => p.toLowerCase().includes(q));
    return okCat && okLvl && okQ;
  });
}

function updateStats() {
  const total = state.speeches.length || 500;
  const favCount = state.prefs.favoriteIds.length;
  const pracCount = state.prefs.practicedIds.length;

  document.getElementById("heroTotalBadge").textContent = `${total} NASKAH LENGKAP`;
  document.getElementById("statPracticed").textContent = `${pracCount} Terlatih`;
  document.getElementById("statFavorites").textContent = `${favCount} Favorit`;
  document.getElementById("favTopSubtitle").textContent = `Kelola naskah pilihan & pantau hafalan (${total} pidato)`;
  document.getElementById("progressNum").textContent = `${pracCount} / ${total}`;
  document.getElementById("progressFill").style.width = `${Math.min(100, (pracCount / total) * 100)}%`;
  document.getElementById("segFavBtn").textContent = `Favorit (${favCount})`;
  document.getElementById("segPracBtn").textContent = `Terlatih (${pracCount})`;

  const resumeBtn = document.getElementById("resumeBtn");
  if (state.prefs.lastReadId) {
    resumeBtn.textContent = `▶ Lanjut #${state.prefs.lastReadId}`;
    resumeBtn.classList.remove("hidden");
  } else {
    resumeBtn.classList.add("hidden");
  }
}

function renderFilterChips() {
  const catWrap = document.getElementById("categoryChips");
  catWrap.replaceChildren();
  for (const cat of state.categories) {
    const label = cat === "Semua" ? `Semua (${state.speeches.length})` : cat;
    const btn = el("button", {
      type: "button",
      className: `chip${state.selectedCategory === cat ? " selected" : ""}`,
      text: label,
      onClick: () => {
        state.selectedCategory = cat;
        renderFilterChips();
        renderList();
      },
    });
    catWrap.appendChild(btn);
  }

  const lvlWrap = document.getElementById("levelChips");
  lvlWrap.replaceChildren();
  for (const lvl of LEVELS) {
    const btn = el("button", {
      type: "button",
      className: `chip${state.selectedLevel === lvl ? " level-selected" : ""}`,
      text: lvl,
      onClick: () => {
        state.selectedLevel = lvl;
        renderFilterChips();
        renderList();
      },
    });
    lvlWrap.appendChild(btn);
  }
}

function heartSvg(filled) {
  const svgNS = "http://www.w3.org/2000/svg";
  const svg = document.createElementNS(svgNS, "svg");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("width", "19");
  svg.setAttribute("height", "19");
  const path = document.createElementNS(svgNS, "path");
  path.setAttribute(
    "d",
    "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z",
  );
  if (filled) {
    path.setAttribute("fill", "currentColor");
  } else {
    path.setAttribute("fill", "none");
    path.setAttribute("stroke", "currentColor");
    path.setAttribute("stroke-width", "2");
  }
  svg.appendChild(path);
  return svg;
}

function renderList() {
  const listEl = document.getElementById("speechList");
  const items = getFilteredSpeeches();

  document.getElementById("listCount").textContent = `Menampilkan ${items.length} dari ${state.speeches.length}`;
  listEl.replaceChildren();

  if (items.length === 0) {
    const empty = el("div", { className: "empty-box" }, [
      el("p", {
        text:
          state.activeTab === "favorites"
            ? state.favSubTab === "favorites"
              ? "Belum ada pidato favorit. Ketuk ikon hati pada judul pidato untuk menyimpannya."
              : 'Belum ada pidato yang ditandai terlatih. Buka naskah lalu pilih "Tandai Sudah Dilatih".'
            : "Tidak ada pidato yang cocok dengan pencarian Anda.",
      }),
    ]);
    if (state.activeTab === "home") {
      empty.appendChild(
        el("button", {
          type: "button",
          className: "btn-primary",
          style: "padding: 0 20px; margin-top: 8px;",
          text: `Tampilkan Semua ${state.speeches.length} Pidato`,
          onClick: () => {
            state.searchQuery = "";
            state.selectedCategory = "Semua";
            state.selectedLevel = "Semua Tingkat";
            document.getElementById("searchInput").value = "";
            document.getElementById("clearSearchBtn").classList.add("hidden");
            renderFilterChips();
            renderList();
          },
        }),
      );
    }
    listEl.appendChild(empty);
    return;
  }

  const frag = document.createDocumentFragment();
  for (const speech of items) {
    const fav = isFavorite(speech.id);
    const prac = isPracticed(speech.id);
    const sel = speech.id === state.selectedSpeechId;

    const favBtn = el(
      "button",
      {
        type: "button",
        className: `card-fav-btn${fav ? " is-fav" : ""}`,
        "aria-label": fav ? "Hapus dari favorit" : "Simpan ke favorit",
        onClick: (e) => {
          e.stopPropagation();
          toggleFavorite(speech.id);
        },
      },
      [heartSvg(fav)],
    );

    const card = el(
      "div",
      {
        className: `speech-card${sel ? " selected" : ""}${prac ? " practiced" : ""}`,
        role: "button",
        tabindex: "0",
        onClick: () => openSpeech(speech.id),
      },
      [
        el("span", { className: "speech-num", text: String(speech.number) }),
        el("span", { className: "speech-title", text: speech.title }),
        favBtn,
      ],
    );
    card.addEventListener("keydown", (e) => {
      if (e.key === "Enter" || e.key === " ") {
        e.preventDefault();
        openSpeech(speech.id);
      }
    });
    frag.appendChild(card);
  }
  listEl.appendChild(frag);
}

function getSelectedSpeech() {
  return state.speeches.find((s) => s.id === state.selectedSpeechId) || state.speeches[0] || null;
}

function openSpeech(id) {
  state.selectedSpeechId = id;
  state.prefs.lastReadId = id;
  state.elapsedSeconds = 0;
  stopTimer();
  savePrefs();
  updateStats();
  renderList();
  renderDetail();

  if (window.innerWidth < 840) {
    document.getElementById("appShell").classList.add("mobile-detail-open");
  }
  document.getElementById("detailScroll").scrollTop = 0;
}

function renderDetailTopbar() {
  const speech = getSelectedSpeech();
  if (!speech) return;
  document.getElementById("detailTopTitle").textContent = `Pidato #${speech.number} • ${speech.title}`;
  document.getElementById("detailTopSubtitle").textContent = `${speech.category} • ${speech.level}`;

  const favBtn = document.getElementById("detailFavBtn");
  const fav = isFavorite(speech.id);
  favBtn.classList.toggle("active-gold", fav);
  favBtn.setAttribute("aria-label", fav ? "Hapus favorit" : "Tambah ke favorit");
}

function formatTimer(sec) {
  const m = String(Math.floor(sec / 60)).padStart(2, "0");
  const s = String(sec % 60).padStart(2, "0");
  return `${m}:${s}`;
}

function stopTimer() {
  state.timerRunning = false;
  if (state.timerHandle) {
    clearInterval(state.timerHandle);
    state.timerHandle = null;
  }
}

function toggleTimerRun() {
  if (state.timerRunning) {
    stopTimer();
  } else {
    state.timerRunning = true;
    state.timerHandle = setInterval(() => {
      state.elapsedSeconds += 1;
      const valEl = document.getElementById("timerValueEl");
      const speech = getSelectedSpeech();
      if (valEl && speech) {
        valEl.textContent = `${formatTimer(state.elapsedSeconds)} / Target ~${speech.durationMinutes}:00`;
      }
    }, 1000);
  }
  const runBtn = document.getElementById("timerRunBtn");
  if (runBtn) runBtn.textContent = state.timerRunning ? "Jeda" : "Mulai";
}

function renderDetail() {
  const speech = getSelectedSpeech();
  const container = document.getElementById("detailContent");
  document.documentElement.style.setProperty("--reader-size", `${state.prefs.fontSizePx}px`);
  renderDetailTopbar();

  if (!speech) {
    container.replaceChildren(
      el("div", { className: "empty-detail" }, [el("p", { text: "Pilih salah satu judul pidato dari daftar." })]),
    );
    return;
  }

  const muq = getMuqaddimah(state.prefs.muqaddimahStyle);
  const prac = isPracticed(speech.id);
  const children = [];

  if (state.showTimer) {
    children.push(
      el("div", { className: "timer-card no-print" }, [
        el("div", {}, [
          el("div", { className: "timer-label", text: "Timer Latihan Panggung" }),
          el("div", {
            className: "timer-value",
            id: "timerValueEl",
            text: `${formatTimer(state.elapsedSeconds)} / Target ~${speech.durationMinutes}:00`,
          }),
        ]),
        el("div", { className: "timer-controls" }, [
          el("button", {
            type: "button",
            className: "timer-btn",
            id: "timerRunBtn",
            text: state.timerRunning ? "Jeda" : "Mulai",
            onClick: toggleTimerRun,
          }),
          el("button", {
            type: "button",
            className: "timer-btn",
            text: "Ulang",
            onClick: () => {
              stopTimer();
              state.elapsedSeconds = 0;
              renderDetail();
            },
          }),
        ]),
      ]),
    );
  }

  // Title header card
  children.push(
    el("div", { className: "card detail-header-card" }, [
      el("div", { className: "badge-row" }, [
        el("span", { className: "pill-primary", text: `Pidato #${speech.number}` }),
        el("span", { className: "pill-secondary", text: speech.level }),
        el("span", { className: "meta-dur", text: `~${speech.durationMinutes} menit` }),
      ]),
      el("h1", { className: "detail-title", text: speech.title }),
    ]),
  );

  // 1. Pembukaan (Muqaddimah)
  const muqChildren = [
    el("div", { className: "section-top" }, [
      el("span", { className: "section-badge", text: "1. PEMBUKAAN (MUQADDIMAH)" }),
      el("button", {
        type: "button",
        className: "section-action-pill no-print",
        text: muq.label,
        onClick: () => switchTab("sambutan"),
      }),
    ]),
    el("p", { className: "salam", text: "Assalamu'alaikum warahmatullahi wabarakatuh." }),
  ];
  if (state.prefs.showArabic) {
    muqChildren.push(el("div", { className: "arabic", text: muq.arabic }));
  }
  muqChildren.push(el("p", { className: "latin", text: muq.latin }));
  muqChildren.push(
    el("button", {
      type: "button",
      className: "text-toggle-btn no-print",
      text: state.showMeaning ? "Sembunyikan Arti" : "Lihat Arti Muqaddimah",
      onClick: () => {
        state.showMeaning = !state.showMeaning;
        renderDetail();
      },
    }),
  );
  if (state.showMeaning) {
    muqChildren.push(el("p", { className: "meaning-text", text: muq.translation }));
  }
  children.push(el("article", { className: "card section-pad" }, muqChildren));

  // 2. Sambutan Hadirin
  const sambChildren = [
    el("div", { className: "section-top" }, [
      el("span", { className: "section-badge", text: "2. SAMBUTAN HADIRIN" }),
      el("button", {
        type: "button",
        className: "section-action-pill no-print",
        text: "Sesuaikan Nama",
        onClick: () => switchTab("sambutan"),
      }),
    ]),
  ];
  for (const line of buildSambutanLines(state.prefs, speech.title)) {
    sambChildren.push(el("p", { className: "reader-p", text: line }));
  }
  children.push(el("article", { className: "card section-pad" }, sambChildren));

  // 3. Isi Pidato & Dalil
  const bodyChildren = [
    el("div", { className: "section-top" }, [
      el("span", { className: "section-badge", text: "3. ISI PIDATO" }),
    ]),
  ];
  speech.paragraphs.forEach((raw, idx) => {
    const { cue, body } = splitStageCue(raw);
    if (state.prefs.showStageCues && cue) {
      bodyChildren.push(el("span", { className: "cue-tag", text: `Ekspresi: ${cue}` }));
    }
    bodyChildren.push(el("p", { className: "reader-p", text: body }));
    if (idx === 0) {
      const dalilNodes = [el("div", { className: "section-badge", text: "DALIL PILIHAN" })];
      if (state.prefs.showArabic) {
        dalilNodes.push(el("div", { className: "arabic", text: speech.dalilArabic }));
      }
      dalilNodes.push(el("p", { className: "latin", text: speech.dalilLatin }));
      dalilNodes.push(el("p", { className: "dalil-trans", text: speech.dalilTranslation }));
      bodyChildren.push(el("div", { className: "dalil-box" }, dalilNodes));
    }
  });
  children.push(el("article", { className: "card section-pad" }, bodyChildren));

  // 4. Penutup
  children.push(
    el("article", { className: "card section-pad" }, [
      el("div", { className: "section-top" }, [
        el("span", { className: "section-badge", text: "4. PENUTUP (KHATIMAH)" }),
      ]),
      el("div", { className: "pantun-box", text: speech.closingPantun }),
      el("p", {
        className: "reader-p",
        text: "Demikian pidato yang dapat saya sampaikan. Mohon maaf apabila ada tutur kata yang kurang berkenan di hati Bapak, Ibu, dan hadirin sekalian. Billahit-taufiq wal-hidayah, war-ridha wal-'inayah.",
      }),
      el("p", {
        className: "salam",
        style: "margin-top: 10px;",
        text: "Wassalamu'alaikum warahmatullahi wabarakatuh.",
      }),
    ]),
  );

  // Practiced toggle
  children.push(
    el(
      "button",
      {
        type: "button",
        className: `card practiced-card no-print${prac ? " is-practiced" : ""}`,
        onClick: () => togglePracticed(speech.id),
      },
      [
        el("span", { className: "practiced-icon", text: prac ? "✓" : "○" }),
        el("span", {}, [
          el("strong", {
            style: "display:block;font-size:14.5px;",
            text: prac ? "Pidato Sudah Dihafal / Dilatih" : "Tandai Sudah Dilatih",
          }),
          el("small", {
            style: "color:var(--muted);font-size:12.5px;",
            text: prac
              ? "Ketuk lagi jika ingin menghapus tanda selesai."
              : "Catat kemajuan latihan anak di perangkat ini.",
          }),
        ]),
      ],
    ),
  );

  container.replaceChildren(...children);
}

function switchTab(tab) {
  state.activeTab = tab;
  document.getElementById("appShell").classList.remove("mobile-detail-open");

  document.querySelectorAll(".nav-item").forEach((btn) => {
    const active = btn.dataset.tab === tab;
    btn.classList.toggle("active", active);
    if (active) btn.setAttribute("aria-current", "page");
    else btn.removeAttribute("aria-current");
  });

  const catalogWs = document.getElementById("catalogWorkspace");
  const sambWs = document.getElementById("sambutanWorkspace");

  if (tab === "sambutan") {
    catalogWs.classList.remove("active");
    sambWs.classList.add("active");
    initSambutanForm();
  } else {
    sambWs.classList.remove("active");
    catalogWs.classList.add("active");
    document.getElementById("homeHeader").classList.toggle("hidden", tab !== "home");
    document.getElementById("favoritesHeader").classList.toggle("hidden", tab !== "favorites");
    renderList();
    renderDetail();
  }
}

function initSambutanForm() {
  state.draftSambutan = {
    kiaiName: state.prefs.kiaiName,
    speakerName: state.prefs.speakerName,
    eventName: state.prefs.eventName,
    includeUstaz: state.prefs.includeUstaz,
    includeJuri: state.prefs.includeJuri,
    includeHadirin: state.prefs.includeHadirin,
    includeTeman: state.prefs.includeTeman,
    muqaddimahStyle: state.prefs.muqaddimahStyle,
  };

  document.getElementById("kiaiInput").value = state.draftSambutan.kiaiName;
  document.getElementById("speakerInput").value = state.draftSambutan.speakerName;
  document.getElementById("eventInput").value = state.draftSambutan.eventName;
  document.getElementById("chkUstaz").checked = state.draftSambutan.includeUstaz;
  document.getElementById("chkJuri").checked = state.draftSambutan.includeJuri;
  document.getElementById("chkHadirin").checked = state.draftSambutan.includeHadirin;
  document.getElementById("chkTeman").checked = state.draftSambutan.includeTeman;

  renderMuqaddimahChoices();
  renderSambutanPreview();
}

function renderMuqaddimahChoices() {
  const wrap = document.getElementById("muqaddimahChoices");
  wrap.replaceChildren();
  for (const style of Object.values(MUQADDIMAH_STYLES)) {
    const selected = state.draftSambutan.muqaddimahStyle === style.id;
    wrap.appendChild(
      el(
        "button",
        {
          type: "button",
          className: `style-choice${selected ? " selected" : ""}`,
          onClick: () => {
            state.draftSambutan.muqaddimahStyle = style.id;
            renderMuqaddimahChoices();
            renderSambutanPreview();
          },
        },
        [el("strong", { text: style.label }), el("small", { text: style.subtitle })],
      ),
    );
  }
}

function renderSambutanPreview() {
  const preview = document.getElementById("sambutanPreview");
  const muq = getMuqaddimah(state.draftSambutan.muqaddimahStyle);
  const nodes = [
    el("p", { className: "salam", text: "Assalamu'alaikum warahmatullahi wabarakatuh." }),
    el("div", { className: "arabic", style: "font-size:20px;line-height:1.9;", text: muq.arabic }),
    el("p", { className: "latin", style: "font-size:14px;", text: muq.latin }),
    el("hr", { className: "divider" }),
  ];
  for (const line of buildSambutanLines(state.draftSambutan, "Berbakti kepada Kedua Orang Tua")) {
    nodes.push(el("p", { style: "font-size:14px;line-height:1.58;margin:0 0 8px;", text: line }));
  }
  preview.replaceChildren(...nodes);
}

async function copyText(text) {
  if (navigator.clipboard && window.isSecureContext) {
    await navigator.clipboard.writeText(text);
    return;
  }
  const ta = document.createElement("textarea");
  ta.value = text;
  ta.style.position = "fixed";
  ta.style.opacity = "0";
  document.body.appendChild(ta);
  ta.select();
  document.execCommand("copy");
  ta.remove();
}

function wireEvents() {
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.dataset.tab));
  });

  const searchInput = document.getElementById("searchInput");
  const clearBtn = document.getElementById("clearSearchBtn");
  searchInput.addEventListener("input", () => {
    state.searchQuery = searchInput.value;
    clearBtn.classList.toggle("hidden", !state.searchQuery);
    renderList();
  });
  clearBtn.addEventListener("click", () => {
    state.searchQuery = "";
    searchInput.value = "";
    clearBtn.classList.add("hidden");
    renderList();
    searchInput.focus();
  });

  document.getElementById("resumeBtn").addEventListener("click", () => {
    if (state.prefs.lastReadId) openSpeech(state.prefs.lastReadId);
  });

  document.getElementById("segFavBtn").addEventListener("click", () => {
    state.favSubTab = "favorites";
    document.getElementById("segFavBtn").classList.add("active");
    document.getElementById("segPracBtn").classList.remove("active");
    renderList();
  });
  document.getElementById("segPracBtn").addEventListener("click", () => {
    state.favSubTab = "practiced";
    document.getElementById("segPracBtn").classList.add("active");
    document.getElementById("segFavBtn").classList.remove("active");
    renderList();
  });

  document.getElementById("detailBackBtn").addEventListener("click", () => {
    document.getElementById("appShell").classList.remove("mobile-detail-open");
  });

  document.getElementById("toggleTimerBtn").addEventListener("click", () => {
    state.showTimer = !state.showTimer;
    renderDetail();
  });

  document.getElementById("detailFavBtn").addEventListener("click", () => {
    const speech = getSelectedSpeech();
    if (speech) toggleFavorite(speech.id);
  });

  // 3-Column Bottom Actions: 1. Print, 2. Bagikan, 3. Salin
  document.getElementById("actionPrintBtn").addEventListener("click", () => {
    const speech = getSelectedSpeech();
    if (!speech) return;
    window.print();
  });

  document.getElementById("actionShareBtn").addEventListener("click", async () => {
    const speech = getSelectedSpeech();
    if (!speech) return;
    const text = buildFullSpeechText(speech);
    if (navigator.share) {
      try {
        await navigator.share({
          title: `Pidato Anak Islami #${speech.number}: ${speech.title}`,
          text,
        });
        return;
      } catch (err) {
        if (err && err.name === "AbortError") return;
      }
    }
    try {
      await copyText(text);
      showToast("Naskah disalin agar mudah dibagikan!");
    } catch {
      showToast("Gagal membagikan naskah.");
    }
  });

  document.getElementById("actionCopyBtn").addEventListener("click", async () => {
    const speech = getSelectedSpeech();
    if (!speech) return;
    try {
      await copyText(buildFullSpeechText(speech));
      showToast(`Naskah Pidato #${speech.number} berhasil disalin!`);
    } catch {
      showToast("Gagal menyalin naskah.");
    }
  });

  // Settings Modal
  const settingsModal = document.getElementById("settingsModal");
  document.getElementById("readerSettingsBtn").addEventListener("click", () => {
    document.getElementById("fontSizeRange").value = String(state.prefs.fontSizePx);
    document.getElementById("fontSizeValue").textContent = `${state.prefs.fontSizePx} px`;
    document.getElementById("chkShowArabic").checked = state.prefs.showArabic;
    document.getElementById("chkShowCues").checked = state.prefs.showStageCues;
    settingsModal.classList.remove("hidden");
  });
  document.getElementById("closeSettingsBtn").addEventListener("click", () => {
    settingsModal.classList.add("hidden");
  });
  settingsModal.addEventListener("click", (e) => {
    if (e.target === settingsModal) settingsModal.classList.add("hidden");
  });
  document.getElementById("fontSizeRange").addEventListener("input", (e) => {
    state.prefs.fontSizePx = Number(e.target.value);
    document.getElementById("fontSizeValue").textContent = `${state.prefs.fontSizePx} px`;
    savePrefs();
    renderDetail();
  });
  document.getElementById("chkShowArabic").addEventListener("change", (e) => {
    state.prefs.showArabic = e.target.checked;
    savePrefs();
    renderDetail();
  });
  document.getElementById("chkShowCues").addEventListener("change", (e) => {
    state.prefs.showStageCues = e.target.checked;
    savePrefs();
    renderDetail();
  });

  // Sambutan Editor
  const syncDraft = () => {
    if (!state.draftSambutan) return;
    state.draftSambutan.kiaiName = document.getElementById("kiaiInput").value;
    state.draftSambutan.speakerName = document.getElementById("speakerInput").value;
    state.draftSambutan.eventName = document.getElementById("eventInput").value;
    state.draftSambutan.includeUstaz = document.getElementById("chkUstaz").checked;
    state.draftSambutan.includeJuri = document.getElementById("chkJuri").checked;
    state.draftSambutan.includeHadirin = document.getElementById("chkHadirin").checked;
    state.draftSambutan.includeTeman = document.getElementById("chkTeman").checked;
    renderSambutanPreview();
  };
  ["kiaiInput", "speakerInput", "eventInput", "chkUstaz", "chkJuri", "chkHadirin", "chkTeman"].forEach((id) => {
    const node = document.getElementById(id);
    node.addEventListener("input", syncDraft);
    node.addEventListener("change", syncDraft);
  });

  document.getElementById("resetSambutanBtn").addEventListener("click", () => {
    const def = defaultPrefs();
    Object.assign(state.prefs, {
      kiaiName: def.kiaiName,
      speakerName: def.speakerName,
      eventName: def.eventName,
      includeUstaz: def.includeUstaz,
      includeJuri: def.includeJuri,
      includeHadirin: def.includeHadirin,
      includeTeman: def.includeTeman,
      muqaddimahStyle: def.muqaddimahStyle,
    });
    savePrefs();
    initSambutanForm();
    renderDetail();
    showToast("Sambutan dikembalikan ke setelan awal.");
  });

  document.getElementById("saveSambutanBtn").addEventListener("click", () => {
    Object.assign(state.prefs, {
      ...state.draftSambutan,
      kiaiName: (state.draftSambutan.kiaiName || "").trim() || "Bapak Kiai Fulan",
    });
    savePrefs();
    renderDetail();
    showToast(`Sambutan disimpan untuk semua ${state.speeches.length} pidato!`);
  });

  window.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      settingsModal.classList.add("hidden");
    }
  });
}

async function init() {
  wireEvents();
  try {
    const res = await fetch("/data/pidato_500.json");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    state.speeches = Array.isArray(data) ? data : [];
    state.categories = ["Semua", ...new Set(state.speeches.map((s) => s.category))];
    state.selectedSpeechId = state.prefs.lastReadId || state.speeches[0]?.id || 1;
    updateStats();
    renderFilterChips();
    renderList();
    renderDetail();
  } catch (err) {
    document.getElementById("speechList").replaceChildren(
      el("div", { className: "empty-box" }, [
        el("p", { text: `Gagal memuat daftar pidato: ${err.message}` }),
      ]),
    );
  }
}

init();
