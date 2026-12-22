# Panduan Upload Web ke Domain `kangbas.my.id`

Folder `/web/` berisi versi web responsif (tampilan **PC Desktop** + **Tablet** + **HP**) dari **Gudang Puisi Islami** dengan seluruh **1.000 Puisi Islami** dan **1.000 Pantun Islami**.

## Cara Deploy (Sangat Mudah, Tanpa Server Node.js)

1. Unduh atau ekspor seluruh **isi di dalam folder `/web/`**:
   - `index.html`
   - `styles.css`
   - `app.js`
   - `site.webmanifest`
   - `data/` (seluruh file JSON + `files.json`)
   - `img/` (seluruh gambar `.jpg`)
2. Unggah semua file tersebut ke folder root web hosting domain `kangbas.my.id` (biasanya `public_html/` di cPanel, atau direktori root Netlify / Vercel / Cloudflare Pages / GitHub Pages).
3. Buka **`https://kangbas.my.id`** melalui browser PC atau HP:
   - Pada layar PC/Laptop (`>= 1024px`), sidebar navigasi permanen dan **Master-Detail Split View** aktif otomatis.
   - Pada layar HP/Tablet, tata letak menyesuaikan otomatis menjadi navigasi bawah dan pembaca layar penuh.
