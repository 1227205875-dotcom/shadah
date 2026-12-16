package com.dclass.review

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val ink = Color(0xFF17212B)
private val muted = Color(0xFF718096)
private val pageBg = Color(0xFFF3F5F7)
private val accent = Color(0xFF2868C7)
private val red = Color(0xFFD94B4B)
private val green = Color(0xFF159B75)
private val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE

data class StockLog(
    val name: String = "",
    val code: String = "",
    val dType: String = "待分类",
    val trend: String = "",
    val volume: String = "",
    val amount: String = "",
    val turnover: String = "",
    val judgment: String = "",
    val nextPlan: String = "",
    val photos: List<String> = emptyList()
)

data class DayLog(
    val mood: String = "",
    val indexChange: String = "",
    val turnoverAmount: String = "",
    val advances: String = "",
    val declines: String = "",
    val limitUp: String = "",
    val limitDown: String = "",
    val marketNote: String = "",
    val strongBoards: String = "",
    val weakBoards: String = "",
    val daySummary: String = "",
    val stocks: List<StockLog> = emptyList(),
    val marketPhotos: List<String> = emptyList(),
    val savedAt: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DClassApp() }
    }
}

private fun loadLog(context: Context, date: String): DayLog {
    val raw = context.getSharedPreferences("dclass_daily", Context.MODE_PRIVATE).getString("day_$date", null)
        ?: return DayLog()
    return runCatching {
        val o = JSONObject(raw)
        val stocksJson = o.optJSONArray("stocks") ?: JSONArray()
        val stocks = (0 until stocksJson.length()).map { i ->
            val s = stocksJson.getJSONObject(i)
            StockLog(s.optString("name"), s.optString("code"), s.optString("dType", "待分类"),
                s.optString("trend"), s.optString("volume"), s.optString("amount"),
                s.optString("turnover"), s.optString("judgment"), s.optString("nextPlan"),
                (s.optJSONArray("photos") ?: JSONArray()).let { a -> (0 until a.length()).map { a.getString(it) } })
        }
        val marketPhotosJson = o.optJSONArray("marketPhotos") ?: o.optJSONArray("photos") ?: JSONArray()
        val marketPhotos = (0 until marketPhotosJson.length()).map { marketPhotosJson.getString(it) }
        DayLog(o.optString("mood"), o.optString("indexChange"), o.optString("turnoverAmount"),
            o.optString("advances"), o.optString("declines"), o.optString("limitUp"),
            o.optString("limitDown"), o.optString("marketNote"), o.optString("strongBoards"),
            o.optString("weakBoards"), o.optString("daySummary"), stocks, marketPhotos, o.optString("savedAt"))
    }.getOrDefault(DayLog())
}

private fun saveLog(context: Context, date: String, log: DayLog) {
    val prefs = context.getSharedPreferences("dclass_daily", Context.MODE_PRIVATE)
    val previous = prefs.getString("day_$date", null)
    if (previous != null) prefs.edit().putString("revision_${date}_${System.currentTimeMillis()}", previous).apply()
    val o = JSONObject()
    o.put("mood", log.mood); o.put("indexChange", log.indexChange)
    o.put("turnoverAmount", log.turnoverAmount); o.put("advances", log.advances)
    o.put("declines", log.declines); o.put("limitUp", log.limitUp); o.put("limitDown", log.limitDown)
    o.put("marketNote", log.marketNote); o.put("strongBoards", log.strongBoards)
    o.put("weakBoards", log.weakBoards); o.put("daySummary", log.daySummary)
    o.put("savedAt", java.time.LocalDateTime.now().toString())
    val stocks = JSONArray()
    log.stocks.forEach { s ->
        stocks.put(JSONObject().put("name", s.name).put("code", s.code).put("dType", s.dType)
            .put("trend", s.trend).put("volume", s.volume).put("amount", s.amount)
            .put("turnover", s.turnover).put("judgment", s.judgment).put("nextPlan", s.nextPlan)
            .put("photos", JSONArray().also { a -> s.photos.forEach { a.put(it) } }))
    }
    val marketPhotos = JSONArray()
    log.marketPhotos.forEach { marketPhotos.put(it) }
    o.put("stocks", stocks); o.put("marketPhotos", marketPhotos)
    prefs.edit().putString("day_$date", o.toString()).apply()
}

@Composable
private fun DClassApp() {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(LocalDate.now().format(dateFmt)) }
    var mood by remember { mutableStateOf("") }
    var indexChange by remember { mutableStateOf("") }
    var turnoverAmount by remember { mutableStateOf("") }
    var advances by remember { mutableStateOf("") }
    var declines by remember { mutableStateOf("") }
    var limitUp by remember { mutableStateOf("") }
    var limitDown by remember { mutableStateOf("") }
    var marketNote by remember { mutableStateOf("") }
    var strongBoards by remember { mutableStateOf("") }
    var weakBoards by remember { mutableStateOf("") }
    var daySummary by remember { mutableStateOf("") }
    val stocks = remember { mutableStateListOf<StockLog>() }
    val marketPhotos = remember { mutableStateListOf<String>() }
    var saveMessage by remember { mutableStateOf("") }

    fun applyLog(log: DayLog) {
        mood = log.mood; indexChange = log.indexChange; turnoverAmount = log.turnoverAmount
        advances = log.advances; declines = log.declines; limitUp = log.limitUp
        limitDown = log.limitDown; marketNote = log.marketNote; strongBoards = log.strongBoards
        weakBoards = log.weakBoards; daySummary = log.daySummary
        stocks.clear(); stocks.addAll(log.stocks)
        marketPhotos.clear(); marketPhotos.addAll(log.marketPhotos)
    }
    LaunchedEffect(selectedDate) { applyLog(loadLog(context, selectedDate)); saveMessage = "" }

    var stockPhotoTarget by remember { mutableIntStateOf(-1) }
    val marketPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        uris.forEach { uri ->
            runCatching {
                val dir = File(context.filesDir, "daily_photos").apply { mkdirs() }
                val file = File(dir, "${selectedDate}_market_${System.currentTimeMillis()}_${marketPhotos.size}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                if (file.exists() && file.length() > 0) marketPhotos.add(file.absolutePath)
            }
        }
    }
    val stockPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        val target = stockPhotoTarget
        if (target in stocks.indices) uris.forEach { uri ->
            runCatching {
                val dir = File(context.filesDir, "daily_photos").apply { mkdirs() }
                val file = File(dir, "${selectedDate}_stock_${target}_${System.currentTimeMillis()}_${stocks[target].photos.size}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                if (file.exists() && file.length() > 0) stocks[target] = stocks[target].copy(photos = stocks[target].photos + file.absolutePath)
            }
        }
        stockPhotoTarget = -1
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = accent, background = pageBg)) {
        Scaffold(containerColor = pageBg, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("每日复盘", "个股追踪", "历史记录", "使用说明").forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i },
                        icon = { Text(listOf("▤", "↗", "◷", "ⓘ")[i], fontSize = 18.sp) },
                        label = { Text(label, fontSize = 11.sp) })
                }
            }
        }) { padding ->
            when (tab) {
                0 -> DailyPage(
                    Modifier.padding(padding), selectedDate, { selectedDate = it },
                    mood, { mood = it }, indexChange, { indexChange = it },
                    turnoverAmount, { turnoverAmount = it }, advances, { advances = it },
                    declines, { declines = it }, limitUp, { limitUp = it }, limitDown, { limitDown = it },
                    marketNote, { marketNote = it }, strongBoards, { strongBoards = it },
                    weakBoards, { weakBoards = it }, stocks, marketPhotos, daySummary, { daySummary = it },
                    { stocks.add(StockLog()) }, { i -> if (i in stocks.indices) stocks.removeAt(i) },
                    { i, s -> if (i in stocks.indices) stocks[i] = s },
                    { marketPhotoPicker.launch("image/*") },
                    { index -> if (index in stocks.indices) { stockPhotoTarget = index; stockPhotoPicker.launch("image/*") } },
                    {
                        saveLog(context, selectedDate, DayLog(mood, indexChange, turnoverAmount, advances,
                            declines, limitUp, limitDown, marketNote, strongBoards, weakBoards, daySummary,
                            stocks.toList(), marketPhotos.toList()))
                        saveMessage = "已保存至本机 · ${java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))}"
                    }, saveMessage
                )
                1 -> StockTrackPage(Modifier.padding(padding), context)
                2 -> HistoryPage(Modifier.padding(padding), context) { date -> selectedDate = date; tab = 0 }
                else -> HelpPage(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun DailyPage(
    modifier: Modifier, date: String, setDate: (String) -> Unit,
    mood: String, setMood: (String) -> Unit,
    indexChange: String, setIndexChange: (String) -> Unit,
    turnoverAmount: String, setTurnoverAmount: (String) -> Unit,
    advances: String, setAdvances: (String) -> Unit,
    declines: String, setDeclines: (String) -> Unit,
    limitUp: String, setLimitUp: (String) -> Unit,
    limitDown: String, setLimitDown: (String) -> Unit,
    marketNote: String, setMarketNote: (String) -> Unit,
    strongBoards: String, setStrongBoards: (String) -> Unit,
    weakBoards: String, setWeakBoards: (String) -> Unit,
    stocks: List<StockLog>, marketPhotos: List<String>, daySummary: String, setDaySummary: (String) -> Unit,
    addStock: () -> Unit, removeStock: (Int) -> Unit, updateStock: (Int, StockLog) -> Unit,
    addMarketPhotos: () -> Unit, addStockPhotos: (Int) -> Unit, save: () -> Unit, saveMessage: String
) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 16.dp)) {
                Text("D类每日复盘", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ink)
                Text("一天一页 · 市场、板块、个股、量价与截图", fontSize = 12.sp, color = muted)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { runCatching { setDate(LocalDate.parse(date).minusDays(1).format(dateFmt)) } }) { Text("‹") }
                    Text(date, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { runCatching { setDate(LocalDate.parse(date).plusDays(1).format(dateFmt)) } }) { Text("›") }
                    TextButton(onClick = { setDate(LocalDate.now().format(dateFmt)) }) { Text("今天") }
                }
            }
        }
        item {
            SectionCard("01  大盘温度", "记录当日市场整体状态") {
                Text("市场状态", color = muted, fontSize = 12.sp)
                FlowRowCompat {
                    listOf("冰点", "偏冷", "震荡", "偏热", "亢奋").forEach { label ->
                        FilterChip(selected = mood == label, onClick = { setMood(label) }, label = { Text(label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("主要指数涨跌幅", indexChange, setIndexChange, Modifier.weight(1f), "如 +0.8%")
                    Field("两市成交额", turnoverAmount, setTurnoverAmount, Modifier.weight(1f), "亿元")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("上涨家数", advances, setAdvances, Modifier.weight(1f))
                    Field("下跌家数", declines, setDeclines, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("涨停家数", limitUp, setLimitUp, Modifier.weight(1f))
                    Field("跌停家数", limitDown, setLimitDown, Modifier.weight(1f))
                }
                Field("市场温度补充判断", marketNote, setMarketNote, Modifier.fillMaxWidth(), "例如：缩量反弹、普涨但持续性一般……", 3)
                Divider(Modifier.padding(vertical = 8.dp))
                Text("大盘走势截图", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ink)
                Text("指数分时、上证/深证走势、市场全景等集中放在这里", fontSize = 11.sp, color = muted)
                OutlinedButton(onClick = addMarketPhotos, modifier = Modifier.fillMaxWidth()) { Text("+ 上传大盘截图") }
                PhotoGallery(marketPhotos, "暂未上传大盘截图")
            }
        }
        item {
            SectionCard("02  大涨与大跌板块", "强弱板块分别记录，建议按排名填写") {
                Field("大涨板块 TOP5", strongBoards, setStrongBoards, Modifier.fillMaxWidth(),
                    "板块｜涨幅｜涨停数｜领涨股｜持续性", 5)
                Field("大跌板块 TOP5", weakBoards, setWeakBoards, Modifier.fillMaxWidth(),
                    "板块｜跌幅｜领跌股｜下跌原因", 5)
            }
        }
        item {
            SectionCard("03  当日 D 类个股与量价", "一天可添加多只股票；每只股票单独记录") {
                stocks.forEachIndexed { index, stock ->
                    StockEditor(index, stock, { updateStock(index, it) }, { removeStock(index) }, { addStockPhotos(index) })
                }
                OutlinedButton(onClick = addStock, modifier = Modifier.fillMaxWidth()) {
                    Text("+ 添加一只 D 类股票")
                }
            }
        }
        item {
            SectionCard("05  当日总结与次日计划", "保留当时的原始判断，后续复核不覆盖") {
                Field("今日核心判断 / 经验总结", daySummary, setDaySummary, Modifier.fillMaxWidth(),
                    "今天市场给了什么信号？D类走势有哪些变化？哪些判断需要后续验证？", 5)
            }
        }
        item {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Button(onClick = save, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("保存当天复盘", fontSize = 16.sp) }
                if (saveMessage.isNotBlank()) Text(saveMessage, color = green, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                Text("记录保存在本机。当前版本不自动获取行情；市场数据与个股量价由你手动填写。", color = muted,
                    fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockEditor(index: Int, stock: StockLog, update: (StockLog) -> Unit, remove: () -> Unit, addPhotos: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).background(pageBg, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("股票 ${index + 1}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = remove) { Text("删除", color = red) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Field("股票名称", stock.name, { update(stock.copy(name = it)) }, Modifier.weight(1f))
            Field("代码", stock.code, { update(stock.copy(code = it)) }, Modifier.weight(1f))
        }
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(stock.dType, {}, readOnly = true, label = { Text("D类分类") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf("D1 突发异动", "D2 双底反转", "D3 下降楔形", "D4 底部横盘突破", "D5 涨停后量价跟踪", "待分类").forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { update(stock.copy(dType = it)); expanded = false })
                }
            }
        }
        Field("当日走势 / 形态变化", stock.trend, { update(stock.copy(trend = it)) }, Modifier.fillMaxWidth(), "如放量突破、缩量回踩、放量滞涨")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Field("成交量变化", stock.volume, { update(stock.copy(volume = it)) }, Modifier.weight(1f), "如较5日均量1.6倍")
            Field("成交额", stock.amount, { update(stock.copy(amount = it)) }, Modifier.weight(1f), "亿元")
        }
        Field("换手率 / 变化", stock.turnover, { update(stock.copy(turnover = it)) }, Modifier.fillMaxWidth(), "如 5.2%，较均值上升")
        Field("个人判断与风险", stock.judgment, { update(stock.copy(judgment = it)) }, Modifier.fillMaxWidth(), "有利因素、风险、关键支撑压力位", 3)
        Field("下一交易日观察", stock.nextPlan, { update(stock.copy(nextPlan = it)) }, Modifier.fillMaxWidth(), "需要验证什么？什么情况代表形态失效？", 2)
        Divider(Modifier.padding(vertical = 8.dp))
        Text("这只股票的走势截图", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ink)
        Text("日K、分时、成交量等图片只归档在这只股票下面", fontSize = 11.sp, color = muted)
        OutlinedButton(onClick = addPhotos, modifier = Modifier.fillMaxWidth()) { Text("+ 上传本股截图") }
        PhotoGallery(stock.photos, "暂未上传该股截图")
    }
}

@Composable
private fun PhotoGallery(paths: List<String>, emptyText: String) {
    if (paths.isEmpty()) {
        Text(emptyText, color = muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 6.dp))
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            paths.chunked(2).forEach { rowPaths ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rowPaths.forEach { path ->
                        val file = File(path)
                        val bitmap = remember(path) { if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null }
                        Column(Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)).padding(4.dp)) {
                            if (bitmap != null) Image(bitmap, null, Modifier.fillMaxWidth().height(112.dp))
                            Text(file.name, fontSize = 9.sp, color = muted, maxLines = 1)
                        }
                    }
                    if (rowPaths.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Field(label: String, value: String, onValue: (String) -> Unit,
                  modifier: Modifier = Modifier, hint: String = "", lines: Int = 1) {
    OutlinedTextField(value, onValue, modifier = modifier.padding(vertical = 4.dp),
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { if (hint.isNotBlank()) Text(hint, fontSize = 11.sp) },
        minLines = lines, maxLines = if (lines == 1) 1 else lines + 2)
}

@Composable
private fun SectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .background(Color.White, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ink)
        Text(subtitle, color = muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp, bottom = 8.dp))
        content()
    }
}

@Composable
private fun FlowRowCompat(content: @Composable RowScope.() -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), content = content)
}

@Composable
private fun HistoryPage(modifier: Modifier, context: Context, open: (String) -> Unit) {
    val dates = remember {
        context.getSharedPreferences("dclass_daily", Context.MODE_PRIVATE).all.keys
            .filter { it.startsWith("day_") }.map { it.removePrefix("day_") }.sortedDescending()
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Color.White).padding(18.dp)) {
                Text("历史复盘", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ink)
                Text("按日期回看当天完整记录，不做跨市场环境关联统计。", fontSize = 12.sp, color = muted)
            }
        }
        if (dates.isEmpty()) item {
            SectionCard("还没有历史记录", "保存每日复盘后，这里会自动形成日期档案") {
                Text("先到「每日复盘」填写并保存当天内容。", color = muted, fontSize = 13.sp)
            }
        }
        itemsIndexed(dates) { _, date ->
            val log = remember(date) { loadLog(context, date) }
            Card(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(14.dp)) {
                    Text(date, fontWeight = FontWeight.Bold)
                    Text("市场：${log.mood.ifBlank { "未填写" }} · D类股票：${log.stocks.size}只 · 大盘截图：${log.marketPhotos.size}张 · 个股截图：${log.stocks.sumOf { it.photos.size }}张",
                        color = muted, fontSize = 12.sp)
                    TextButton(onClick = { open(date) }) { Text("打开当天记录") }
                }
            }
        }
    }
}

@Composable
private fun StockTrackPage(modifier: Modifier, context: Context) {
    val allRecords = remember {
        context.getSharedPreferences("dclass_daily", Context.MODE_PRIVATE).all.keys
            .filter { it.startsWith("day_") }
            .map { it.removePrefix("day_") }
            .sorted()
            .flatMap { date -> loadLog(context, date).stocks.map { stock -> date to stock } }
            .filter { (_, stock) -> stock.code.isNotBlank() || stock.name.isNotBlank() }
    }
    val grouped = remember(allRecords) {
        allRecords.groupBy { (_, stock) -> stock.code.trim().ifBlank { stock.name.trim() }.uppercase() }
            .toList().sortedByDescending { (_, records) -> records.maxOfOrNull { it.first } ?: "" }
    }
    var selectedKey by remember { mutableStateOf<String?>(null) }
    val selected = grouped.firstOrNull { it.first == selectedKey }

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Color.White).padding(18.dp)) {
                Text("个股追踪总览", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ink)
                Text("按股票代码串联不同交易日的记录，观察形态与量价演变", fontSize = 12.sp, color = muted)
            }
        }
        if (selected == null) {
            item {
                SectionCard("持续追踪的个股", "同一只股票跨日期自动归并；优先按代码识别") {
                    Text("共追踪 ${grouped.size} 只 · 共 ${allRecords.size} 条日记录", color = muted, fontSize = 12.sp)
                }
            }
            if (grouped.isEmpty()) item {
                SectionCard("暂时没有可追踪的个股", "保存每日复盘并填写股票名称或代码后，这里会自动汇总") {
                    Text("建议每天使用一致的股票代码，避免同一只股票被重复归档。", color = muted, fontSize = 12.sp)
                }
            }
            itemsIndexed(grouped) { _, entry ->
                val (key, records) = entry
                val latest = records.maxByOrNull { it.first }
                Card(onClick = { selectedKey = key },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(latest?.second?.name?.ifBlank { "未命名个股" } ?: "未命名个股",
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ink)
                                Text("${latest?.second?.code?.ifBlank { "无代码" } ?: "无代码"} · ${latest?.second?.dType ?: "待分类"}",
                                    color = muted, fontSize = 11.sp)
                            }
                            Text("${records.size} 次记录", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("最近记录：${latest?.first ?: "--"}", color = muted, fontSize = 11.sp)
                        Text("最新走势：${latest?.second?.trend?.ifBlank { "尚未填写" } ?: "尚未填写"}",
                            color = ink, fontSize = 12.sp, maxLines = 2)
                        Text("点击查看完整追踪时间线  ›", color = accent, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        } else {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                    TextButton(onClick = { selectedKey = null }) { Text("‹ 返回个股列表") }
                    Text(selected.second.lastOrNull()?.second?.name?.ifBlank { "个股详情" } ?: "个股详情",
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ink)
                    Text("代码：${selected.second.lastOrNull()?.second?.code ?: selected.first} · 历史记录：${selected.second.size} 次",
                        color = muted, fontSize = 12.sp)
                }
            }
            itemsIndexed(selected.second.sortedByDescending { it.first }) { _, record ->
                val (date, stock) = record
                SectionCard(date, "${stock.dType} · 当日个股跟踪") {
                    Text("走势 / 形态变化", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = muted)
                    Text(stock.trend.ifBlank { "未填写" }, color = ink, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("成交量：${stock.volume.ifBlank { "未填写" }}", color = ink, fontSize = 12.sp)
                            Text("成交额：${stock.amount.ifBlank { "未填写" }}", color = ink, fontSize = 12.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("换手率：${stock.turnover.ifBlank { "未填写" }}", color = ink, fontSize = 12.sp)
                        }
                    }
                    Text("个人判断与风险", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = muted,
                        modifier = Modifier.padding(top = 6.dp))
                    Text(stock.judgment.ifBlank { "未填写" }, color = ink, fontSize = 13.sp)
                    Text("下一交易日观察", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = muted,
                        modifier = Modifier.padding(top = 6.dp))
                    Text(stock.nextPlan.ifBlank { "未填写" }, color = ink, fontSize = 13.sp)
                    if (stock.photos.isNotEmpty()) {
                        Text("当日个股截图", fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp))
                        PhotoGallery(stock.photos, "暂无截图")
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpPage(modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Color.White).padding(18.dp)) {
                Text("使用说明", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ink)
                Text("围绕每日记录建立自己的 D 类交易档案", fontSize = 12.sp, color = muted)
            }
        }
        item {
            SectionCard("建议的每日记录顺序", "尽量在收盘后完成") {
                listOf("1. 先记录大盘温度与主要指数、成交额、涨跌家数。",
                    "2. 分别填写大涨板块 TOP5 和大跌板块 TOP5。",
                    "3. 添加当天需要观察的 D 类股票，记录走势、量价、判断和失效条件。",
                    "4. 在大盘温度模块上传大盘截图，在每只 D 类股票下上传对应个股截图。",
                    "5. 点击保存当天复盘；以后从历史记录按日期回看。").forEach {
                    Text(it, fontSize = 13.sp, color = ink, modifier = Modifier.padding(vertical = 5.dp))
                }
            }
        }
        item {
            SectionCard("数据与备份提示", "当前阶段的真实能力边界") {
                Text("本版本已支持本机文字记录与截图复制保存。尚未接入真实行情接口、自动收盘更新、云端同步和PDF/Excel导出。卸载应用或清除应用数据前，请先等待后续版本提供完整备份导出功能。", fontSize = 12.sp, color = muted)
            }
        }
    }
}
