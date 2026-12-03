import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Kopi Senja — sistem pesan menu cafe (versi Java).
 * Kompilasi:  javac Cafe.java
 * Jalankan :  java Cafe
 */
public class Cafe {

    record Item(String nama, int harga) {}
    record Kategori(String nama, List<Item> items) {}

    // Data menu sama dengan yang dipakai website (index.html)
    static final List<Kategori> MENU = List.of(
        new Kategori("Kopi", List.of(
            new Item("Kopi Susu Gula Aren", 22000),
            new Item("Americano", 18000),
            new Item("Cappuccino", 24000),
            new Item("V60 Gayo Wine", 28000)
        )),
        new Kategori("Non-Kopi", List.of(
            new Item("Matcha Latte", 26000),
            new Item("Es Teh Lemon", 15000),
            new Item("Dark Chocolate", 24000)
        )),
        new Kategori("Makanan", List.of(
            new Item("Pizza Margherita", 55000),
            new Item("Nasi Goreng Senja", 32000),
            new Item("Truffle Fries", 28000)
        )),
        new Kategori("Dessert", List.of(
            new Item("Molten Brownie", 30000),
            new Item("Butter Croissant", 20000)
        ))
    );

    static final String WA_NUMBER = "6281234567890";

    // nama -> jumlah (urutan pesanan dipertahankan)
    static final Map<String, Integer> KERANJANG = new LinkedHashMap<>();

    public static void main(String[] args) {
        List<Item> semua = tampilkanMenu();
        ambilPesanan(semua, new Scanner(System.in));
        int total = tampilkanStruk();
        kirimWhatsapp(total);
    }

    static String rupiah(int n) {
        return "Rp " + java.text.NumberFormat.getIntegerInstance().format(n);
    }

    static List<Item> flatten() {
        List<Item> semua = new ArrayList<>();
        for (Kategori k : MENU) semua.addAll(k.items());
        return semua;
    }

    static List<Item> tampilkanMenu() {
        List<Item> semua = flatten();
        System.out.println("\n=== MENU KOPI SENJA ===");
        int nomor = 1;
        for (Kategori k : MENU) {
            System.out.println("\n-- " + k.nama() + " --");
            for (Item it : k.items()) {
                System.out.printf("%2d. %-24s %s%n", nomor, it.nama(), rupiah(it.harga()));
                nomor++;
            }
        }
        return semua;
    }

    static void ambilPesanan(List<Item> semua, Scanner in) {
        while (true) {
            System.out.print("\nPilih nomor menu (0 untuk selesai): ");
            String baris = in.nextLine().trim();
            if (baris.equals("0")) break;
            int pilih;
            try {
                pilih = Integer.parseInt(baris);
            } catch (NumberFormatException e) {
                System.out.println("Nomor tidak valid, coba lagi.");
                continue;
            }
            if (pilih < 1 || pilih > semua.size()) {
                System.out.println("Nomor tidak valid, coba lagi.");
                continue;
            }
            Item it = semua.get(pilih - 1);
            KERANJANG.merge(it.nama(), 1, Integer::sum);
            System.out.println("Ditambahkan: " + it.nama() + " (total " + KERANJANG.get(it.nama()) + ")");
        }
    }

    static int tampilkanStruk() {
        if (KERANJANG.isEmpty()) {
            System.out.println("\nKeranjang kosong, tidak ada pesanan.");
            return 0;
        }
        System.out.println("\n===== STRUK PESANAN =====");
        int total = 0;
        for (Map.Entry<String, Integer> e : KERANJANG.entrySet()) {
            Item it = cariItem(e.getKey());
            int subtotal = it.harga() * e.getValue();
            System.out.printf("%s x%-3d %12s%n", it.nama(), e.getValue(), rupiah(subtotal));
            total += subtotal;
        }
        System.out.println("-------------------------");
        System.out.printf("%-19s %12s%n", "TOTAL", rupiah(total));
        return total;
    }

    static Item cariItem(String nama) {
        for (Item it : flatten()) if (it.nama().equals(nama)) return it;
        throw new IllegalStateException("Item tidak ditemukan: " + nama);
    }

    static void kirimWhatsapp(int total) {
        if (KERANJANG.isEmpty()) return;
        StringBuilder pesan = new StringBuilder("Halo Kopi Senja! Mau pesan:\n");
        for (Map.Entry<String, Integer> e : KERANJANG.entrySet()) {
            pesan.append("- ").append(e.getKey()).append(" x").append(e.getValue()).append("\n");
        }
        pesan.append("Total: ").append(rupiah(total));
        String url = "https://wa.me/" + WA_NUMBER
                + "?text=" + java.net.URLEncoder.encode(pesan.toString(), java.nio.charset.StandardCharsets.UTF_8);
        System.out.println("\nLink pesanan WhatsApp:");
        System.out.println(url);
    }
}
