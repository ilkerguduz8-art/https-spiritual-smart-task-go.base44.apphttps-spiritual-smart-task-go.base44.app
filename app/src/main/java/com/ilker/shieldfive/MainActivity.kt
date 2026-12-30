package com.ilker.shieldfive

import android.content.Context
import android.content.SharedPreferences
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilker.shieldfive.ui.theme.ShieldFiveTheme
import kotlinx.coroutines.delay
import java.util.Locale

private val bg = Color(0xFF0B1020)
private val surface = Color(0xFF151B2E)
private val cyan = Color(0xFF58E7D7)
private val purple = Color(0xFF8F7AF6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShieldFiveTheme {
                AppRoot(applicationContext)
            }
        }
    }
}

@Composable
private fun AppRoot(context: Context) {
    val prefs = remember { context.getSharedPreferences("shieldfive", Context.MODE_PRIVATE) }
    val legacyPin = remember { prefs.getString("pin", null) }
    var pinHashValue by remember {
        mutableStateOf(
            prefs.getString("pin_hash", null)
                ?: legacyPin?.let { PinCredentials.legacyHash(it) }.orEmpty()
        )
    }
    LaunchedEffect(pinHashValue) {
        if (pinHashValue.isNotEmpty() && prefs.getString("pin_hash", null) == null) {
            prefs.edit().putString("pin_hash", pinHashValue).remove("pin").apply()
        }
    }
    var unlocked by remember { mutableStateOf(false) }
    var gameUnlocked by remember { mutableStateOf(false) }

    if (pinHashValue.isEmpty()) {
        PinScreen(
            title = "İlk kurulum",
            buttonText = "PIN Oluştur",
            confirmPin = true,
            onSubmit = { entered, confirmation ->
                if (entered != confirmation) {
                    false
                } else {
                    pinHashValue = PinCredentials.save(prefs, entered)
                    unlocked = true
                    true
                }
            }
        )
        return
    }

    if (!unlocked) {
        PinScreen(
            title = "ShieldFive Kilidi",
            buttonText = "Kilidi Aç",
            onSubmit = { entered, _ ->
                val verifiedHash = PinCredentials.verify(prefs, entered)
                if (verifiedHash != null) {
                    pinHashValue = verifiedHash
                    unlocked = true
                    true
                } else {
                    false
                }
            }
        )
        return
    }

    var selected by remember { mutableStateOf(0) }
    Scaffold(
        containerColor = bg,
        bottomBar = {
            NavigationBar(containerColor = surface) {
                listOf(
                    NavItem("Ana Sayfa", Icons.Default.Dashboard),
                    NavItem("Tara", Icons.Default.Security),
                    NavItem("Uygulamalar", Icons.Default.Apps),
                    NavItem("Asistan", Icons.Default.SportsEsports),
                    NavItem("Ayarlar", Icons.Default.Settings)
                ).forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = {
                            selected = index
                            if (index == 3) gameUnlocked = false
                        },
                        icon = { Icon(item.icon, null) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = cyan,
                            selectedTextColor = cyan,
                            indicatorColor = Color(0xFF223B45),
                            unselectedIconColor = Color(0xFF8992A8)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selected) {
                0 -> Dashboard(context)
                1 -> ScanScreen(context)
                2 -> AppLockScreen(context)
                3 -> if (gameUnlocked) {
                    GameScreen()
                } else {
                    PinScreen(
                        title = "Oyun Kilidi",
                        buttonText = "Oyunu Aç",
                        onSubmit = { entered, _ ->
                            val verifiedHash = PinCredentials.verify(prefs, entered)
                            if (verifiedHash != null) {
                                pinHashValue = verifiedHash
                                gameUnlocked = true
                                true
                            } else {
                                false
                            }
                        }
                    )
                }
                4 -> SettingsScreen(context, prefs, pinHashValue) { pinHashValue = it }
            }
        }
    }
}

private data class NavItem(val label: String, val icon: ImageVector)

@Composable
private fun Dashboard(context: Context) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17243A)), shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, null, tint = cyan, modifier = Modifier.size(58.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("ShieldFive", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Güvenlik merkezine hoş geldin", color = Color(0xFFAEB6CA), fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, null, tint = cyan, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("PIN koruması açık", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Uygulama kilidi ve cihaz kontrolleri", color = Color(0xFFAEB6CA), fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Text("Araçlar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCard("Güvenlik Taraması", Icons.Default.Radar, cyan, Modifier.weight(1f))
                ToolCard("Uygulama Kilidi", Icons.Default.Lock, purple, Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17243A)), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = cyan)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Tam virüs taraması için Play Protect kullanalım.",
                        color = Color(0xFFC8D0E2),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }) { Text("Kontrol", color = cyan) }
                }
            }
        }
    }
}

@Composable
private fun ToolCard(title: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(modifier.height(130.dp), colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = color, modifier = Modifier.size(34.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ScanScreen(context: Context) {
    var scanning by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var findings by remember { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize().background(bg).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Güvenlik Taraması", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                "Kurulu uygulamaların hassas izinleri kontrol edilir. Android kısıtlamaları nedeniyle diğer uygulamaların özel dosyaları taranamaz.",
                color = Color(0xFFAEB6CA)
            )
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (done) Icons.Default.VerifiedUser else Icons.Default.Radar,
                        null,
                        tint = if (done) cyan else purple,
                        modifier = Modifier.size(90.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (scanning) "Uygulamalar inceleniyor..." else if (done) "Tarama tamamlandı" else "Henüz tarama yapılmadı",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        enabled = !scanning,
                        onClick = {
                            scanning = true
                            val result = scanInstalledApps(context)
                            findings = result
                            scanning = false
                            done = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
                    ) {
                        Text("Şimdi Tara")
                    }
                }
            }
        }
        if (done) item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17243A)), shape = RoundedCornerShape(18.dp)) {
                Text(findings, Modifier.padding(18.dp), color = Color(0xFFD7DDEF))
            }
        }
    }
}

private fun scanInstalledApps(context: Context): String {
    val pm = context.packageManager
    val apps = pm.getInstalledApplications(0)
    var suspicious = 0
    val risky = mutableListOf<String>()
    val riskyPermissions = setOf(
        android.Manifest.permission.READ_SMS,
        android.Manifest.permission.RECORD_AUDIO,
        android.Manifest.permission.CAMERA,
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )
    apps.forEach { app ->
        if (app.flags and ApplicationInfo.FLAG_SYSTEM != 0) return@forEach
        val requested = try {
            pm.getPackageInfo(app.packageName, android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions?.toSet().orEmpty()
        } catch (_: Exception) { emptySet() }
        val matched = requested.intersect(riskyPermissions)
        if (matched.size >= 2) {
            suspicious++
            risky.add(app.loadLabel(pm).toString())
        }
    }
    return if (suspicious == 0)
        "Kontrol edilen kullanıcı uygulamalarında belirgin yüksek riskli izin kümesi bulunmadı."
    else
        "${suspicious} uygulamada birden fazla hassas izin bulundu:\n• " + risky.joinToString("\n• ")
}

@Composable
private fun AppLockScreen(context: Context) {
    val prefs = remember { context.getSharedPreferences("shieldfive", Context.MODE_PRIVATE) }
    val accessibilityDisclosureShown = remember { mutableStateOf(false) }
    var lockedPackages by remember {
        mutableStateOf(prefs.getStringSet("locked_packages", emptySet())?.toSet().orEmpty())
    }
    val apps = remember {
        val pm = context.packageManager
        pm.getInstalledApplications(0)
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .filter { it.packageName != context.packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
    }
    LazyColumn(Modifier.fillMaxSize().background(bg).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Uygulama Kilidi", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Kilitlemek istediğin uygulamaları seç.", color = Color(0xFFAEB6CA))
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17243A))) {
                Text(
                "Seçtiklerini korumak için ShieldFive Erişilebilirlik hizmetini açmalısın. Hizmet yalnızca öndeki uygulamanın adını görür; ekran içeriğini okuyamaz.",
                    Modifier.padding(14.dp),
                    color = Color(0xFFD7DDEF),
                    fontSize = 13.sp
                )
            }
        }
        item {
            Button(
                onClick = { accessibilityDisclosureShown.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
            ) { Text("Erişilebilirlik ayarlarını aç") }
        }
        items(apps) { app ->
            val checked = app.packageName in lockedPackages
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text(app.loadLabel(context.packageManager).toString(), color = Color.White)
                        Text(app.packageName, color = Color(0xFF8992A8), fontSize = 11.sp)
                    }
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { value ->
                            val next = if (value) lockedPackages + app.packageName else lockedPackages - app.packageName
                            lockedPackages = next
                            prefs.edit().putStringSet("locked_packages", next).apply()
                        },
                        colors = CheckboxDefaults.colors(checkedColor = cyan, uncheckedColor = Color(0xFF8992A8))
                    )
                }
            }
            if (accessibilityDisclosureShown.value) {
                AlertDialog(
                    onDismissRequest = { accessibilityDisclosureShown.value = false },
                    title = { Text("Uygulama kilidi izni") },
                    text = {
                        Text(
                            "Seçtiğin uygulamaları PIN ekranıyla korumak için ShieldFive, Android Erişilebilirlik hizmetini kullanır. Hizmet yalnızca öndeki uygulamanın adını algılar; ekran metnini, yazdıklarını veya kişisel içeriğini okuyup kaydetmez ya da göndermez. Android ayarlarında izni dilediğin zaman kapatabilirsin."
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            accessibilityDisclosureShown.value = false
                            context.startActivity(
                                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }) { Text("Anladım, ayarlara git") }
                    },
                    dismissButton = {
                        TextButton(onClick = { accessibilityDisclosureShown.value = false }) {
                            Text("Vazgeç")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun GameScreen() {
    var target by remember { mutableStateOf((100..999).random()) }
    var guess by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var score by remember { mutableStateOf(0) }

    Column(
        Modifier.fillMaxSize().background(bg).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ShieldFive Asistanı", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        GameHelper()
        Text("Sayı oyunu", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Üç haneli sayıyı tahmin et", color = Color(0xFFAEB6CA))
                Spacer(Modifier.height(12.dp))
                Text(target.toString(), color = cyan, fontSize = 42.sp, fontWeight = FontWeight.Black)
                Text("Hatırla, sonra tahminini yaz", color = Color(0xFFAEB6CA), fontSize = 13.sp)
            }
        }
        OutlinedTextField(
            value = guess,
            onValueChange = { guess = it.filter(Char::isDigit).take(3) },
            label = { Text("Tahmin") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (guess == target.toString()) {
                    score++
                    result = "Doğru! Puan: $score"
                    target = (100..999).random()
                    guess = ""
                } else {
                    result = "Yanlış. Doğru sayı: $target"
                    target = (100..999).random()
                    guess = ""
                }
            },
            enabled = guess.length == 3,
            colors = ButtonDefaults.buttonColors(containerColor = purple)
        ) { Text("Kontrol Et") }
        if (result.isNotEmpty()) Text(result, color = Color.White, textAlign = TextAlign.Center)
    }
}

@Composable
private fun GameHelper() {
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Akıllı Oyun Yardımcısı", color = Color.White, fontWeight = FontWeight.Bold)
        Text("İnternet kullanmadan temel oyun ipuçları verir.", color = Color(0xFFAEB6CA), fontSize = 13.sp)
        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            label = { Text("Oyunu veya takıldığın bölümü yaz") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { answer = gameHint(question) }, colors = ButtonDefaults.buttonColors(containerColor = purple)) {
            Text("İpucu Ver")
        }
        if (answer.isNotEmpty()) Text(answer, color = Color(0xFFD7DDEF))
    }
}

private fun gameHint(question: String): String {
    val text = question.lowercase(Locale.ROOT)
    return when {
        text.contains("tahmin") || text.contains("sayı") || text.contains("sayi") ->
            "Önce ortadaki sayıyı dene; sonuca göre aralığı daralt."
        text.contains("bulmaca") || text.contains("puzzle") || text.contains("eşleştir") ->
            "Önce hedefi ve ipuçlarını incele. Her hamlede tek değişkeni değiştir."
        text.contains("platform") || text.contains("zıpla") || text.contains("zipla") ->
            "Engelin mesafesini gözle ve zıplama tuşuna biraz erken bas."
        text.contains("boss") || text.contains("patron") || text.contains("düşman") ->
            "Rakibin hareket düzenini izle; saldırıdan sonra oluşan kısa boşlukta hamle yap."
        text.contains("görev") || text.contains("gorev") || text.contains("bölüm") ->
            "Görev hedefini ve ekrandaki ipuçlarını kontrol et; bölüm adını da yazabilirsin."
        else ->
            "Bu çevrimdışı yardımcı her oyunu bilemez. Oyunun adını ve takıldığın bölümü yaz."
    }
}

@Composable
private fun SettingsScreen(
    context: Context,
    prefs: SharedPreferences,
    pinHashValue: String,
    onPinChanged: (String) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().background(bg).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Ayarlar", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("5 haneli PIN", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    PinScreen(
                        title = if (pinHashValue.isEmpty()) "Yeni PIN oluştur" else "PIN değiştir",
                        buttonText = "Kaydet",
                        compact = true,
                        confirmPin = true,
                        onSubmit = { value, confirmation ->
                            if (value != confirmation) {
                                false
                            } else {
                                val hash = PinCredentials.save(prefs, value)
                                onPinChanged(hash)
                                true
                            }
                        }
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Hakkında", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("ShieldFive 1.3.0", color = cyan)
                    Text(
                        "Cihaz güvenliği için yerel kontroller sunar. Gerçek zamanlı virüs koruması Google Play Protect tarafından sağlanır.",
                        color = Color(0xFFAEB6CA),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PinScreen(
    title: String,
    buttonText: String,
    compact: Boolean = false,
    confirmPin: Boolean = false,
    onSubmit: (String, String) -> Boolean
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("shieldfive", Context.MODE_PRIVATE) }
    var pin by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(prefs.getInt("failed_attempts", 0)) }
    var lockoutUntil by remember { mutableLongStateOf(prefs.getLong("lockout_until", 0L)) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    LaunchedEffect(lockoutUntil) {
        if (lockoutUntil > 0L && lockoutUntil <= System.currentTimeMillis()) {
            prefs.edit().remove("lockout_until").putInt("failed_attempts", 0).apply()
            lockoutUntil = 0L
            failedAttempts = 0
        }
        while (lockoutUntil > System.currentTimeMillis()) {
            secondsLeft = ((lockoutUntil - System.currentTimeMillis() + 999) / 1000).toInt()
            delay(1000)
        }
        if (lockoutUntil != 0L) {
            prefs.edit().remove("lockout_until").putInt("failed_attempts", 0).apply()
            lockoutUntil = 0L
            secondsLeft = 0
            failedAttempts = 0
            error = false
        }
    }
    val rootModifier = if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize().background(bg).padding(24.dp)
    Column(
        modifier = rootModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (compact) Arrangement.Top else Arrangement.Center
    ) {
        if (!compact) {
            Box(Modifier.size(82.dp).background(surface, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Lock, null, tint = cyan, modifier = Modifier.size(42.dp))
            }
            Spacer(Modifier.height(18.dp))
        }
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = pin,
            onValueChange = {
                pin = it.filter(Char::isDigit).take(5)
                error = false
            },
            label = { Text("5 haneli PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            isError = error,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (confirmPin) {
            OutlinedTextField(
                value = confirmation,
                onValueChange = {
                    confirmation = it.filter(Char::isDigit).take(5)
                    error = false
                },
                label = { Text("PIN'i tekrar gir") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        when {
            lockoutUntil > 0L -> Text("İki yanlış deneme. $secondsLeft saniye bekle.", color = Color(0xFFFF8383))
            error -> Text(
                if (confirmPin) "PIN'ler eşleşmedi veya PIN doğru değil. Tekrar dene." else "PIN doğru değil. Tekrar dene.",
                color = Color(0xFFFF8383)
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            enabled = pin.length == 5 && (!confirmPin || confirmation.length == 5) && lockoutUntil == 0L,
            onClick = {
                if (onSubmit(pin, confirmation)) {
                    error = false
                    failedAttempts = 0
                    prefs.edit().remove("failed_attempts").remove("lockout_until").apply()
                    pin = ""
                    confirmation = ""
                } else {
                    error = true
                    if (!confirmPin) {
                        failedAttempts++
                        prefs.edit().putInt("failed_attempts", failedAttempts).apply()
                        if (failedAttempts >= 2) {
                            failedAttempts = 0
                            lockoutUntil = System.currentTimeMillis() + 60_000L
                            prefs.edit().putInt("failed_attempts", 0)
                                .putLong("lockout_until", lockoutUntil).apply()
                            secondsLeft = 60
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
        ) { Text(buttonText) }
    }
}
