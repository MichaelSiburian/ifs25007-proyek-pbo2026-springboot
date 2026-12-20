package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.adapter.json.Json;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.usecase.Upload;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.Html;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Halaman yang tampilannya berupa markup HTML (kelas CSS prototipe DelShare). Klik pada elemen ber-atribut
 * data-act dikirim ke server lewat {@link #act}; nilai input bernama di dalam data-scope ikut dikirim.
 *
 * <p>Atribut tambahan agar perilaku prototipe bisa ditiru tanpa komponen Vaadin:
 * <ul>
 *   <li>{@code data-toggle="id"}: buka/tutup elemen (dropdown, lembar/sheet) di sisi klien.</li>
 *   <li>{@code data-confirm="teks"}: minta konfirmasi sebelum aksi dikirim.</li>
 *   <li>{@code data-pv="nama" data-val="nilai"}: chip pilihan; mengisi input tersembunyi bernama sama.</li>
  *   <li>{@code data-cls-on/data-cls-off}: kelas tombol saat terpilih/tidak pada grup data-pv.</li>
 *   <li>{@code data-fill="nama" data-val="nilai"}: mengisi input bernama (mis. pindai simulasi).</li>
 *   <li>{@code data-slot="kunci:indeks"}: slot foto prototipe; foto diperkecil lalu dikirim ke {@link #upload}.</li>
 *   <li>{@code input type=file data-file="kunci"}: unggah berkas apa adanya (dokumen) ke {@link #upload}.</li>
 *   <li>{@code input data-filter="id"}: menyaring anak .li pada elemen #id sambil mengetik.</li>
 *   <li>{@code input type=checkbox data-multi}: nilai yang dicentang digabung dengan "|".</li>
 * </ul>
 */
abstract class HtmlPage extends Div {

    private static final String JS = """
            if (this.__ds) { return; }
            this.__ds = true;
            const el = this;
            const collect = (t) => {
              const scope = t.closest('[data-scope]') || el;
              const f = {};
              scope.querySelectorAll('input[name],select[name],textarea[name]').forEach((i) => {
                if (i.type === 'file') { return; }
                if (i.type === 'checkbox' && i.dataset.multi !== undefined) {
                  if (!(i.name in f)) { f[i.name] = ''; }
                  if (i.checked) { f[i.name] = f[i.name] ? f[i.name] + '|' + i.value : i.value; }
                }
                else if (i.type === 'checkbox') { f[i.name] = String(i.checked); }
                else if (i.type === 'radio') { if (i.checked) { f[i.name] = i.value; } }
                else { f[i.name] = i.value; }
              });
              return JSON.stringify(f);
            };
            const send = (action, arg, t) => el.$server.act(action, arg || '', collect(t));
            const shrink = (file, max) => new Promise((res, rej) => {
              const fr = new FileReader();
              fr.onerror = rej;
              fr.onload = () => {
                const im = new Image();
                im.onerror = rej;
                im.onload = () => {
                  const k = Math.min(1, max / Math.max(im.width, im.height));
                  const c = document.createElement('canvas');
                  c.width = Math.round(im.width * k); c.height = Math.round(im.height * k);
                  c.getContext('2d').drawImage(im, 0, 0, c.width, c.height);
                  res(c.toDataURL('image/jpeg', .82));
                };
                im.src = fr.result;
              };
              fr.readAsDataURL(file);
            });
            const raw = (file) => new Promise((res, rej) => {
              const fr = new FileReader(); fr.onerror = rej; fr.onload = () => res(fr.result); fr.readAsDataURL(file);
            });
            const toast = (m) => {
              const t = document.createElement('div'); t.className = 'toast tbad'; t.setAttribute('role', 'alert'); t.textContent = m;
              document.body.appendChild(t); setTimeout(() => t.remove(), 3500);
            };
            const pickSlot = (s) => {
              const f = document.createElement('input');
              f.type = 'file'; f.accept = 'image/*';
              f.onchange = async () => {
                const file = f.files[0];
                if (!file) { return; }
                if (!file.type.startsWith('image/')) { toast('Pilih berkas gambar (JPG, PNG, WebP, atau GIF).'); return; }
                try {
                  const data = await shrink(file, Number(s.dataset.max || 1280));
                  s.innerHTML = '<img src="' + data + '" alt="">';
                  s.classList.add('filled');
                  el.$server.upload(s.dataset.slot, 'foto.jpg', data);
                } catch (err) { toast('Foto tidak dapat dibaca.'); }
              };
              f.click();
            };
            const loadScript = (src) => new Promise((res, rej) => {
              const sc = document.createElement('script');
              sc.src = src; sc.onload = res; sc.onerror = rej;
              document.head.appendChild(sc);
            });
            const stopScan = () => {
              const cur = el.__scan;
              el.__scan = null;
              if (cur) {
                cur.running = false;
                cur.stream.getTracks().forEach((t) => t.stop());
              }
            };
            const startScan = async (btn) => {
              const wrap = btn.closest('[data-scan-wrap]');
              const video = wrap.querySelector('[data-scan-video]');
              const status = wrap.querySelector('[data-scan-status]');
              const input = wrap.querySelector('input[name=code]');
              const say = (m) => { status.textContent = m; };
              stopScan();
              if (!window.isSecureContext) { say('Kamera hanya bisa dipakai lewat HTTPS atau localhost. Ketik kodenya di bawah.'); return; }
              if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) { say('Browser ini tidak mendukung kamera. Ketik kodenya di bawah.'); return; }
              let stream;
              try {
                stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: 'environment' } }, audio: false });
              } catch (err) { say('Kamera tidak diizinkan atau tidak ditemukan. Ketik kodenya di bawah.'); return; }
              const cur = { running: true, stream: stream };
              el.__scan = cur;
              video.srcObject = stream;
              video.style.display = 'block';
              try { await video.play(); } catch (err) { /* diputar otomatis oleh browser */ }
              let detector = null;
              if ('BarcodeDetector' in window) {
                try { detector = new BarcodeDetector({ formats: ['qr_code'] }); } catch (err) { detector = null; }
              }
              if (!detector && !window.jsQR) {
                try { await loadScript('/js/jsQR.js'); } catch (err) { stopScan(); say('Pemindai gagal dimuat. Ketik kodenya di bawah.'); return; }
              }
              say('Arahkan kamera ke QR Code peminjam...');
              const canvas = document.createElement('canvas');
              const ctx = canvas.getContext('2d', { willReadFrequently: true });
              const tick = async () => {
                if (!cur.running) { return; }
                if (!document.body.contains(video)) { stopScan(); return; }
                if (video.readyState >= 2 && video.videoWidth > 0) {
                  const k = Math.min(1, 640 / video.videoWidth);
                  canvas.width = Math.round(video.videoWidth * k);
                  canvas.height = Math.round(video.videoHeight * k);
                  ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
                  let text = null;
                  try {
                    if (detector) {
                      const found = await detector.detect(canvas);
                      if (found.length > 0) { text = found[0].rawValue; }
                    } else {
                      const px = ctx.getImageData(0, 0, canvas.width, canvas.height);
                      const r = window.jsQR(px.data, canvas.width, canvas.height, { inversionAttempts: 'dontInvert' });
                      if (r) { text = r.data; }
                    }
                  } catch (err) { text = null; }
                  if (text) {
                    stopScan();
                    say('QR terbaca, memeriksa...');
                    input.value = text;
                    send('confirm', input.dataset.arg, input);
                    return;
                  }
                }
                setTimeout(() => requestAnimationFrame(tick), 120);
              };
              tick();
            };
            el.addEventListener('click', (e) => {
              const tg = e.target.closest('[data-toggle]');
              if (tg && el.contains(tg)) {
                e.stopPropagation();
                e.preventDefault();
                const d = document.getElementById(tg.dataset.toggle);
                if (d) { d.hidden = !d.hidden; }
                return;
              }
              const ov = e.target.classList && e.target.classList.contains('ov') ? e.target : null;
              if (ov && el.contains(ov) && ov.id) { ov.hidden = true; return; }
              const pv = e.target.closest('[data-pv]');
              if (pv && el.contains(pv)) {
                const n = pv.dataset.pv;
                const scope = pv.closest('[data-scope]') || el;
                const inp = scope.querySelector('input[name="' + n + '"]') || el.querySelector('input[name="' + n + '"]');
                if (inp) { inp.value = pv.dataset.val; }
                el.querySelectorAll('[data-pv="' + n + '"]').forEach((c) => {
                  c.classList.toggle('on', c === pv);
                  if (c.dataset.clsOn) { c.className = c === pv ? c.dataset.clsOn : c.dataset.clsOff; }
                });
              }
              const sb = e.target.closest('[data-scan-start]');
              if (sb && el.contains(sb)) { e.preventDefault(); startScan(sb); return; }
              const fl = e.target.closest('[data-fill]');
              if (fl && el.contains(fl)) {
                const inp = el.querySelector('input[name="' + fl.dataset.fill + '"]');
                if (inp) { inp.value = fl.dataset.val; inp.focus(); }
                return;
              }
              const s = e.target.closest('[data-slot]');
              if (s && el.contains(s)) { pickSlot(s); return; }
              const t = e.target.closest('[data-act]');
              if (t && el.contains(t)) {
                if (t.tagName === 'A' && t.dataset.act === 'go' && (e.ctrlKey || e.metaKey || e.shiftKey || e.altKey)) { return; }
                e.preventDefault();
                if (t.dataset.confirm && !window.confirm(t.dataset.confirm)) { return; }
                send(t.dataset.act, t.dataset.arg, t);
              }
            });
            el.addEventListener('keydown', (e) => {
              if (e.key !== 'Enter') { return; }
              const t = e.target.closest('[data-enter]');
              if (t && el.contains(t)) { e.preventDefault(); send(t.dataset.enter, t.dataset.arg, t); }
            });
            el.addEventListener('input', (e) => {
              const i = e.target;
              if (i.dataset && i.dataset.filter !== undefined) {
                const q = i.value.toLowerCase();
                el.querySelectorAll('#' + i.dataset.filter + ' > .li, #' + i.dataset.filter + ' tr[data-row]').forEach((r) => {
                  r.style.display = r.textContent.toLowerCase().includes(q) ? '' : 'none';
                });
              }
            });
            el.addEventListener('change', async (e) => {
              const i = e.target;
              if (i.type === 'checkbox' && i.dataset.multi !== undefined) {
                const sum = el.querySelector('[data-sum="' + i.name + '"]');
                if (sum) {
                  const v = [...el.querySelectorAll('input[name="' + i.name + '"][data-multi]:checked')].map((x) => x.value);
                  sum.textContent = v.length ? v.join(', ') : (sum.dataset.ph || '');
                  sum.style.color = v.length ? 'var(--tx)' : 'var(--mu)';
                }
              }
              if (i.type === 'file' && i.dataset.file !== undefined) {
                const file = i.files[0];
                i.value = '';
                if (!file) { return; }
                if (file.size > 5 * 1024 * 1024) { toast('Ukuran berkas maksimal 5 MB.'); return; }
                try {
                  if (file.type.startsWith('image/') && i.dataset.shrink !== undefined) {
                    const data = await shrink(file, 1280);
                    el.$server.upload(i.dataset.file, file.name.replace(/\\.[^.]+$/, '') + '.jpg', data);
                  } else {
                    el.$server.upload(i.dataset.file, file.name, await raw(file));
                  }
                } catch (err) { toast('Berkas tidak dapat dibaca.'); }
                return;
              }
              const t = i.closest('[data-change]');
              if (t && el.contains(t)) { send(t.dataset.change, t.dataset.arg, t); }
            });
            if (!window.__dsDd) {
              window.__dsDd = true;
              document.addEventListener('click', () => { const d = document.getElementById('dd'); if (d) { d.hidden = true; } });
            }
            """;

    private final Map<String, Upload> uploads = new TreeMap<>();

    /**
     * Memuat lapisan efek prototipe (tema gelap, mode ringan, musik, partikel) satu kali per tab. Font Google
     * dimuat tanpa memblokir render pertama (media=print lalu diganti all saat selesai diunduh).
     */
    private static final String FX = "if (!window.__dsFxLoad) { window.__dsFxLoad = 1;"
            + " const s = document.createElement('script'); s.src = 'delshare-fx.js'; s.defer = true;"
            + " document.head.appendChild(s);"
            + " const pc = document.createElement('link'); pc.rel = 'preconnect'; pc.href = 'https://fonts.gstatic.com';"
            + " pc.crossOrigin = ''; document.head.appendChild(pc);"
            + " const f = document.createElement('link'); f.rel = 'stylesheet'; f.media = 'print';"
            + " f.href = 'https://fonts.googleapis.com/css2?family=Ubuntu:ital,wght@0,400;0,500;0,700;1,400;1,700"
            + "&family=Ubuntu+Mono:wght@400;700&display=swap';"
            + " f.onload = () => { f.media = 'all'; }; document.head.appendChild(f); }";

    /**
     * Perbaikan aksesibilitas di sisi klien (idempotent, dijalankan tiap render dan tiap DOM berubah): bahasa
     * dokumen, landmark main, satu h1, urutan heading, label input/select, nama tautan ikon, dan alt gambar.
     */
    private static final String A11Y = """
            const el = this;
            document.documentElement.lang = 'id';
            const names = { username: 'Username', fullName: 'Nama lengkap', pw: 'Password', pw2: 'Konfirmasi password',
              angkatan: 'Angkatan', prodi: 'Program studi', nim: 'NIM', email: 'Email', wa: 'Nomor WhatsApp',
              u: 'Username atau email', p: 'Password' };
            const labelOf = (i) => {
              if (names[i.name]) { return names[i.name]; }
              if (i.getAttribute('placeholder')) { return i.getAttribute('placeholder'); }
              let p = i.previousElementSibling;
              while (p) {
                const tx = (p.textContent || '').trim();
                if (tx && tx.length <= 60) { return tx; }
                p = p.previousElementSibling;
              }
              return i.name || 'Isian';
            };
            const fix = () => {
              const mains = document.querySelectorAll('main,[role=main]');
              if (mains.length === 0) { el.setAttribute('role', 'main'); el.setAttribute('data-auto-main', ''); }
              else if (mains.length > 1 && el.hasAttribute('data-auto-main')) {
                el.removeAttribute('role'); el.removeAttribute('data-auto-main');
              }
              const auto = el.querySelector('[data-auto-h1]');
              const real = [...document.querySelectorAll('h1')].filter((h) => !h.hasAttribute('data-auto-h1'));
              if (real.length === 0 && !auto) {
                const h = document.createElement('h1');
                h.className = 'sr-only'; h.setAttribute('data-auto-h1', '');
                h.textContent = (document.title || 'DelShare').trim();
                el.insertBefore(h, el.firstChild);
              } else if (real.length > 0 && auto) { auto.remove(); }
              let prev = (document.querySelector('h1') && !el.querySelector('h1')) ? 1 : 0;
              el.querySelectorAll('h1,h2,h3,h4,h5,h6').forEach((h) => {
                if (h.hasAttribute('data-fixlv')) { prev = Number(h.getAttribute('aria-level')); return; }
                const lv = Number(h.tagName.charAt(1));
                if (prev && lv > prev + 1) {
                  h.setAttribute('role', 'heading'); h.setAttribute('aria-level', String(prev + 1));
                  h.setAttribute('data-fixlv', ''); prev = prev + 1;
                } else { prev = lv; }
              });
              el.querySelectorAll('input,select,textarea').forEach((i) => {
                if (i.type === 'hidden' || i.type === 'checkbox' || i.type === 'radio') { return; }
                if (i.getAttribute('aria-label') || i.getAttribute('aria-labelledby') || i.title) { return; }
                if (i.labels && i.labels.length) { return; }
                i.setAttribute('aria-label', labelOf(i));
              });
              el.querySelectorAll('a[href],button').forEach((a) => {
                if (a.getAttribute('aria-label') || a.getAttribute('aria-labelledby') || a.title) { return; }
                if ((a.innerText || '').trim()) { return; }
                if ([...a.querySelectorAll('img')].some((m) => m.getAttribute('alt'))) { return; }
                const tx = (a.textContent || '').trim();
                let lb = tx || 'Tombol';
                if (a.dataset.act === 'back') { lb = 'Kembali'; }
                else if (a.dataset.toggle !== undefined) { lb = tx ? 'Menu akun ' + tx : 'Buka menu'; }
                a.setAttribute('aria-label', lb);
              });
              el.querySelectorAll('img:not([alt])').forEach((m) => {
                m.setAttribute('alt', /logo/i.test(m.getAttribute('src') || '') ? 'DelShare' : '');
              });
            };
            if (!el.__a11y) {
              el.__a11y = true;
              let t = null;
              new MutationObserver(() => { clearTimeout(t); t = setTimeout(fix, 150); })
                .observe(el, { childList: true, subtree: true });
            }
            fix();
            """;

    HtmlPage() {
        getElement().executeJs(JS);
        getElement().executeJs(FX);
    }

    /** Mengganti seluruh isi halaman dengan markup baru. */
    protected void render(String html) {
        removeAll();
        add(new Html("<div>" + Links.crawlable(html) + "</div>"));
        getElement().executeJs(A11Y);
    }

    /** Menampilkan pesan pada elemen kesalahan inline (class "er") berdasarkan id. */
    protected void inlineError(String id, String message) {
        getElement().executeJs("const e = this.querySelector('#' + $0); if (e) { e.textContent = $1;"
                + " if (e.scrollIntoView) { e.scrollIntoView({block: 'center'}); } }", id, message);
    }

    /**
     * Menghubungkan tombol Google bergaya DelShare (#gbtn) ke Firebase Authentication: klik membuka jendela masuk
     * Google, lalu ID token Firebase dikirim ke aksi server "google". Verifikasinya dilakukan di server, bukan di
     * browser. {@code firebaseConfig} adalah JSON konfigurasi web Firebase (apiKey, authDomain, projectId, appId).
     */
    protected void initGoogle(String firebaseConfig) {
        getElement().executeJs("""
                const el = this; const cfg = JSON.parse($0);
                const btn = el.querySelector('#gbtn');
                if (!btn || btn.__fb) { return; }
                btn.__fb = true;
                const base = 'https://www.gstatic.com/firebasejs/13.4.0/';
                window.__fbSdk = window.__fbSdk || Promise.all([
                  import(base + 'firebase-app.js'), import(base + 'firebase-auth.js')]);
                const fail = (m) => { const e = el.querySelector('#ge'); if (e) { e.textContent = m; } };
                btn.addEventListener('click', () => {
                  fail(''); btn.disabled = true;
                  window.__fbSdk.then(([app, auth]) => {
                    const a = app.getApps().length ? app.getApp() : app.initializeApp(cfg);
                    const au = auth.getAuth(a); au.languageCode = 'id';
                    const prov = new auth.GoogleAuthProvider();
                    prov.setCustomParameters({ prompt: 'select_account' });
                    return auth.signInWithPopup(au, prov)
                      .then((r) => r.user.getIdToken())
                      .then((t) => { el.$server.act('google', t, '{}'); return auth.signOut(au); });
                  }).catch((err) => {
                    const c = (err && err.code) || '';
                    if (c === 'auth/popup-closed-by-user' || c === 'auth/cancelled-popup-request') { return; }
                    fail('Masuk dengan Google gagal' + (c ? ' (' + c + ')' : '') + '. Coba lagi.');
                  }).finally(() => { btn.disabled = false; });
                });
                """, firebaseConfig);
    }

    /** Menjalankan potongan JavaScript kecil pada elemen halaman ini (this = elemen halaman). */
    protected void js(String script) {
        getElement().executeJs(script);
    }

    @ClientCallable
    public void act(String action, String arg, String formJson) {
        try {
            switch (action) {
                case "go" -> UI.getCurrent().navigate(arg);
                case "back" -> UI.getCurrent().getPage().getHistory().back();
                default -> handle(action, arg, parse(formJson));
            }
        } catch (DomainException e) {
            Ui.error(e.getMessage());
        }
    }

    /** Menerima berkas dari slot foto/input file (data URL base64). Nama kosong berarti hapus. */
    @ClientCallable
    public void upload(String key, String name, String dataUrl) {
        try {
            if (name == null || name.isBlank() || dataUrl == null || dataUrl.isBlank()) {
                uploads.remove(key);
                onUpload(key, null);
                return;
            }
            int comma = dataUrl.indexOf(',');
            byte[] data = Base64.getDecoder().decode(comma < 0 ? dataUrl : dataUrl.substring(comma + 1));
            Upload u = new Upload(name, data);
            uploads.put(key, u);
            onUpload(key, u);
        } catch (IllegalArgumentException e) {
            Ui.error("Berkas tidak dapat dibaca.");
        } catch (DomainException e) {
            Ui.error(e.getMessage());
        }
    }

    /** Dipanggil setelah berkas diterima; bawaan tidak melakukan apa pun. */
    protected void onUpload(String key, Upload upload) {
        // diganti oleh halaman yang perlu langsung memproses berkas (mis. kirim lampiran chat)
    }

    /** Berkas yang sudah diterima dengan awalan kunci tertentu (mis. "cp:"), urut kunci. */
    protected List<Upload> uploads(String prefix) {
        List<Upload> out = new ArrayList<>();
        uploads.forEach((k, v) -> {
            if (k.startsWith(prefix)) {
                out.add(v);
            }
        });
        return out;
    }

    protected void clearUploads(String prefix) {
        uploads.keySet().removeIf(k -> k.startsWith(prefix));
    }

    /** Menangani aksi selain go/back; boleh melempar DomainException (ditampilkan sebagai notifikasi). */
    protected abstract void handle(String action, String arg, Map<String, String> form);

    static Map<String, String> parse(String json) {
        Map<String, String> out = new HashMap<>();
        if (json == null || json.isBlank()) {
            return out;
        }
        ((Map<?, ?>) Json.parse(json)).forEach((k, v) -> out.put(String.valueOf(k), v == null ? "" : String.valueOf(v)));
        return out;
    }

    static boolean flag(Map<String, String> form, String key) {
        return "true".equals(form.get(key));
    }
}
