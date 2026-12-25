package com.example.data

import com.example.data.Difficulty.HARD
import com.example.data.Difficulty.MEDIUM
import com.example.data.Difficulty.VERY_EASY
import com.example.data.Difficulty.VERY_HARD
import com.example.data.SubjectType.ALQURAN_HADITS
import com.example.data.SubjectType.BAHASA_INDONESIA
import com.example.data.SubjectType.BAHASA_INGGRIS
import com.example.data.SubjectType.FIKIH
import com.example.data.SubjectType.INFORMATIKA
import com.example.data.SubjectType.IPA
import com.example.data.SubjectType.IPS
import com.example.data.SubjectType.MATEMATIKA
import com.example.data.SubjectType.PENJASKES
import com.example.data.SubjectType.PKN
import com.example.data.SubjectType.SEJARAH_ISLAM
import com.example.data.SubjectType.SEJARAH_UMUM
import com.example.data.SubjectType.SENI_BUDAYA

internal val curatedQuestions: List<QuizQuestion> = listOf(
    // ===== MATEMATIKA =====
    QuizQuestion("c_mtk_e1", MATEMATIKA, VERY_EASY, "Hasil dari 15 + 27 adalah…", listOf("40", "42", "44", "45"), 1),
    QuizQuestion("c_mtk_e2", MATEMATIKA, VERY_EASY, "Bangun datar yang memiliki 3 sisi disebut…", listOf("Persegi", "Segitiga", "Lingkaran", "Trapesium"), 1),
    QuizQuestion("c_mtk_m1", MATEMATIKA, MEDIUM, "Jika 4x = 36, maka nilai x adalah…", listOf("6", "8", "9", "12"), 2),
    QuizQuestion("c_mtk_m2", MATEMATIKA, MEDIUM, "KPK dari 6 dan 8 adalah…", listOf("12", "16", "24", "48"), 2),
    QuizQuestion("c_mtk_h1", MATEMATIKA, HARD, "Sisi miring segitiga siku-siku dengan sisi 9 cm dan 12 cm adalah…", listOf("13 cm", "14 cm", "15 cm", "18 cm"), 2),
    QuizQuestion("c_mtk_h2", MATEMATIKA, HARD, "Jumlah sudut dalam sebuah segilima adalah…", listOf("360°", "450°", "540°", "720°"), 2),
    QuizQuestion("c_mtk_vh1", MATEMATIKA, VERY_HARD, "Nilai diskriminan dari persamaan kuadrat 2x² - 4x + 2 = 0 adalah…", listOf("-8", "0", "4", "16"), 1),
    QuizQuestion("c_mtk_vh2", MATEMATIKA, VERY_HARD, "Nilai sin 30° + cos 60° adalah…", listOf("0,5", "1", "√3/2", "1,5"), 1),

    // ===== IPA =====
    QuizQuestion("c_ipa_e1", IPA, VERY_EASY, "Organ tubuh manusia yang memompa darah ke seluruh tubuh adalah…", listOf("Paru-paru", "Jantung", "Lambung", "Ginjal"), 1),
    QuizQuestion("c_ipa_e2", IPA, VERY_EASY, "Planet terdekat dari Matahari adalah…", listOf("Venus", "Merkurius", "Bumi", "Mars"), 1),
    QuizQuestion("c_ipa_m1", IPA, MEDIUM, "Satuan Internasional (SI) untuk gaya adalah…", listOf("Joule", "Newton", "Watt", "Pascal"), 1),
    QuizQuestion("c_ipa_m2", IPA, MEDIUM, "Organel sel tumbuhan tempat terjadinya fotosintesis adalah…", listOf("Mitokondria", "Kloroplas", "Ribosom", "Vakuola"), 1),
    QuizQuestion("c_ipa_h1", IPA, HARD, "Jaringan tumbuhan pengangkut air dari akar ke daun disebut…", listOf("Floem", "Xilem", "Kambium", "Stomata"), 1),
    QuizQuestion("c_ipa_h2", IPA, HARD, "Hambatan pengganti paralel dari 6 Ω dan 3 Ω adalah…", listOf("1 Ω", "2 Ω", "4,5 Ω", "9 Ω"), 1),
    QuizQuestion("c_ipa_vh1", IPA, VERY_HARD, "Enzim pada lambung yang mengubah protein menjadi pepton adalah…", listOf("Amilase", "Pepsin", "Lipase", "Tripsin"), 1),
    QuizQuestion("c_ipa_vh2", IPA, VERY_HARD, "Rumus kimia senyawa asam sulfat adalah…", listOf("HCl", "H₂SO₄", "HNO₃", "NaOH"), 1),

    // ===== IPS =====
    QuizQuestion("c_ips_e1", IPS, VERY_EASY, "Ibu kota negara Indonesia saat ini adalah…", listOf("Bandung", "Jakarta", "Surabaya", "Medan"), 1),
    QuizQuestion("c_ips_e2", IPS, VERY_EASY, "Benua terbesar di dunia adalah…", listOf("Afrika", "Asia", "Eropa", "Amerika"), 1),
    QuizQuestion("c_ips_m1", IPS, MEDIUM, "Letak astronomis Indonesia berada di antara…", listOf("6°LU–11°LS, 95°BT–141°BT", "10°LU–15°LS, 90°BT–130°BT", "0°–12°LS, 95°BT–145°BT", "6°LS–11°LU, 95°BB–141°BB"), 0),
    QuizQuestion("c_ips_m2", IPS, MEDIUM, "Bila harga barang turun, jumlah barang yang diminta cenderung…", listOf("Turun", "Naik", "Tetap nol", "Hilang"), 1),
    QuizQuestion("c_ips_h1", IPS, HARD, "ASEAN didirikan pada tanggal 8 Agustus 1967 di kota…", listOf("Jakarta", "Bangkok", "Manila", "Singapura"), 1),
    QuizQuestion("c_ips_h2", IPS, HARD, "Garis khayal pemisah fauna Asiatis dan Peralihan di Indonesia disebut garis…", listOf("Weber", "Wallace", "Khatulistiwa", "Meridian"), 1),
    QuizQuestion("c_ips_vh1", IPS, VERY_HARD, "Inflasi yang sangat parah dengan laju di atas 100% per tahun disebut…", listOf("Deflasi", "Hiperinflasi", "Resesi ringan", "Stagnasi"), 1),
    QuizQuestion("c_ips_vh2", IPS, VERY_HARD, "Indeks yang digunakan untuk mengukur ketimpangan distribusi pendapatan disebut…", listOf("Indeks Gini", "Indeks Harga Saham", "PDB Nominal", "Kurs Valuta"), 0),

    // ===== SEJARAH ISLAM =====
    QuizQuestion("c_si_e1", SEJARAH_ISLAM, VERY_EASY, "Kota tempat lahirnya Nabi Muhammad SAW adalah…", listOf("Madinah", "Makkah", "Thaif", "Yaman"), 1),
    QuizQuestion("c_si_e2", SEJARAH_ISLAM, VERY_EASY, "Peristiwa hijrah Nabi dilakukan dari Makkah menuju…", listOf("Syam", "Madinah", "Mesir", "Irak"), 1),
    QuizQuestion("c_si_m1", SEJARAH_ISLAM, MEDIUM, "Khalifah pertama dari Khulafaur Rasyidin adalah…", listOf("Umar bin Khattab", "Abu Bakar Ash-Shiddiq", "Utsman bin Affan", "Ali bin Abi Thalib"), 1),
    QuizQuestion("c_si_m2", SEJARAH_ISLAM, MEDIUM, "Pusat ilmu pengetahuan terkenal pada masa Dinasti Abbasiyah di Baghdad adalah…", listOf("Baitul Hikmah", "Darul Arqam", "Quba", "Al-Aqsa"), 0),
    QuizQuestion("c_si_h1", SEJARAH_ISLAM, HARD, "Ilmuwan Muslim penulis kitab Al-Jabr wal Muqabalah adalah…", listOf("Ibnu Sina", "Al-Khawarizmi", "Al-Farabi", "Ibnu Khaldun"), 1),
    QuizQuestion("c_si_h2", SEJARAH_ISLAM, HARD, "Walisongo yang berdakwah dengan media wayang kulit adalah…", listOf("Sunan Gresik", "Sunan Kalijaga", "Sunan Kudus", "Sunan Drajat"), 1),
    QuizQuestion("c_si_vh1", SEJARAH_ISLAM, VERY_HARD, "Perjanjian damai antara umat Islam Madinah dan Quraisy pada 6 H disebut Perjanjian…", listOf("Aqabah I", "Hudaibiyah", "Siffin", "Taif"), 1),
    QuizQuestion("c_si_vh2", SEJARAH_ISLAM, VERY_HARD, "Karya monumental Ibnu Sina di bidang kedokteran bernama…", listOf("Al-Qanun fi al-Tibb", "Muqaddimah", "Ihya Ulumuddin", "Al-Muwaththa"), 0),

    // ===== SEJARAH UMUM =====
    QuizQuestion("c_su_e1", SEJARAH_UMUM, VERY_EASY, "Hari Kemerdekaan Indonesia diperingati setiap tanggal…", listOf("10 November", "17 Agustus", "28 Oktober", "1 Juni"), 1),
    QuizQuestion("c_su_e2", SEJARAH_UMUM, VERY_EASY, "Pembaca teks Proklamasi Kemerdekaan RI adalah…", listOf("Soedirman", "Ir. Soekarno", "Ki Hajar Dewantara", "Pattimura"), 1),
    QuizQuestion("c_su_m1", SEJARAH_UMUM, MEDIUM, "Candi Borobudur dibangun pada masa Dinasti…", listOf("Majapahit", "Syailendra", "Singasari", "Demak"), 1),
    QuizQuestion("c_su_m2", SEJARAH_UMUM, MEDIUM, "Sumpah Pemuda diikrarkan pada tanggal 28 Oktober tahun…", listOf("1908", "1928", "1945", "1955"), 1),
    QuizQuestion("c_su_h1", SEJARAH_UMUM, HARD, "Konferensi Asia-Afrika tahun 1955 diselenggarakan di kota…", listOf("Jakarta", "Bandung", "Yogyakarta", "Bogor"), 1),
    QuizQuestion("c_su_h2", SEJARAH_UMUM, HARD, "Kerajaan maritim Hindu-Buddha terbesar di Sumatera adalah…", listOf("Sriwijaya", "Tarumanegara", "Kutai", "Mataram Kuno"), 0),
    QuizQuestion("c_su_vh1", SEJARAH_UMUM, VERY_HARD, "Revolusi Industri pertama kali dimulai pada abad ke-18 di negara…", listOf("Prancis", "Inggris", "Jerman", "Spanyol"), 1),
    QuizQuestion("c_su_vh2", SEJARAH_UMUM, VERY_HARD, "Perjanjian yang mengakhiri Perang Dunia I pada tahun 1919 adalah Perjanjian…", listOf("Versailles", "Renville", "Linggarjati", "Westfalen"), 0),

    // ===== PKN =====
    QuizQuestion("c_pkn_e1", PKN, VERY_EASY, "Jumlah sila dalam Pancasila adalah…", listOf("3", "4", "5", "6"), 2),
    QuizQuestion("c_pkn_e2", PKN, VERY_EASY, "Lambang negara Indonesia adalah…", listOf("Harimau Sumatera", "Garuda Pancasila", "Komodo", "Elang Jawa"), 1),
    QuizQuestion("c_pkn_m1", PKN, MEDIUM, "Simbol sila ketiga Pancasila 'Persatuan Indonesia' adalah…", listOf("Bintang", "Pohon Beringin", "Rantai", "Padi dan Kapas"), 1),
    QuizQuestion("c_pkn_m2", PKN, MEDIUM, "Norma yang sanksinya tegas dari negara disebut norma…", listOf("Kesopanan", "Hukum", "Kebiasaan", "Kesusilaan"), 1),
    QuizQuestion("c_pkn_h1", PKN, HARD, "Semboyan Bhinneka Tunggal Ika diambil dari kitab Sutasoma karya…", listOf("Mpu Prapanca", "Mpu Tantular", "Mpu Gandring", "Ronggowarsito"), 1),
    QuizQuestion("c_pkn_h2", PKN, HARD, "Pancasila tercantum dalam Pembukaan UUD 1945 alinea ke…", listOf("Pertama", "Kedua", "Ketiga", "Keempat"), 3),
    QuizQuestion("c_pkn_vh1", PKN, VERY_HARD, "Lembaga negara yang berwenang menguji undang-undang terhadap UUD 1945 adalah…", listOf("Mahkamah Agung", "Mahkamah Konstitusi", "BPK", "KPU"), 1),
    QuizQuestion("c_pkn_vh2", PKN, VERY_HARD, "Prinsip pembagian kekuasaan legislatif, eksekutif, dan yudikatif dikenal sebagai…", listOf("Trias Politica", "Bicameralism", "Otonomi Luas", "Federalisme"), 0),

    // ===== BAHASA INDONESIA =====
    QuizQuestion("c_bi_e1", BAHASA_INDONESIA, VERY_EASY, "Antonim dari kata 'besar' adalah…", listOf("Luas", "Kecil", "Tinggi", "Berat"), 1),
    QuizQuestion("c_bi_e2", BAHASA_INDONESIA, VERY_EASY, "Tanda baca untuk mengakhiri kalimat tanya adalah…", listOf("Titik (.)", "Tanda tanya (?)", "Koma (,)", "Titik dua (:)"), 1),
    QuizQuestion("c_bi_m1", BAHASA_INDONESIA, MEDIUM, "Pantun memiliki pola rima akhir…", listOf("a-a-a-a", "a-b-a-b", "a-a-b-b", "b-b-a-a"), 1),
    QuizQuestion("c_bi_m2", BAHASA_INDONESIA, MEDIUM, "Singkatan unsur berita 5W + 1H dalam Bahasa Indonesia adalah…", listOf("ADIKSIMBA", "SPOK", "PUEBI", "KBBI"), 0),
    QuizQuestion("c_bi_h1", BAHASA_INDONESIA, HARD, "Kalimat 'Ombak berkejar-kejaran di pantai' bermajas…", listOf("Metafora", "Personifikasi", "Hiperbola", "Litotes"), 1),
    QuizQuestion("c_bi_h2", BAHASA_INDONESIA, HARD, "Kalimat utama yang terletak di akhir paragraf disebut paragraf…", listOf("Deduktif", "Induktif", "Campuran", "Naratif"), 1),
    QuizQuestion("c_bi_vh1", BAHASA_INDONESIA, VERY_HARD, "Majas yang merendahkan diri secara halus disebut…", listOf("Litotes", "Ironi", "Paradoks", "Eufemisme"), 0),
    QuizQuestion("c_bi_vh2", BAHASA_INDONESIA, VERY_HARD, "Imbuhan gabung 'ke-an' pada kata 'kehujanan' bermakna…", listOf("Tempat", "Menderita / tertimpa", "Hal abstrak", "Kumpulan"), 1),

    // ===== BAHASA INGGRIS =====
    QuizQuestion("c_en_e1", BAHASA_INGGRIS, VERY_EASY, "Bahasa Inggris dari kata 'buku' adalah…", listOf("Pen", "Book", "Bag", "Chair"), 1),
    QuizQuestion("c_en_e2", BAHASA_INGGRIS, VERY_EASY, "Arti dari ungkapan 'Good morning' adalah…", listOf("Selamat malam", "Selamat pagi", "Selamat tidur", "Sampai jumpa"), 1),
    QuizQuestion("c_en_m1", BAHASA_INGGRIS, MEDIUM, "She ___ to school every day.", listOf("go", "goes", "going", "gone"), 1),
    QuizQuestion("c_en_m2", BAHASA_INGGRIS, MEDIUM, "Bentuk comparative dari 'big' adalah…", listOf("biger", "bigger", "biggest", "more big"), 1),
    QuizQuestion("c_en_h1", BAHASA_INGGRIS, HARD, "Tujuan utama 'Recount Text' adalah…", listOf("Menceritakan pengalaman masa lalu", "Cara membuat makanan", "Iklan produk", "Mendeskripsikan gedung"), 0),
    QuizQuestion("c_en_h2", BAHASA_INGGRIS, HARD, "Passive voice dari 'Rina wrote a letter.' adalah…", listOf("A letter is written by Rina.", "A letter was written by Rina.", "A letter wrote by Rina.", "Rina was written a letter."), 1),
    QuizQuestion("c_en_vh1", BAHASA_INGGRIS, VERY_HARD, "If I ___ enough money, I would buy a new laptop.", listOf("have", "had", "has", "will have"), 1),
    QuizQuestion("c_en_vh2", BAHASA_INGGRIS, VERY_HARD, "Synonym of the word 'Meticulous' is…", listOf("Careless", "Thorough", "Rushed", "Noisy"), 1),

    // ===== INFORMATIKA =====
    QuizQuestion("c_inf_e1", INFORMATIKA, VERY_EASY, "Alat untuk mengetik huruf pada komputer disebut…", listOf("Mouse", "Keyboard", "Monitor", "Speaker"), 1),
    QuizQuestion("c_inf_e2", INFORMATIKA, VERY_EASY, "Bagian komputer yang menampilkan gambar adalah…", listOf("Monitor", "CPU", "Printer", "Scanner"), 0),
    QuizQuestion("c_inf_m1", INFORMATIKA, MEDIUM, "Otak pemrosesan utama komputer disebut…", listOf("RAM", "CPU", "USB", "LAN"), 1),
    QuizQuestion("c_inf_m2", INFORMATIKA, MEDIUM, "Sistem bilangan komputer yang hanya memakai angka 0 dan 1 adalah…", listOf("Desimal", "Biner", "Oktal", "Romawi"), 1),
    QuizQuestion("c_inf_h1", INFORMATIKA, HARD, "Jaringan komputer dalam cakupan satu gedung sekolah disebut…", listOf("LAN", "WAN", "MAN", "VPN"), 0),
    QuizQuestion("c_inf_h2", INFORMATIKA, HARD, "Penipuan digital yang menyamar untuk mencuri sandi disebut…", listOf("Phishing", "Backup", "Caching", "Routing"), 0),
    QuizQuestion("c_inf_vh1", INFORMATIKA, VERY_HARD, "Kompleksitas waktu pencarian biner (Binary Search) adalah…", listOf("O(1)", "O(log n)", "O(n)", "O(n²)"), 1),
    QuizQuestion("c_inf_vh2", INFORMATIKA, VERY_HARD, "Protokol web terenkripsi aman menggunakan port default…", listOf("21", "80", "443", "3306"), 2),

    // ===== PENJASKES =====
    QuizQuestion("c_pj_e1", PENJASKES, VERY_EASY, "Jumlah pemain inti satu tim sepak bola adalah…", listOf("6", "9", "11", "12"), 2),
    QuizQuestion("c_pj_e2", PENJASKES, VERY_EASY, "Olahraga yang menggunakan raket dan kok disebut…", listOf("Tenis meja", "Bulu tangkis", "Voli", "Basket"), 1),
    QuizQuestion("c_pj_m1", PENJASKES, MEDIUM, "Start yang digunakan pada lari sprint 100 meter adalah start…", listOf("Berdiri", "Jongkok", "Melayang", "Duduk"), 1),
    QuizQuestion("c_pj_m2", PENJASKES, MEDIUM, "Latihan push-up terutama menguatkan otot…", listOf("Betis", "Lengan & dada", "Leher", "Telinga"), 1),
    QuizQuestion("c_pj_h1", PENJASKES, HARD, "Jumlah pemain inti satu tim bola voli di lapangan adalah…", listOf("5", "6", "7", "11"), 1),
    QuizQuestion("c_pj_h2", PENJASKES, HARD, "Induk organisasi sepak bola internasional adalah…", listOf("FIBA", "FIFA", "FIVB", "BWF"), 1),
    QuizQuestion("c_pj_vh1", PENJASKES, VERY_HARD, "Rumus denyut nadi maksimal (DNM) standar menurut usia adalah…", listOf("180 - usia", "200 - usia", "220 - usia", "240 - usia"), 2),
    QuizQuestion("c_pj_vh2", PENJASKES, VERY_HARD, "Nomor lari estafet standar di Olimpiade terdiri atas berapa pelari per tim?", listOf("2", "3", "4", "6"), 2),

    // ===== SENI BUDAYA =====
    QuizQuestion("c_sb_e1", SENI_BUDAYA, VERY_EASY, "Warna merah, kuning, dan biru disebut warna…", listOf("Sekunder", "Primer", "Tersier", "Netral"), 1),
    QuizQuestion("c_sb_e2", SENI_BUDAYA, VERY_EASY, "Angklung adalah alat musik tradisional yang terbuat dari…", listOf("Besi", "Bambu", "Kaca", "Plastik"), 1),
    QuizQuestion("c_sb_m1", SENI_BUDAYA, MEDIUM, "Tari Saman yang terkenal dengan gerakan kompak berasal dari provinsi…", listOf("Bali", "Aceh", "Papua", "Riau"), 1),
    QuizQuestion("c_sb_m2", SENI_BUDAYA, MEDIUM, "Campuran warna biru dan kuning menghasilkan warna…", listOf("Ungu", "Hijau", "Oranye", "Cokelat"), 1),
    QuizQuestion("c_sb_h1", SENI_BUDAYA, HARD, "Teknik menggambar dengan goresan garis sejajar/silang disebut…", listOf("Arsir", "Kolase", "Cetak", "Mozaik"), 0),
    QuizQuestion("c_sb_h2", SENI_BUDAYA, HARD, "Karya seni patung termasuk seni rupa…", listOf("Dua dimensi", "Tiga dimensi", "Grafis datar", "Digital saja"), 1),
    QuizQuestion("c_sb_vh1", SENI_BUDAYA, VERY_HARD, "Tangga nada pentatonis khas gamelan Jawa terdiri dari slendro dan…", listOf("Diatonis", "Pelog", "Kromatis", "Mayor"), 1),
    QuizQuestion("c_sb_vh2", SENI_BUDAYA, VERY_HARD, "Teknik lukis menempelkan potongan kecil keramik atau kaca berwarna disebut…", listOf("Mozaik", "Aquarel", "Plakat", "Pointilis"), 0),

    // ===== AL-QUR'AN HADITS =====
    QuizQuestion("c_qh_e1", ALQURAN_HADITS, VERY_EASY, "Surah pembuka dalam Al-Qur'an adalah…", listOf("Al-Baqarah", "Al-Fatihah", "An-Nas", "Al-Ikhlas"), 1),
    QuizQuestion("c_qh_e2", ALQURAN_HADITS, VERY_EASY, "Jumlah juz dalam Al-Qur'an adalah…", listOf("20", "25", "30", "40"), 2),
    QuizQuestion("c_qh_m1", ALQURAN_HADITS, MEDIUM, "Hukum bacaan Mad Thabi'i dibaca panjang sebanyak…", listOf("1 harakat", "2 harakat", "4 harakat", "6 harakat"), 1),
    QuizQuestion("c_qh_m2", ALQURAN_HADITS, MEDIUM, "Jumlah surah dalam Al-Qur'an seluruhnya adalah…", listOf("112", "114", "116", "120"), 1),
    QuizQuestion("c_qh_h1", ALQURAN_HADITS, HARD, "Hukum nun sukun bertemu huruf 'ب' (Ba) disebut…", listOf("Izhar", "Iqlab", "Idgham", "Ikhfa"), 1),
    QuizQuestion("c_qh_h2", ALQURAN_HADITS, HARD, "Hadits yang diriwayatkan banyak perawi di tiap tingkat disebut…", listOf("Ahad", "Mutawatir", "Dhaif", "Maudhu"), 1),
    QuizQuestion("c_qh_vh1", ALQURAN_HADITS, VERY_HARD, "Hukum bacaan Mad Wajib Muttashil dibaca panjang umumnya…", listOf("2 harakat", "4–5 harakat", "1 harakat", "3 harakat saja"), 1),
    QuizQuestion("c_qh_vh2", ALQURAN_HADITS, VERY_HARD, "Lima huruf Qalqalah yang memantul saat sukun adalah…", listOf("ق ط ب ج د", "ي ن م و ر", "ا و ي ه ح", "ص ض ط ظ ع"), 0),

    // ===== FIKIH =====
    QuizQuestion("c_fk_e1", FIKIH, VERY_EASY, "Jumlah rakaat shalat Subuh adalah…", listOf("1", "2", "3", "4"), 1),
    QuizQuestion("c_fk_e2", FIKIH, VERY_EASY, "Ibadah puasa wajib dilakukan pada bulan…", listOf("Syawal", "Ramadhan", "Rajab", "Safar"), 1),
    QuizQuestion("c_fk_m1", FIKIH, MEDIUM, "Kadar zakat fitrah per jiwa berupa beras umumnya adalah…", listOf("1 kg", "2,5 kg", "5 kg", "10 kg"), 1),
    QuizQuestion("c_fk_m2", FIKIH, MEDIUM, "Menggabungkan dua shalat fardhu dalam satu waktu disebut shalat…", listOf("Qashar", "Jama'", "Dhuha", "Tahajud"), 1),
    QuizQuestion("c_fk_h1", FIKIH, HARD, "Sujud karena membaca atau mendengar ayat sajadah disebut sujud…", listOf("Sahwi", "Tilawah", "Syukur", "Rakaat"), 1),
    QuizQuestion("c_fk_h2", FIKIH, HARD, "Penyembelihan hewan kurban dilaksanakan pada tanggal…", listOf("1–3 Syawal", "10–13 Dzulhijjah", "1–4 Muharram", "15–17 Ramadhan"), 1),
    QuizQuestion("c_fk_vh1", FIKIH, VERY_HARD, "Nishab zakat emas yang wajib dikeluarkan zakatnya sebesar 2,5% adalah…", listOf("40 gram", "65 gram", "85 gram", "120 gram"), 2),
    QuizQuestion("c_fk_vh2", FIKIH, VERY_HARD, "Air suci yang tidak dapat menyucikan (misal air teh) disebut air…", listOf("Mutlaq", "Thahir ghairu muthahhir", "Mutanajjis", "Musyammas"), 1)
)
