package com.ilker.shieldfive

import android.content.Context
import android.content.SharedPreferences
import android.content.Intent
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.Brush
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

private val bg = Color(0xFF09120F)
private val surface = Color(0xFF14201B)
private val cyan = Color(0xFF9DEB55)
private val purple = Color(0xFF49C99A)
private val muted = Color(0xFF9BAAA2)

private val sensitivePermissions = linkedMapOf(
    android.Manifest.permission.CAMERA to "Kamera",
    android.Manifest.permission.RECORD_AUDIO to "Mikrofon",
    android.Manifest.permission.ACCESS_FINE_LOCATION to "Kesin konum",
    android.Manifest.permission.ACCESS_COARSE_LOCATION to "Yaklaşık konum",
    android.Manifest.permission.READ_CONTACTS to "Kişiler",
    android.Manifest.permission.READ_SMS to "SMS",
    android.Manifest.permission.CALL_PHONE to "Telefon araması"
)

private data class AppPermissionFinding(
    val name: String,
    val packageName: String,
    val permissions: List<String>
)

private data class PermissionScan(
    val visibleApps: Int,
    val findings: List<AppPermissionFinding>
)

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
                    NavItem("Kontrol", Icons.Default.Security),
                    NavItem("Gizlilik", Icons.Default.PrivacyTip),
                    NavItem("Araçlar", Icons.Default.Apps),
                    NavItem("Ayarlar", Icons.Default.Settings)
                ).forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = {
                            selected = index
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
                0 -> Dashboard(context) { selected = it }
                1 -> ScanScreen(context)
                2 -> PrivacyScreen(context)
                3 -> ToolsScreen(context)
                4 -> SettingsScreen(context, prefs, pinHashValue) { pinHashValue = it }
            }
        }
    }
}

private data class NavItem(val label: String, val icon: ImageVector)

@Composable
private fun Dashboard(context: Context, onNavigate: (Int) -> Unit) {
    val prefs = remember { context.getSharedPreferences("shieldfive", Context.MODE_PRIVATE) }
    val lastScan = prefs.getLong("last_scan_at", 0L)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = surface),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF183B28), surface)))
                        .padding(22.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(54.dp).background(Color(0xFF264833), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, null, tint = cyan, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("ShieldFive", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("Güvenlik ve gizlilik merkezi", color = muted, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        if (lastScan == 0L) "İlk kontrolünü çalıştır"
                        else "Yerel izin kontrolü hazır",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (lastScan == 0L) "Başlatıcı uygulamalarının istediği hassas izinleri incele."
                        else "Kontrol geçmişi bu cihazda saklanır.",
                        color = muted,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onNavigate(1) },
                        colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
                    ) {
                        Icon(Icons.Default.Radar, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Güvenlik kontrolü")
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
                        Text("Uygulama PIN'i etkin", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("ShieldFive ve seçtiğin uygulamalar için PIN", color = muted, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Text("Güvenlik araçları", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCard(
                    "İzin kontrolü",
                    Icons.Default.Security,
                    cyan,
                    Modifier.weight(1f).clickable { onNavigate(1) }
                )
                ToolCard(
                    "Gizlilik özeti",
                    Icons.Default.PrivacyTip,
                    purple,
                    Modifier.weight(1f).clickable { onNavigate(2) }
                )
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = cyan)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "İzin isteyen uygulamalar. Bilgiler cihazda kalır.",
                        color = Color(0xFFD8E5DC),
                        modifier = Modifier.weight(1f)
                    )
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
    val prefs = remember { context.getSharedPreferences("shieldfive", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    var scan by remember { mutableStateOf<PermissionScan?>(null) }

    LazyColumn(
        Modifier.fillMaxSize().background(bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeading("Güvenlik kontrolü", "Cihazındaki görünür uygulamaların istediği hassas izinler.")
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Radar, null, tint = cyan, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (scanning) "Kontrol ediliyor"
                                else scan?.let { "${it.visibleApps} uygulama kontrol edildi" } ?: "Yerel izin özeti",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Hiçbir uygulama verisi cihazdan gönderilmez.", color = muted, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        enabled = !scanning,
                        onClick = {
                            scope.launch {
                                scanning = true
                                scan = withContext(Dispatchers.IO) { scanInstalledApps(context) }
                                prefs.edit().putLong("last_scan_at", System.currentTimeMillis()).apply()
                                scanning = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
                    ) {
                        Text(if (scanning) "Kontrol ediliyor…" else "Şimdi kontrol et")
                    }
                }
            }
        }
        scan?.let { result ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp)) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (result.findings.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Info,
                            null,
                            tint = if (result.findings.isEmpty()) cyan else Color(0xFFFFC46B),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (result.findings.isEmpty()) "Bu kontrolde eşleşme bulunmadı"
                                else "${result.findings.size} uygulamada hassas izin isteği var",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text("İzin istemesi tek başına kötü amaçlı olduğu anlamına gelmez.", color = muted, fontSize = 12.sp)
                        }
                    }
                }
            }
            items(result.findings, key = { it.packageName }) { finding ->
                PermissionFindingCard(finding)
            }
        }
        item { DisclaimerCard("Bu bir virüs taraması değildir. Android, diğer uygulamaların özel dosyalarını incelemeye izin vermez.") }
    }
}

@Composable
private fun PrivacyScreen(context: Context) {
    val scope = rememberCoroutineScope()
    var findings by remember { mutableStateOf<List<AppPermissionFinding>?>(null) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        findings = withContext(Dispatchers.IO) { scanInstalledApps(context).findings }
        loading = false
    }

    LazyColumn(
        Modifier.fillMaxSize().background(bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeading("Gizlilik özeti", "Uygulamaların hangi hassas izinleri talep ettiğini gör.")
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrivacyFact("Telefon numarası, arama ve SMS", "İzin istenmez")
                    HorizontalDivider(color = Color(0xFF29382F))
                    PrivacyFact("Rehber, arama ve SMS", "İzin istenmez")
                    HorizontalDivider(color = Color(0xFF29382F))
                    PrivacyFact("Erişilebilirlik kilidi", "İsteğe bağlı özel erişim")
                    HorizontalDivider(color = Color(0xFF29382F))
                    PrivacyFact("İnternet bağlantısı", "Uygulama verisi gönderilmez")
                    HorizontalDivider(color = Color(0xFF29382F))
                    PrivacyFact("PIN", "Tuzlu özet olarak cihazda saklanır")
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hassas izin isteyen uygulamalar", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    scope.launch {
                        loading = true
                        findings = withContext(Dispatchers.IO) { scanInstalledApps(context).findings }
                        loading = false
                    }
                }) { Text("Yenile", color = cyan) }
            }
        }
        if (loading) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = cyan) }
        } else {
            val list = findings.orEmpty()
            if (list.isEmpty()) {
                item { DisclaimerCard("Görünür uygulamalarda incelenen hassas izinleri isteyen uygulama bulunmadı.") }
            } else {
                items(list, key = { it.packageName }) { finding -> PermissionFindingCard(finding) }
            }
        }
        item { DisclaimerCard("İzin istemek, uygulamanın bu izni kullandığını veya kötü amaçlı olduğunu kanıtlamaz. İzinleri Android Ayarları'ndan yönetebilirsin.") }
        item {
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            ) {
                Icon(Icons.Default.Settings, null)
                Spacer(Modifier.width(8.dp))
                Text("ShieldFive izinlerini aç")
            }
        }
    }
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = muted, fontSize = 14.sp)
    }
}

@Composable
private fun PermissionFindingCard(finding: AppPermissionFinding) {
    val context = LocalContext.current
    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(finding.name, color = Color.White, fontWeight = FontWeight.Bold)
            Text(finding.permissions.joinToString(" · "), color = cyan, fontSize = 13.sp)
            Text(finding.packageName, color = muted, fontSize = 11.sp)
            TextButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(Uri.parse("package:${finding.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            ) {
                Icon(Icons.Default.Tune, null)
                Spacer(Modifier.width(6.dp))
                Text("Uygulama izinlerini yönet")
            }
        }
    }
}

@Composable
private fun PrivacyFact(title: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color(0xFFD8E5DC), fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = cyan, fontSize = 12.sp, textAlign = TextAlign.End)
    }
}

@Composable
private fun DisclaimerCard(text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20291F)), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Info, null, tint = Color(0xFFFFC46B), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(text, color = Color(0xFFD8E5DC), fontSize = 12.sp)
        }
    }
}

private data class LockableApp(val name: String, val packageName: String)

private fun getLockableApps(context: Context): List<LockableApp> {
    val pm = context.packageManager
    return pm.getInstalledApplications(PackageManager.GET_META_DATA)
        .filter { app ->
            (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                app.packageName != context.packageName
        }
        .map { LockableApp(pm.getApplicationLabel(it).toString(), it.packageName) }
        .sortedBy { it.name.lowercase() }
}

private fun isAppLockServiceEnabled(context: Context): Boolean {
    val expected = ComponentName(context, AppLockAccessibilityService::class.java)
    return Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ).orEmpty().split(':').any { ComponentName.unflattenFromString(it) == expected }
}

@Composable
private fun ToolsScreen(context: Context) {
    var selectedTool by remember { mutableStateOf("menu") }
    when (selectedTool) {
        "lock" -> AppLockSettingsScreen(context) { selectedTool = "menu" }
        "helper" -> OfflineHelperScreen { selectedTool = "menu" }
        "car" -> CarGameScreen { selectedTool = "menu" }
        else -> LazyColumn(
            Modifier.fillMaxSize().background(bg).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ScreenHeading("Araçlar", "Cihazında çalışan ek özellikler.") }
            item {
                ToolEntry(
                    "Uygulama kilidi",
                    "Seçtiğin uygulamaları PIN ekranıyla koru.",
                    Icons.Default.Lock
                ) { selectedTool = "lock" }
            }
            item {
                ToolEntry(
                    "Çevrimdışı yardım",
                    "Sınırlı, hazır güvenlik ve uygulama yanıtları.",
                    Icons.Default.Chat
                ) { selectedTool = "helper" }
            }
            item {
                ToolEntry(
                    "Araba oyunu",
                    "Basit ve internetsiz şerit değiştirme oyunu.",
                    Icons.Default.DirectionsCar
                ) { selectedTool = "car" }
            }
        }
    }
}

@Composable
private fun ToolEntry(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = cyan, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(description, color = muted, fontSize = 13.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = muted)
        }
    }
}

@Composable
private fun AppLockSettingsScreen(context: Context, onBack: () -> Unit) {
    val prefs = remember { context.getSharedPreferences("shieldfive", Context.MODE_PRIVATE) }
    var apps by remember { mutableStateOf<List<LockableApp>>(emptyList()) }
    var selectedApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var serviceEnabled by remember { mutableStateOf(isAppLockServiceEnabled(context)) }
    var loading by remember { mutableStateOf(true) }
    var showDisclosure by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { getLockableApps(context) }
        selectedApps = prefs.getStringSet("locked_apps", emptySet()).orEmpty().toSet()
        loading = false
    }

    LazyColumn(
        Modifier.fillMaxSize().background(bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = cyan)
                Spacer(Modifier.width(6.dp))
                Text("Araçlara dön", color = cyan)
            }
            ScreenHeading("Uygulama kilidi", "Kilitlenecek uygulamaları kendin seç.")
        }
        item {
            DisclaimerCard(
                "Bu özellik Android'in özel Erişilebilirlik erişimini gerektirir. Hizmet yalnızca seçtiğin uygulamanın açıldığını algılar; ekran yazısını veya tuş girişlerini okumaz ve hiçbir veriyi göndermez. Android Ayarları'ndan istediğin zaman kapatabilirsin."
            )
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (serviceEnabled) "Uygulama kilidi etkin" else "Android erişimi henüz açılmadı",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Seçilen uygulama sayısı: ${selectedApps.size}",
                        color = muted,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = selectedApps.isNotEmpty(),
                            onClick = { showDisclosure = true },
                            colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
                        ) {
                            Text(if (serviceEnabled) "Erişim ayarlarını aç" else "Kilidi etkinleştir")
                        }
                        TextButton(onClick = { serviceEnabled = isAppLockServiceEnabled(context) }) {
                            Text("Durumu yenile", color = cyan)
                        }
                    }
                }
            }
        }
        if (loading) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = cyan) }
        } else if (apps.isEmpty()) {
            item { DisclaimerCard("Kilitlenecek uygulama bulunamadı.") }
        } else {
            item { Text("Kilitlenecek uygulamaları seç", color = Color.White, fontWeight = FontWeight.Bold) }
            items(apps, key = { it.packageName }) { app ->
                val checked = app.packageName in selectedApps
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedApps = if (checked) selectedApps - app.packageName
                        else selectedApps + app.packageName
                        prefs.edit().putStringSet("locked_apps", selectedApps.toMutableSet()).apply()
                    },
                    colors = CardDefaults.cardColors(containerColor = surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(app.name, color = Color.White, fontWeight = FontWeight.Medium)
                            Text(app.packageName, color = muted, fontSize = 11.sp)
                        }
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { shouldLock ->
                                selectedApps = if (shouldLock) selectedApps + app.packageName
                                else selectedApps - app.packageName
                                prefs.edit().putStringSet("locked_apps", selectedApps.toMutableSet()).apply()
                            },
                            colors = CheckboxDefaults.colors(checkedColor = cyan)
                        )
                    }
                }
            }
        }
    }

    if (showDisclosure) {
        AlertDialog(
            onDismissRequest = { showDisclosure = false },
            title = { Text("Özel erişimi aç") },
            text = {
                Text(
                    "ShieldFive yalnızca seçtiğin uygulamaların pencere açılış olaylarını kullanarak PIN ekranını gösterecek. Ekran içeriği okunmaz. Android'in Erişilebilirlik ayarlarında ShieldFive hizmetini sen açmalısın."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDisclosure = false
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }) { Text("Android ayarlarına git") }
            },
            dismissButton = {
                TextButton(onClick = { showDisclosure = false }) { Text("İptal") }
            }
        )
    }
}

private fun offlineAnswer(question: String): String {
    val text = question.lowercase()
    return when {
        listOf("pin", "şifre", "sifre", "kilit").any(text::contains) ->
            "PIN'ini kimseyle paylaşma. İki yanlış girişten sonra kısa bir bekleme uygulanır. Uygulama kilidi için Araçlar > Uygulama kilidi bölümünden uygulama seçip Android Erişilebilirlik erişimini kendin aç."
        listOf("izin", "kamera", "konum", "mikrofon", "rehber").any(text::contains) ->
            "Android Ayarları > Uygulamalar > ilgili uygulama > İzinler yolundan izinleri gözden geçir. Bir izin isteği tek başına zararlı yazılım kanıtı değildir."
        listOf("virüs", "virus", "zararlı", "zararli", "güvenlik", "guvenlik").any(text::contains) ->
            "ShieldFive virüs tarayıcısı değildir ve diğer uygulamaların özel dosyalarını incelemez. Android/Google Play Protect kontrollerini de kullan; şüpheli bir uygulamayı yüklememeyi veya kaldırmayı değerlendir."
        listOf("araba", "oyun", "oyunu").any(text::contains) ->
            "Araçlar bölümündeki araba oyununda soldaki ve sağdaki düğmelerle şerit değiştir; engellerden kaçın."
        else ->
            "Bu basit çevrimdışı yardımcıda bu konu için hazır bir yanıt yok. ChatGPT değildir; internete bağlanmaz ve genel bilgileri bilemez. Daha güvenilir bilgi için cihazının resmi yardımını veya güvenilir bir yetişkini/uzmanı kullan."
    }
}

@Composable
private fun OfflineHelperScreen(onBack: () -> Unit) {
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null, tint = cyan)
            Spacer(Modifier.width(6.dp))
            Text("Araçlara dön", color = cyan)
        }
        ScreenHeading("Çevrimdışı yardım", "İnternet kullanmaz; yalnızca sınırlı hazır yanıtları vardır.")
        DisclaimerCard("Bu ChatGPT veya genel amaçlı yapay zekâ değildir. Sorun ve yanıtlar cihazda kalır.")
        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ne öğrenmek istiyorsun?") },
            minLines = 2
        )
        Button(
            enabled = question.isNotBlank(),
            onClick = { answer = offlineAnswer(question.trim()) },
            colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
        ) { Text("Çevrimdışı yanıtla") }
        answer?.let {
            Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
                Text(it, Modifier.padding(18.dp), color = Color.White)
            }
        }
    }
}

@Composable
private fun CarGameScreen(onBack: () -> Unit) {
    var carLane by remember { mutableIntStateOf(1) }
    var obstacleLane by remember { mutableIntStateOf(0) }
    var obstacleRow by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running) {
            delay(650)
            if (obstacleRow >= 4) {
                if (obstacleLane == carLane) {
                    crashed = true
                    running = false
                } else {
                    score++
                    obstacleRow = 0
                    obstacleLane = Random.nextInt(0, 3)
                }
            } else {
                obstacleRow++
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(bg).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Icon(Icons.Default.ArrowBack, null, tint = cyan)
            Spacer(Modifier.width(6.dp))
            Text("Araçlara dön", color = cyan)
        }
        ScreenHeading("Araba oyunu", "Engellerden kaçmak için şerit değiştir.")
        Text("Skor: $score", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Column(
            Modifier.widthIn(max = 300.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(5) { rowIndex ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(3) { lane ->
                        val isCar = rowIndex == 4 && lane == carLane
                        val hasObstacle = rowIndex == obstacleRow && lane == obstacleLane
                        Box(
                            Modifier.weight(1f).height(52.dp)
                                .background(
                                    if ((rowIndex + lane) % 2 == 0) surface else Color(0xFF1A2A22),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isCar -> Icon(Icons.Default.DirectionsCar, "Senin araban", tint = cyan)
                                hasObstacle -> Icon(Icons.Default.Warning, "Engel", tint = Color(0xFFFFC46B))
                            }
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            OutlinedButton(onClick = { carLane = (carLane - 1).coerceAtLeast(0) }, enabled = running) {
                Icon(Icons.Default.ArrowBack, "Sola")
            }
            OutlinedButton(onClick = { carLane = (carLane + 1).coerceAtMost(2) }, enabled = running) {
                Icon(Icons.Default.ArrowForward, "Sağa")
            }
        }
        if (crashed) Text("Çarptın! Skorun: $score", color = Color(0xFFFFC46B))
        Button(
            onClick = {
                if (!running) {
                    score = 0
                    carLane = 1
                    obstacleLane = Random.nextInt(0, 3)
                    obstacleRow = 0
                    crashed = false
                    running = true
                }
            },
            enabled = !running,
            colors = ButtonDefaults.buttonColors(containerColor = cyan, contentColor = bg)
        ) { Text(if (crashed) "Yeniden oyna" else "Oyunu başlat") }
        Text("Oyun tamamen cihazında çalışır.", color = muted, fontSize = 12.sp)
    }
}

@Suppress("DEPRECATION")
private fun scanInstalledApps(context: Context): PermissionScan {
    val pm = context.packageManager
    val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        .filter { app ->
            (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                app.packageName != context.packageName
        }
    val findings = mutableListOf<AppPermissionFinding>()
    apps.forEach { app ->
        val requested = try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    app.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
                )
            } else {
                pm.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
            }
            info.requestedPermissions.orEmpty().toSet()
        } catch (_: PackageManager.NameNotFoundException) {
            emptySet()
        }
        val matched = sensitivePermissions.filterKeys { it in requested }.values.toList()
        if (matched.isNotEmpty()) {
            findings += AppPermissionFinding(
                name = app.loadLabel(pm).toString(),
                packageName = app.packageName,
                permissions = matched
            )
        }
    }
    return PermissionScan(visibleApps = apps.size, findings = findings.sortedBy { it.name.lowercase() })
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
                    Text("ShieldFive 1.6.0", color = cyan)
                    Text(
                        "Seçtiğin uygulama açıldığında PIN istemek için Android Erişilebilirlik özel erişimi isteğe bağlıdır. Telefon numarası, arama, SMS veya rehber izni istemez.",
                        color = Color(0xFFAEB6CA),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "İzin denetimi başlatıcı uygulamalarının bildirdiği hassas izinlere bakar; virüs taraması değildir.",
                        color = Color(0xFFAEB6CA),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_SECURITY_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    ) {
                        Icon(Icons.Default.Security, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Android güvenlik ayarları")
                    }
                }
            }
        }
    }
}

@Composable
internal fun PinScreen(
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
