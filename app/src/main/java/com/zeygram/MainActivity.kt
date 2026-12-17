package com.zeygram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeygram.data.sampleProjects

private val Purple = Color(0xFF7650C8)
private val Pink = Color(0xFFFF78B7)
private val Ink = Color(0xFF211A2B)
private val Muted = Color(0xFF82798D)
private val Canvas = Color(0xFFFFFAFF)
private val Lilac = Color(0xFFF1EAFE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ZeygramApp() }
    }
}

@Composable
fun ZeygramApp() {
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf("Beranda", "Chat", "Komunitas", "Project", "Profil")
    val icons = listOf(Icons.Default.Home, Icons.Default.ChatBubble, Icons.Default.Groups, Icons.Default.Favorite, Icons.Default.Person)
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = Pink, background = Canvas, surface = Color.White)) {
        Scaffold(
            containerColor = Canvas,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Lilac)
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> HomeScreen(Modifier.padding(padding), onOpen = { selected = it })
                1 -> ChatScreen(Modifier.padding(padding))
                2 -> CommunityScreen(Modifier.padding(padding))
                3 -> ProjectsScreen(Modifier.padding(padding))
                else -> ProfileScreen(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun BrandHeader(title: String, subtitle: String, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("ZEYGRAM", color = Purple, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 3.sp)
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        if (action != null) action()
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onOpen: (Int) -> Unit) {
    LazyColumn(modifier.fillMaxSize()) {
        item {
            BrandHeader("Halo, Fan! 💜", "Satu tempat untuk berbagi cerita dan dukungan.") {
                Surface(shape = CircleShape, color = Lilac, modifier = Modifier.size(42.dp)) {
                    IconButton(onClick = { onOpen(4) }) { Icon(Icons.Default.NotificationsNone, "Notifikasi", tint = Purple) }
                }
            }
        }
        item {
            Column(
                Modifier.padding(horizontal = 18.dp).fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF43256F), Purple, Color(0xFFB96FCB), Pink)), RoundedCornerShape(24.dp))
                    .padding(22.dp)
            ) {
                Text("WELCOME TO YOUR FAN UNIVERSE", color = Color.White.copy(alpha = .85f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(9.dp))
                Text("Connect. Share. Support.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("Ruang komunitas fan-made untuk saling terhubung.", color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onOpen(2) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple)) {
                    Text("Jelajahi komunitas", fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowForward, null, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                }
            }
        }
        item { SectionHeading("Jelajahi ZEYGRAM", "Pilih ruang yang ingin kamu kunjungi") }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                FeatureTile("Chat", Icons.Default.Chat, Modifier.weight(1f)) { onOpen(1) }
                FeatureTile("Komunitas", Icons.Default.Groups, Modifier.weight(1f)) { onOpen(2) }
                FeatureTile("Fan Project", Icons.Default.Favorite, Modifier.weight(1f)) { onOpen(3) }
            }
        }
        item { SectionHeading("Sorotan komunitas", "Inspirasi aktivitas para fans") }
        item { FeedCard("🎂", "Birthday Project", "Ruang ide untuk merayakan momen spesial member.", "FAN PROJECT") }
        item { FeedCard("🎤", "Theater Buddies", "Temukan teman diskusi dan berbagi pengalaman theater.", "COMMUNITY") }
        item { FeedCard("🎨", "Creative Fans", "Pamerkan desain, fan art, edit, dan karya kreatif.", "CREATIVE") }
        item { Text("ZEYGRAM adalah proyek fan-made independen dan bukan aplikasi resmi JKT48.", Modifier.padding(20.dp), color = Muted, fontSize = 10.sp) }
    }
}

@Composable
private fun ChatScreen(modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    var activeChat by remember { mutableStateOf<String?>(null) }
    val chats = listOf(
        Triple("General Wota", "Diskusi santai seputar fandom.", "GW"),
        Triple("Theater Buddies", "Berbagi pengalaman theater.", "TB"),
        Triple("Creative Fans", "Desain, fan art, dan karya.", "CF"),
        Triple("Oshi Circle", "Ngobrol bareng sesama fans.", "OC")
    )
    val messages = remember(activeChat) {
        mutableStateListOf(
            "Selamat datang di ruang obrolan demo! 💜",
            "Jaga diskusi tetap ramah dan saling menghargai."
        )
    }
    var draft by remember { mutableStateOf("") }

    Column(modifier.fillMaxSize()) {
        if (activeChat == null) {
            BrandHeader("Pesan", "Percakapan dan ruang obrolan fans.")
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                placeholder = { Text("Cari percakapan") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true, shape = RoundedCornerShape(16.dp)
            )
            LazyColumn(contentPadding = PaddingValues(vertical = 10.dp)) {
                items(chats.filter { it.first.contains(query, ignoreCase = true) }) { chat ->
                    Row(
                        Modifier.fillMaxWidth().clickable { activeChat = chat.first }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(48.dp).background(Lilac, CircleShape), contentAlignment = Alignment.Center) {
                            Text(chat.third, color = Purple, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(chat.first, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(chat.second, color = Muted, fontSize = 12.sp, maxLines = 1)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Muted)
                    }
                    HorizontalDivider(color = Color(0xFFF0ECF4), modifier = Modifier.padding(start = 78.dp))
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { activeChat = null }) { Icon(Icons.Default.ArrowBack, "Kembali") }
                Column {
                    Text(activeChat ?: "", color = Ink, fontWeight = FontWeight.Bold)
                    Text("Ruang obrolan demo", color = Muted, fontSize = 11.sp)
                }
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Surface(color = Lilac, shape = RoundedCornerShape(16.dp)) {
                            Text(message, Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = Ink, fontSize = 13.sp)
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft, onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Tulis pesan...") },
                    shape = RoundedCornerShape(24.dp), maxLines = 3
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            messages.add(draft.trim())
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank()
                ) { Icon(Icons.Default.Send, "Kirim", tint = Purple) }
            }
            Text("Pesan hanya tersimpan sementara di layar ini; belum dikirim ke pengguna lain.", Modifier.padding(horizontal = 16.dp, vertical = 4.dp), color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CommunityScreen(modifier: Modifier = Modifier) {
    val groups = listOf(
        Triple("General Wota", "Diskusi santai seputar JKT48 dan fandom.", "💬"),
        Triple("Oshi Circle", "Berkumpul dengan fans yang punya oshi sama.", "💜"),
        Triple("Theater Buddies", "Cari teman nonton dan berbagi tips theater.", "🎭"),
        Triple("Creative Fans", "Desain, fotografi, fan art, dan karya fans.", "🎨"),
        Triple("Fan Project Team", "Kolaborasi ide project komunitas.", "🎀")
    )
    val joined = remember { mutableStateListOf<String>() }
    LazyColumn(modifier.fillMaxSize()) {
        item { BrandHeader("Komunitas", "Temukan circle dan teman seperjuangan.") }
        item {
            Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Lilac)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Temukan circle-mu ✨", color = Purple, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Pilih komunitas untuk menandainya sebagai favoritmu di demo ini.", color = Ink, fontSize = 12.sp)
                    Text("${joined.size} komunitas dipilih", color = Purple, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                }
            }
        }
        items(groups) { group ->
            val isJoined = group.first in joined
            Card(Modifier.padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(group.third, fontSize = 25.sp)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(group.first, color = Ink, fontWeight = FontWeight.Bold)
                        Text(group.second, color = Muted, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { if (isJoined) joined.remove(group.first) else joined.add(group.first) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(if (isJoined) "Dipilih ✓" else "Pilih", fontSize = 11.sp)
                    }
                }
            }
        }
        item { Text("Pilihan komunitas hanya tersimpan sementara dalam demo aplikasi. Belum ada server atau anggota sungguhan.", Modifier.padding(20.dp), color = Muted, fontSize = 10.sp) }
    }
}

@Composable
private fun ProjectsScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize()) {
        item { BrandHeader("Fan Projects", "Ide dan kolaborasi dari komunitas.") }
        item {
            Text("Seluruh data di bawah hanya ilustrasi, bukan penggalangan dana aktif.",
                Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = Muted, fontSize = 11.sp)
        }
        items(sampleProjects.size) { index ->
            val project = sampleProjects[index]
            Card(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(project.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(project.description, color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(progress = { project.progress }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Purple, trackColor = Lilac)
                    Spacer(Modifier.height(6.dp))
                    Text(project.label, color = Muted, fontSize = 10.sp)
                }
            }
        }
        item {
            OutlinedButton(onClick = { }, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
                Icon(Icons.Default.Add, null)
                Text("Usulkan fan project", modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier = Modifier) {
    var notifications by remember { mutableStateOf(true) }
    var darkMode by remember { mutableStateOf(false) }
    LazyColumn(modifier.fillMaxSize()) {
        item { BrandHeader("Profil", "Identitas dan pengaturan akunmu.") }
        item {
            Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(62.dp).background(Lilac, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = Purple, modifier = Modifier.size(34.dp))
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Wota Baru", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("@zeygram_user", color = Muted, fontSize = 12.sp)
                        Text("Profil demo · belum terhubung akun", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
        item { SectionHeading("Pengaturan", "Preferensi aplikasi") }
        item {
            SettingRow("Notifikasi", "Pengingat dan kabar komunitas", notifications) { notifications = it }
            SettingRow("Mode gelap", "Preferensi tampilan (demo)", darkMode) { darkMode = it }
        }
        item {
            Text("Tentang ZEYGRAM", Modifier.padding(start = 20.dp, top = 22.dp, bottom = 6.dp), color = Ink, fontWeight = FontWeight.Bold)
            Text("ZEYGRAM adalah proyek komunitas fan-made yang independen. Tidak berafiliasi dengan JKT48 atau manajemennya.", Modifier.padding(horizontal = 20.dp), color = Muted, fontSize = 11.sp)
            Text("Versi 1.0.0 · UI prototype", Modifier.padding(20.dp), color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChecked(!checked) }.padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(Modifier.padding(start = 20.dp, top = 22.dp, bottom = 12.dp)) {
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun FeedCard(emoji: String, title: String, description: String, category: String) {
    Card(Modifier.padding(horizontal = 18.dp, vertical = 5.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(Lilac, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 23.sp)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(category, color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun FeatureTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(7.dp))
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
        }
    }
}
