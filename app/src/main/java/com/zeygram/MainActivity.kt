package com.zeygram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = Pink, background = Color(0xFFFFFAFF))) {
        Scaffold(
            containerColor = Color(0xFFFFFAFF),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> SimpleScreen("Pesan", "Ruang chat penggemar akan hadir di sini.", Icons.Default.ChatBubble, Modifier.padding(padding))
                2 -> SimpleScreen("Komunitas", "Temukan teman sesama fans dan ruang diskusi.", Icons.Default.Groups, Modifier.padding(padding))
                3 -> ProjectsScreen(Modifier.padding(padding))
                else -> SimpleScreen("Profil", "Kelola profil dan preferensi akun ZEYGRAM.", Icons.Default.Person, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text("ZEYGRAM", color = Purple, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, letterSpacing = 3.sp)
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 27.sp)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize()) {
        item { Header("Halo, Fan! 💜", "Satu tempat untuk berbagi cerita dan dukungan.") }
        item {
            Column(Modifier.padding(horizontal = 18.dp).fillMaxWidth()
                .background(Brush.linearGradient(listOf(Purple, Color(0xFFAD69C9), Pink)), RoundedCornerShape(24.dp))
                .padding(22.dp)) {
                Text("WELCOME TO ZEYGRAM", color = Color.White.copy(alpha = .85f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("Connect. Share. Support.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("Ruang komunitas fan-made untuk saling terhubung.", color = Color.White, fontSize = 13.sp)
            }
        }
        item { SectionTitle("Jelajahi ZEYGRAM") }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("Chat Fans", Icons.Default.Chat, Modifier.weight(1f))
                FeatureTile("Komunitas", Icons.Default.Groups, Modifier.weight(1f))
                FeatureTile("Fan Project", Icons.Default.Favorite, Modifier.weight(1f))
            }
        }
        item { SectionTitle("Dari komunitas") }
        item {
            Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("✨ Ruang untuk semua fans", fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(5.dp))
                    Text("Bagikan karya, diskusikan momen favorit, dan dukung proyek komunitas dengan positif.", color = Muted, fontSize = 13.sp)
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun ProjectsScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize()) {
        item { Header("Fan Projects", "Ide dan kolaborasi dari komunitas.") }
        item {
            Text("Catatan: seluruh data di bawah hanya contoh ilustratif, bukan penggalangan dana aktif.",
                Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = Muted, fontSize = 12.sp)
        }
        items(sampleProjects.size) { index ->
            val project = sampleProjects[index]
            Card(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(project.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(project.description, color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(progress = { project.progress }, modifier = Modifier.fillMaxWidth(), color = Purple, trackColor = Color(0xFFEDE6F7))
                    Spacer(Modifier.height(6.dp))
                    Text(project.label, color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun SimpleScreen(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(14.dp))
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Spacer(Modifier.height(6.dp))
        Text(description, color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        AssistChip(onClick = {}, label = { Text("Segera hadir") })
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, Modifier.padding(start = 20.dp, top = 22.dp, bottom = 12.dp), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
}

@Composable
private fun FeatureTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(7.dp))
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
    }
}
