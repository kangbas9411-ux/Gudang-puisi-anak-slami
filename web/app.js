(() => {
  const PAGE_SIZE = 60;
  const TEXT_SIZES = [
    { key: "kecil", label: "Kecil" },
    { key: "sedang", label: "Sedang" },
    { key: "besar", label: "Besar" },
    { key: "panggung", label: "Panggung" }
  ];
  const SPEED_DELAYS = { lambat: 48, sedang: 28, cepat: 14 };
  const PUISI_JENJANG = ["Semua", "PAUD / TK", "SD / TPA Dasar", "TPQ Lanjut"];
  const PANTUN_ACARA = [
    "Semua",
    "Pembuka Acara",
    "Penutup Acara",
    "Apel Pagi TPA",
    "Hafalan Harian",
    "Pentas Seni",
    "Lomba Da'i",
    "Ramadhan",
    "Idul Fitri"
  ];
  const QUICK_ACARA = [
    "Pembuka Acara",
    "Penutup Acara",
    "Apel Pagi TPA",
    "Pentas Seni",
    "Lomba Da'i",
    "Ramadhan",
    "Idul Fitri"
  ];

  const STORAGE_KEYS = {
    fav: "gudang_puisi_fav_ids_v1",
    practiced: "gudang_puisi_practiced_ids_v1",
    dark: "gudang_puisi_dark_v1",
    textSize: "gudang_puisi_text_size_v1"
  };

  const state = {
    allKarya: [],
    puisiList: [],
    pantunList: [],
    puisiCategories: [],
    pantunCategories: [],
    puisiCatCounts: {},
    pantunCatCounts: {},
    tab: "beranda",
    puisiFilter: { query: "", cat: "Semua", secondary: "Semua" },
    pantunFilter: { query: "", cat: "Semua", secondary: "Semua" },
    favoritFilter: { practicedOnly: false, jenis: "ALL" },
    koleksiLimit: PAGE_SIZE,
    favoriteIds: new Set(loadJsonArray(STORAGE_KEYS.fav)),
    practicedIds: new Set(loadJsonArray(STORAGE_KEYS.practiced)),
    darkMode: safeStorageGet(STORAGE_KEYS.dark) === "1",
    textSizeIdx: parseTextSizeIdx(safeStorageGet(STORAGE_KEYS.textSize)),
    selectedId: null,
    stageMode: false,
    autoScrolling: false,
    scrollSpeed: "sedang",
    scrollTimer: null,
    speaking: false
  };

  const el = {
    workspace: document.getElementById("workspace"),
    loadingBanner: document.getElementById("loadingBanner"),
    viewBeranda: document.getElementById("viewBeranda"),
    viewKoleksi: document.getElementById("viewKoleksi"),
    viewFavorit: document.getElementById("viewFavorit"),
    sidebarCountBadge: document.getElementById("sidebarCountBadge"),
    badgePuisiCount: document.getElementById("badgePuisiCount"),
    badgePantunCount: document.getElementById("badgePantunCount"),
    badgeFavCount: document.getElementById("badgeFavCount"),
    heroSubtitle: document.getElementById("heroSubtitle"),
    heroProgressLabel: document.getElementById("heroProgressLabel"),
    heroProgressFill: document.getElementById("heroProgressFill"),
    berandaPuisiSub: document.getElementById("berandaPuisiSub"),
    berandaPantunSub: document.getElementById("berandaPantunSub"),
    dailySpotlightGrid: document.getElementById("dailySpotlightGrid"),
    quickAcaraRow: document.getElementById("quickAcaraRow"),
    berandaPuisiCats: document.getElementById("berandaPuisiCats"),
    berandaPantunCats: document.getElementById("berandaPantunCats"),
    koleksiBannerImg: document.getElementById("koleksiBannerImg"),
    koleksiCountPill: document.getElementById("koleksiCountPill"),
    koleksiHeadline: document.getElementById("koleksiHeadline"),
    koleksiSubheadline: document.getElementById("koleksiSubheadline"),
    koleksiSearchInput: document.getElementById("koleksiSearchInput"),
    btnClearSearch: document.getElementById("btnClearSearch"),
    koleksiCategoryChips: document.getElementById("koleksiCategoryChips"),
    koleksiSecondaryChips: document.getElementById("koleksiSecondaryChips"),
    koleksiJumpChips: document.getElementById("koleksiJumpChips"),
    koleksiGrid: document.getElementById("koleksiGrid"),
    koleksiLoadMoreWrap: document.getElementById("koleksiLoadMoreWrap"),
    btnLoadMoreKoleksi: document.getElementById("btnLoadMoreKoleksi"),
    koleksiEmpty: document.getElementById("koleksiEmpty"),
    favoritRankPill: document.getElementById("favoritRankPill"),
    favoritPracticedNumber: document.getElementById("favoritPracticedNumber"),
    favoritProgressFill: document.getElementById("favoritProgressFill"),
    segFavorit: document.getElementById("segFavorit"),
    segPracticed: document.getElementById("segPracticed"),
    favoritJenisChips: document.getElementById("favoritJenisChips"),
    favoritGrid: document.getElementById("favoritGrid"),
    favoritEmpty: document.getElementById("favoritEmpty"),
    favoritEmptyTitle: document.getElementById("favoritEmptyTitle"),
    btnFavoritExplore: document.getElementById("btnFavoritExplore"),
    detailPane: document.getElementById("detailPane"),
    detailTopLabel: document.getElementById("detailTopLabel"),
    detailTopCategory: document.getElementById("detailTopCategory"),
    detailFavBtn: document.getElementById("btnDetailFav"),
    detailScroll: document.getElementById("detailScroll"),
    detailJenjangBadge: document.getElementById("detailJenjangBadge"),
    detailAcaraBadge: document.getElementById("detailAcaraBadge"),
    btnCycleTextSize: document.getElementById("btnCycleTextSize"),
    detailJudul: document.getElementById("detailJudul"),
    detailBody: document.getElementById("detailBody"),
    detailHikmah: document.getElementById("detailHikmah"),
    detailTips: document.getElementById("detailTips"),
    btnDetailTts: document.getElementById("btnDetailTts"),
    btnDetailPracticed: document.getElementById("btnDetailPracticed"),
    stageOverlay: document.getElementById("stageOverlay"),
    stageScroll: document.getElementById("stageScroll"),
    stageJudul: document.getElementById("stageJudul"),
    stageBody: document.getElementById("stageBody"),
    stageTips: document.getElementById("stageTips"),
    btnStageTextSize: document.getElementById("btnStageTextSize"),
    btnStageAutoScroll: document.getElementById("btnStageAutoScroll"),
    toast: document.getElementById("toast")
  };

  function safeStorageGet(key) {
    try {
      return localStorage.getItem(key);
    } catch {
      return null;
    }
  }

  function safeStorageSet(key, value) {
    try {
      localStorage.setItem(key, value);
    } catch {
      // Ignore storage quota/privacy restrictions
    }
  }

  function parseTextSizeIdx(raw) {
    const num = Number.parseInt(raw ?? "1", 10);
    if (!Number.isInteger(num) || num < 0) return 1;
    return num % TEXT_SIZES.length;
  }

  function loadJsonArray(key) {
    try {
      const parsed = JSON.parse(safeStorageGet(key) || "[]");
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }

  function saveSet(key, set) {
    safeStorageSet(key, JSON.stringify([...set]));
  }

  function showToast(msg) {
    el.toast.textContent = msg;
    el.toast.classList.remove("hidden");
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => el.toast.classList.add("hidden"), 2500);
  }

  function applyTheme() {
    document.documentElement.setAttribute("data-theme", state.darkMode ? "dark" : "light");
    const label = state.darkMode ? "☀️ Mode Terang" : "🌙 Mode Malam";
    const sidebarBtn = document.getElementById("btnSidebarDarkMode");
    const mobileBtn = document.getElementById("btnMobileDarkMode");
    if (sidebarBtn) sidebarBtn.textContent = label;
    if (mobileBtn) mobileBtn.textContent = state.darkMode ? "☀️" : "🌙";
  }

  function categoryEmoji(cat) {
    const c = cat.toLowerCase();
    if (c.includes("allah")) return "✨";
    if (c.includes("rasul")) return "🌙";
    if (c.includes("qur'an") || c.includes("mengaji")) return "📖";
    if (c.includes("orang tua") || c.includes("ibu")) return "🤲";
    if (c.includes("akhlak")) return "🤝";
    if (c.includes("ibadah")) return "🕌";
    if (c.includes("ramadhan")) return "🏮";
    if (c.includes("pembuka")) return "👋";
    if (c.includes("nasihat")) return "💡";
    if (c.includes("penutup")) return "🏆";
    return "🌱";
  }

  function previewLines(isi) {
    return isi
      .split("\n")
      .map((s) => s.trim())
      .filter(Boolean)
      .slice(0, 2)
      .join(" • ");
  }

  function escapeHtml(str) {
    return String(str)
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;")
      .replaceAll("'", "&#39;");
  }

  async function loadAllData() {
    el.loadingBanner.classList.remove("hidden");
    el.loadingBanner.innerHTML = `<div class="spinner" aria-hidden="true"></div><p>Memuat 1.000 Puisi &amp; 1.000 Pantun Islami...</p>`;

    const res = await fetch("/data/karya.json", { cache: "no-cache" });
    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }
    const payload = await res.json();
    if (!Array.isArray(payload.puisi) || !Array.isArray(payload.pantun)) {
      throw new Error("Format data tidak valid");
    }

    const puisi = payload.puisi
      .map((item) => ({ ...item, jenis: "PUISI" }))
      .sort((a, b) => a.nomor - b.nomor);
    const pantun = payload.pantun
      .map((item) => ({ ...item, jenis: "PANTUN" }))
      .sort((a, b) => a.nomor - b.nomor);

    state.puisiList = puisi;
    state.pantunList = pantun;
    state.allKarya = [...puisi, ...pantun];

    state.puisiCatCounts = {};
    puisi.forEach((x) => {
      state.puisiCatCounts[x.kategori] = (state.puisiCatCounts[x.kategori] || 0) + 1;
    });
    state.puisiCategories = ["Semua", ...Object.keys(state.puisiCatCounts)];

    state.pantunCatCounts = {};
    pantun.forEach((x) => {
      state.pantunCatCounts[x.kategori] = (state.pantunCatCounts[x.kategori] || 0) + 1;
    });
    state.pantunCategories = ["Semua", ...Object.keys(state.pantunCatCounts)];

    el.loadingBanner.classList.add("hidden");
    renderAll();
  }

  function getFilteredKoleksi() {
    const isPuisi = state.tab === "puisi";
    const list = isPuisi ? state.puisiList : state.pantunList;
    const f = isPuisi ? state.puisiFilter : state.pantunFilter;
    const q = f.query.trim().toLowerCase();
    const numQ = Number.parseInt(q.replace(/^#/, ""), 10);
    const hasExactNum = !Number.isNaN(numQ) && String(numQ) === q.replace(/^#/, "");

    return list.filter((item) => {
      const matchCat = f.cat === "Semua" || item.kategori === f.cat;
      const matchSec = f.secondary === "Semua" || (isPuisi ? item.jenjang === f.secondary : item.acara === f.secondary);
      const matchQ =
        !q ||
        (hasExactNum && item.nomor === numQ) ||
        item.judul.toLowerCase().includes(q) ||
        item.isi.toLowerCase().includes(q) ||
        item.hikmah.toLowerCase().includes(q) ||
        item.acara.toLowerCase().includes(q);
      return matchCat && matchSec && matchQ;
    });
  }

  function getSavedKarya() {
    return state.allKarya.filter((item) => {
      const base = state.favoritFilter.practicedOnly
        ? state.practicedIds.has(item.id)
        : state.favoriteIds.has(item.id);
      const j = state.favoritFilter.jenis === "ALL" || item.jenis === state.favoritFilter.jenis;
      return base && j;
    });
  }

  function renderNavCounts() {
    const total = state.allKarya.length;
    el.sidebarCountBadge.textContent = `${total.toLocaleString("id-ID")} Karya TPA/TPQ`;
    el.badgePuisiCount.textContent = state.puisiList.length;
    el.badgePantunCount.textContent = state.pantunList.length;
    el.badgeFavCount.textContent = state.favoriteIds.size;

    document.querySelectorAll("[data-tab]").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-tab") === state.tab);
    });
  }

  function renderBeranda() {
    const pCount = state.puisiList.length;
    const pnCount = state.pantunList.length;
    const total = pCount + pnCount || 1;
    const practiced = state.practicedIds.size;

    el.heroSubtitle.textContent = `${pCount.toLocaleString("id-ID")} Puisi Islami • ${pnCount.toLocaleString("id-ID")} Pantun Berima a-b-a-b`;
    el.heroProgressLabel.textContent = `${practiced} / ${total}`;
    el.heroProgressFill.style.width = `${Math.min(100, (practiced / total) * 100)}%`;
    el.berandaPuisiSub.textContent = `${pCount.toLocaleString("id-ID")} puisi untuk TK, SD & Lomba Pentas`;
    el.berandaPantunSub.textContent = `${pnCount.toLocaleString("id-ID")} pantun ceria & nasihat berima a-b-a-b`;
    document.getElementById("btnHeroPuisi").textContent = `📖 Jelajahi ${pCount.toLocaleString("id-ID")} Puisi`;
    document.getElementById("btnHeroPantun").textContent = `🎙️ Jelajahi ${pnCount.toLocaleString("id-ID")} Pantun`;

    // Daily spotlight seeded by day-of-year
    const now = new Date();
    const start = new Date(now.getFullYear(), 0, 0);
    const dayOfYear = Math.floor((now - start) / 86400000);
    const dailyPuisi = state.puisiList[dayOfYear % Math.max(1, pCount)];
    const dailyPantun = state.pantunList[(dayOfYear * 3 + 7) % Math.max(1, pnCount)];

    el.dailySpotlightGrid.innerHTML = [
      dailyPuisi ? { karya: dailyPuisi, cls: "puisi", label: "Puisi Pilihan" } : null,
      dailyPantun ? { karya: dailyPantun, cls: "pantun", label: "Pantun Pilihan" } : null
    ]
      .filter(Boolean)
      .map(
        ({ karya, cls, label }) => `
        <button class="spotlight-card ${cls}" data-open-id="${karya.id}" type="button">
          <span class="spotlight-badge">${label}</span>
          <h3>${escapeHtml(karya.judul)}</h3>
          <p>${escapeHtml(previewLines(karya.isi))}</p>
          <span class="spotlight-cta">Baca &amp; Latih →</span>
        </button>`
      )
      .join("");

    el.quickAcaraRow.innerHTML = QUICK_ACARA.map(
      (ac) => `<button class="chip" data-quick-acara="${escapeHtml(ac)}" type="button">🎤 ${escapeHtml(ac)}</button>`
    ).join("");

    el.berandaPuisiCats.innerHTML = state.puisiCategories
      .filter((c) => c !== "Semua")
      .map(
        (c) => `
        <button class="cat-card" data-open-cat-puisi="${escapeHtml(c)}" type="button">
          <span class="cat-icon">${categoryEmoji(c)}</span>
          <div>
            <strong>${escapeHtml(c)}</strong>
            <small>${state.puisiCatCounts[c] || 0} karya</small>
          </div>
        </button>`
      )
      .join("");

    el.berandaPantunCats.innerHTML = state.pantunCategories
      .filter((c) => c !== "Semua")
      .map(
        (c) => `
        <button class="cat-card" data-open-cat-pantun="${escapeHtml(c)}" type="button">
          <span class="cat-icon">${categoryEmoji(c)}</span>
          <div>
            <strong>${escapeHtml(c)}</strong>
            <small>${state.pantunCatCounts[c] || 0} karya</small>
          </div>
        </button>`
      )
      .join("");
  }

  function renderKaryaCardsHtml(items) {
    return items
      .map((item) => {
        const isFav = state.favoriteIds.has(item.id);
        const isPrac = state.practicedIds.has(item.id);
        const isSel = state.selectedId === item.id;
        const jenisLabel = item.jenis === "PUISI" ? "Puisi" : "Pantun";
        const num = String(item.nomor).padStart(3, "0");
        return `
        <div class="karya-card ${isSel ? "selected" : ""} ${isPrac ? "practiced" : ""}" data-open-id="${item.id}" role="button" tabindex="0">
          <div class="card-top">
            <div class="card-badges">
              <span class="num-pill">${categoryEmoji(item.kategori)} ${jenisLabel} #${num}</span>
              <span class="jenjang-pill">${escapeHtml(item.jenjang)}</span>
              ${isPrac ? '<span title="Sudah dilatih">✅</span>' : ""}
            </div>
            <button class="fav-icon-btn" data-toggle-fav="${item.id}" type="button" aria-label="Simpan favorit">
              ${isFav ? "❤️" : "🤍"}
            </button>
          </div>
          <h3>${escapeHtml(item.judul)}</h3>
          <p class="karya-preview">${escapeHtml(previewLines(item.isi))}</p>
          <div class="card-foot">
            <span>${escapeHtml(item.kategori)}</span>
            <span>•</span>
            <strong>${escapeHtml(item.acara)}</strong>
          </div>
        </div>`;
      })
      .join("");
  }

  function renderKoleksi() {
    if (state.tab !== "puisi" && state.tab !== "pantun") return;
    const isPuisi = state.tab === "puisi";
    const totalCount = isPuisi ? state.puisiList.length : state.pantunList.length;
    const f = isPuisi ? state.puisiFilter : state.pantunFilter;
    const cats = isPuisi ? state.puisiCategories : state.pantunCategories;
    const secs = isPuisi ? PUISI_JENJANG : PANTUN_ACARA;
    const filtered = getFilteredKoleksi();

    el.koleksiBannerImg.src = isPuisi ? "/img/img_puisi_banner.jpg" : "/img/img_pantun_banner.jpg";
    el.koleksiCountPill.textContent = `Menampilkan ${filtered.length} dari ${totalCount}`;
    el.koleksiHeadline.textContent = isPuisi
      ? `${totalCount.toLocaleString("id-ID")} Puisi Islami`
      : `${totalCount.toLocaleString("id-ID")} Pantun Islami`;
    el.koleksiSubheadline.textContent = isPuisi
      ? "Syair indah untuk lomba, hafalan, & perenungan santri"
      : "Pantun berima a-b-a-b untuk MC, salam, & nasihat TPA";

    el.koleksiSearchInput.value = f.query;
    el.koleksiSearchInput.placeholder = isPuisi
      ? "Cari judul, nomor (#750), bait puisi, atau hikmah..."
      : "Cari judul, nomor (#750), sampiran, atau isi pantun...";
    el.btnClearSearch.classList.toggle("hidden", !f.query);

    el.koleksiCategoryChips.innerHTML = cats
      .map(
        (c) => `<button class="chip ${c === f.cat ? "active" : ""}" data-cat="${escapeHtml(c)}" type="button">${escapeHtml(c)}</button>`
      )
      .join("");

    el.koleksiSecondaryChips.innerHTML = secs
      .map(
        (s) =>
          `<button class="chip secondary ${s === f.secondary ? "active" : ""}" data-sec="${escapeHtml(s)}" type="button">${escapeHtml(
            s === "Semua" ? (isPuisi ? "Semua Jenjang" : "Semua Acara") : s
          )}</button>`
      )
      .join("");

    if (filtered.length > 40) {
      const step = Math.floor(filtered.length / 4);
      const points = [0, step, step * 2, step * 3];
      el.koleksiJumpChips.innerHTML =
        `<span class="jump-label">Lompat cepat:</span>` +
        points
          .map((idx) => `<button class="chip" data-jump-idx="${idx}" type="button">#${filtered[idx].nomor}</button>`)
          .join("");
      el.koleksiJumpChips.classList.remove("hidden");
    } else {
      el.koleksiJumpChips.innerHTML = "";
      el.koleksiJumpChips.classList.add("hidden");
    }

    if (filtered.length === 0) {
      el.koleksiGrid.innerHTML = "";
      el.koleksiLoadMoreWrap.classList.add("hidden");
      el.koleksiEmpty.classList.remove("hidden");
    } else {
      el.koleksiEmpty.classList.add("hidden");
      const visible = filtered.slice(0, state.koleksiLimit);
      el.koleksiGrid.innerHTML = renderKaryaCardsHtml(visible);
      if (filtered.length > state.koleksiLimit) {
        const rem = filtered.length - state.koleksiLimit;
        el.btnLoadMoreKoleksi.textContent = `Tampilkan Lebih Banyak (+${Math.min(PAGE_SIZE, rem)} dari ${rem} tersisa)`;
        el.koleksiLoadMoreWrap.classList.remove("hidden");
      } else {
        el.koleksiLoadMoreWrap.classList.add("hidden");
      }
    }
  }

  function renderFavorit() {
    const total = Math.max(1, state.allKarya.length);
    const prac = state.practicedIds.size;
    const fav = state.favoriteIds.size;
    const badge =
      prac >= 100
        ? "Pujangga Utama TPA"
        : prac >= 30
        ? "Bintang Pentas TPA"
        : prac >= 10
        ? "Santri Tekun"
        : "Santri Pemula";

    el.favoritRankPill.textContent = `🏆 Peringkat: ${badge}`;
    el.favoritPracticedNumber.textContent = prac;
    el.favoritProgressFill.style.width = `${Math.min(100, (prac / total) * 100)}%`;
    el.segFavorit.textContent = `❤️ Favorit (${fav})`;
    el.segPracticed.textContent = `✅ Sudah Dilatih (${prac})`;
    el.segFavorit.classList.toggle("active", !state.favoritFilter.practicedOnly);
    el.segPracticed.classList.toggle("active", state.favoritFilter.practicedOnly);

    el.favoritJenisChips.querySelectorAll("[data-jenis]").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-jenis") === state.favoritFilter.jenis);
    });

    const saved = getSavedKarya();
    if (saved.length === 0) {
      el.favoritGrid.innerHTML = "";
      el.favoritEmpty.classList.remove("hidden");
      el.favoritEmptyTitle.textContent = state.favoritFilter.practicedOnly
        ? "Belum ada karya yang ditandai selesai dilatih"
        : "Belum ada Puisi atau Pantun favorit";
      el.btnFavoritExplore.textContent = `✨ Jelajahi ${state.allKarya.length.toLocaleString("id-ID")} Karya`;
    } else {
      el.favoritEmpty.classList.add("hidden");
      el.favoritGrid.innerHTML = renderKaryaCardsHtml(saved);
    }
  }

  function renderDetailAndStage() {
    const karya = state.allKarya.find((x) => x.id === state.selectedId);
    const hasDetail = Boolean(karya);
    const isDesktopSplit = window.matchMedia("(min-width: 1024px)").matches && hasDetail;

    el.workspace.classList.toggle("split-active", isDesktopSplit);
    el.detailPane.classList.toggle("hidden", !hasDetail);

    if (!karya) {
      el.stageOverlay.classList.add("hidden");
      stopAutoScroll();
      stopTts();
      return;
    }

    const num = String(karya.nomor).padStart(3, "0");
    const jenisLabel = karya.jenis === "PUISI" ? "Puisi" : "Pantun";
    const isFav = state.favoriteIds.has(karya.id);
    const isPrac = state.practicedIds.has(karya.id);
    const sz = TEXT_SIZES[state.textSizeIdx];

    el.detailTopLabel.textContent = `${jenisLabel} #${num}`;
    el.detailTopCategory.textContent = karya.kategori;
    el.detailFavBtn.textContent = isFav ? "❤️" : "🤍";
    el.detailJenjangBadge.textContent = karya.jenjang;
    el.detailAcaraBadge.textContent = karya.acara;
    el.btnCycleTextSize.textContent = `Aa ${sz.label}`;
    el.btnStageTextSize.textContent = `Aa ${sz.label}`;
    el.detailJudul.textContent = karya.judul;
    el.detailHikmah.textContent = karya.hikmah;
    el.detailTips.textContent = karya.tipsPentas;
    el.btnDetailPracticed.textContent = isPrac ? "✅ Sudah Dilatih" : "⭕ Tandai Hafal";
    el.btnDetailTts.textContent = state.speaking ? "⏹ Hentikan" : "🔊 Bacakan";

    el.detailBody.className = `manuscript-body size-${sz.key}`;
    if (karya.jenis === "PANTUN") {
      const lines = karya.isi.split("\n").map((l) => l.trim()).filter(Boolean);
      const sampiran = lines.slice(0, 2).join("\n");
      const isiPantun = lines.slice(2).join("\n");
      el.detailBody.innerHTML = `
        <div class="pantun-sampiran">${escapeHtml(sampiran)}</div>
        ${isiPantun ? `<div class="pantun-isi">${escapeHtml(isiPantun)}</div>` : ""}
      `;
    } else {
      const baits = karya.isi.split("\n\n").map((b) => b.trim()).filter(Boolean);
      el.detailBody.innerHTML = baits.map((b) => `<div>${escapeHtml(b)}</div>`).join("");
    }

    // Stage Overlay
    el.stageOverlay.classList.toggle("hidden", !state.stageMode);
    if (state.stageMode) {
      el.stageJudul.textContent = karya.judul;
      el.stageBody.className = `stage-body size-${sz.key}`;
      const baits = karya.isi.split("\n\n").map((b) => b.trim()).filter(Boolean);
      el.stageBody.innerHTML = baits.map((b) => `<div>${escapeHtml(b)}</div>`).join("");
      el.stageTips.textContent = `Tips Pentas: ${karya.tipsPentas}`;
      el.btnStageAutoScroll.textContent = state.autoScrolling ? "⏸ Jeda Gulir" : "▶ Gulir Otomatis";
    } else {
      stopAutoScroll();
    }
  }

  function renderAll() {
    applyTheme();
    renderNavCounts();
    el.viewBeranda.classList.toggle("active", state.tab === "beranda");
    el.viewKoleksi.classList.toggle("active", state.tab === "puisi" || state.tab === "pantun");
    el.viewFavorit.classList.toggle("active", state.tab === "favorit");
    renderBeranda();
    renderKoleksi();
    renderFavorit();
    renderDetailAndStage();
  }

  function switchTab(tab) {
    state.tab = tab;
    state.koleksiLimit = PAGE_SIZE;
    if (tab === "beranda") {
      state.selectedId = null;
    }
    renderAll();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function openDetail(id, stageMode = false) {
    stopTts();
    stopAutoScroll();
    state.selectedId = id;
    state.stageMode = stageMode;
    renderAll();
    if (el.detailScroll) el.detailScroll.scrollTop = 0;
    if (el.stageScroll) el.stageScroll.scrollTop = 0;
  }

  function openRandom(jenis = null, stageMode = false) {
    const pool =
      jenis === "PUISI" ? state.puisiList : jenis === "PANTUN" ? state.pantunList : state.allKarya;
    if (!pool.length) return;
    const picked = pool[Math.floor(Math.random() * pool.length)];
    openDetail(picked.id, stageMode);
  }

  function navigateAdjacent(offset) {
    const current = state.allKarya.find((x) => x.id === state.selectedId);
    if (!current) return;
    const pool = current.jenis === "PUISI" ? state.puisiList : state.pantunList;
    const idx = pool.findIndex((x) => x.id === current.id);
    if (idx < 0 || !pool.length) return;
    const nextIdx = (idx + offset + pool.length) % pool.length;
    openDetail(pool[nextIdx].id, state.stageMode);
  }

  function toggleFav(id) {
    if (state.favoriteIds.has(id)) {
      state.favoriteIds.delete(id);
    } else {
      state.favoriteIds.add(id);
    }
    saveSet(STORAGE_KEYS.fav, state.favoriteIds);
    renderAll();
  }

  function togglePracticed(id) {
    if (state.practicedIds.has(id)) {
      state.practicedIds.delete(id);
    } else {
      state.practicedIds.add(id);
    }
    saveSet(STORAGE_KEYS.practiced, state.practicedIds);
    renderAll();
  }

  function stopTts() {
    if ("speechSynthesis" in window) {
      window.speechSynthesis.cancel();
    }
    state.speaking = false;
    if (el.btnDetailTts) el.btnDetailTts.textContent = "🔊 Bacakan";
  }

  function toggleTts() {
    const karya = state.allKarya.find((x) => x.id === state.selectedId);
    if (!karya) return;
    if (!("speechSynthesis" in window)) {
      showToast("Browser ini belum mendukung pembacaan suara otomatis.");
      return;
    }
    if (state.speaking) {
      stopTts();
      return;
    }
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(`${karya.judul}. ${karya.isi}`);
    utter.lang = "id-ID";
    utter.rate = 0.92;
    utter.onend = () => {
      state.speaking = false;
      el.btnDetailTts.textContent = "🔊 Bacakan";
    };
    utter.onerror = () => {
      state.speaking = false;
      el.btnDetailTts.textContent = "🔊 Bacakan";
    };
    state.speaking = true;
    el.btnDetailTts.textContent = "⏹ Hentikan";
    window.speechSynthesis.speak(utter);
  }

  function stopAutoScroll() {
    state.autoScrolling = false;
    clearInterval(state.scrollTimer);
    state.scrollTimer = null;
    if (el.btnStageAutoScroll) el.btnStageAutoScroll.textContent = "▶ Gulir Otomatis";
  }

  function toggleAutoScroll() {
    if (state.autoScrolling) {
      stopAutoScroll();
      return;
    }
    state.autoScrolling = true;
    el.btnStageAutoScroll.textContent = "⏸ Jeda Gulir";
    state.scrollTimer = setInterval(() => {
      if (!state.autoScrolling || !state.stageMode) {
        stopAutoScroll();
        return;
      }
      el.stageScroll.scrollTop += 1;
      if (el.stageScroll.scrollTop + el.stageScroll.clientHeight >= el.stageScroll.scrollHeight - 2) {
        stopAutoScroll();
      }
    }, SPEED_DELAYS[state.scrollSpeed]);
  }

  // Event Listeners
  document.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.getAttribute("data-tab")));
  });

  document.getElementById("btnHeroPuisi").addEventListener("click", () => switchTab("puisi"));
  document.getElementById("btnHeroPantun").addEventListener("click", () => switchTab("pantun"));
  document.getElementById("btnAllPuisiLink").addEventListener("click", () => switchTab("puisi"));
  document.getElementById("btnAllPantunLink").addEventListener("click", () => switchTab("pantun"));
  document.getElementById("btnQuickRandomPuisi").addEventListener("click", () => openRandom("PUISI", false));
  document.getElementById("btnQuickRandomPantun").addEventListener("click", () => openRandom("PANTUN", false));
  document.getElementById("btnQuickStageMode").addEventListener("click", () => openRandom(null, true));
  document.getElementById("btnSidebarStageRandom").addEventListener("click", () => openRandom(null, true));
  document.getElementById("btnKoleksiRandom").addEventListener("click", () =>
    openRandom(state.tab === "puisi" ? "PUISI" : "PANTUN", false)
  );
  el.btnFavoritExplore.addEventListener("click", () => switchTab("puisi"));

  const toggleDark = () => {
    state.darkMode = !state.darkMode;
    safeStorageSet(STORAGE_KEYS.dark, state.darkMode ? "1" : "0");
    applyTheme();
  };
  document.getElementById("btnSidebarDarkMode").addEventListener("click", toggleDark);
  document.getElementById("btnMobileDarkMode").addEventListener("click", toggleDark);

  el.koleksiSearchInput.addEventListener("input", (e) => {
    const f = state.tab === "puisi" ? state.puisiFilter : state.pantunFilter;
    f.query = e.target.value;
    state.koleksiLimit = PAGE_SIZE;
    renderKoleksi();
  });

  el.btnClearSearch.addEventListener("click", () => {
    const f = state.tab === "puisi" ? state.puisiFilter : state.pantunFilter;
    f.query = "";
    state.koleksiLimit = PAGE_SIZE;
    renderKoleksi();
  });

  document.getElementById("btnResetKoleksiFilters").addEventListener("click", () => {
    const f = state.tab === "puisi" ? state.puisiFilter : state.pantunFilter;
    f.query = "";
    f.cat = "Semua";
    f.secondary = "Semua";
    state.koleksiLimit = PAGE_SIZE;
    renderKoleksi();
  });

  el.btnLoadMoreKoleksi.addEventListener("click", () => {
    state.koleksiLimit += PAGE_SIZE;
    renderKoleksi();
  });

  el.segFavorit.addEventListener("click", () => {
    state.favoritFilter.practicedOnly = false;
    renderFavorit();
  });
  el.segPracticed.addEventListener("click", () => {
    state.favoritFilter.practicedOnly = true;
    renderFavorit();
  });
  el.favoritJenisChips.addEventListener("click", (e) => {
    const btn = e.target.closest("[data-jenis]");
    if (!btn) return;
    state.favoritFilter.jenis = btn.getAttribute("data-jenis");
    renderFavorit();
  });

  // Delegated clicks for cards, categories, chips
  document.body.addEventListener("click", (e) => {
    const favBtn = e.target.closest("[data-toggle-fav]");
    if (favBtn) {
      e.stopPropagation();
      toggleFav(favBtn.getAttribute("data-toggle-fav"));
      return;
    }

    const openBtn = e.target.closest("[data-open-id]");
    if (openBtn) {
      openDetail(openBtn.getAttribute("data-open-id"), false);
      return;
    }

    const catPuisi = e.target.closest("[data-open-cat-puisi]");
    if (catPuisi) {
      state.puisiFilter = { query: "", cat: catPuisi.getAttribute("data-open-cat-puisi"), secondary: "Semua" };
      switchTab("puisi");
      return;
    }

    const catPantun = e.target.closest("[data-open-cat-pantun]");
    if (catPantun) {
      state.pantunFilter = { query: "", cat: catPantun.getAttribute("data-open-cat-pantun"), secondary: "Semua" };
      switchTab("pantun");
      return;
    }

    const quickAcara = e.target.closest("[data-quick-acara]");
    if (quickAcara) {
      state.pantunFilter = { query: "", cat: "Semua", secondary: quickAcara.getAttribute("data-quick-acara") };
      switchTab("pantun");
      return;
    }

    const catChip = e.target.closest("#koleksiCategoryChips [data-cat]");
    if (catChip) {
      const f = state.tab === "puisi" ? state.puisiFilter : state.pantunFilter;
      f.cat = catChip.getAttribute("data-cat");
      state.koleksiLimit = PAGE_SIZE;
      renderKoleksi();
      return;
    }

    const secChip = e.target.closest("#koleksiSecondaryChips [data-sec]");
    if (secChip) {
      const f = state.tab === "puisi" ? state.puisiFilter : state.pantunFilter;
      f.secondary = secChip.getAttribute("data-sec");
      state.koleksiLimit = PAGE_SIZE;
      renderKoleksi();
      return;
    }

    const jumpChip = e.target.closest("[data-jump-idx]");
    if (jumpChip) {
      const idx = Number(jumpChip.getAttribute("data-jump-idx"));
      if (idx + 12 > state.koleksiLimit) {
        state.koleksiLimit = idx + PAGE_SIZE;
        renderKoleksi();
      }
      const cards = el.koleksiGrid.querySelectorAll(".karya-card");
      if (cards[idx]) {
        cards[idx].scrollIntoView({ behavior: "smooth", block: "start" });
      }
    }
  });

  // Detail & Stage controls
  document.getElementById("btnDetailClose").addEventListener("click", () => {
    state.selectedId = null;
    state.stageMode = false;
    renderAll();
  });
  el.detailFavBtn.addEventListener("click", () => state.selectedId && toggleFav(state.selectedId));
  el.btnDetailPracticed.addEventListener("click", () => state.selectedId && togglePracticed(state.selectedId));
  el.btnDetailTts.addEventListener("click", toggleTts);
  document.getElementById("btnDetailStage").addEventListener("click", () => {
    state.stageMode = true;
    renderDetailAndStage();
  });
  document.getElementById("btnStageClose").addEventListener("click", () => {
    state.stageMode = false;
    renderDetailAndStage();
  });

  const cycleTextSize = () => {
    state.textSizeIdx = (state.textSizeIdx + 1) % TEXT_SIZES.length;
    safeStorageSet(STORAGE_KEYS.textSize, String(state.textSizeIdx));
    renderDetailAndStage();
  };
  el.btnCycleTextSize.addEventListener("click", cycleTextSize);
  el.btnStageTextSize.addEventListener("click", cycleTextSize);
  el.btnStageAutoScroll.addEventListener("click", toggleAutoScroll);

  document.querySelectorAll(".speed-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.scrollSpeed = btn.getAttribute("data-speed");
      document.querySelectorAll(".speed-btn").forEach((b) => b.classList.toggle("active", b === btn));
      if (state.autoScrolling) {
        stopAutoScroll();
        toggleAutoScroll();
      }
    });
  });

  document.getElementById("btnDetailPrev").addEventListener("click", () => navigateAdjacent(-1));
  document.getElementById("btnDetailNext").addEventListener("click", () => navigateAdjacent(1));

  document.getElementById("btnDetailCopy").addEventListener("click", async () => {
    const karya = state.allKarya.find((x) => x.id === state.selectedId);
    if (!karya) return;
    const text = `${karya.judul}\n\n${karya.isi}\n\n— Gudang Puisi Islami TPA (kangbas.my.id)`;
    try {
      await navigator.clipboard.writeText(text);
      showToast("Teks disalin ke papan klip!");
    } catch {
      showToast("Gagal menyalin otomatis. Silakan salin manual.");
    }
  });

  document.getElementById("btnDetailShare").addEventListener("click", async () => {
    const karya = state.allKarya.find((x) => x.id === state.selectedId);
    if (!karya) return;
    const jenisLabel = karya.jenis === "PUISI" ? "Puisi Islami" : "Pantun Islami";
    const shareText = `*${karya.judul}*\n(${jenisLabel} • ${karya.kategori})\n\n${karya.isi}\n\nHikmah: ${karya.hikmah}\n\nhttps://kangbas.my.id`;
    if (navigator.share) {
      try {
        await navigator.share({ title: karya.judul, text: shareText, url: "https://kangbas.my.id" });
        return;
      } catch {
        // fallback to clipboard
      }
    }
    try {
      await navigator.clipboard.writeText(shareText);
      showToast("Teks siap bagikan telah disalin!");
    } catch {
      showToast("Bagikan tautan: https://kangbas.my.id");
    }
  });

  document.body.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      if (state.stageMode) {
        state.stageMode = false;
        renderDetailAndStage();
      } else if (state.selectedId) {
        state.selectedId = null;
        renderAll();
      }
      return;
    }
    if ((e.key === "Enter" || e.key === " ") && e.target.matches?.(".karya-card[data-open-id]")) {
      e.preventDefault();
      openDetail(e.target.getAttribute("data-open-id"), false);
    }
  });

  window.addEventListener("resize", () => {
    if (state.selectedId) renderDetailAndStage();
  });

  function startLoad() {
    loadAllData().catch((err) => {
      console.error(err);
      el.loadingBanner.innerHTML = `
        <div>
          <p style="margin:0 0 8px;">Gagal memuat data puisi &amp; pantun. Periksa koneksi lalu coba lagi.</p>
          <button id="btnRetryLoad" class="btn-tonal" type="button">Coba Muat Ulang</button>
        </div>
      `;
      const retryBtn = document.getElementById("btnRetryLoad");
      if (retryBtn) retryBtn.addEventListener("click", startLoad);
    });
  }

  applyTheme();
  startLoad();
})();
