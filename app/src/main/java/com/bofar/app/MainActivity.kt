package com.bofar.app

import android.animation.ObjectAnimator
import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*
import android.media.AudioManager
import android.media.ToneGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val navy = Color.rgb(23, 43, 77)
    private val green = Color.rgb(143, 227, 176)
    private val darkGreen = Color.rgb(48, 150, 104)
    private val cream = Color.rgb(247, 248, 242)
    private val paleBlue = Color.rgb(226, 239, 255)
    private var xp = 0
    private var completed = mutableSetOf<Int>()
    private var streak = 0
    private var rescues = 3
    private var lastStudyDay = ""
    private var lastStreakDay = ""
    private var tone: ToneGenerator? = null

    private val lessons = listOf(
        Lesson("Hisse nedir?", "Bir şirketin minicik bir ortaklık payı gibi düşün. Hisse aldığında şirketin küçük bir bölümüne sahip olursun. Ama fiyatı hem çıkabilir hem düşebilir.", "Bir şirketin hissesi neyi temsil eder?", listOf("Şirkette küçük bir ortaklık payını", "Kesin kazancı", "Bankadaki mevduatı"), 0, "Bir şirketin 1000 eşit payı varsa, 1 pay o şirketin çok küçük bir bölümüdür.", 20, "BORSAYA MERHABA"),
        Lesson("Borsa nasıl çalışır?", "Borsa, insanların finansal varlıkları alıp sattığı düzenlenmiş bir pazardır. Fiyat; alıcıların, satıcıların ve beklentilerin etkisiyle değişebilir.", "Borsa fiyatları neden değişebilir?", listOf("Alıcı-satıcı dengesi ve beklentiler", "Her zaman sabit olduğu için", "Sadece uygulamanın rengi yüzünden"), 0, "Bir ürüne talep artarsa fiyatı yükselme eğilimi gösterebilir; borsada daha fazla etken vardır.", 25, "PİYASA NASIL İŞLER?"),
        Lesson("Risk ne demek?", "Risk, sonucun kesin olmaması demek. Bir yatırımın değeri düşebilir. 'Kesin kazanç' sözü finans dünyasında alarm zili gibi düşün.", "Hangisi daha doğru bir ifade?", listOf("Bu hisse kesin yükselir", "Fiyat yükselebilir de düşebilir de", "Risk diye bir şey yok"), 1, "Anlamadığın bir finansal ürünü yalnızca örnekler üzerinden öğren. Bu uygulama gerçek işlem yapmaz.", 30, "RİSKİ TANI"),
        Lesson("Çeşitlendirme", "Bütün yumurtaları tek sepete koymamak gibi. Farklı varlıklara yaymak, tek bir şeye bağlı kalma riskini azaltmaya yardımcı olabilir. Riski sıfırlamaz.", "Çeşitlendirme ne amaçlar?", listOf("Riski azaltmaya yardımcı olmak", "Kazancı garanti etmek", "Fiyatları sabitlemek"), 0, "Farklı sektörleri incelemek, tek bir şirkete bağımlılığı azaltabilir.", 25, "AKILLI DAĞILIM"),
        Lesson("Endeks nedir?", "Endeks, belirli bir kurala göre seçilen varlıkların genel hareketini takip eden bir ölçü gibidir. Piyasanın bir bölümünü anlamaya yardımcı olur.", "Endeks en iyi nasıl tanımlanır?", listOf("Bir grup varlığın hareketini ölçen gösterge", "Tek bir şirketin garantili kârı", "Banka şifresi"), 0, "Endeksler farklı şirketleri veya piyasaları temsil edebilir.", 30, "PİYASAYI OKU")
    )
    data class Lesson(val title:String, val body:String, val question:String, val choices:List<String>, val correct:Int, val example:String, val points:Int, val unit:String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("bofar_progress", MODE_PRIVATE)
        xp = prefs.getInt("xp", 0)
        completed = prefs.getStringSet("completed", emptySet())!!.mapNotNull { it.toIntOrNull() }.toMutableSet()
        streak = prefs.getInt("streak", 0)
        rescues = prefs.getInt("rescues", 3)
        lastStudyDay = prefs.getString("lastStudyDay", "") ?: ""
        lastStreakDay = prefs.getString("lastStreakDay", "") ?: ""
        tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
        home()
    }

    private fun today() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private fun yesterday() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86400000L))
    private fun save() {
        getSharedPreferences("bofar_progress", MODE_PRIVATE).edit()
            .putInt("xp", xp).putStringSet("completed", completed.map { it.toString() }.toSet())
            .putInt("streak", streak).putInt("rescues", rescues)
            .putString("lastStudyDay", lastStudyDay).putString("lastStreakDay", lastStreakDay).apply()
    }
    private fun registerStudy() {
        if (lastStudyDay == today()) return
        streak = if (lastStreakDay == yesterday()) streak + 1 else 1
        lastStudyDay = today()
        lastStreakDay = today()
        save()
    }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
    private fun text(s: String, size: Float, color: Int = navy, bold: Boolean = false): TextView = TextView(this).apply {
        text = s; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(0, dp(6), 0, dp(6))
    }
    private fun button(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label; textSize = 15f; setTextColor(navy); isAllCaps = false
        setBackgroundColor(green); setPadding(dp(14), dp(9), dp(14), dp(9))
        setOnClickListener { animate().scaleX(0.97f).scaleY(0.97f).setDuration(75).withEndAction {
            animate().scaleX(1f).scaleY(1f).setDuration(100).start(); action()
        }.start() }
    }
    private fun shell(): LinearLayout {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(cream); setPadding(dp(20), dp(18), dp(20), dp(24)) }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        scroll.addView(root)
        setContentView(scroll)
        return root
    }
    private fun addMascot(parent: LinearLayout, mood: MascotView.Mood = MascotView.Mood.IDLE) {
        val mascot = MascotView(this, mood)
        val params = LinearLayout.LayoutParams(dp(156), dp(156)).apply { gravity = Gravity.CENTER; topMargin = dp(8); bottomMargin = dp(8) }
        parent.addView(mascot, params)
        mascot.animate().translationY(-dp(7).toFloat()).setDuration(850).withEndAction {
            mascot.animate().translationY(0f).setDuration(850).start()
        }.start()
    }
    private fun header(root: LinearLayout, subtitle: String) {
        root.addView(text("BOFAR", 27f, navy, true))
        root.addView(text(subtitle, 13f, Color.GRAY, true))
    }
    private fun home() {
        val root = shell()
        header(root, "ÖĞREN • KEŞFET • GELİŞ")
        addMascot(root)
        root.addView(text("Selam! Ben BOfar 👋", 23f, navy, true))
        root.addView(text("Borsa öğrenmek sıkıcı olmak zorunda değil. Hazırsan ilk adımı atalım!", 16f))
        val stats = TextView(this).apply {
            text = "⭐  $xp XP       🔥  $streak gün       🛟  $rescues hak"
            textSize = 15f; setTextColor(navy); typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setPadding(dp(10), dp(15), dp(10), dp(15)); setBackgroundColor(Color.WHITE)
        }
        root.addView(stats)
        root.addView(text("ÖĞRENME YOLCULUĞUN", 17f, navy, true))
        root.addView(text("Dersleri sırayla tamamla, yeni durakların kilidini aç.", 14f, Color.DKGRAY))
        lessons.forEachIndexed { i, l ->
            val unlocked = i == 0 || completed.contains(i - 1)
            val done = completed.contains(i)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(9), dp(12), dp(9)); setBackgroundColor(if (done) Color.rgb(225, 247, 234) else Color.WHITE)
            }
            val node = TextView(this).apply {
                text = when { done -> "✓"; unlocked -> "${i + 1}"; else -> "🔒" }
                textSize = 22f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
                setTextColor(if (done) darkGreen else navy); setBackgroundColor(if (done) green else paleBlue)
            }
            row.addView(node, LinearLayout.LayoutParams(dp(48), dp(48)))
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
            info.addView(text(l.title, 17f, navy, true))
            info.addView(text("${l.unit}  •  ${l.points} XP", 11f, Color.DKGRAY))
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val status = TextView(this).apply { text = if (done) "TAMAM" else if (unlocked) "BAŞLA  ›" else "KİLİTLİ"; textSize = 10f; typeface = Typeface.DEFAULT_BOLD; setTextColor(if (unlocked) darkGreen else Color.GRAY) }
            row.addView(status)
            row.setOnClickListener { if (unlocked) lesson(i) else Toast.makeText(this, "Önce bir önceki dersi tamamla!", Toast.LENGTH_SHORT).show() }
            val lp = LinearLayout.LayoutParams(-1, dp(76)).apply { topMargin = dp(8) }
            root.addView(row, lp)
            if (i < lessons.lastIndex) {
                root.addView(TextView(this).apply { text = "│"; textSize = 19f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER }, LinearLayout.LayoutParams(-1, dp(22)))
            }
        }
        root.addView(button("Seri kurtarma haklarım 🛟") { rescueInfo() })
        root.addView(text("BOfar eğitim amaçlıdır. Gerçek para ile işlem yapmaz ve yatırım tavsiyesi vermez.", 12f, Color.DKGRAY))
    }
    private fun lesson(i: Int) {
        val l = lessons[i]
        val root = shell()
        root.addView(button("← Haritaya dön") { home() })
        root.addView(text("${l.unit}     ${i + 1}/${lessons.size}", 12f, darkGreen, true))
        addMascot(root)
        root.addView(text(l.title, 27f, navy, true))
        root.addView(text(l.body, 17f))
        val example = TextView(this).apply {
            text = "💡 BOfar'dan örnek\n${l.example}"; textSize = 15f; setTextColor(navy)
            setPadding(dp(15), dp(15), dp(15), dp(15)); setBackgroundColor(Color.WHITE)
        }
        root.addView(example)
        root.addView(text("Mini quiz", 22f, navy, true))
        root.addView(text(l.question, 17f, navy, true))
        l.choices.forEachIndexed { n, choice ->
            root.addView(button(choice) {
                if (n == l.correct) {
                    tone?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                    val earned = !completed.contains(i)
                    if (earned) { completed.add(i); xp += l.points; registerStudy(); save() }
                    val win = shell(); addMascot(win, MascotView.Mood.HAPPY)
                    win.addView(text("EFSANESİN!", 27f, darkGreen, true))
                    win.addView(text(if (earned) "Doğru cevap! +${l.points} XP ⭐" else "Doğru cevap! Bu dersin XP'sini zaten aldın ⭐", 18f, navy, true))
                    win.addView(text("Yeni durağın kilidi açıldı. Böyle devam!", 15f))
                    win.addView(button("Haritada devam et") { home() })
                } else {
                    tone?.startTone(ToneGenerator.TONE_PROP_NACK, 220)
                    val wrong = shell(); addMascot(wrong, MascotView.Mood.SAD)
                    wrong.addView(text("HOPPALA!", 25f, navy, true))
                    wrong.addView(text("Bu cevap doğru değil. Sorun değil, birlikte tekrar deneyelim.", 16f))
                    wrong.addView(button("Tekrar dene") { lesson(i) })
                    wrong.addView(button("Haritaya dön") { home() })
                }
            })
        }
    }
    private fun rescueInfo() {
        val root = shell()
        addMascot(root)
        root.addView(text("Seri kurtarma 🛟", 25f, navy, true))
        root.addView(text("Her gün en az bir yeni dersi tamamlayınca serin artar. Bir günü kaçırırsan seri sıfırlanır. Kurtarma hakları demo amaçlıdır; en fazla 3 hakkın var.", 16f))
        root.addView(text("Kalan hak: $rescues", 18f, darkGreen, true))
        root.addView(button("Bir kurtarma hakkı kullan") {
            val broken = lastStreakDay.isNotEmpty() && lastStreakDay != today() && lastStreakDay != yesterday()
            if (broken && rescues > 0) {
                rescues--
                lastStreakDay = today()
                lastStudyDay = today()
                save()
                Toast.makeText(this, "Serin korundu! 🛟", Toast.LENGTH_SHORT).show()
                home()
            } else {
                Toast.makeText(this, if (rescues <= 0) "Kurtarma hakkın kalmadı." else "Şu an serin bozulmamış.", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(button("Ana sayfaya dön") { home() })
    }
    override fun onDestroy() { tone?.release(); tone = null; super.onDestroy() }
}

private class MascotView(context: android.content.Context, private val mood: Mood) : View(context) {
    enum class Mood { IDLE, HAPPY, SAD }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(143, 227, 176); style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(23, 43, 77); style = Paint.Style.STROKE; strokeWidth = 7f; strokeCap = Paint.Cap.ROUND }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(23, 43, 77); style = Paint.Style.FILL }
    private val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = minOf(width, height).toFloat(); val cx = width / 2f; val cy = height / 2f
        canvas.save(); canvas.translate(cx, cy); canvas.scale(s / 160f, s / 160f)
        // rounded green mascot body
        canvas.drawRoundRect(RectF(-59f, -58f, 59f, 60f), 43f, 43f, fill)
        canvas.drawRoundRect(RectF(-59f, -58f, 59f, 60f), 43f, 43f, stroke)
        // tiny leaf / market sprout
        val leaf = Path().apply { moveTo(-8f, -58f); cubicTo(-29f, -87f, 6f, -91f, 11f, -64f); cubicTo(5f, -62f, -2f, -59f, -8f, -58f); close() }
        canvas.drawPath(leaf, fill); canvas.drawPath(leaf, stroke)
        canvas.drawLine(0f, -65f, 4f, -79f, stroke)
        // eyes
        canvas.drawCircle(-22f, -13f, 6f, ink); canvas.drawCircle(22f, -13f, 6f, ink)
        val mouth = Path()
        if (mood == Mood.SAD) {
            mouth.moveTo(-22f, 27f); mouth.quadTo(0f, 5f, 22f, 27f)
        } else {
            mouth.moveTo(-24f, 15f); mouth.quadTo(0f, 45f, 24f, 15f)
        }
        canvas.drawPath(mouth, stroke)
        if (mood == Mood.HAPPY) {
            canvas.drawCircle(-39f, 10f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 145, 145) })
            canvas.drawCircle(39f, 10f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 145, 145) })
            canvas.drawLine(42f, -47f, 52f, -59f, stroke)
            canvas.drawLine(52f, -59f, 59f, -48f, stroke)
        }
        if (mood == Mood.SAD) {
            canvas.drawCircle(39f, 3f, 4f, white)
            canvas.drawLine(39f, 8f, 39f, 18f, stroke)
        }
        canvas.restore()
    }
}
