# Panduan Kontribusi (Contributing Guidelines)

Terima kasih atas minat Anda untuk berkontribusi pada **Kasir Pintar POS**! Proyek ini bersifat open-source dan terbuka untuk perbaikan bug, penambahan fitur baru, perbaikan dokumentasi, maupun optimasi performa.

---

## 🌟 Cara Berkontribusi

### 1. Melaporkan Bug (Issue Reporting)
- Pastikan bug belum pernah dilaporkan di tab **Issues**.
- Jelaskan langkah-langkah untuk mereproduksi bug (*step-by-step reproduction*).
- Lampirkan informasi versi Android dan tangkapan layar jika relevan.

### 2. Mengajukan Fitur Baru (Feature Requests)
- Buat Issue dengan label `enhancement`.
- Jelaskan use case dan bagaimana fitur tersebut dapat membantu pengguna/pemilik toko.

### 3. Mengirimkan Pull Request (PR)
1. **Fork** repositori ini ke akun GitHub Anda.
2. Buat branch baru untuk fitur Anda:
   ```bash
   git checkout -b feature/nama-fitur-baru
   ```
3. Lakukan perubahan kode sesuai dengan konvensi kode:
   - Gunakan **Kotlin** & **Jetpack Compose (Material 3)**.
   - Pertahankan arsitektur **MVVM** dan pemisahan layer data/domain/UI.
   - Tambahkan test unit atau Robolectric di `app/src/test/java/` jika membuat logika kalkulasi baru.
4. Pastikan build berhasil dan tidak ada lint error:
   ```bash
   gradle :app:testDebugUnitTest
   ```
5. Commit perubahan Anda dengan pesan commit yang jelas:
   ```bash
   git commit -m "feat(pos): tambahkan fitur X"
   ```
6. Push branch ke fork Anda dan buka **Pull Request** ke branch `main`.

---

## 📜 Lisensi Kontribusi

Dengan mengirimkan kontribusi ke repositori ini, Anda menyetujui bahwa kontribusi Anda akan dilisensikan di bawah [Apache License 2.0](LICENSE).
