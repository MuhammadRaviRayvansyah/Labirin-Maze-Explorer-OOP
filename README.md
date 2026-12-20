# Labirin-Maze-Explorer-OOP

Game labirin berbasis Java Swing (OOP) dengan **map statis**: setiap tingkat
kesulitan memiliki 3 map berbeda yang dipilih pemain sebelum bermain.

## Fitur

- Pilih username, tingkat kesulitan (`MUDAH` 10×10, `SEDANG` 20×20, `SULIT` 30×30).
- Dialog **Pilih Map** menampilkan 3 kartu map (dengan pratinjau) untuk level terpilih.
- Hitung mundur 3-2-1 sebelum bermain (tanpa animasi pembentukan labirin).
- Kontrol pemain: tombol panah atau `WASD`.
- Efek suara klik tombol/pilihan, beep hitung mundur, langkah pemain, musik latar
  yang berulang selama bermain, dan fanfare saat mencapai finish.
- Tombol **Ulang**: pemain kembali ke start dan langkah direset ke 0, waktu tetap berjalan.
- Tombol **Keluar**: kembali ke menu utama.
- Setelah mencapai finish: skor dihitung dan disimpan, lalu muncul pilihan
  **Main Lagi** (map berikutnya di level yang sama), **Ulang** (map yang sama),
  atau **Keluar** (ke menu utama).
- Leaderboard dan riwayat pemain tersimpan di database MySQL/MariaDB.

## Struktur Singkat

- `src/logic/` — model labirin (`Maze`, `Cell`, `Direction`), map statis
  (`MazeMap`, `MazeCatalog`, `MazeLayouts`, `MazeParser`), `Difficulty`.
- `src/entity/` — `GameEntity`, `Player`, `Start`, `Finish`, `Movable`.
- `src/ui/` — `MainMenuFrame`, `MapSelectionDialog`, `GameFrame`, `GamePanel`,
  `GameTimer`, `LeaderboardFrame`, `ResultDialog` (popup hasil permainan).
- `src/audio/` — `Sound` (daftar suara) dan `SoundManager` (pemutar audio).
- `assets/audio/` — file WAV: `click`, `type`, `erase`, `countdown`,
  `countdown-go`, `step-1`, `step-2`, `victory`, `bgm-gameplay`.
- `src/db/` — `DBConnection`, `PlayerDAO`, `ScoreDAO`, `ScoreCalculator`,
  `maze_explorer.sql`, driver `mysql-connector-j-26.10.0.jar`.

## Audio

Audio memakai `javax.sound.sampled` (bawaan JDK, tanpa library tambahan) dan
dimuat dari folder `assets/audio/` relatif terhadap root proyek. Jadi aplikasi
harus dijalankan dari root proyek.

| File | Kapan berbunyi |
| --- | --- |
| `click.wav` | Menekan tombol (termasuk **Mulai** dan **Main Lagi**) atau memilih level/map |
| `type.wav` | Mengetik username (menu utama dan filter username Leaderboard) |
| `erase.wav` | Menghapus karakter username (Backspace/Delete) |
| `countdown.wav` | Angka hitung mundur 3, 2, 1 |
| `countdown-go.wav` | Saat hitung mundur selesai dan permainan mulai |
| `step-1.wav`, `step-2.wav` | Setiap langkah pemain (bergantian, jeda minimum 70 ms) |
| `bgm-gameplay.wav` | Musik latar berulang selama bermain, berhenti saat finish/keluar |
| `victory.wav` | Sekali putar saat mencapai finish |

Bunyi ketik/hapus memakai jeda minimum 40 ms agar tahan-tombol tidak terlalu
rapat. Popup hasil permainan (`ResultDialog`) memakai tombol sungguhan sehingga
bunyi klik terdengar langsung saat ditekan.

Semua file berformat WAV PCM 16-bit 44.1 kHz (musik stereo, efek suara mono).
Untuk mengganti suara, timpa file dengan nama yang sama. Volume tiap suara
diatur lewat nilai `gainDb` di `Sound.java`. Kalau file atau perangkat audio
tidak tersedia, game tetap berjalan tanpa suara.

## Format Map Statis

Layout map disimpan sebagai ASCII di `src/logic/MazeLayouts.java`:
`#` = dinding, `.` = lorong. Untuk grid `N × N` sel, layout berukuran
`(2N + 1) × (2N + 1)` karakter; sel `(r, c)` ada di karakter `(2r + 1, 2c + 1)`.
Start di pojok kiri atas, finish di pojok kanan bawah. Semua layout divalidasi
oleh `MazeParser` (dimensi, batas luar, pilar, dan keterhubungan semua sel).

## Menjalankan

```powershell
# kompilasi
javac -d out (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName)

# jalankan aplikasi (pastikan database maze_explorer sudah dibuat dari src/db/maze_explorer.sql)
java -cp "out;src/app/mysql-connector-j-26.10.0.jar" app.Main
```

> Catatan: `java`/`javac` harus tersedia di PATH. Koneksi database diatur lewat
> environment variable `db_url`, `db_user`, `db_pw` (lihat `DBConnection.java`).
