# Panduan Deploy ke Cloudflare (`kangbas.my.id`)

Proyek ini sudah dikonfigurasi agar bisa di-deploy **tanpa gagal** ke **Cloudflare Workers (Static Assets)** maupun **Cloudflare Pages**, tanpa perlu build Node.js/npm.

## Opsi 1 — Cloudflare Workers & Pages via GitHub (Direkomendasikan)
File `wrangler.jsonc` sudah tersedia di root proyek dan langsung mengarahkan aset statis ke folder `./web`.
1. Push proyek ini ke repository GitHub Anda.
2. Buka Dashboard Cloudflare → **Workers & Pages** → **Create** → **Import a repository**.
3. Pilih repository ini. Pengaturan default:
   - **Build command:** *(kosongkan)*
   - **Deploy command:** `npx wrangler deploy` (otomatis membaca `wrangler.jsonc`)
4. Klik **Deploy**.
5. Setelah berhasil, buka **Settings → Domains & Routes → Add → Custom Domain** dan masukkan **`kangbas.my.id`**.

## Opsi 2 — Cloudflare Pages (Direct Upload / Git)
- **Jika via Git ke Pages:**
  - **Framework preset:** `None`
  - **Build command:** *(kosongkan)*
  - **Build output directory:** `web`
- **Jika via Direct Upload ZIP:**
  - Kompres **isi di dalam folder `web/`** (sehingga `index.html`, `styles.css`, `app.js`, `_headers`, `data/`, dan `img/` berada langsung di root ZIP).
  - Unggah di **Workers & Pages → Create → Pages → Upload assets**.

## Ringkasan Konfigurasi Anti-Gagal
- `wrangler.jsonc`: konfigurasi murni **Static Assets** (`./web`) tanpa entry point Worker (`main`), sehingga tidak akan error *Missing entry-point*.
- `web/data/karya.json`: seluruh **1.000 Puisi + 1.000 Pantun** digabung menjadi **1 file JSON** sehingga cepat dimuat di jaringan Indonesia dan bebas error request parsial.
- `web/_headers`: header keamanan, MIME type `application/manifest+json` & `application/json`, dan aturan cache optimal.
- `web/.assetsignore`: menyembunyikan file dokumentasi ini dari URL publik.
- Semua path aset (`styles.css`, `app.js`, `data/karya.json`, `img/*`, `site.webmanifest`) memakai root-relative path (`/`) agar aman terhadap SPA fallback routing Cloudflare.
