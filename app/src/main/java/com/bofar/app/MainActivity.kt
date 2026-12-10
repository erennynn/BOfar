package com.bofar.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val navy = Color.rgb(23, 43, 77)
    private val green = Color.rgb(143, 227, 176)
    private val cream = Color.rgb(247, 248, 242)
    private var xp = 0
    private var completed = mutableSetOf<Int>()
    private var streak = 0
    private var rescues = 3
    private var lastStudyDay = ""
    private var lastStreakDay = ""
    private var tone: ToneGenerator? = null

    private val lessons = listOf(
        Lesson("Hisse nedir?", "Bir şirketin minicik bir ortaklık payı gibi düşün. Hisse aldığında şirketin küçük bir bölümüne sahip olursun. Ama fiyatı hem çıkabilir hem düşebilir.", "Bir şirketin hissesi neyi temsil eder?", listOf("Şirkette küçük bir ortaklık payını", "Kesin kazancı", "Bankadaki mevduatı"), 0, "Örnek: Bir şirketin 1000 eşit payı varsa, 1 pay o şirketin çok küçük bir bölümüdür.", 20),
        Lesson("Borsa nasıl çalışır?", "Borsa, insanların finansal varlıkları alıp sattığı düzenlenmiş bir pazardır. Fiyat; alıcıların, satıcıların ve şirketle ilgili beklentilerin etkisiyle değişebilir.", "Borsa fiyatları neden değişebilir?", listOf("Alıcı-satıcı dengesi ve beklentiler", "Her zaman sabit olduğu için", "Sadece uygulamanın rengi yüzünden"), 0, "Bir ürüne talep artarsa fiyatı yükselme eğilimi gösterebilir; borsada daha fazla etken vardır.", 25),
        Lesson("Risk ne demek?", "Risk, sonucunun kesin olmaması demek. Bir yatırımın değer kaybetmesi mümkündür. 'Kesin kazanç' sözü finans dünyasında alarm zili gibi düşün 🚨", "Hangisi daha doğru bir ifade?", listOf("Bu hisse kesin yükselir", "Fiyat yükselebilir de düşebilir de", "Risk diye bir şey yok"), 1, "Anlamadığın ürüne para koyma. Eğitimde örnekleri sanal olarak incele.", 30),
        Lesson("Çeşitlendirme", "Bütün yumurtaları tek sepete koymamak gibi. Farklı varlıklara yaymak, tek bir şeye bağlı kalma riskini azaltabilir. Riski sıfırlamaz.", "Çeşitlendirme ne amaçlar?", listOf("Riski azaltmaya yardımcı olmak", "Kazancı garanti etmek", "Fiyatları sabitlemek"), 0, "Tek şirket yerine farklı sektörleri incelemek, tek şirkete bağımlılığı azaltabilir.", 25),
        Lesson("Endeks nedir?", "Endeks, belirli bir kurala göre seçilen varlıkların genel hareketini takip eden bir ölçü gibidir. Piyasanın bir bölümünün nasıl hareket ettiğini anlamaya yardımcı olur.", "Endeks en iyi nasıl tanımlanır?", listOf("Bir grup varlığın hareketini ölçen gösterge", "Tek bir şirketin garantili kârı", "Banka şifresi"), 0, "Endeksler farklı şirketleri veya piyasaları temsil edebilir.", 30)
    )
    data class Lesson(val title:String, val body:String, val question:String, val choices:List<String>, val correct:Int, val example:String, val points:Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs=getSharedPreferences("bofar_progress", MODE_PRIVATE)
        xp=prefs.getInt("xp",0)
        completed=prefs.getStringSet("completed", emptySet())!!.mapNotNull { it.toIntOrNull() }.toMutableSet()
        streak=prefs.getInt("streak",0)
        rescues=prefs.getInt("rescues",3)
        lastStudyDay=prefs.getString("lastStudyDay","") ?: ""
        lastStreakDay=prefs.getString("lastStreakDay","") ?: ""
        tone=ToneGenerator(AudioManager.STREAM_NOTIFICATION,75)
        home()
    }
    private fun today():String=SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private fun yesterday():String=SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis()-86400000L))
    private fun save() {
        getSharedPreferences("bofar_progress", MODE_PRIVATE).edit()
            .putInt("xp",xp).putStringSet("completed",completed.map{it.toString()}.toSet())
            .putInt("streak",streak).putInt("rescues",rescues)
            .putString("lastStudyDay",lastStudyDay).putString("lastStreakDay",lastStreakDay).apply()
    }
    private fun registerStudy() {
        if(lastStudyDay==today()) return
        if(lastStreakDay==yesterday()) streak++ else if(lastStreakDay!=today()) streak=1
        lastStudyDay=today(); lastStreakDay=today(); save()
    }
    private fun text(s:String, size:Float, color:Int, bold:Boolean=false): TextView =
        TextView(this).apply { text=s; textSize=size; setTextColor(color); if(bold) typeface=Typeface.DEFAULT_BOLD; setPadding(0,8,0,8) }
    private fun button(label:String, action:()->Unit): Button = Button(this).apply {
        text=label; setTextColor(navy); setBackgroundColor(green); textSize=16f
        setPadding(18,12,18,12); setOnClickListener { action() }
    }
    private fun shell(): LinearLayout {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(cream); setPadding(24,24,24,24) }
        val scroll=ScrollView(this); scroll.addView(root); setContentView(scroll); return root
    }
    private fun mascot(mood:String):TextView = TextView(this).apply {
        text=when(mood) { "sad" -> "📉  BOfar: Oooopss! Bir daha dene 😢"; "happy" -> "📈  BOfar: İşte buuu! 🎉"; else -> "📈  BOfar: Hadi borsayı çözelim! 😎" }
        textSize=19f; setTextColor(navy); gravity=Gravity.CENTER; setPadding(14,18,14,18); setBackgroundColor(Color.WHITE)
    }
    private fun home() {
        val root=shell()
        root.addView(text("BOfar 📈",30f,navy,true))
        root.addView(mascot("neutral"))
        root.addView(text("Borsayı öğren. Panik yapma. Grafiğe trip atma. 😎",17f,navy))
        root.addView(text("⭐ $xp XP     🔥 $streak günlük seri     🛟 $rescues kurtarma hakkı",17f,navy,true))
        root.addView(text("BUGÜNÜN GÖREVİ\\nBir ders öğren + mini quiz çöz",18f,navy,true))
        
lessons.forEachIndexed { i, l ->
    root.addView(
        button("${if(completed.contains(i)) "✅" else "🔓"}  ${i+1}. ${l.title}  ·  ${l.points} XP") {
            lesson(i)
        }
    )
}

        root.addView(button("Seri kurtarma hakkında") { rescueInfo() })
        root.addView(text("BOfar eğitim amaçlıdır; gerçek para ile işlem yapmaz ve yatırım tavsiyesi vermez.",13f,Color.DKGRAY))
    }
    private fun lesson(i:Int) {
        val l=lessons[i]; val root=shell()
        root.addView(text("DERS ${i+1} / ${lessons.size}   ·   ${l.points} XP",14f,Color.GRAY,true))
        root.addView(mascot("neutral")); root.addView(text(l.title,28f,navy,true))
        root.addView(text(l.body,19f,navy))
        root.addView(TextView(this).apply { text="💡 BOfar örneği\\n${l.example}"; textSize=16f; setTextColor(navy); setPadding(18,18,18,18); setBackgroundColor(Color.WHITE) })
        root.addView(text("Mini quiz",22f,navy,true)); root.addView(text(l.question,18f,navy))
        l.choices.forEachIndexed { n, choice ->
            root.addView(button(choice) {
                if(n==l.correct) {
                    tone?.startTone(ToneGenerator.TONE_PROP_ACK,180)
                    if(!completed.contains(i)) { completed.add(i); xp+=l.points; registerStudy(); save() }
                    val win=shell(); win.addView(mascot("happy")); win.addView(text("DOĞRUUU! +${l.points} XP ⭐",25f,navy,true))
                    win.addView(text("BOfar senden gururlu 😎",18f,navy)); win.addView(button("Devam et") { home() })
                } else {
                    tone?.startTone(ToneGenerator.TONE_PROP_NACK,220)
                    val wrong=shell(); wrong.addView(mascot("sad")); wrong.addView(text("Yanlış cevap 😅 Bir daha düşün!",20f,navy,true))
                    wrong.addView(button("Tekrar dene") { lesson(i) }); wrong.addView(button("Ana sayfa") { home() })
                }
            })
        }
        root.addView(button("← Ana sayfa") { home() })
    }
    private fun rescueInfo() {
        val root=shell()
        root.addView(mascot("neutral"))
        root.addView(text("Seri kurtarma 🛟",26f,navy,true))
        root.addView(text("Her gün en az bir dersi tamamlayınca seri 1 artar. Aynı gün içinde ikinci ders seriyi tekrar artırmaz. Bir gün kaçırırsan seri sıfırlanır. En fazla 3 kurtarma hakkın var; seri bozulduğunda bir hak kullanarak önceki serini koruyabilirsin.",17f,navy))
        root.addView(button("Seriyi kurtar (demo)") {
            if(rescues>0 && lastStreakDay.isNotEmpty() && lastStreakDay!=today()) {
                rescues--; lastStreakDay=today(); save(); Toast.makeText(this,"Serin kurtarıldı! 🛟",Toast.LENGTH_SHORT).show(); home()
            } else Toast.makeText(this,"Şu an kurtarma gerekmiyor ya da hak kalmadı.",Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Ana sayfa") { home() })
    }
    override fun onDestroy() { tone?.release(); tone=null; super.onDestroy() }
}
