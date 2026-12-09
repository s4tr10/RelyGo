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
            safetyNoteEn = "Fasten the top shirt button and fold the collar up while tying, then fold it down cleanly at the end.",
            safetyNoteId = "Kancingkan bagian paling atas kemeja dan naikkan kerah dulu saat mengikat, lalu turunkan kerah dengan rapi di akhir.",
            completionPraiseEn = "Clean knot.",
            completionPraiseId = "Simpul rapi.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Drape and Set Lengths",
                    titleId = "Atur Panjang Kanan dan Kiri",
                    instructionEn = "Put the tie around your neck with the seam facing inward. Let the wide end hang on your right side about 30 cm lower than the narrow end, near your belt line while the narrow tip sits around mid-chest.",
                    instructionId = "Kalungkan dasi dengan jahitan menghadap dalam. Pastikan ujung lebar di kanan sekitar 30 cm lebih panjang dari ujung kecil, kira-kira menggantung dekat ikat pinggang sementara ujung kecil di sekitar tengah dada.",
                    tipEn = "Most first tries end up too short because the wide end started too high; adjust using your waist and chest as landmarks.",
                    tipId = "Kebanyakan orang gagal di percobaan pertama karena ujung lebarnya terlalu pendek di awal; jadikan pinggang dan dada sebagai patokan tinggi."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Cross Wide Over Narrow",
                    titleId = "Silangkan Ujung Lebar ke Depan",
                    instructionEn = "Cross the wide end over the front of the narrow end toward your left, then wrap it behind the narrow end back toward your right.",
                    instructionId = "Silangkan ujung lebar ke depan ujung kecil mengarah ke kiri, lalu putar lewat belakang kembali ke arah kanan.",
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
                    titleEn = "Tuck Up, Check Length, and Finish",
                    titleId = "Masukkan ke Lubang, Cek Panjang, dan Rapikan",
                    instructionEn = "Pull the wide end up from behind the neck loop and tuck it straight down through the front loop. Hold the narrow end while sliding the knot gently up to your collar, check that the wide tip meets the top of your belt buckle, tuck the narrow tail into the back keeper loop, and fold the collar down.",
                    instructionId = "Tarik ujung lebar ke atas lewat belakang lingkar leher lalu selipkan lurus ke bawah masuk ke lubang depan. Tahan ujung kecil sambil mendorong simpul perlahan ke kerah, pastikan ujung lebar menyentuh tepi atas gesper sabuk, selipkan ekor kecil ke pengait di belakang dasi, lalu turunkan kerah.",
                    tipEn = "If the tie ends much higher or lower than your belt buckle, loosen the knot and restart with the wide end lower or higher.",
                    tipId = "Jika ujung dasi jauh di atas atau di bawah gesper, ulangi dengan menurunkan atau menaikkan posisi awal ujung lebar."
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
            toolsNeededEn = listOf("Replacement button", "Sewing needle", "Matching thread (60 to 80 cm)", "Small scissors or nail clipper", "A toothpick (optional spacer)"),
            toolsNeededId = listOf("Kancing pengganti", "Jarum jahit", "Benang sewarna (60 sampai 80 cm)", "Gunting kecil atau pemotong kuku", "Tusuk gigi (opsional)"),
            safetyNoteEn = "Set the needle down on a cloth or cap when pausing so it does not drop onto your chair or floor.",
            safetyNoteId = "Taruh jarum di atas kain atau bantal kecil saat berhenti supaya tidak jatuh ke kursi atau lantai.",
            completionPraiseEn = "Button secured.",
            completionPraiseId = "Kancing aman.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Thread and Double Knot",
                    titleId = "Masukkan Benang dan Ikat Ujung",
                    instructionEn = "Pull thread through the needle eye until both ends meet evenly (giving 30 to 40 cm of working length). Tie the two loose tails together into a solid double knot. Use Work Light if threading in a dim room.",
                    instructionId = "Masukkan benang ke lubang jarum lalu sejajarkan kedua ujungnya (panjang kerja sekitar 30 sampai 40 cm). Ikat kedua ujung dengan simpul ganda. Gunakan Lampu Kerja bila ruangan agak gelap.",
                    tipEn = "Doubling the thread makes your stitches twice as strong with half the passes.",
                    tipId = "Benang rangkap dua membuat jahitan dua kali lebih kuat.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Anchor From Underneath",
                    titleId = "Mulai Menusuk dari Sisi Dalam",
                    instructionEn = "Push the needle up through the single front fabric layer right where the old thread marks remain, then pass it up through one buttonhole. Make sure the shirt back is out of the way so you do not sew both sides together.",
                    instructionId = "Tusukkan jarum hanya melalui satu lapis kain depan tepat di bekas jahitan lama, lalu tembuskan ke salah satu lubang kancing. Pastikan kain punggung baju tidak ikut terjahit.",
                    tipEn = "Hiding the starting knot underneath keeps the front of the shirt clean.",
                    tipId = "Memulai dari dalam membuat simpul awal tersembunyi rapi."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Make 4 to 5 Cross Stitches",
                    titleId = "Jahit Silang 4 Sampai 5 Kali",
                    instructionEn = "Place a toothpick on top of a 4-hole button as a tiny spacer, then alternate stitching both diagonal hole pairs 4 to 5 times each to form an X. For a 2-hole button, stitch straight through the two holes 4 to 5 times.",
                    instructionId = "Taruh tusuk gigi di atas kancing 4 lubang sebagai ganjalan tipis, lalu jahit bergantian di kedua pasang lubang diagonal masing-masing 4 sampai 5 kali membentuk huruf X. Untuk kancing 2 lubang, jahit lurus lewat kedua lubangnya 4 sampai 5 kali.",
                    tipEn = "The toothpick leaves just enough slack so the button slides easily through the buttonhole.",
                    tipId = "Ganjalan tipis membuat kancing tidak terlalu ketat saat dikancingkan."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Wrap the Shank, Knot, and Trim",
                    titleId = "Lilit Bawah Kancing, Kunci Simpul, dan Potong",
                    instructionEn = "Remove the toothpick, bring the needle up through the fabric just beside the stitches (not through a hole) so it sits between the button and shirt, wrap thread tightly around the base 4 times, push to the back, knot twice, and trim excess thread.",
                    instructionId = "Lepas tusuk gigi, keluarkan jarum lewat kain di sebelah jahitan (bukan lubang kancing) hingga berada di antara kancing dan baju, lilitkan benang 4 kali di leher kancing, bawa ke belakang kain, ikat dua kali, lalu potong sisa benang.",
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
            toolsNeededEn = listOf("Iron", "Ironing board or flat table with a thick folded towel", "Clothes hanger", "Clean spray bottle with water (optional)"),
            toolsNeededId = listOf("Setrika", "Papan setrika atau meja datar beralas handuk tebal", "Hanger kemeja", "Semprotan air tipis (opsional)"),
            safetyNoteEn = "Check the fabric tag first. Lower heat for polyester or synthetic blends, keep fingers clear of hot steam, never leave the hot soleplate resting on fabric, and unplug right after finishing.",
            safetyNoteId = "Cek label bahan dulu sebelum menyalakan setrika. Turunkan suhu untuk bahan sintetis atau campuran poliester, hindari uap panas ke tangan, jangan pernah meninggalkan pelat panas menempel di kain, dan langsung cabut colokan setelah selesai.",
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
                    instructionEn = "Unbutton the cuffs, lay each flat, and press the inside first, then flip and press the outside. Next, smooth each sleeve flat along its bottom seam and press gently.",
                    instructionId = "Buka kancing pergelangan, bentangkan rata lalu setrika sisi dalam dulu baru sisi luarnya. Setelah itu bentangkan lengan mengikuti garis jahitan bawah lalu gosok merata.",
                    tipEn = "Stop just short of the sleeve edge if you do not want a sharp crease down the arm.",
                    tipId = "Jangan tekan terlalu keras di lipatan tepi lengan kalau ingin tampilan lebih natural."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Shoulders, Back, and Front Panels",
                    titleId = "Lanjut Bahu, Punggung, Lalu Depan",
                    instructionEn = "Unbutton the front of the shirt first. Briefly press the shoulders (yoke), lay the back panel across the board top to bottom, then move to the front button placket and glide the tip carefully around buttons.",
                    instructionId = "Buka semua kancing depan kemeja lebih dulu. Setrika sebentar bagian bahu, bentangkan punggung dari atas ke bawah, lalu rapikan bagian depan sambil mengarahkan ujung setrika di sela-sela kancing.",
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
            summaryEn = "Sort colors, measure detergent properly, choose the right water temperature, and read care tags.",
            summaryId = "Pisahkan warna, pakai takaran deterjen yang pas, atur suhu air, dan pahami label pakaian.",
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
                    titleEn = "Empty Pockets, Zip Up, and Sort",
                    titleId = "Kosongkan Saku, Tutup Resleting, dan Pisah Warna",
                    instructionEn = "Check every pocket for tissues, coins, or keys, and zip up jackets or hooks so they do not snag other clothes. Split into whites, darks, and bright colors, and wash brand-new dark items or batik separately the first time.",
                    instructionId = "Periksa semua saku dari tisu, koin, atau kunci, lalu tutup resleting dan pengait agar tidak menyangkut kain lain. Pisahkan baju putih, gelap, dan warna cerah, serta cuci terpisah baju gelap baru atau batik pada pencucian pertama.",
                    tipEn = "Turn graphic tees and dark jeans inside out to keep prints and color looking fresh.",
                    tipId = "Balik kaus bergambar dan celana gelap agar sablon dan warnanya tidak cepat pudar."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Check Confusing Care Tags",
                    titleId = "Cek Simbol Label Perawatan",
                    instructionEn = "A bucket with one dot means cold water (30°C). A hand in a bucket means hand wash only. If a symbol confuses you, snap a photo for Mentor.",
                    instructionId = "Gambar bak dengan satu titik artinya air dingin (30°C). Gambar tangan artinya cuci manual. Kalau bingung simbolnya, foto saja ke Mentor.",
                    tipEn = "Cold water prevents shrinking and protects most daily clothes, and a crossed-out triangle means no bleach.",
                    tipId = "Air dingin mencegah baju menyusut, dan simbol segitiga disilang berarti jangan pakai pemutih."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Use Normal Detergent Amount",
                    titleId = "Pakai Deterjen Sesuai Takaran",
                    instructionEn = "Fill the drum only about three-quarters full so clothes have room to move. Measure liquid or powder using the dosage mark on the bottle cap, scoop, or sachet for your load size, and use low-suds (matic) detergent for front-load machines.",
                    instructionId = "Isi mesin maksimal tiga per empat penuh agar baju berputar bersih. Ikuti garis takaran pada tutup botol, sendok takar, atau saset sesuai jumlah cucian, dan wajib gunakan deterjen rendah busa (matic) untuk mesin bukaan depan.",
                    tipEn = "More foam does not mean cleaner clothes; too much detergent leaves stiff residue and can overflow a front-load washer.",
                    tipId = "Busa melimpah bukan tanda lebih bersih; deterjen berlebih meninggalkan kerak kaku dan bisa meluap di mesin bukaan depan."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Shake Out and Dry Smart",
                    titleId = "Kebas Dulu Baru Jemur",
                    instructionEn = "Take clothes out soon after the cycle ends, give each piece one firm shake, and hang shirts evenly to cut ironing time in half.",
                    instructionId = "Begitu mesin selesai, segera keluarkan cucian, kebaskan tiap baju sekali, lalu gantung rapi supaya tidak banyak kerutan.",
                    tipEn = "Dry dark clothes and batik in the shade so sunlight does not fade them, and dry heavy sweaters flat.",
                    tipId = "Jemur baju gelap dan batik di tempat teduh agar warnanya tidak pudar kena matahari, dan keringkan sweater berat secara mendatar."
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
            toolsNeededEn = listOf("Pencil", "Wall anchors and screws", "Drill with matching masonry bit (or hammer for nails and tapping anchors)", "Screwdriver", "Safety glasses", "RelyGo Wall Scanner and Level"),
            toolsNeededId = listOf("Pensil", "Fischer dan sekrup", "Bor dengan mata bor beton seukuran fischer (atau palu untuk paku dan mengetuk fischer)", "Obeng", "Kacamata pelindung", "Pindai Dinding dan Waterpas RelyGo"),
            safetyNoteEn = "A phone Wall Scanner cannot detect plastic PVC water pipes or every shielded AC wire inside brick or concrete walls. Always check outlets, switches, faucets, and AC pipes on BOTH sides of the wall before drilling.",
            safetyNoteId = "Pindai Dinding HP tidak dapat mendeteksi pipa paralon PVC atau semua kabel listrik terbungkus di dalam tembok bata atau beton. Selalu cek stopkontak, saklar, keran, dan jalur pipa AC di KEDUA sisi dinding sebelum mengebor.",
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
                    titleEn = "Scan the Entire Bracket Span",
                    titleId = "Pindai Sepanjang Area Rak",
                    instructionEn = "Use Wall Scanner across the entire planned shelf width where both left and right brackets will sit to check for hidden steel studs, metal pipes, or magnetic fields. Also inspect for outlets, faucets, and PVC pipe runs on both sides of the wall.",
                    instructionId = "Gunakan Pindai Dinding menyusuri seluruh lebar posisi rak tempat kedua braket kiri dan kanan akan dipasang untuk mengecek besi, pipa logam, atau medan magnet. Cek juga adanya stopkontak, keran, dan jalur pipa PVC di kedua sisi tembok.",
                    tipEn = "Calibrate in open air first, move slowly across every mark, and stop if readings spike or a pipe could run behind the spot.",
                    tipId = "Kalibrasi di udara terbuka dulu, geser pelan melewati tiap titik, dan hentikan jika sinyal melonjak atau ada dugaan jalur pipa." ,
                    toolType = SensorToolType.WALL_SCANNER,
                    toolActionLabelEn = "Open Wall Scanner",
                    toolActionLabelId = "Buka Pindai Dinding"
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Level the Second Mark",
                    titleId = "Ratakan Titik Kedua Pakai Waterpas",
                    instructionEn = "Place your phone along the shelf or between both bracket marks using Spirit Level mode until it reads 0.0 degrees, then mark the second hole.",
                    instructionId = "Tempelkan sisi HP di sepanjang garis rak dengan mode Waterpas sampai mendekati 0,0 derajat, lalu tandai titik lubang kedua.",
                    tipEn = "Even 2 degrees off shows clearly across a wide shelf; sweep Wall Scanner over this second mark too before drilling.",
                    tipId = "Miring 2 derajat saja sudah terlihat jelas pada rak panjang; pindai juga titik kedua ini dengan Pindai Dinding sebelum dibor.",
                    toolType = SensorToolType.SLOPE_LEVEL,
                    toolActionLabelEn = "Open Spirit Level",
                    toolActionLabelId = "Buka Waterpas",
                    slopeMode = SlopeToolMode.SPIRIT_LEVEL
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Drill to Match Anchor Size and Tighten",
                    titleId = "Bor Sesuai Ukuran Fischer dan Kencangkan",
                    instructionEn = "Wear safety glasses, drill holes using a masonry bit that matches your wall anchor diameter (such as 6 mm for an S6 anchor), tap anchors flush, mount the shelf, and tighten screws snugly.",
                    instructionId = "Pakai kacamata pelindung, bor lubang memakai mata bor beton yang ukurannya sama persis dengan fischer (misalnya 6 mm untuk fischer S6), ketuk fischer hingga rata tembok, pasang braket, lalu kencangkan sekrup secukupnya.",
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
            toolsNeededEn = listOf("Bucket and old rag", "Adjustable wrench or pliers", "Screwdriver or Allen key", "Replacement rubber washer or PTFE seal tape"),
            toolsNeededId = listOf("Ember dan kain lap", "Kunci inggris atau tang", "Obeng atau kunci L", "Karet seal cadangan atau seal tape"),
            safetyNoteEn = "Before loosening any tap or valve, close the shut-off valve under the sink clockwise until water stops. If there is no sink valve, close the main PDAM meter valve or turn off the water pump switch.",
            safetyNoteId = "Sebelum melepas bagian keran, tutup penuh stop kran di bawah wastafel searah jarum jam sampai air berhenti. Jika tidak ada kran bawah, tutup stop kran utama meteran PDAM atau matikan saklar pompa air.",
            completionPraiseEn = "Leak stopped.",
            completionPraiseId = "Keran aman.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Close Water Valve and Light Up",
                    titleId = "Tutup Katup Air dan Terangi Area",
                    instructionEn = "If fixing a dripping tap, close the shut-off valve under the sink or at the main water meter and place a bucket below the U-trap. If you are only clearing a slow drain, skip closing the valve and just set the bucket under the U-trap. Turn on Work Light if dark.",
                    instructionId = "Jika memperbaiki keran menetes, tutup stop kran bawah wastafel atau kran utama dan taruh ember di bawah pipa leher angsa. Jika hanya membersihkan wastafel mampet, lewati menutup kran dan cukup taruh ember di bawah pipa U. Nyalakan Lampu Kerja bila gelap.",
                    tipEn = "When the supply valve is closed, open the tap briefly to release leftover water pressure.",
                    tipId = "Setelah menutup katup pasokan, buka keran sebentar untuk membuang sisa tekanan air.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "For Slow Drain: Clear the Trap",
                    titleId = "Jika Mampet: Bersihkan Pipa U",
                    instructionEn = "Skip to Step 3 if the sink drains smoothly and only the tap drips. Otherwise unscrew the two large slip nuts on the curved U-pipe by hand, empty trapped hair or debris into the bucket, rinse, and screw back evenly.",
                    instructionId = "Lewati ke Langkah 3 jika pembuangan lancar dan hanya kerannya yang menetes. Jika mampet, putar dua mur besar pada pipa U dengan tangan, buang kotoran ke ember, bilas, lalu pasang kembali rata.",
                    tipEn = "Turn on Wave Control before your hands get wet so you can move to the next step hands-free, and keep the rubber rings inside each nut aligned.",
                    tipId = "Aktifkan Kontrol Lambaian sebelum tangan basah agar bisa lanjut langkah tanpa menyentuh HP, dan pastikan cincin karet dalam mur terpasang rata.",
                    toolType = SensorToolType.WAVE_CONTROL,
                    toolActionLabelEn = "Open Wave Control",
                    toolActionLabelId = "Buka Kontrol Lambaian",
                    needsWorkLight = true
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "For Dripping Tap: Washer or Seal Tape",
                    titleId = "Jika Keran Netes: Ganti Seal atau Seal Tape",
                    instructionEn = "For a screw-handle tap, pry off the cap, remove the handle screw, loosen the valve stem with a cloth-wrapped wrench, and swap the worn rubber washer. For leaking wall tap threads, clean the threads and wrap 4 to 6 clockwise turns of PTFE seal tape before tightening.",
                    instructionId = "Untuk keran putar, congkel tutup baut gagang, lepas sekrupnya, buka inti keran memakai kunci berlapis kain, lalu ganti karet seal yang gepeng. Untuk drat keran tembok yang merembes, bersihkan ulir dan lilitkan 4 sampai 6 putaran seal tape searah jarum jam sebelum dipasang.",
                    tipEn = "Modern single-lever mixer taps use a ceramic cartridge instead of a flat washer; bring the old part or a clear photo to a hardware store.",
                    tipId = "Keran mixer satu tuas modern memakai kartrid keramik, bukan karet datar; bawa komponen lama atau fotonya ke toko bangunan agar ukurannya pas."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Reopen Valve and Dry-Check",
                    titleId = "Buka Katup dan Cek Kebocoran",
                    instructionEn = "Turn the shut-off valve back on slowly. Wipe all joints dry with a tissue and watch for 30 seconds to confirm zero drips.",
                    instructionId = "Buka kembali katup air perlahan. Lap kering sambungan memakai tisu dan amati 30 detik untuk memastikan tidak ada rembesan.",
                    tipEn = "If Wave Control is active, wave your hand above the screen so you do not wet your phone.",
                    tipId = "Jika Kontrol Lambaian aktif, cukup lambaikan tangan di atas layar agar HP tetap kering."
                )
            )
        ),
        GuideItem(
            id = "power_trips",
            category = GuideCategory.HOME,
            titleEn = "Breaker Trips and Safe Bulb Swap",
            titleId = "Listrik Jeglek dan Ganti Lampu Aman",
            summaryEn = "Find what overloaded the circuit, reset the MCB cleanly, and replace a dead bulb without risking shock.",
            summaryId = "Cari penyebab beban berlebih, naikkan MCB dengan aman, dan ganti lampu mati tanpa risiko setrum.",
            minutes = 7,
            difficultyEn = "Easy",
            difficultyId = "Mudah",
            toolsNeededEn = listOf("Dry footwear", "Phone Work Light", "Replacement LED bulb (matching base and wattage)"),
            toolsNeededId = listOf("Alas kaki kering", "Lampu Kerja HP", "Bohlam LED cadangan sesuai dudukan dan watt"),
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
                    tipEn = "Keep your hands completely dry and keep one hand in your pocket when opening the MCB panel door.",
                    tipId = "Biasakan satu tangan di saku dan pastikan tangan kering sempurna saat membuka penutup kotak MCB.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Unplug High-Draw Appliances",
                    titleId = "Cabut Perangkat Daya Besar",
                    instructionEn = "Before touching the breaker, unplug whatever just turned on when the power dropped, such as an iron, kettle, water heater, or microwave.",
                    instructionId = "Sebelum menaikkan saklar MCB, cabut alat berdaya besar yang baru dinyalakan seperti setrika, teko listrik, dispenser, atau microwave.",
                    tipEn = "If every indoor MCB switch is still UP, also check the outdoor PLN meter MCB and prepaid electricity token balance.",
                    tipId = "Jika semua saklar MCB di dalam rumah masih menghadap atas, cek juga MCB meteran PLN di luar dan sisa pulsa token listrik."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Reset the Tripped Switch",
                    titleId = "Naikkan Tuas MCB yang Turun",
                    instructionEn = "Stand slightly to the side of the panel, find the switch sitting in the middle or down position, push it firmly all the way OFF first, then flip it cleanly back ON. Never force or tape a tripping switch UP.",
                    instructionId = "Berdirilah agak menyamping dari panel, cari tuas MCB yang turun atau di posisi tengah, tekan penuh ke bawah (OFF) dulu, lalu dorong mantap ke atas (ON). Jangan pernah mengganjal atau memaksa tuas yang terus turun.",
                    tipEn = "If it snaps back down right away, leave it OFF, unplug everything in that room, and call a licensed electrician.",
                    tipId = "Jika tuas langsung turun lagi, biarkan OFF, cabut semua colokan di ruangan itu, dan hubungi teknisi listrik."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Changing a Dead Bulb Safely",
                    titleId = "Tips Aman Saat Ganti Bohlam",
                    instructionEn = "If only one light is out, turn the wall switch OFF, wait 5 minutes for hot glass to cool, check the socket base (such as E27 or E14) and max wattage, unscrew counter-clockwise without touching shattered glass, and fit the new LED.",
                    instructionId = "Jika hanya satu lampu mati, pastikan saklar dinding posisi OFF, tunggu 5 menit sampai bohlam dingin, cek kecocokan ulir lampu (seperti E27 atau E14) dan batas watt, putar berlawanan arah jarum jam tanpa menyentuh kaca pecah dengan tangan kosong, lalu pasang bohlam LED baru.",
                    tipEn = "Stand on a sturdy step stool (never a rolling chair), wear dry rubber footwear, and never touch inside the metal socket because some switches only cut neutral instead of live voltage; switch off the lighting MCB to be 100 percent sure.",
                    tipId = "Gunakan tangga atau kursi kokoh (bukan kursi beroda), pakai alas kaki karet kering, dan jangan menyentuh bagian logam di dalam fitting karena sebagian saklar memutus kabel netral bukan fasa; matikan MCB lampu bila ingin 100 persen aman."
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
            toolsNeededEn = listOf("Cotton or nylon rope, paracord, or a cargo strap"),
            toolsNeededId = listOf("Tali tambang katun atau nilon, paracord, atau strap barang"),
            safetyNoteEn = "Never use knotted household rope for climbing or suspending heavy overhead loads over people.",
            safetyNoteId = "Jangan gunakan simpul tali harian untuk panjat tebing atau menggantung beban berat di atas kepala orang.",
            completionPraiseEn = "Knots locked in.",
            completionPraiseId = "Simpul aman.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Square Knot: Bind a Parcel or Bundle",
                    titleId = "Simpul Mati: Ikat Paket atau Bundelan",
                    instructionEn = "Wrap around your box or rolled mat, then cross right over left and tuck under. Next cross left over right and tuck under: right over left, left over right. Use this only to bind around a bundle, not to join two separate load-bearing ropes or slippery plastic twine.",
                    instructionId = "Lingkarkan tali mengelilingi kardus atau gulungan, silangkan kanan di atas kiri lalu masukkan. Setelah itu silangkan kiri di atas kanan lalu masukkan. Pakai simpul ini hanya untuk mengikat bundelan barang, bukan menyambung dua tali terpisah berbeban atau tali plastik licin.",
                    tipEn = "Both working ends should sit parallel to the main rope (otherwise you tied a slipping Granny Knot); use a Sheet Bend if joining two separate ropes.",
                    tipId = "Kedua ujung pendek harus sejajar dengan tali utama agar tidak membentuk simpul salah yang mudah lepas; gunakan Simpul Anyam bila harus menyambung dua tali berbeda."
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Clove Hitch: Tie to a Pole or Rack",
                    titleId = "Simpul Pangkal: Ikat ke Tiang atau Rak",
                    instructionEn = "Wrap the rope once around the bar, cross over itself to form an X, wrap around a second time, and tuck the tail under the crossing X.",
                    instructionId = "Lingkarkan tali ke tiang atau besi motor, silangkan membentuk huruf X, lingkar sekali lagi, lalu selipkan ujung tali di bawah garis silang.",
                    tipEn = "Add one extra half-hitch knot on the tail so vibration on the road cannot shake it loose.",
                    tipId = "Tambahkan satu setengah simpul pengunci di ujung tali agar tidak kendur kena getaran jalan."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Bowline: Loop That Never Jams",
                    titleId = "Simpul Tiang (Bowline): Lingkaran Anti-Macet",
                    instructionEn = "Form a small crossing loop with the short tail lying OVER the long standing line, like the number 6. Pass the tail up from underneath through the hole, wrap it around behind the standing line, and tuck it back down into the same hole.",
                    instructionId = "Buat lingkaran kecil dengan ujung pendek menindih di ATAS tali utama, seperti angka 6. Masukkan ujung pendek dari bawah lubang, putar lewat belakang tali utama, lalu masukkan kembali ke bawah melalui lubang yang sama.",
                    tipEn = "Even after heavy pulls you can break it loose by bending the collar backward; add a simple stopper knot on the tail if tying vibrating motorbike cargo.",
                    tipId = "Meski ditarik kuat, simpul ini mudah dilepas dengan menekuk bagian leher belakangnya; tambah simpul pengunci sederhana di ujung pendek bila dipakai untuk barang motor yang bergetar."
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
            defaultReminderTitleEn = "Repair or replace flat tire",
            defaultReminderTitleId = "Tambal ban utama dan cek tekanan ban serep",
            defaultReminderNoteEn = "Visit a tire shop soon; spare tires have speed limits.",
            defaultReminderNoteId = "Segera ke bengkel ban karena ban serep tidak untuk kecepatan tinggi.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Park Safe, Chock Wheel, and Check Slope",
                    titleId = "Menepi Aman, Ganjal Roda, dan Cek Kemiringan",
                    instructionEn = "Pull onto flat, firm ground away from traffic. Turn the engine OFF, shift into Park (P) or 1st/Reverse gear, pull the handbrake firmly, turn on hazard lights, have all passengers exit safely away from traffic, set the warning triangle 30 to 50 m behind the car, chock the diagonally opposite wheel, and check Road Slope mode on the ground beside the flat tire.",
                    instructionId = "Menepi ke permukaan rata dan keras jauh dari lalu lintas. Matikan mesin, masukkan transmisi ke Park (P) atau gigi 1/R, tarik rem tangan penuh, nyalakan hazard, minta seluruh penumpang turun menjauh dari lajur kendaraan, pasang segitiga pengaman 30 sampai 50 m di belakang mobil, ganjal roda yang berseberangan secara diagonal, lalu cek kemiringan aspal dengan mode Kemiringan Jalan.",
                    tipEn = "Only use a jack when the ground slope reads under 3.5 degrees.",
                    tipId = "Pastikan kemiringan aspal terbaca di bawah 3,5 derajat sebelum mendongkrak.",
                    toolType = SensorToolType.SLOPE_LEVEL,
                    toolActionLabelEn = "Check Road Slope",
                    toolActionLabelId = "Cek Kemiringan Jalan",
                    slopeMode = SlopeToolMode.ROAD_SLOPE
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Crack Lug Nuts Loose First",
                    titleId = "Kendurkan Mur/Baut Roda Sebelum Dongkrak",
                    instructionEn = "If your wheel has a snap-on plastic cover, pry it off first. While the tire still touches the ground, turn each lug nut counter-clockwise just half a turn so it breaks loose without spinning the wheel.",
                    instructionId = "Jika velg memakai dop penutup plastik, lepas dulu. Selagi ban masih menapak aspal, putar tiap mur atau baut roda berlawanan arah jarum jam setengah putaran saja agar terlepas dari kuncian.",
                    tipEn = "Do not remove the nuts yet, just break them free; open Work Light at night.",
                    tipId = "Jangan dilepas dulu, cukup kendurkan setengah putaran; gunakan Lampu Kerja jika malam hari.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Jack Up at the Pinch Weld",
                    titleId = "Dongkrak di Titik Tumpu Rangka",
                    instructionEn = "Place the jack under the reinforced metal notch near the tire (check your owner sticker). Raise the car until the flat tire clears the ground by 10 to 15 cm so the inflated spare can slide onto the studs.",
                    instructionId = "Pasang dongkrak tepat di lekukan rangka besi dekat roda, bukan di bodi plastik. Putar naik sampai ban bocor terangkat 10 sampai 15 cm dari aspal agar ban serep yang terisi penuh bisa masuk ke baut.",
                    tipEn = "Slide the spare tire flat under the car sill while lifting as an extra safety backup before swapping.",
                    tipId = "Selipkan ban serep mendatar di kolong pinggir mobil saat mengangkat sebagai pengaman cadangan."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Swap Tires and Snug in a Star or X",
                    titleId = "Tukar Ban dan Pasang Baut Pola Bintang atau X",
                    instructionEn = "Pull out the spare from under the sill, remove the lug nuts, take off the flat, and slide the flat tire flat under the sill while lifting on the spare. Hand-tighten all nuts with the tapered side facing inward toward the wheel, then snug them in a star pattern (5 lugs) or crisscross X pattern (4 lugs).",
                    instructionId = "Keluarkan ban serep dari kolong, lepas semua mur/baut, tarik ban bocor lalu selipkan ban bocor tersebut mendatar di kolong pinggir sebagai pengaman saat memasang ban serep. Pasang semua mur dengan sisi kerucut menghadap ke dalam ke arah velg lalu kencangkan menyilang (pola bintang untuk 5 baut atau pola X untuk 4 baut).",
                    tipEn = "Open Wave Control so you can switch steps hands-free without getting grease on your phone, and keep loose nuts inside the wheel cap.",
                    tipId = "Buka Kontrol Lambaian agar bisa pindah langkah tanpa mengotori HP dengan oli atau debu rem, dan taruh mur di dalam tutup velg.",
                    toolType = SensorToolType.WAVE_CONTROL,
                    toolActionLabelEn = "Open Wave Control",
                    toolActionLabelId = "Buka Kontrol Lambaian"
                ),
                GuideStep(
                    stepNumber = 5,
                    titleEn = "Lower, Final Tighten, and Pack Up",
                    titleId = "Turunkan, Kencangkan Penuh, dan Bereskan",
                    instructionEn = "Remove the flat tire from under the sill before lowering. Lower the car onto the ground, remove the jack, tighten every lug nut firmly in the same crisscross pattern, then pack away the flat tire, wheel chock, and warning triangle.",
                    instructionId = "Keluarkan dulu ban bocor dari bawah kolong sebelum menurunkan mobil. Turunkan dongkrak hingga ban menapak penuh, lepas dongkrak, kencangkan maksimal seluruh mur/baut dengan pola menyilang, lalu simpan ban bocor, pengganjal roda, dan segitiga pengaman sebelum jalan.",
                    tipEn = "Keep speed below 80 km/h (50 mph) on a compact donut spare, visit a tire shop soon, and re-check lug tightness after 50 to 100 km.",
                    tipId = "Jika memakai ban serep tipis, batasi kecepatan di bawah 80 km/jam, segera ke bengkel ban, dan cek ulang kekencangan baut setelah 50 sampai 100 km."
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
            safetyNoteEn = "Verify both vehicles use 12V batteries (never jump a 12V car from a 24V truck). Keep sparks and cigarettes away, never lean your face directly over a battery, never let red and black clamps touch while connected, and never jump a cracked or leaking battery.",
            safetyNoteId = "Pastikan kedua kendaraan sama-sama memakai aki 12V (jangan jumper mobil 12V dari truk 24V). Jauhkan percikan api dan rokok, jangan mencondongkan wajah tepat di atas aki, jangan sampai penjepit merah dan hitam bersentuhan, dan jangan jumper aki retak atau bocor.",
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
                    titleId = "Posisikan Kedua Mobil dan Matikan Beban Listrik",
                    instructionEn = "Park the working car facing or beside yours without bumpers touching. Shift both into Park (P) or Neutral (N), pull handbrakes, turn both ignitions OFF, switch OFF AC, headlights, and audio on both cars, and open both hoods.",
                    instructionId = "Parkirkan mobil donor berdekatan tanpa bodi saling bersentuhan. Masukkan tuas ke Park (P) atau Netral (N), tarik rem tangan, matikan mesin, matikan AC, lampu besar, dan audio di kedua mobil, lalu buka kap mesin.",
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
                    tipEn = "Positive terminals usually have a red plastic cover or a plus (+) sign molded on top.",
                    tipId = "Kutub positif biasanya ditutup plastik merah atau bertanda plus (+)."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Connect Black Clamps (Ground Last)",
                    titleId = "Pasang Kabel Hitam (-) ke Massa Besi",
                    instructionEn = "Clamp BLACK to the negative (-) terminal of the good battery, then clamp the other BLACK end to an unpainted metal bolt on your engine block away from the battery. Route all cables well clear of cooling fans, belts, and hot exhaust parts.",
                    instructionId = "Jepitkan kabel HITAM ke kutub negatif (-) aki donor, lalu ujung HITAM terakhir dijepit ke baut atau besi rangka polos di ruang mesin mobilmu (jauh dari aki). Pastikan jalur kabel aman jauh dari kipas radiator, belt berputar, dan pipa knalpot panas.",
                    tipEn = "Grounding on the metal frame keeps any tiny spark away from battery gas.",
                    tipId = "Menjepit ke rangka besi menjauhkan percikan kecil dari area aki."
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Start, Unclip in Reverse, and Recharge",
                    titleId = "Nyalakan Mesin, Lepas Terbalik, dan Isi Ulang Aki",
                    instructionEn = "Run the donor car for 2 minutes, then start yours (do not crank more than 5 seconds per try; wait 30 seconds between tries). Once running, remove clamps in exact reverse order: 1. dead car black, 2. good car black, 3. good car red, 4. dead car red. Keep the engine running or drive 15 to 30 minutes to recharge.",
                    instructionId = "Nyalakan mesin mobil donor sekitar 2 menit, baru starter mobilmu (jangan tahan starter lebih dari 5 detik per percobaan; jeda 30 detik bila belum hidup). Setelah menyala, lepas kabel dengan urutan terbalik persis: 1. hitam dari besi rangka mobilmu, 2. hitam dari aki donor, 3. merah dari aki donor, 4. merah dari aki mobilmu. Biarkan mesin menyala atau kendarai 15 sampai 30 menit agar aki terisi kembali.",
                    tipEn = "Keep the clamps apart as you unclip each one and never let loose ends dangle near spinning belts.",
                    tipId = "Jauhkan penjepit satu sama lain saat melepasnya dan jangan sampai kabel menjuntai dekat kipas atau belt yang berputar."
                )
            )
        ),
        GuideItem(
            id = "check_oil_tires",
            category = GuideCategory.ROAD,
            titleEn = "Check Engine Oil and Tire Pressure",
            titleId = "Cek Oli Mesin dan Tekanan Angin Ban",
            summaryEn = "Five-minute monthly car check (with quick motorbike notes) that saves fuel and prevents breakdowns.",
            summaryId = "Pengecekan rutin 5 menit tiap bulan untuk mobil (plus catatan praktis motor) agar mesin awet dan irit.",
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
                    instructionEn = "On level ground with the engine cool, open Work Light if the bay is dim. Pull the yellow or orange dipstick out, wipe it dry, push it all the way back in, and pull out once more to read the oil level. If low, top up slowly using the viscosity in your manual (such as 0W-20 or 5W-30) and never pass Max.",
                    instructionId = "Di tempat datar saat mesin dingin, nyalakan Lampu Kerja bila ruang mesin gelap. Tarik tongkat ukur oli (dipstick), lap sampai kering, masukkan penuh kembali, lalu tarik lagi untuk membaca batas oli. Jika kurang, tambah perlahan sesuai kekentalan di buku manual (misal 0W-20 atau 5W-30) tanpa melewati batas Max.",
                    tipEn = "The oil mark should sit between the two dots or lines (Min and Max); honey to dark brown is normal, milky grey means see a mechanic. On a motorbike, stand it level and check the oil sight glass or crankcase dipstick.",
                    tipId = "Bekas oli harus berada di antara dua titik atau garis (Min dan Max); cokelat wajar, tetapi keruh seperti susu harus ke bengkel. Untuk motor, posisikan standar tengah lalu cek kaca pengintip atau stik tutup oli mesin.",
                    toolType = SensorToolType.WORK_LIGHT,
                    toolActionLabelEn = "Open Work Light",
                    toolActionLabelId = "Buka Lampu Kerja"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Listen to Steady Idle Sound",
                    titleId = "Dengar Suara Halus Mesin saat Idle",
                    instructionEn = "With the engine idling, hold your phone just outside the open hood using Sound Check for a quick baseline reading of dB and peak hum frequency. Keep hands, phone, loose sleeves, and hair strictly clear of spinning cooling fans, moving belts, and hot exhaust parts.",
                    instructionId = "Saat mesin menyala langsam, pegang HP agak berjarak di luar tepi kap menggunakan Cek Suara untuk mencatat dB dan frekuensi dengung normal. Jauhkan tangan, HP, baju longgar, dan rambut dari kipas radiator yang berputar, belt, serta knalpot panas.",
                    tipEn = "Sharp metallic ticking or loud squealing belts are signs to have a mechanic inspect it.",
                    tipId = "Suara ketukan logam nyaring atau decitan belt adalah tanda perlu dicek bengkel.",
                    toolType = SensorToolType.SOUND_CHECK,
                    toolActionLabelEn = "Open Sound Check",
                    toolActionLabelId = "Buka Cek Suara"
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Check Cold Tire PSI Against Sticker",
                    titleId = "Sesuaikan Angin Ban Dingin dengan Stiker",
                    instructionEn = "Open the driver door and read the tire PSI sticker on the pillar (not the max number molded on the tire sidewall; for motorbikes, check the swingarm or under-seat sticker). Inflate when tires are cold (before driving more than 2 to 3 km) and screw valve stem caps back on snugly.",
                    instructionId = "Lihat stiker standar tekanan ban (PSI) di pilar pintu pengemudi, bukan angka maksimal di dinding ban (untuk motor, cek stiker di lengan ayun atau bawah jok). Isi angin saat ban dingin (sebelum menempuh lebih dari 2 sampai 3 km) dan pasang kembali tutup pentil dengan rapat.",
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
            safetyNoteEn = "Important: Seek emergency medical care immediately (call 112, 119, or local emergency services) for deep wounds still bleeding after 10 minutes of firm pressure, large or chemical burns, electrical burns, burns on the face, hands, feet, major joints, or groin, or burns on young children or older adults.",
            safetyNoteId = "Penting: Segera cari pertolongan medis darurat (hubungi 112 atau 119) untuk luka dalam yang terus berdarah setelah ditekan 10 menit, luka bakar luas atau akibat bahan kimia, sengatan listrik, luka bakar di wajah, tangan, kaki, sendi utama, atau area selangkangan, maupun pada anak kecil dan lansia.",
            completionPraiseEn = "Handled calmly.",
            completionPraiseId = "Penanganan awal beres.",
            steps = listOf(
                GuideStep(
                    stepNumber = 1,
                    titleEn = "Minor Cuts: Press and Rinse",
                    titleId = "Luka Sayat Kecil: Tekan dan Bilas",
                    instructionEn = "Wash your hands with mild soap first. Press gently on the cut with clean gauze until bleeding slows, then rinse under cool clean running water and wash gently around the skin with mild soap (do not scrub inside an open cut or pull out deeply stuck glass or metal).",
                    instructionId = "Cuci tanganmu dulu dengan sabun lembut. Tekan pelan luka memakai kasa bersih sampai darah melambat, lalu bilas di bawah air mengalir bersih dan bersihkan area kulit di sekitar luka dengan sabun lembut (jangan menggosok bagian dalam luka atau mencabut kaca maupun logam yang menancap dalam).",
                    tipEn = "Avoid pouring strong alcohol or hydrogen peroxide directly into an open cut, check if a tetanus shot is needed for dirty or rusty wounds, and open Wave Control if your hands are wet or soapy.",
                    tipId = "Hindari menuang alkohol keras langsung ke luka terbuka, cek apakah perlu suntik tetanus untuk luka kotor atau berkarat, dan aktifkan Kontrol Lambaian bila tangan sedang basah atau bersabun.",
                    toolType = SensorToolType.WAVE_CONTROL,
                    toolActionLabelEn = "Open Wave Control",
                    toolActionLabelId = "Buka Kontrol Lambaian"
                ),
                GuideStep(
                    stepNumber = 2,
                    titleEn = "Minor Cuts: Cover Cleanly",
                    titleId = "Luka Sayat Kecil: Tutup dengan Bersih",
                    instructionEn = "Pat dry around the skin with a clean cloth, apply a thin layer of plain petroleum jelly if handy, and cover with a clean bandage or sterile gauze. Replace the dressing whenever it gets wet or dirty.",
                    instructionId = "Keringkan tepi kulit dengan kain bersih, oleskan petroleum jelly polos tipis jika ada, lalu tutup dengan plester atau kasa steril. Ganti penutup setiap kali basah atau kotor.",
                    tipEn = "Watch over the next days for spreading redness, swelling, warmth, increasing pain, or pus, and see a doctor if any appear.",
                    tipId = "Pantau beberapa hari ke depan; jika muncul kemerahan meluas, bengkak, terasa hangat, nyeri bertambah, atau nanah, segera periksakan ke klinik atau dokter."
                ),
                GuideStep(
                    stepNumber = 3,
                    titleEn = "Minor Burns: Cool Water 15 to 20 Min",
                    titleId = "Luka Bakar Ringan: Siram Air Mengalir 15-20 Menit",
                    instructionEn = "Hold the minor burn under cool (never icy) running tap water for 15 to 20 minutes. Remove rings or watches near the area gently before swelling starts, and NEVER peel off clothing stuck or melted to burned skin.",
                    instructionId = "Alirkan air keran sejuk (bukan air es) selama 15 sampai 20 menit. Lepas cincin atau jam tangan di dekat area tersebut pelan sebelum bengkak, dan JANGAN PERNAH mengelupas pakaian yang menempel pada kulit terbakar.",
                    tipEn = "Never put toothpaste, butter, soy sauce, or ice on a burn; activate Wave Control so you can switch steps hands-free while cooling under running water.",
                    tipId = "Jangan pernah mengoleskan pasta gigi, mentega, kecap, atau es batu karena memperparah luka; aktifkan Kontrol Lambaian agar tetap bisa berpindah langkah tanpa menyentuh HP saat menyiram luka.",
                    toolType = SensorToolType.WAVE_CONTROL,
                    toolActionLabelEn = "Open Wave Control",
                    toolActionLabelId = "Buka Kontrol Lambaian"
                ),
                GuideStep(
                    stepNumber = 4,
                    titleEn = "Protect Blisters Loosely",
                    titleId = "Lindungi Lepuhan dengan Longgar",
                    instructionEn = "Do not pop any blisters that form. Cover the cooled burn loosely with clean non-stick sterile gauze or clean food wrap.",
                    instructionId = "Jangan memecahkan gelembung atau lepuhan kulit yang muncul. Tutup longgar luka yang sudah dingin memakai kasa steril anti-lengket atau plastik pembungkus makanan bersih.",
                    tipEn = "If the burn is larger than a palm or blisters deeply, go to a medical clinic.",
                    tipId = "Jika ukuran luka bakar lebih besar dari telapak tangan atau menimbulkan lepuhan dalam, segera bawa ke fasilitas kesehatan."
                )
            )
        )
    )
}
