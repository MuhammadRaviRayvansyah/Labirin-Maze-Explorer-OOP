# Labirin-Maze-Explorer-OOP

Game labirin berbasis Java Swing (OOP) dengan **map statis**: setiap tingkat
kesulitan memiliki 3 map berbeda yang dipilih pemain sebelum bermain.

## Fitur

- Pilih username, tingkat kesulitan (`MUDAH` 10×10, `SEDANG` 20×20, `SULIT` 30×30).
- Dialog **Pilih Map** menampilkan 3 kartu map (dengan pratinjau) untuk level terpilih.
- Hitung mundur 3-2-1 sebelum bermain (tanpa animasi pembentukan labirin).
- Kontrol pemain: tombol panah atau `WASD`.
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
  `GameTimer`, `LeaderboardFrame`.
- `src/db/` — `DBConnection`, `PlayerDAO`, `ScoreDAO`, `ScoreCalculator`,
  `maze_explorer.sql`, driver `mysql-connector-j-26.10.0.jar`.
- `test/MazeTest.java` — pengujian mandiri kesembilan map statis.

## Format Map Statis

Layout map disimpan sebagai ASCII di `src/logic/MazeLayouts.java`:
`#` = dinding, `.` = lorong. Untuk grid `N × N` sel, layout berukuran
`(2N + 1) × (2N + 1)` karakter; sel `(r, c)` ada di karakter `(2r + 1, 2c + 1)`.
Start di pojok kiri atas, finish di pojok kanan bawah. Semua layout divalidasi
oleh `MazeParser` (dimensi, batas luar, pilar, dan keterhubungan semua sel).

## Menjalankan

```powershell
# kompilasi
javac -d out (Get-ChildItem src,test -Recurse -Filter *.java | ForEach-Object FullName)

# pengujian map statis
java -cp out MazeTest

# jalankan aplikasi (pastikan database maze_explorer sudah dibuat dari src/db/maze_explorer.sql)
java -cp "out;src/app/mysql-connector-j-26.10.0.jar" app.Main
```

> Catatan: `java`/`javac` harus tersedia di PATH. Koneksi database diatur lewat
> environment variable `db_url`, `db_user`, `db_pw` (lihat `DBConnection.java`).
