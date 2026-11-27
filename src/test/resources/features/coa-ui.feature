@ui
Feature: Mengelola Chart of Accounts lewat aplikasi web
  Sebagai accountant
  Saya ingin menambah akun dari halaman web
  Agar COA bisa dikelola tanpa memanggil API secara manual

  Background:
    Given accountant membuka halaman Chart of Accounts

  Scenario: Accountant menambah akun baru
    When accountant menambah akun "1301" dengan nama "Persediaan"
    Then akun "1301 - Persediaan" tampil di daftar akun

  Scenario: Kode akun duplikat ditolak
    When accountant menambah akun "1101" dengan nama "Kas Kecil"
    Then muncul pesan error "Kode akun 1101 sudah digunakan"
