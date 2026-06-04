DROP DATABASE IF EXISTS tugas5_1402025066;
CREATE DATABASE tugas5_1402025066;
USE tugas5_1402025066;

CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('user','admin') NOT NULL DEFAULT 'user'
);

CREATE TABLE buku (
    id_buku INT AUTO_INCREMENT PRIMARY KEY,
    kode_buku VARCHAR(20) NOT NULL UNIQUE,
    judul VARCHAR(150) NOT NULL,
    penulis VARCHAR(100) NOT NULL,
    penerbit VARCHAR(100) NOT NULL,
    tahun INT NOT NULL,
    stok INT NOT NULL
);

CREATE TABLE peminjaman (
    id_peminjaman INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    id_buku INT NOT NULL,
    nama_peminjam VARCHAR(100) NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    tanggal_kembali DATE NOT NULL,
    status ENUM('Dipinjam','Dikembalikan') NOT NULL DEFAULT 'Dipinjam',
    FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE,
    FOREIGN KEY (id_buku) REFERENCES buku(id_buku) ON DELETE CASCADE
);

INSERT INTO users (nama, username, password, role) VALUES
('Administrator BukuKu', 'admin', 'admin123', 'admin'),
('User Contoh', 'user', 'user12345', 'user');

INSERT INTO buku (kode_buku, judul, penulis, penerbit, tahun, stok) VALUES
('BK001', 'Pemrograman Java Dasar', 'Budi Raharjo', 'Informatika', 2022, 8),
('BK002', 'Belajar JDBC dan MySQL', 'Andi Setiawan', 'Elex Media', 2021, 5),
('BK003', 'Dasar-Dasar OOP', 'Siti Aminah', 'Gramedia', 2020, 7),
('BK004', 'Java Swing untuk Pemula', 'Rizky Pratama', 'Yarsi Press', 2023, 6),
('BK005', 'Database Relasional', 'Dewi Lestari', 'Andi Publisher', 2019, 4);

INSERT INTO peminjaman (id_user, id_buku, nama_peminjam, tanggal_pinjam, tanggal_kembali, status) VALUES
(2, 1, 'User Contoh', '2026-05-14', '2026-05-21', 'Dipinjam');
