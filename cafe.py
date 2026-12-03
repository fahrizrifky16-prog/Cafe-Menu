"""
Kopi Senja — sistem pesan menu cafe (versi Python)
Jalankan di terminal:  python3 cafe.py
"""
import json
import urllib.parse
WA_NUMBER = "6281234567890"

# Data menu sama dengan yang dipakai website (index.html)
MENU = [
    ("Kopi", [
        ("Kopi Susu Gula Aren", 22000),
        ("Americano", 18000),
        ("Cappuccino", 24000),
        ("V60 Gayo Wine", 28000),
    ]),
    ("Non-Kopi", [
        ("Matcha Latte", 26000),
        ("Es Teh Lemon", 15000),
        ("Dark Chocolate", 24000),
    ]),
    ("Makanan", [
        ("Pizza Margherita", 55000),
        ("Nasi Goreng Senja", 32000),
        ("Truffle Fries", 28000),
    ]),
    ("Dessert", [
        ("Molten Brownie", 30000),
        ("Butter Croissant", 20000),
    ]),
]


def rupiah(n):
    return "Rp " + format(n, ",d").replace(",", ".")


def flatten():
    """Gabungkan semua kategori jadi satu daftar bernomor."""
    semua = []
    for kategori, items in MENU:
        for nama, harga in items:
            semua.append((nama, harga, kategori))
    return semua


def tampilkan_menu():
    semua = flatten()
    print("\n=== MENU KOPI SENJA ===")
    nomor = 1
    for kategori, items in MENU:
        print(f"\n-- {kategori} --")
        for nama, harga in items:
            print(f"{nomor:2d}. {nama:<24} {rupiah(harga)}")
            nomor += 1
    return semua


def ambil_pesanan(semua):
    keranjang = {}  # nama -> [harga, jumlah]
    while True:
        pilih = input("\nPilih nomor menu (0 untuk selesai): ").strip()
        if pilih == "0":
            break
        if not pilih.isdigit() or not (1 <= int(pilih) <= len(semua)):
            print("Nomor tidak valid, coba lagi.")
            continue
        nama, harga, _ = semua[int(pilih) - 1]
        keranjang[nama] = [harga, keranjang.get(nama, [harga, 0])[1] + 1]
        print(f"Ditambahkan: {nama} (total {keranjang[nama][1]})")
    return keranjang


def tampilkan_struk(keranjang):
    if not keranjang:
        print("\nKeranjang kosong, tidak ada pesanan.")
        return 0
    print("\n===== STRUK PESANAN =====")
    total = 0
    for nama, (harga, jumlah) in keranjang.items():
        subtotal = harga * jumlah
        print(f"{nama} x{jumlah:<3} {rupiah(subtotal):>12}")
        total += subtotal
    print("-------------------------")
    print(f"{'TOTAL':<19} {rupiah(total):>12}")
    return total


def kirim_whatsapp(keranjang, total):
    if not keranjang:
        return
    pesan = "Halo Kopi Senja! Mau pesan:\n"
    pesan += "\n".join(f"- {n} x{q}" for n, (h, q) in keranjang.items())
    pesan += f"\nTotal: {rupiah(total)}"
    url = f"https://wa.me/{WA_NUMBER}?text={urllib.parse.quote(pesan)}"
    print("\nLink pesanan WhatsApp:")
    print(url)


if __name__ == "__main__":
    semua = tampilkan_menu()
    keranjang = ambil_pesanan(semua)
    total = tampilkan_struk(keranjang)
    kirim_whatsapp(keranjang, total)
