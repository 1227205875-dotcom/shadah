package com.dclass.review

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val red = Color(0xFFD94B4B)
private val green = Color(0xFF159B75)
private val muted = Color(0xFF718096)
private val ink = Color(0xFF17212B)
private val bg = Color(0xFFF4F6F8)

data class Stock(val code: String, val name: String, val kind: String, val pct: String, val volume: String)
private val samples = listOf(
    Stock("600171", "上海贝岭", "D5 · 涨停后量价跟踪", "+2.36%", "放量 1.8 倍"),
    Stock("300604", "长川科技", "D4 · 底部横盘突破", "+1.42%", "温和放量"),
    Stock("688372", "伟测科技", "D3 · 下降楔形", "-0.86%", "缩量整理"),
    Stock("300766", "每日互动", "D1 · 突发异动", "+3.10%", "放量 1.5 倍")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

@Composable
private fun App() {
    var page by remember { mutableIntStateOf(0) }
    var focus by remember { mutableStateOf(samples.first()) }
    var watch by remember { mutableStateOf(samples) }
    var memo by remember { mutableStateOf("") }
    var add by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF246BCE))) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("首页", "市场", "发现", "跟踪", "报告").forEachIndexed { i, s ->
                    NavigationBarItem(selected = page == i, onClick = { page = i },
                        icon = { Text(listOf("⌂", "▥", "⌕", "◷", "▤")[i]) },
                        label = { Text(s, fontSize = 11.sp) })
                }
            }
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad)) {
                when (page) {
                    0 -> Home(watch) { focus = it; page = 3 }
                    1 -> Market()
                    2 -> Discover { add = true }
                    3 -> Track(focus, watch, memo, { memo = it }, { focus = it })
                    else -> Reports()
                }
            }
        }
        if (add) AlertDialog(onDismissRequest = { add = false }, title = { Text("加入跟踪股票") },
            text = { Column {
                OutlinedTextField(code, { code = it }, label = { Text("股票代码") }, singleLine = true)
                OutlinedTextField(name, { name = it }, label = { Text("股票名称") }, singleLine = true)
                Text("当前版本行情为演示占位。", color = muted, fontSize = 12.sp)
            } },
            confirmButton = { TextButton(onClick = {
                if (code.isNotBlank() && name.isNotBlank()) {
                    val s = Stock(code, name, "待分类", "--", "待更新")
                    watch = listOf(s) + watch; focus = s
                }
                code = ""; name = ""; add = false
            }) { Text("添加") } },
            dismissButton = { TextButton(onClick = { add = false }) { Text("取消") } })
    }
}

@Composable
private fun Head(title: String, sub: String) {
    Column(Modifier.fillMaxWidth().background(Color.White).padding(18.dp)) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ink)
        Text(sub, fontSize = 12.sp, color = muted)
    }
}
@Composable
private fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .background(Color.White, RoundedCornerShape(16.dp)).padding(14.dp), content = content)
}
@Composable
private fun Home(list: List<Stock>, open: (Stock) -> Unit) {
    Head("D类复盘助手", "把每日判断沉淀为可验证的交易经验")
    LazyColumn {
        item { CardBox {
            Text("市场环境", color = muted, fontSize = 12.sp)
            Text("等待录入今日市场数据", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniStat("跟踪股票", list.size.toString()); MiniStat("今日记录", "0"); MiniStat("待复核", "0")
            }
        } }
        item { Text("重点跟踪", Modifier.padding(18.dp), fontWeight = FontWeight.Bold) }
        items(list) { s ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                .background(Color.White, RoundedCornerShape(14.dp)).clickable { open(s) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${s.name}  ${s.code}", fontWeight = FontWeight.SemiBold)
                    Text(s.kind, color = muted, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(s.pct, color = if (s.pct.startsWith("-")) green else red)
                    Text(s.volume, color = muted, fontSize = 11.sp)
                }
            }
        }
        item { CardBox {
            Text("今日提醒", fontWeight = FontWeight.Bold)
            Text("先记录市场环境与强势板块，再检查个股量价变化。系统建议仅作复盘参考，不构成买卖信号。",
                color = muted, fontSize = 13.sp)
        } }
    }
}
@Composable
private fun MiniStat(label: String, value: String) {
    Column { Text(label, color = muted, fontSize = 11.sp); Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
}
@Composable
private fun Market() {
    Head("市场复盘", "记录大盘环境与强势板块")
    LazyColumn {
        item { CardBox {
            Text("大盘环境", fontWeight = FontWeight.Bold)
            Text("今日数据尚未录入", color = muted, fontSize = 13.sp)
            Text("指数涨跌 · 成交额 · 涨跌家数 · 涨停/跌停", color = muted, fontSize = 12.sp)
        } }
        item { Text("强势板块 TOP5", Modifier.padding(18.dp), fontWeight = FontWeight.Bold) }
        items(listOf("半导体", "人工智能", "光模块", "机器人", "先进封装")) { s ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 3.dp)
                .background(Color.White, RoundedCornerShape(12.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text(s); Text("待录入", color = muted, fontSize = 12.sp)
            }
        }
    }
}
@Composable
private fun Discover(add: () -> Unit) {
    Head("股票发现", "全A股搜索与筛选入口")
    Column(Modifier.padding(14.dp)) {
        OutlinedTextField("", {}, enabled = false, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("股票代码 / 名称（行情源接入后启用）") })
        CardBox {
            Text("D类形态分类", fontWeight = FontWeight.Bold)
            listOf("D1 突发异动型", "D2 双底反转型", "D3 下降楔形型",
                "D4 底部横盘突破型", "D5 涨停后量价跟踪型").forEach { Text(it, Modifier.padding(vertical = 5.dp)) }
        }
        Button(onClick = add, modifier = Modifier.fillMaxWidth()) { Text("手动添加跟踪股票") }
        Text("全部A股自动搜索需接入合规行情服务。", color = muted, fontSize = 12.sp)
    }
}
@Composable
private fun Track(stock: Stock, list: List<Stock>, memo: String, save: (String) -> Unit, choose: (Stock) -> Unit) {
    Head("股票跟踪", "${stock.name} · ${stock.code}")
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            list.take(3).forEach { s -> FilterChip(stock.code == s.code, { choose(s) }, label = { Text(s.name, fontSize = 10.sp) }) }
        }
        LazyColumn {
            item { CardBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("日K走势", fontWeight = FontWeight.Bold); Text("演示图 · 非真实行情", color = muted, fontSize = 10.sp)
                }
                Candles()
                Text("成交量", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                VolumeBars()
                Text("真实日K、复权和成交量需接入行情数据服务。", color = muted, fontSize = 10.sp)
            } }
            item { CardBox {
                Text("量价诊断", fontWeight = FontWeight.Bold)
                Diagnostic("有利变化", "价格与成交量同步增强时，关注突破有效性。", red)
                Diagnostic("风险因素", "放量但收盘走弱，警惕放量滞涨。", red)
                Diagnostic("下一步观察", "检查能否守住平台上沿，回踩时是否缩量。", Color(0xFF246BCE))
                Diagnostic("失效条件", "跌破关键支撑且无法快速收回，重新评估形态。", muted)
            } }
            item { CardBox {
                Text("每日人工复盘", fontWeight = FontWeight.Bold)
                OutlinedTextField(memo, save, modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                    placeholder = { Text("记录今日判断、支撑压力位、次日观察重点……") })
                Text("当前原型输入仅在运行期间保留。", color = muted, fontSize = 10.sp)
            } }
        }
    }
}
@Composable
private fun Diagnostic(label: String, body: String, color: Color) {
    Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.Top) {
        Text(label, color = color, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(82.dp))
        Text(body, color = ink, fontSize = 12.sp)
    }
}
@Composable
private fun Candles() {
    val v = listOf(48,56,51,66,60,75,68,82,72,91,80,96,88,105,94,116,103,125)
    Canvas(Modifier.fillMaxWidth().height(180.dp).background(Color(0xFFFBFCFD), RoundedCornerShape(8.dp))) {
        for (i in 1..4) drawLine(Color(0xFFE9EDF2), Offset(0f, size.height*i/5), Offset(size.width, size.height*i/5), 1f)
        val gap = size.width / (v.size + 1)
        v.forEachIndexed { i, n ->
            val y = size.height - n.toFloat()/140f*size.height*.78f
            val c = if (i % 3 == 0) red else green
            drawLine(c, Offset(gap*(i+1), y-12), Offset(gap*(i+1), y+18), 2f)
            drawRect(c, Offset(gap*(i+1)-4, y), Size(8f, 19f))
        }
        val ma = listOf(.78f,.75f,.72f,.70f,.66f,.62f,.59f,.55f,.52f,.49f,.45f,.42f,.39f,.35f,.32f,.29f,.26f,.23f)
        for (i in 0 until ma.size-1) drawLine(Color(0xFFE0A12F),
            Offset(gap*(i+1), size.height*ma[i]), Offset(gap*(i+2), size.height*ma[i+1]), 2.5f)
    }
}
@Composable
private fun VolumeBars() {
    val v = listOf(24,32,20,44,35,55,38,63,47,70,51,78,59,67,49,83,62,90)
    Canvas(Modifier.fillMaxWidth().height(68.dp)) {
        val gap = size.width/(v.size+1)
        v.forEachIndexed { i, n ->
            val h = n/100f*size.height
            drawRect(if (i%3==0) red else green, Offset(gap*(i+1)-4, size.height-h), Size(8f,h))
        }
    }
}
@Composable
private fun Reports() {
    Head("复盘报告", "按周、月或自定义周期沉淀经验")
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("周度复盘", "月度复盘", "D1-D5专项统计", "成功与失败案例", "数据备份与恢复").forEach {
            CardBox { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(it, fontWeight = FontWeight.SemiBold); Text("待完善", color = muted, fontSize = 12.sp)
            } }
        }
        Text("PDF / Excel / CSV 导出将在后续版本接入。", color = muted, fontSize = 12.sp)
    }
}
