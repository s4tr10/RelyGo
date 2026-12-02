package com.example.finalproject_pemrogramanmobile.data.local

import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.data.model.GuideItem
import com.example.finalproject_pemrogramanmobile.data.model.GuideStep
import com.example.finalproject_pemrogramanmobile.data.model.SensorToolType
import com.example.finalproject_pemrogramanmobile.data.model.SlopeToolMode
import java.util.Locale

object GuideRepository {

    fun getAllGuides(): List<GuideItem> = guides

    fun getByCategory(category: GuideCategory?): List<GuideItem> {
        return if (category == null) guides else guides.filter { it.category == category }
    }

    fun getById(id: String): GuideItem? = guides.firstOrNull { it.id == id }

    fun search(query: String, category: GuideCategory? = null): List<GuideItem> {
        val scoped = getByCategory(category)
        val terms = query.trim()
            .lowercase(Locale.US)
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
        if (terms.isEmpty()) return scoped

        return scoped.filter { guide ->
            val corpus = buildString {
                append(guide.titleEn).append(' ')
                append(guide.titleId).append(' ')
                append(guide.summaryEn).append(' ')
                append(guide.summaryId).append(' ')
                append(guide.toolsNeededEn.joinToString(" ")).append(' ')
                append(guide.toolsNeededId.joinToString(" ")).append(' ')
                guide.steps.forEach { step ->
                    append(step.titleEn).append(' ')
                    append(step.titleId).append(' ')
                }
            }.lowercase(Locale.US)
            terms.all { term -> corpus.contains(term) }
        }
    }

    private val guides: List<GuideItem> = listOf(
        // 1. DAILY LOOK
        GuideItem(
            id = "tie_necktie",
            category = GuideCategory.DAILY_LOOK,
            titleEn = "Tie a Clean Necktie",
            titleId = "Pakai Dasi yang Rapi",
            summaryEn = "A simple four-in-hand knot that works for interviews, graduations, and formal events.",
            summaryId = "Simpul klasik paling mudah untuk wisuda, wawancara kerja, atau acara resmi.",
            minutes = 4,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Your necktie", "A collared shirt", "A mirror"),
            toolsNeededId = listOf("Dasi", "Kemeja berkerah", "Cermin"),
            safetyNoteEn = "Keep the collar folded up while tying, then fold it down cleanly at the end.",
            safetyNoteId = "Naikkan kerah kemeja dulu saat mengikat, baru turunkan rapi di akhir.",
            completionPraiseEn = "Clean knot.",
            completionPraiseId = "Simpul rapi.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Drape and Set Lengths",
                    titleId = "Atur Panjang Kanan dan Kiri",
                    instructionEn = "Put the tie around your neck with the seam facing inward. Let the wide end hang on your right side, about 30 cm lower than the narrow end.",
                    instructionId = "Kalungkan dasi dengan jahitan menghadap dalam. Pastikan ujung lebar di kanan sekitar 30 cm lebih panjang dari ujung kecil.",
                    tipEn = "Most first tries end up too short because the wide end started too high.",
                    tipId = "Kebanyakan orang gagal di percobaan pertama karena ujung lebarnya kurang panjang di awal."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Cross Wide Over Narrow",
                    titleId = "Silangkan Ujung Lebar ke Depan",
                    instructionEn = "Cross the wide end over the front of the narrow end toward your left, then wrap it behind the narrow end back toward your right.",
                    instructionId = "Silangkan ujung lebar ke depan ujung kecil mengarah ke kiri, lalu putar lewat belakang kembali ke arah kanan." ,
                    tipEn = "Pinch the crossing point lightly with your left thumb and index finger so it stays neat.",
                    tipId = "Jepit titik persilangannya pelan dengan jari kiri supaya bentuknya tidak kendur."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Loop Across the Front",
                    titleId = "Putar Melintang di Bagian Depan",
                    instructionEn = "Bring the wide end across the front from right to left again, forming a clean horizontal band over the knot.",
                    instructionId = "Tarik lagi ujung lebar melintang di bagian depan dari kanan ke kiri hingga membentuk sabuk simpul yang rapi.",
                    tipEn = "Keep the fabric flat here so the front of the knot looks smooth, not twisted.",
                    tipId = "Jaga kain tetap rata agar bagian depan simpul terlihat mulus."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Tuck Up and Slide Through",
                    titleId = "Masukkan dari Bawah ke Lubang Depan",
                    instructionEn = "Pull the wide end up from behind the neck loop, then tuck it straight down through the front loop you just formed.",
                    instructionId = "Tarik ujung lebar ke atas lewat belakang lingkar leher, lalu selipkan lurus ke bawah masuk ke lubang depan.",
                    tipEn = "Hold the narrow end with one hand while sliding the knot gently up to your collar.",
                    tipId = "Tahan ujung kecil sambil mendorong simpul perlahan ke arah kerah."
                )
            )
        ),
        GuideItem(
            id = "sew_button",
            category = GuideCategory.DAILY_LOOK,
            titleEn = "Fix a Loose Button",
            titleId = "Jahit Kancing yang Lepas",
            summaryEn = "Reattach a shirt or jacket button in five minutes without messy knots.",
            summaryId = "Pasang kembali kancing kemeja yang lepas dalam 5 menit dengan rapi.",
            minutes = 6,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Sewing needle", "Matching thread (about 45 cm)", "Small scissors or nail clipper", "A toothpick (optional spacer)"),
            toolsNeededId = listOf("Jarum jahit", "Benang sewarna (sekitar 45 cm)", "Gunting kecil atau pemotong kuku", "Tusuk gigi (opsional)"),
            safetyNoteEn = "Set the needle down on a cloth or cap when pausing so it does not drop onto your chair or floor.",
            safetyNoteId = "Taruh jarum di atas kain atau bantal kecil saat berhenti supaya tidak jatuh ke kursi atau lantai.",
            completionPraiseEn = "Button secured.",
            completionPraiseId = "Kancing aman.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Thread and Double Knot",
                    titleId = "Masukkan Benang dan Ikat Ujung",
                    instructionEn = "Pull thread through the needle eye until both ends meet evenly. Tie the two loose tails together into a solid double knot.",
                    instructionId = "Masukkan benang ke lubang jarum lalu sejajarkan kedua ujungnya. Ikat kedua ujung dengan simpul ganda.",
                    tipEn = "Doubling the thread makes your stitches twice as strong with half the passes.",
                    tipId = "Benang rangkap dua membuat jahitan dua kali lebih kuat."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Anchor From Underneath",
                    titleId = "Mulai Menusuk dari Sisi Dalam",
                    instructionEn = "Push the needle up from the underside of the fabric right where the old thread marks remain, then pass it up through one buttonhole.",
                    instructionId = "Tusukkan jarum dari bagian dalam baju tepat di bekas jahitan lama, lalu tembuskan ke salah satu lubang kancing.",
                    tipEn = "Hiding the starting knot underneath keeps the front of the shirt clean.",
                    tipId = "Memulai dari dalam membuat simpul awal tersembunyi rapi."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Make Four Cross Stitches",
                    titleId = "Jahit Silang 4 Sampai 5 Kali",
                    instructionEn = "Place a toothpick on top of the button as a tiny spacer, then stitch diagonally across the holes 4 to 5 times in an X pattern.",
                    instructionId = "Taruh tusuk gigi di atas kancing sebagai ganjalan tipis, lalu jahit menyilang membentuk huruf X sebanyak 4 sampai 5 kali.",
                    tipEn = "The toothpick leaves just enough slack so the button slides easily through the buttonhole.",
                    tipId = "Ganjalan tipis membuat kancing tidak terlalu ketat saat dikancingkan."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Wrap the Shank and Tie Off",
                    titleId = "Lilit Bawah Kancing dan Kunci Simpul",
                    instructionEn = "Remove the toothpick, bring the needle between the button and shirt, wrap thread tightly around the base 4 times, push to the back, and knot twice.",
                    instructionId = "Lepas tusuk gigi, keluarkan jarum di bawah kancing, lilitkan benang 4 kali di leher kancing, bawa ke belakang kain, lalu ikat dua kali sebelum dipotong.",
                    tipEn = "Wrapping the base locks the tension so the stitches will not unravel in the wash.",
                    tipId = "Lilitan di bawah kancing ini yang bikin jahitan awet meski dicuci berkali-kali."
                )
            )
        ),
        GuideItem(
            id = "iron_shirt",
            category = GuideCategory.DAILY_LOOK,
            titleEn = "Iron a Shirt Without Creases",
            titleId = "Setrika Kemeja Biar Nggak Kusut",
            summaryEn = "Follow the quick collar-cuffs-sleeves-body order so wrinkles do not come back.",
            summaryId = "Urutan paling gampang dari kerah sampai badan supaya baju cepat rapi.",
            minutes = 8,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Iron", "Flat surface or ironing board", "Clean spray bottle with water (optional)"),
            toolsNeededId = listOf("Setrika", "Meja datar atau papan setrika", "Semprotan air tipis (opsional)"),
            safetyNoteEn = "Check the fabric tag first. Lower the heat for polyester blends and unplug the iron right after finishing.",
            safetyNoteId = "Cek label bahan dulu sebelum menyalakan setrika, turunkan suhu untuk bahan tipis, dan langsung cabut colokan setelah selesai.",
            completionPraiseEn = "Shirt ready.",
            completionPraiseId = "Kemeja rapi.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Start With the Collar",
                    titleId = "Mulai dari Bagian Kerah",
                    instructionEn = "Pop the collar flat and press from the outer points toward the center on the inside first, then flip and press the outside.",
                    instructionId = "Bentangkan kerah rata, setrika bagian dalam dari ujung ke tengah, lalu balik dan rapikan sisi luarnya.",
                    tipEn = "Pressing from the tips inward stops tiny creases from bunching up at the collar corners.",
                    tipId = "Menyetrika dari ujung ke tengah mencegah lipatan menumpuk di sudut kerah."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Press Cuffs and Sleeves",
                    titleId = "Rapikan Pergelangan dan Lengan",
                    instructionEn = "Unbutton the cuffs, lay each flat, and press inside out. Next, smooth each sleeve flat along its seam and press gently.",
                    instructionId = "Buka kancing pergelangan, ratakan dan setrika dulu. Setelah itu bentangkan lengan mengikuti garis jahitan bawah lalu gosok merata.",
                    tipEn = "Stop just short of the sleeve edge if you do not want a sharp crease down the arm.",
                    tipId = "Jangan tekan terlalu keras di lipatan tepi lengan kalau ingin tampilan lebih natural."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Back, Then Front Panels",
                    titleId = "Lanjut Punggung Lalu Bagian Depan",
                    instructionEn = "Lay the back panel across the board and press top to bottom. Move to the front button placket, gliding the tip carefully around buttons.",
                    instructionId = "Bentangkan bagian punggung dari atas ke bawah. Terakhir rapikan bagian depan sambil mengarahkan ujung setrika di sela-sela kancing.",
                    tipEn = "Never press directly over plastic buttons, or they can melt or mark the fabric.",
                    tipId = "Hindari menempelkan pelat panas langsung di atas kancing plastik supaya tidak meleleh."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Hang Right Away",
                    titleId = "Langsung Gantung di Hanger",
                    instructionEn = "Put the shirt on a hanger immediately and fasten the top button so it cools down in shape.",
                    instructionId = "Segera gantung kemeja di hanger dan kancingkan bagian paling atas agar bentuknya terkunci saat mendingin.",
                    tipEn = "Unplug the iron now and leave it upright to cool in a safe spot.",
                    tipId = "Cabut colokan setrika sekarang dan berdirikan di tempat aman."
                )
            )
        ),
        GuideItem(
            id = "do_laundry",
            category = GuideCategory.DAILY_LOOK,
            titleEn = "Do Laundry Without Ruining Clothes",
            titleId = "Cuci Baju Tanpa Bikin Luntur",
            summaryEn = "Sort colors, pick the right water temperature, and read care tags with confidence.",
            summaryId = "Pisah warna, atur takaran deterjen, dan pahami simbol label baju dengan mudah.",
            minutes = 10,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Laundry detergent", "Mesh bag for delicates (optional)", "Drying hangers"),
            toolsNeededId = listOf("Deterjen", "Tas jaring untuk baju sensitif (opsional)", "Hanger jemuran"),
            safetyNoteEn = "Never mix chlorine bleach with vinegar or ammonia cleaners, as that creates dangerous fumes.",
            safetyNoteId = "Jangan pernah mencampur pemutih klorin dengan cuka atau pembersih lain karena menghasilkan uap berbahaya.",
            completionPraiseEn = "Laundry sorted.",
            completionPraiseId = "Cucian beres.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Empty Pockets and Sort Colors",
                    titleId = "Kosongkan Kantong dan Pisah Warna",
                    instructionEn = "Check every pocket for tissues, coins, or keys. Split clothes into three piles: whites, darks, and bright colors.",
                    instructionId = "Periksa semua saku dari tisu, koin, atau kunci. Pisahkan baju menjadi tiga tumpukan: putih, gelap, dan warna cerah.",
                    tipEn = "Turn graphic tees and dark jeans inside out to keep prints and color looking fresh.",
                    tipId = "Balik kaus bergambar dan celana gelap agar sablon dan warnanya tidak cepat pudar."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Check Confusing Care Tags",
                    titleId = "Cek Simbol Label Perawatan",
                    instructionEn = "A bucket with one dot means cold water (30 C). A hand in a bucket means hand wash only. If a symbol confuses you, snap a photo for Mentor.",
                    instructionId = "Gambar bak dengan satu titik artinya air dingin (30 C). Gambar tangan artinya cuci manual. Kalau bingung simbolnya, foto saja ke Mentor.",
                    tipEn = "Cold water works for 90 percent of daily clothes and prevents shrinking.",
                    tipId = "Air dingin aman untuk hampir semua pakaian harian dan mencegah penyusutan."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Use Normal Detergent Amount",
                    titleId = "Pakai Deterjen Secukupnya",
                    instructionEn = "Fill the machine only about three-quarters full so clothes have room to move. Too much detergent leaves stiff residue.",
                    instructionId = "Isi mesin maksimal tiga per empat penuh agar baju berputar bersih. Deterjen kebanyakan justru bikin kain kaku dan bau.",
                    tipEn = "More foam does not mean cleaner clothes; stick to one capful for a normal load.",
                    tipId = "Busa melimpah bukan tanda lebih bersih, cukup ikuti takaran satu tutup botol."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Shake Out and Dry Smart",
                    titleId = "Kebas Dulu Baru Jemur",
                    instructionEn = "Take clothes out soon after the cycle ends, give each piece one firm shake, and hang shirts evenly to cut ironing time in half.",
                    instructionId = "Begitu mesin selesai, segera keluarkan cucian, kebaskan tiap baju sekali, lalu gantung rapi supaya tidak banyak kerutan.",
                    tipEn = "Avoid hanging heavy sweaters by the shoulders; dry them flat over a drying rack.",
                    tipId = "Kaus rajut atau sweater berat sebaiknya dijemur mendatar supaya bahunya tidak melar."
                )
            )
        ),

        // 2. AROUND THE HOME
        GuideItem(
            id = "hang_shelf",
            category = GuideCategory.HOME,
            titleEn = "Hang a Shelf or Frame Straight",
            titleId = "Pasang Rak atau Bingkai Lurus",
            summaryEn = "Scan the wall before drilling and level your marks cleanly.",
            summaryId = "Pindai dinding dulu sebelum memaku atau bor, lalu ratakan posisinya pakai waterpas.",
            minutes = 15,
            difficultyEn = "Moderate",
            difficultyId = "Sedang",
            toolsNeededEn = listOf("Pencil", "Wall anchors and screws", "Drill or hammer", "RelyGo Wall Scanner and Level"),
            toolsNeededId = listOf("Pensil", "Fischer dan sekrup", "Bor atau palu", "Pindai Dinding dan Waterpas RelyGo"),
            safetyNoteEn = "Never drill directly above or below an electrical outlet or water valve without checking first.",
            safetyNoteId = "Jangan pernah mengebor lurus di atas atau di bawah stopkontak listrik serta jalur keran air tanpa dicek dulu.",
            completionPraiseEn = "Straight and level.",
            completionPraiseId = "Lurus dan rapi.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Pick and Mark the First Hole",
                    titleId = "Tandai Titik Lubang Pertama",
                    instructionEn = "Hold the bracket or frame against the wall at eye height and mark the first screw spot lightly with a pencil.",
                    instructionId = "Tempelkan braket atau bingkai di dinding sesuai tinggi yang pas, lalu tandai titik sekrup pertama dengan pensil.",
                    tipEn = "Stepping back two paces before marking helps you spot if it is centered with the room.",
                    tipId = "Mundur dua langkah sebelum menandai biar yakin posisinya pas di tengah ruangan."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Scan the Wall Area First",
                    titleId = "Pindai Area Dinding Terlebih Dulu",
                    instructionEn = "Use the Wall Scanner tool around your pencil marks to check for hidden steel studs, metal pipes, or magnetic fields before making a hole.",
                    instructionId = "Gunakan Pindai Dinding di sekitar tanda pensil untuk mengecek apakah ada besi, pipa logam, atau medan magnet sebelum mengebor.",
                    tipEn = "Calibrate in open air first, then move slowly across the spot.",
                    tipId = "Lakukan kalibrasi di udara terbuka dulu, lalu geser pelan di dinding.",
                    toolType = SensorToolType.WALL_SCANNER,
                    toolActionLabelEn = "Open Wall Scanner",
                    toolActionLabelId = "Buka Pindai Dinding"
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Level the Second Mark",
                    titleId = "Ratakan Titik Kedua Pakai Waterpas",
                    instructionEn = "Place your phone along the shelf or between both bracket marks using Spirit Level mode until it reads 0.0 deg, then mark the second hole.",
                    instructionId = "Tempelkan sisi HP di sepanjang garis rak dengan mode Waterpas sampai mendekati 0,0 derajat, lalu tandai titik lubang kedua.",
                    tipEn = "Even 2 degrees off becomes very obvious across a wide shelf.",
                    tipId = "Miring 2 derajat saja sudah terlihat jelas pada rak yang panjang.",
                    toolType = SensorToolType.SLOPE_LEVEL,
                    toolActionLabelEn = "Open Spirit Level",
                    toolActionLabelId = "Buka Waterpas",
                    slopeMode = SlopeToolMode.SPIRIT_LEVEL
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Insert Anchors and Tighten",
                    titleId = "Pasang Fischer dan Kencangkan Sekrup",
                    instructionEn = "Make the holes, tap wall anchors flush into masonry or drywall, mount the shelf, and tighten screws snugly without stripping them.",
                    instructionId = "Lubangi dinding, masukkan fischer sampai rata permukaan, pasang braket atau rak, lalu kencangkan sekrup secukupnya.",
                    tipEn = "Test gently with your hand before putting heavy items or glass on the shelf.",
                    tipId = "Tarik dan tekan pelan dengan tangan dulu untuk memastikan rak kokoh sebelum menaruh barang berat."
                )
            )
        ),
        GuideItem(
            id = "dripping_faucet",
            category = GuideCategory.HOME,
            titleEn = "Fix a Dripping Faucet or Slow Sink",
            titleId = "Atasi Keran Netes dan Wastafel Mampet",
            summaryEn = "Shut off the angle valve, clean the trap or washer, and stop water waste.",
            summaryId = "Tutup katup air, bersihkan saringan atau karet seal, dan hentikan kebocoran.",
            minutes = 18,
            difficultyEn = "Moderate",
            difficultyId = "Sedang",
            toolsNeededEn = listOf("Bucket and old rag", "Adjustable wrench or pliers", "Replacement rubber washer or seal tape"),
            toolsNeededId = listOf("Ember dan kain lap", "Kunci inggris atau tang", "Karet seal cadangan atau seal tape"),
            safetyNoteEn = "Always turn the shut-off valve under the sink clockwise until water stops before loosening any pipe or handle.",
            safetyNoteId = "Selalu putar katup air di bawah wastafel searah jarum jam sampai tertutup penuh sebelum membuka bagian keran atau pipa.",
            completionPraiseEn = "Leak stopped.",
            completionPraiseId = "Keran aman.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Close Water Valve and Light Up",
                    titleId = "Tutup Katup Air dan Terangi Area",
                    instructionEn = "Look under the sink and turn the water supply valve off. Put a bucket directly below the U-trap. If it is dark inside the cabinet, turn on Work Light.",
                    instructionId = "Buka kabinet bawah wastafel, putar katup air hingga tertutup, lalu taruh ember di bawah pipa leher angsa. Nyalakan Lampu Kerja jika gelap.",
                    tipEn = "Open the tap once after closing the valve to drain leftover pressure.",
                    tipId = "Buka keran sebentar setelah menutup katup untuk membuang sisa tekanan air.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "For Slow Drain: Clear the Trap",
                    titleId = "Jika Mampet: Bersihkan Pipa U",
                    instructionEn = "Unscrew the two large slip nuts on the curved U-pipe by hand, empty trapped hair or debris into the bucket, rinse, and screw back evenly.",
                    instructionId = "Putar dua mur besar pada pipa berbentuk U dengan tangan, bersihkan kotoran di dalamnya ke ember, bilas, lalu pasang kembali.",
                    tipEn = "Keep the rubber ring inside each nut aligned so it does not drip later.",
                    tipId = "Pastikan cincin karet di dalam mur terpasang rata agar tidak merembes."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "For Dripping Tap: Swap Rubber Washer",
                    titleId = "Jika Keran Netes: Ganti Karet Seal",
                    instructionEn = "Pop off the faucet handle cap, unscrew the handle, loosen the valve stem with a wrench wrapped in cloth, and swap the flattened rubber washer.",
                    instructionId = "Congkel penutup baut gagang keran, lepas gagang, putar bagian inti keran memakai kunci berlapis kain, lalu ganti karet seal yang sudah gepeng.",
                    tipEn = "Take the old washer with you to a hardware store so you get the exact size.",
                    tipId = "Bawa karet lama ke toko bangunan biar ukurannya pasti sama."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Reopen Valve and Dry-Check",
                    titleId = "Buka Katup dan Cek Kebocoran",
                    instructionEn = "Turn the shut-off valve back on slowly. Wipe all joints dry with a tissue and watch for 30 seconds to confirm zero drips.",
                    instructionId = "Buka kembali katup air perlahan. Lap kering sambungan memakai tisu dan amati 30 detik untuk memastikan tidak ada rembesan.",
                    tipEn = "You can wave your hand above the screen anytime here without touching your phone with wet hands.",
                    tipId = "Gunakan lambaian tangan di atas layar jika tanganmu masih basah."
                )
            )
        ),
        GuideItem(
            id = "power_trips",
            category = GuideCategory.HOME,
            titleEn = "When the Breaker Trips Safely",
            titleId = "Listrik Jeglek dan Ganti Lampu Aman",
            summaryEn = "Find which circuit overloaded and reset the MCB without risking a shock.",
            summaryId = "Ketahui sumber beban berlebih dan naikkan MCB rumah dengan langkah aman.",
            minutes = 7,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Dry footwear", "Phone Work Light", "Replacement LED bulb (if changing a dead bulb)"),
            toolsNeededId = listOf("Alas kaki kering", "Lampu Kerja HP", "Bohlam LED cadangan jika ganti lampu"),
            safetyNoteEn = "Never touch the breaker box with wet hands or bare feet on a damp floor. If you smell burning plastic or see sparks, stop and call an electrician.",
            safetyNoteId = "Jangan sentuh kotak sekring dengan tangan basah atau tanpa alas kaki. Jika tercium bau kabel terbakar atau ada percikan api, segera panggil teknisi listrik.",
            completionPraiseEn = "Power restored safely.",
            completionPraiseId = "Listrik aman kembali.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Light the Room Safely",
                    titleId = "Nyalakan Lampu Kerja Dulu",
                    instructionEn = "Put on dry sandals or shoes, then open Work Light so you can see the hallway and breaker panel clearly without tripping over objects.",
                    instructionId = "Pakai sandal kering terlebih dahulu, lalu nyalakan Lampu Kerja supaya jalan ke kotak MCB jelas dan aman.",
                    tipEn = "Keep one hand in your pocket when touching panel doors as a good safety habit.",
                    tipId = "Pastikan tangan kering sempurna sebelum membuka penutup kotak MCB.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Unplug High-Draw Appliances",
                    titleId = "Cabut Perangkat Daya Besar",
                    instructionEn = "Before touching the breaker, unplug whatever just turned on when the power dropped, like an iron, kettle, water heater, or microwave.",
                    instructionId = "Sebelum menaikkan saklar MCB, cabut alat berdaya besar yang baru dinyalakan seperti setrika, teko listrik, dispenser, atau microwave.",
                    tipEn = "Most trips happen simply because two heavy heaters ran on the same line.",
                    tipId = "Umumnya listrik turun karena dua alat pemanas menyala bersamaan di satu jalur."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Reset the Tripped Switch",
                    titleId = "Naikkan Tuas MCB yang Turun",
                    instructionEn = "Find the switch sitting in the middle or down position. Push it firmly all the way OFF first, then flip it cleanly back ON.",
                    instructionId = "Cari tuas MCB yang turun atau berada di posisi tengah. Tekan ke bawah penuh dulu, baru dorong mantap ke atas (ON).",
                    tipEn = "If it snaps back down right away, leave it OFF, unplug everything in that room, or call a licensed electrician.",
                    tipId = "Jika tuas langsung turun lagi, biarkan OFF dan periksa kemungkinan korsleting atau hubungi ahli."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Changing a Dead Bulb Safely",
                    titleId = "Tips Aman Saat Ganti Bohlam",
                    instructionEn = "If only one light is out, switch that room's wall switch OFF, wait 5 minutes for hot glass to cool, unscrew counter-clockwise, and screw in the new LED.",
                    instructionId = "Jika hanya satu lampu mati, pastikan saklar dinding posisi OFF, tunggu bohlam dingin, putar berlawanan arah jarum jam, lalu pasang bohlam LED baru.",
                    tipEn = "Stand on a sturdy step stool, never on a rolling chair.",
                    tipId = "Gunakan tangga atau kursi kokoh, jangan pernah naik di atas kursi beroda."
                )
            )
        ),
        GuideItem(
            id = "everyday_knots",
            category = GuideCategory.HOME,
            titleEn = "Three Useful Everyday Knots",
            titleId = "Tiga Simpul Tali Sehari-hari",
            summaryEn = "Tie cargo on a bike or car, cinch a tarp, and untie it cleanly later.",
            summaryId = "Ikat kardus di motor, kencangkan tali terpal, dan mudah dilepas saat sampai.",
            minutes = 6,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("A piece of rope, paracord, or cargo strap"),
            toolsNeededId = listOf("Tali rafia kuat, tali tambang, atau strap barang"),
            safetyNoteEn = "Never use knotted household rope for climbing or suspending heavy overhead loads over people.",
            safetyNoteId = "Jangan gunakan simpul tali harian untuk panjat tebing atau menggantung beban berat di atas kepala orang.",
            completionPraiseEn = "Knots locked in.",
            completionPraiseId = "Simpul aman.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Square Knot: Join Two Ends",
                    titleId = "Simpul Mati Rapi: Sambung Dua Tali",
                    instructionEn = "Cross right over left and tuck under. Then cross left over right and tuck under. Remember: right over left, left over right.",
                    instructionId = "Silangkan tali kanan di atas kiri lalu masukkan. Setelah itu silangkan kiri di atas kanan lalu masukkan. Polanya: kanan-atas-kiri, lalu kiri-atas-kanan.",
                    tipEn = "Both working ends should sit parallel to the main rope when done right.",
                    tipId = "Simpul yang benar terlihat simetris dan mudah dibuka dengan mendorong kedua sisinya."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Clove Hitch: Tie to a Pole or Rack",
                    titleId = "Simpul Pangkal: Ikat ke Tiang atau Rak",
                    instructionEn = "Wrap the rope once around the bar, cross over itself to form an X, wrap around a second time, and tuck the tail under the crossing X.",
                    instructionId = "Lingkarkan tali ke tiang atau besi motor, silangkan membentuk huruf X, lingkar sekali lagi, lalu selipkan ujung tali di bawah garis silang.",
                    tipEn = "Add one extra half-hitch knot on the tail so vibration on the road cannot shake it loose.",
                    tipId = "Tambahkan satu simpul kunci di ujungnya agar tidak kendur kena getaran jalan."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Bowline: Loop That Never Jams",
                    titleId = "Simpul Kambing: Lingkaran Anti-Macet",
                    instructionEn = "Make a small overhand loop. Pass the tail up through the hole, around behind the standing line, and back down into the same hole.",
                    instructionId = "Buat lingkaran kecil di tengah tali. Masukkan ujung tali dari bawah lubang, putar lewat belakang tali utama, lalu masukkan kembali ke lubang awal.",
                    tipEn = "Even after pulling heavy cargo, you can break this knot loose in two seconds by bending its collar.",
                    tipId = "Meski ditarik sekuat apa pun, simpul ini tetap gampang dibuka dengan menekuk bagian belakangnya."
                )
            )
        ),

        // 3. ON THE ROAD
        GuideItem(
            id = "flat_tire",
            category = GuideCategory.ROAD,
            titleEn = "Change a Flat Tire Safely",
            titleId = "Ganti Ban Bocor di Jalan",
            summaryEn = "Check road flatness first, loosen lugs before lifting, and swap on the spare.",
            summaryId = "Cek kerataan aspal dulu sebelum mendongkrak, kendurkan baut, lalu pasang ban serep.",
            minutes = 20,
            difficultyEn = "Moderate",
            difficultyId = "Sedang",
            toolsNeededEn = listOf("Spare tire", "Car jack", "Lug wrench", "Wheel chock or heavy rock", "Warning triangle"),
            toolsNeededId = listOf("Ban serep", "Dongkrak", "Kunci roda", "Pengganjal roda atau batu besar", "Segitiga pengaman"),
            safetyNoteEn = "Never crawl under a car supported only by a jack. If you are on a fast highway shoulder or steep hill, turn on hazards and call roadside help.",
            safetyNoteId = "Jangan pernah masuk ke kolong mobil yang hanya ditahan dongkrak. Jika di bahu jalan tol padat atau tanjakan curam, nyalakan hazard dan panggil bantuan.",
            completionPraiseEn = "Back on the road.",
            completionPraiseId = "Siap jalan lagi.",
            supportsReminder = true,
            defaultReminderTitleEn = "Repair or replace patched tire",
            defaultReminderTitleId = "Tambal ban utama dan cek tekanan ban serep",
            defaultReminderNoteEn = "Visit a tire shop soon; spare tires have speed limits.",
            defaultReminderNoteId = "Segera ke bengkel ban karena ban serep tidak untuk kecepatan tinggi.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Park Clear and Check Road Slope",
                    titleId = "Menepi dan Cek Datarnya Jalan",
                    instructionEn = "Pull onto flat, firm ground away from traffic. Turn on hazard lights, pull the handbrake firmly, and lay your phone on the ground beside the flat tire using Road Slope mode.",
                    instructionId = "Menepi ke permukaan rata dan keras. Nyalakan lampu hazard, tarik rem tangan penuh, lalu taruh HP di aspal sebelah ban untuk cek kemiringan jalan.",
                    tipEn = "Keep the slope under 3.5 degrees before using a jack, and chock the diagonally opposite wheel.",
                    tipId = "Pastikan kemiringan di bawah 3,5 derajat sebelum mendongkrak, dan ganjal roda di sisi berseberangan.",
                    toolType = SensorToolType.SLOPE_LEVEL,
                    toolActionLabelEn = "Check Road Slope",
                    toolActionLabelId = "Cek Kemiringan Jalan",
                    slopeMode = SlopeToolMode.ROAD_SLOPE
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Crack Lug Nuts Loose First",
                    titleId = "Kendurkan Baut Roda Sebelum Dongkrak",
                    instructionEn = "While the tire still touches the ground, turn each lug nut counter-clockwise just half a turn so it breaks loose without spinning the wheel.",
                    instructionId = "Selagi ban masih menapak aspal, putar tiap baut roda berlawanan arah jarum jam setengah putaran saja agar baut lepas dari kunciannya.",
                    tipEn = "Do not remove the nuts yet, just break them free.",
                    tipId = "Jangan dilepas dulu, cukup kendurkan setengah putaran.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Jack Up at the Pinch Weld",
                    titleId = "Dongkrak di Titik Tumpu Rangka",
                    instructionEn = "Place the jack under the reinforced metal notch near the tire (check your owner sticker). Raise the car until the flat tire clears the ground by 5 cm.",
                    instructionId = "Pasang dongkrak tepat di lekukan rangka besi dekat roda, bukan di bodi plastik. Putar naik sampai ban terangkat sekitar 5 cm dari aspal.",
                    tipEn = "Put the spare tire flat under the car sill while working as an extra safety backup.",
                    tipId = "Selipkan ban serep di bawah kolong pinggir mobil sebagai pengaman cadangan."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Swap Tires and Snug in a Star",
                    titleId = "Tukar Ban dan Pasang Baut Pola Bintang",
                    instructionEn = "Remove the nuts, pull off the flat, slide the spare on, and hand-tighten all nuts. Tighten them snugly in a crisscross star pattern.",
                    instructionId = "Lepas semua baut, tarik ban bocor, pasang ban serep, lalu kencangkan baut secara menyilang (pola bintang) memakai tangan dan kunci secukupnya.",
                    tipEn = "Keep loose lug nuts inside the wheel cap so none roll away.",
                    tipId = "Taruh baut yang dilepas di dalam tutup velg supaya tidak hilang."
                ),
                GuideStep(
                    stepNumber = 5,
                    titleEn = "Lower and Final Tighten",
                    titleId = "Turunkan Dongkrak dan Kencangkan Penuh",
                    instructionEn = "Lower the car back onto the ground, remove the jack, and tighten every lug nut firmly in the same star pattern. Pack the flat tire away.",
                    instructionId = "Turunkan mobil sampai ban menapak penuh, lepas dongkrak, lalu kencangkan maksimal seluruh baut dengan pola bintang.",
                    tipEn = "Drive slowly straight to a tire shop if you mounted a compact donut spare.",
                    tipId = "Jika memakai ban serep tipis, jalan pelan dan segera mampir ke bengkel ban."
                )
            )
        ),
        GuideItem(
            id = "jump_start",
            category = GuideCategory.ROAD,
            titleEn = "Jump-Start a Dead Battery",
            titleId = "Jumper Aki Mobil yang Soak",
            summaryEn = "Connect red and black jumper cables in the exact safe order so electronics stay protected.",
            summaryId = "Urutan pasang kabel merah dan hitam yang benar supaya kelistrikan aman.",
            minutes = 12,
            difficultyEn = "Moderate",
            difficultyId = "Sedang",
            toolsNeededEn = listOf("Working booster car", "Jumper cables (red and black)", "Dry cloth or gloves"),
            toolsNeededId = listOf("Mobil donor dengan aki sehat", "Kabel jumper (merah dan hitam)", "Kain kering atau sarung tangan"),
            safetyNoteEn = "Never let the red and black metal clamps touch each other while connected, and never jump a cracked or leaking battery.",
            safetyNoteId = "Jangan pernah membiarkan penjepit merah dan hitam bersentuhan saat terpasang, dan jangan jumper aki yang retak atau bocor.",
            completionPraiseEn = "Engine started.",
            completionPraiseId = "Mesin nyala lagi.",
            supportsReminder = true,
            defaultReminderTitleEn = "Test car battery health",
            defaultReminderTitleId = "Cek kesehatan aki mobil di bengkel",
            defaultReminderNoteEn = "If it dies again within days, the battery or alternator needs a check.",
            defaultReminderNoteId = "Jika aki tekor lagi dalam beberapa hari, cek umur aki atau alternator.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Position Both Cars Safely",
                    titleId = "Posisikan Kedua Mobil dan Matikan Mesin",
                    instructionEn = "Park the working car facing or beside yours without bumpers touching. Turn both ignitions OFF, engage handbrakes, and open both hoods.",
                    instructionId = "Parkirkan mobil donor berdekatan tanpa bodi saling bersentuhan. Matikan mesin kedua mobil, tarik rem tangan, dan buka kap mesin.",
                    tipEn = "Turn on Work Light if you are doing this at night or in a dim basement.",
                    tipId = "Nyalakan Lampu Kerja jika berada di parkiran basement atau malam hari.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Connect Red Clamps First",
                    titleId = "Pasang Kabel Merah (+) Lebih Dulu",
                    instructionEn = "Clamp one RED cable end to the positive (+) terminal of the dead battery, then clamp the other RED end to the positive (+) terminal of the good battery.",
                    instructionId = "Jepitkan ujung kabel MERAH ke kutub positif (+) aki yang soak, lalu ujung MERAH satunya ke kutub positif (+) aki mobil donor.",
                    tipEn = "Positive terminals usually have a red plastic cover or a plus sign molded on top.",
                    tipId = "Kutub positif biasanya ditutup plastik merah atau bertanda tanda plus (+)."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Connect Black Clamps (Ground Last)",
                    titleId = "Pasang Kabel Hitam (-) ke Massa Besi",
                    instructionEn = "Clamp BLACK to the negative (-) terminal of the good battery, then clamp the other BLACK end to an unpainted metal bolt on your engine block away from the battery.",
                    instructionId = "Jepitkan kabel HITAM ke kutub negatif (-) aki donor, lalu ujung HITAM terakhir dijepit ke baut atau besi rangka polos di ruang mesin mobilmu (jauh dari aki).",
                    tipEn = "Grounding on the metal frame keeps any tiny spark away from battery gas.",
                    tipId = "Menjepit ke rangka besi menjauhkan percikan kecil dari area aki."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Start and Remove in Reverse",
                    titleId = "Nyalakan Mesin dan Lepas Terbalik",
                    instructionEn = "Start the donor car for 2 minutes, then start yours. Once running, remove clamps in exact reverse order: dead car black, good car black, good car red, dead car red.",
                    instructionId = "Nyalakan mesin mobil donor sekitar 2 menit, baru starter mobilmu. Setelah menyala, lepas kabel dengan urutan terbalik persis (hitam rangka dulu, merah terakhir).",
                    tipEn = "Keep the clamps apart as you unclip each one.",
                    tipId = "Jauhkan penjepit satu sama lain saat melepasnya."
                )
            )
        ),
        GuideItem(
            id = "check_oil_tires",
            category = GuideCategory.ROAD,
            titleEn = "Check Engine Oil and Tire Pressure",
            titleId = "Cek Oli Mesin dan Tekanan Angin Ban",
            summaryEn = "Five-minute monthly check that keeps your car or bike reliable and saves fuel.",
            summaryId = "Pengecekan rutin 5 menit tiap bulan biar kendaraan awet dan irit bahan bakar.",
            minutes = 8,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Clean rag or paper towel", "Tire pressure gauge (or gas station air pump)"),
            toolsNeededId = listOf("Kain lap bersih atau tisu tebal", "Alat ukur tekanan ban atau pompa SPBU"),
            safetyNoteEn = "Wait at least 15 minutes after turning off a hot engine before touching the dipstick or oil cap.",
            safetyNoteId = "Tunggu minimal 15 menit setelah mesin dimatikan sebelum memegang batang ukur oli agar tangan tidak melepuh.",
            completionPraiseEn = "Monthly check done.",
            completionPraiseId = "Cek rutin beres.",
            supportsReminder = true,
            defaultReminderTitleEn = "Monthly oil and tire check",
            defaultReminderTitleId = "Cek rutin oli dan angin ban",
            defaultReminderNoteEn = "Check once a month or before a long road trip.",
            defaultReminderNoteId = "Cek sebulan sekali atau sebelum perjalanan jauh.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Pull, Wipe, Dip, and Read",
                    titleId = "Tarik, Lap, Celupkan Ulang, dan Baca",
                    instructionEn = "On level ground with the engine cool, pull the yellow or orange dipstick out, wipe it dry, push it all the way back in, and pull out once more to read the oil level.",
                    instructionId = "Di tempat datar saat mesin dingin, tarik tongkat ukur oli (dipstick), lap sampai kering, masukkan kembali penuh, lalu tarik lagi untuk melihat batas oli.",
                    tipEn = "The oil mark should sit between the two dots or lines (Min and Max). Honey to dark brown is normal; milky grey means get it checked.",
                    tipId = "Bekas oli harus berada di antara dua titik batas. Warna cokelat wajar, kalau keruh seperti susu segera bawa ke bengkel."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Listen to Steady Idle Sound",
                    titleId = "Dengar Suara Halus Mesin saat Idle",
                    instructionEn = "With the engine idling, open Sound Check near the engine bay for a quick baseline reading of dB and peak hum frequency to notice rough rattling.",
                    instructionId = "Saat mesin menyala langsam, kamu bisa gunakan Cek Suara di dekat kap untuk mencatat angka bising dan dengung normal kendaraanmu.",
                    tipEn = "Sharp metallic ticking or loud squealing belts are signs to have a mechanic inspect it.",
                    tipId = "Suara ketukan logam nyaring atau decitan belt adalah tanda perlu dicek bengkel.",
                    toolType = SensorToolType.SOUND_CHECK,
                    toolActionLabelEn = "Open Sound Check",
                    toolActionLabelId = "Buka Cek Suara"
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Check Tire PSI Against Door Sticker",
                    titleId = "Sesuaikan Angin Ban dengan Stiker Pintu",
                    instructionEn = "Open the driver door and read the tire PSI sticker on the frame (not the max number printed on the tire sidewall). Top up air when tires are cold.",
                    instructionId = "Lihat stiker standar tekanan ban (PSI) di pilar pintu pengemudi, bukan angka maksimal di dinding ban. Isi angin saat ban masih dingin.",
                    tipEn = "Do not forget to check your spare tire pressure every few months too.",
                    tipId = "Jangan lupa ikut cek angin ban serep setiap beberapa bulan sekali."
                )
            )
        ),

        // 4. READY TO HELP
        GuideItem(
            id = "minor_first_aid",
            category = GuideCategory.HELP,
            titleEn = "Minor Cuts and Kitchen Burns",
            titleId = "Pertolongan Awal Luka Kecil dan Luka Bakar Ringan",
            summaryEn = "Clean steps to help yourself or someone nearby right away, plus when to call medical help.",
            summaryId = "Langkah cepat dan benar menolong diri sendiri atau orang sekitar saat luka ringan.",
            minutes = 5,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Clean running water", "Clean sterile gauze or bandage", "Mild soap"),
            toolsNeededId = listOf("Air mengalir bersih", "Kasa steril atau plester bersih", "Sabun lembut"),
            safetyNoteEn = "Important: For deep wounds that keep bleeding after 10 minutes of firm pressure, large burns, electrical burns, or burns on the face, seek emergency medical care immediately.",
            safetyNoteId = "Penting: Untuk luka dalam yang terus berdarah setelah ditekan 10 menit, luka bakar luas, luka sengatan listrik, atau di area wajah, segera cari pertolongan medis darurat.",
            completionPraiseEn = "Handled calmly.",
            completionPraiseId = "Penanganan awal beres.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Minor Cuts: Press and Rinse",
                    titleId = "Luka Sayat Kecil: Tekan dan Bilas",
                    instructionEn = "Wash your own hands first if possible. Press gently with clean gauze until bleeding slows, then rinse the cut under cool clean running water.",
                    instructionId = "Cuci tanganmu dulu jika memungkinkan. Tekan pelan luka memakai kasa bersih sampai darah melambat, lalu bilas di bawah air mengalir bersih.",
                    tipEn = "Avoid pouring strong alcohol or hydrogen peroxide directly into an open cut, as it hurts healthy tissue.",
                    tipId = "Hindari menuang alkohol keras langsung ke luka terbuka karena justru merusak jaringan sehat."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Minor Cuts: Cover Cleanly",
                    titleId = "Luka Sayat Kecil: Tutup dengan Bersih",
                    instructionEn = "Pat dry around the skin with clean cloth, apply a thin layer of plain petroleum jelly if handy, and cover with a clean bandage.",
                    instructionId = "Keringkan tepi kulit dengan kain bersih, lalu tutup dengan plester atau kasa steril. Ganti penutup jika basah atau kotor.",
                    tipEn = "Watch over the next days for spreading redness, warmth, or pus, and see a doctor if that happens.",
                    tipId = "Jika muncul kemerahan meluas atau bengkak di hari berikutnya, periksakan ke klinik."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Minor Burns: Cool Water 15 to 20 Min",
                    titleId = "Luka Bakar Ringan: Siram Air Mengalir 15-20 Menit",
                    instructionEn = "Hold the minor burn under cool (never icy) running tap water for 15 to 20 minutes. Remove rings or watches near the area gently before swelling starts.",
                    instructionId = "Alirkan air keran sejuk (bukan air es) selama 15 sampai 20 menit. Lepas cincin atau jam tangan di dekat area tersebut pelan sebelum bengkak.",
                    tipEn = "Never put toothpaste, butter, soy sauce, or ice on a burn. Those trap heat and worsen tissue damage.",
                    tipId = "Jangan pernah mengoleskan pasta gigi, mentega, kecap, atau es batu karena memperparah kerusakan kulit."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Protect Blisters Loosely",
                    titleId = "Lindungi Lepuhan dengan Longgar",
                    instructionEn = "Do not pop any blisters that form. Cover the cooled burn loosely with clean non-stick sterile gauze or clean wrap.",
                    instructionId = "Jangan memecahkan gelembung atau lepuhan kulit yang muncul. Tutup longgar memakai kasa steril anti-lengket.",
                    tipEn = "If the burn is larger than a palm or blisters deeply, go to a medical clinic.",
                    tipId = "Jika ukuran luka bakar lebih besar dari telapak tangan, segera bawa ke fasilitas kesehatan."
                )
            )
        )
    )
}
