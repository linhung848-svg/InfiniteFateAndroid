package com.infinitefate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Night = Color(0xFF101321)
private val Panel = Color(0xFF1B2033)
private val Accent = Color(0xFFB7C8FF)
private val TextMain = Color(0xFFE7EBFF)
private val TextMuted = Color(0xFFAAB3CC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InfiniteFateApp() }
    }
}

enum class Page(val label: String) {
    HOME("首頁"), STORY("故事"), FEMALE("女角圖鑑"), WORLD("世界"), SAVES("存檔")
}

@Composable
fun InfiniteFateApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var action by remember { mutableStateOf("") }
    var story by remember { mutableStateOf("命運尚未開始。建立篇章後，GPT 將依照你的選擇即時創作故事。") }
    var loading by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("原型模式：尚未設定 GPT 伺服器。") }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Accent,
        onBackground = TextMain, onSurface = TextMain
    )) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    Page.entries.forEach { p ->
                        NavigationBarItem(
                            selected = page == p,
                            onClick = { page = p },
                            icon = {
                                Icon(
                                    when (p) {
                                        Page.HOME -> Icons.Default.Home
                                        Page.STORY -> Icons.Default.MenuBook
                                        Page.FEMALE -> Icons.Default.Favorite
                                        Page.WORLD -> Icons.Default.Public
                                        Page.SAVES -> Icons.Default.Save
                                    }, contentDescription = p.label
                                )
                            },
                            label = { Text(p.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TYPE-MOON", color = Accent, fontSize = 11.sp, letterSpacing = 3.sp)
                        Text("無限命運", color = TextMain, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                    AssistChip(onClick = { notice = "Ultimate 2.0｜互動小說優先" }, label = { Text("Prototype 0.1") })
                }
                Spacer(Modifier.height(16.dp))
                when (page) {
                    Page.HOME -> HomePage(onStart = { page = Page.STORY; story = "新篇章已建立。請輸入主角設定或希望的故事起點。" }, onOpenStory = { page = Page.STORY })
                    Page.STORY -> {
                        Text("故事閱讀", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(story, color = TextMain, lineHeight = 25.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("GPT 即時創作：待連接安全後端", color = Accent, fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = action, onValueChange = { action = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("你的行動／對話／選擇") },
                            minLines = 3
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (action.isNotBlank()) {
                                    story += "\n\n你的行動：$action\n\n（原型提示）正式版本將把行動送往 GPT 故事引擎，並回傳正文與下一輪選項。"
                                    action = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (loading) "生成中…" else "提交行動") }
                    }
                    Page.FEMALE -> FemaleGallery()
                    Page.WORLD -> WorldPage()
                    Page.SAVES -> SavesPage()
                }
                Spacer(Modifier.height(10.dp))
                Text(notice, color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun HomePage(onStart: () -> Unit, onOpenStory: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF252D4A)), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("YOUR DESTINY BEGINS HERE", color = Accent, fontSize = 10.sp, letterSpacing = 2.sp)
                    Text("無限命運", color = TextMain, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("每一次選擇，都可能改寫世界的歷史。", color = TextMuted)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("建立新篇章") }
                    OutlinedButton(onClick = onOpenStory, modifier = Modifier.fillMaxWidth()) { Text("繼續故事") }
                }
            }
        }
        item { InfoCard("核心原則", "小說敘事優先；NPC 有自主目標與行動；原作時間線是參考而非固定劇本。") }
        item { InfoCard("結局小說化導出", "故事完結後進行多輪整理：劇情與設定校對、章節重組、小說潤稿、最終校對，再匯出 TXT／Markdown。") }
    }
}

@Composable
fun FemaleGallery() {
    val names = listOf("久遠寺有珠", "蒼崎青子", "蒼崎橙子", "遠坂凜", "間桐櫻", "Saber（阿爾托莉雅）")
    Column {
        Text("命運邂逅・女性角色圖鑑", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("只收錄主角實際接觸過的女性角色；解鎖不代表好感度提升。", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("圖鑑尚未解鎖角色", color = Accent, fontWeight = FontWeight.Bold)
                        Text("下方名稱僅作原型資料展示。正式故事中，必須實際相遇後才會解鎖角色卡與專屬立繪。", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
            items(names) { name ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = TextMuted)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(name, color = TextMain, fontWeight = FontWeight.SemiBold)
                            Text("未相遇｜未解鎖", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorldPage() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("世界資料庫", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        InfoCard("世界時間線", "記錄原作事件、玩家造成的分歧、歷史改變與因果。")
        InfoCard("魔術世界", "時鐘塔、十二君主、魔術基盤、根源、阿爾比恩及各類神秘學設定。")
        InfoCard("NPC 動態", "追蹤重要人物的目標、行程、情報來源與自主計畫。")
        InfoCard("人物關係", "信任、好感、戒心、尊重、敵意與共同經歷；不顯示未被主角得知的秘密。")
    }
}

@Composable
fun SavesPage() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("存檔與小說導出", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        InfoCard("長期章節存檔", "保存主角狀態、人物關係、NPC 記憶、世界時間線、物品、伏筆與未完成事件。")
        InfoCard("跨對話延續", "每章結束產生完整存檔，可複製或匯入新對話。")
        InfoCard("結局後整理", "四階段：連續性與因果校對 → 章節與場景重組 → 網路小說潤稿 → 最終一致性校對。")
        InfoCard("導出格式", "TXT、Markdown；後續可擴充 EPUB。")
        Text("目前為介面原型，存檔與檔案匯出尚待接上本機資料層。", color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = Accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(body, color = TextMuted, lineHeight = 21.sp, fontSize = 13.sp)
        }
    }
}
