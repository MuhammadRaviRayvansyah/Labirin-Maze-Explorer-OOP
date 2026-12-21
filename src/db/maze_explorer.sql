-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 21 Des 2026 pada 11.21
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `maze_explorer`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `game_scores`
--

CREATE TABLE `game_scores` (
  `score_id` int(11) NOT NULL,
  `player_id` int(11) NOT NULL,
  `level` enum('MUDAH','SEDANG','SULIT') NOT NULL,
  `nomor_map` int(11) DEFAULT NULL,
  `waktu` int(11) NOT NULL,
  `langkah` int(11) NOT NULL,
  `skor` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `game_scores`
--

INSERT INTO `game_scores` (`score_id`, `player_id`, `level`, `nomor_map`, `waktu`, `langkah`, `skor`) VALUES
(1, 1, 'MUDAH', NULL, 13599, 64, 804),
(2, 2, 'MUDAH', NULL, 11919, 58, 824),
(3, 2, 'MUDAH', NULL, 12977, 62, 811),
(4, 3, 'MUDAH', NULL, 5920, 26, 918),
(5, 3, 'SULIT', NULL, 26681, 102, 2663),
(6, 3, 'MUDAH', NULL, 5602, 26, 920),
(7, 3, 'MUDAH', NULL, 4918, 20, 935),
(8, 3, 'MUDAH', NULL, 4909, 24, 927),
(9, 3, 'MUDAH', NULL, 5445, 26, 921),
(10, 3, 'MUDAH', NULL, 4461, 18, 942),
(11, 3, 'MUDAH', NULL, 5471, 24, 925);

-- --------------------------------------------------------

--
-- Struktur dari tabel `players`
--

CREATE TABLE `players` (
  `player_id` int(11) NOT NULL,
  `username` varchar(15) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `players`
--

INSERT INTO `players` (`player_id`, `username`) VALUES
(2, 'ajiz'),
(1, 'aziz'),
(3, 'jijur');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `game_scores`
--
ALTER TABLE `game_scores`
  ADD PRIMARY KEY (`score_id`),
  ADD KEY `player_id` (`player_id`);

--
-- Indeks untuk tabel `players`
--
ALTER TABLE `players`
  ADD PRIMARY KEY (`player_id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `game_scores`
--
ALTER TABLE `game_scores`
  MODIFY `score_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT untuk tabel `players`
--
ALTER TABLE `players`
  MODIFY `player_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `game_scores`
--
ALTER TABLE `game_scores`
  ADD CONSTRAINT `game_scores_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`player_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
