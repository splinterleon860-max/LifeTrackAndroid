package com.lifetrack.app

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Bg = Color(0xFF08060D)
private val Panel = Color(0xFF171020)
private val Panel2 = Color(0xFF21132F)
private val Purple = Color(0xFFB45CFF)
private val Violet = Color(0xFF713BDB)
private val Pink = Color(0xFFFF55D9)
private val Muted = Color(0xFFB8A9C8)
private val GoodBlue = Color(0xFF438EFF)
private val ExcellentGreen = Color(0xFF35D6A0)
private val MidYellow = Color(0xFFFFC857)
private val PoorRed = Color(0xFFFF657A)

data class ActivityEntry(val date: String, val name: String, val minutes: Int, val note: String)
data class WeightEntry(val date: String, val value: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("lifetrack", MODE_PRIVATE)
        setContent {
            var activities by remember { mutableStateOf(loadActivities(prefs.getString("activities", "[]") ?: "[]")) }
            var weights by remember { mutableStateOf(loadWeights(prefs.getString("weights", "[]") ?: "[]")) }
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
            var month by remember { mutableStateOf(YearMonth.now()) }
            var tab by remember { mutableIntStateOf(0) }
            var showActivity by remember { mutableStateOf(false) }
            var showWeight by remember { mutableStateOf(false) }

            fun saveActivities() {
                prefs.edit().putString("activities", JSONArray().apply {
                    activities.forEach { put(JSONObject().put("date", it.date).put("name", it.name).put("minutes", it.minutes).put("note", it.note)) }
                }.toString()).apply()
            }
            fun saveWeights() {
                prefs.edit().putString("weights", JSONArray().apply {
                    weights.forEach { put(JSONObject().put("date", it.date).put("value", it.value)) }
                }.toString()).apply()
            }

            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Purple, secondary = Pink,
                onBackground = Color.White, onSurface = Color.White
            )) {
                Box(Modifier.fillMaxSize().background(Bg)) {
                    NeonBackdrop()
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                        Spacer(Modifier.height(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("LIFETRACK", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                                Text("Your days, in motion.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(Modifier.size(42.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Pink, Violet, Purple))), contentAlignment = Alignment.Center) {
                                Text("✦", color = Color.White, fontSize = 22.sp)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TabPill("Today", tab == 0, Modifier.weight(1f)) { tab = 0 }
                            TabPill("Calendar", tab == 1, Modifier.weight(1f)) { tab = 1 }
                            TabPill("Stats", tab == 2, Modifier.weight(1f)) { tab = 2 }
                        }
                        Spacer(Modifier.height(16.dp))
                        when (tab) {
                            0 -> TodayScreen(
                                selectedDate, activities.filter { it.date == selectedDate.toString() },
                                onAdd = { showActivity = true },
                                onWeight = { showWeight = true },
                                weightCount = weights.size
                            )
                            1 -> CalendarScreen(month, selectedDate, activities,
                                onMonth = { month = month.plusMonths(it) },
                                onSelect = { selectedDate = it })
                            else -> StatsScreen(activities, weights)
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    if (showActivity) ActivityDialog(
                        onDismiss = { showActivity = false },
                        onSave = { name, minutes, note ->
                            activities = activities + ActivityEntry(selectedDate.toString(), name, minutes, note)
                            saveActivities(); showActivity = false
                        }
                    )
                    if (showWeight) WeightDialog(
                        onDismiss = { showWeight = false },
                        onSave = { value ->
                            weights = weights + WeightEntry(selectedDate.toString(), value)
                            saveWeights(); showWeight = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        drawCircle(Brush.radialGradient(listOf(Color(0x554C087A), Color.Transparent), center = Offset(w * .88f, h * .12f), radius = w * .7f), radius = w * .7f, center = Offset(w * .88f, h * .12f))
        drawCircle(Brush.radialGradient(listOf(Color(0x333C0D70), Color.Transparent), center = Offset(w * .08f, h * .62f), radius = w * .55f), radius = w * .55f, center = Offset(w * .08f, h * .62f))
        val brush = Brush.linearGradient(listOf(Color.Transparent, Color(0x885B16A7), Color(0x99D13BFF), Color(0x885B16A7), Color.Transparent))
        for (i in 0..2) {
            val y = h * (.18f + i * .035f)
            drawLine(brush, Offset(-30f, y + 65f), Offset(w + 30f, y - 35f), strokeWidth = 2.2f)
            drawLine(brush, Offset(-30f, y + 72f), Offset(w + 30f, y - 28f), strokeWidth = 1f)
        }
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(if (selected) Brush.linearGradient(listOf(Violet, Color(0xFF492078))) else Brush.linearGradient(listOf(Panel2, Panel))).border(1.dp, if (selected) Purple.copy(.8f) else Color.White.copy(.08f), RoundedCornerShape(16.dp)).clickable { onClick() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) Color.White else Muted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xF0251933), Color(0xEE110D19), Color(0xEE21102D)))).border(1.dp, Purple.copy(.23f), RoundedCornerShape(22.dp)).padding(16.dp), content = content)
}

@Composable
private fun TodayScreen(date: LocalDate, entries: List<ActivityEntry>, onAdd: () -> Unit, onWeight: () -> Unit, weightCount: Int) {
    val total = entries.sumOf { it.minutes }
    val score = when { total == 0 -> "No activity logged"; total < 30 -> "A little movement"; total < 60 -> "A steady day"; else -> "Active day" }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(13.dp), contentPadding = PaddingValues(bottom = 22.dp)) {
        item {
            GlassCard {
                Text(date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())), color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(score, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("$total minutes recorded today", color = Purple, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(13.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = Violet), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(5.dp)); Text("Log activity")
                    }
                    OutlinedButton(onClick = onWeight, modifier = Modifier.weight(1f), border = androidx.compose.foundation.BorderStroke(1.dp, Purple.copy(.7f))) {
                        Icon(Icons.Default.MonitorWeight, null); Spacer(Modifier.width(5.dp)); Text("Journal")
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("SESSIONS", entries.size.toString(), Icons.Default.DirectionsRun, Modifier.weight(1f))
                MiniStat("TIME", "${total}m", Icons.Default.Today, Modifier.weight(1f))
                MiniStat("JOURNAL", weightCount.toString(), Icons.Default.EditNote, Modifier.weight(1f))
            }
        }
        item { Text("TODAY'S ACTIVITY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp) }
        if (entries.isEmpty()) item {
            GlassCard { Text("Nothing logged yet", color = Color.White, fontWeight = FontWeight.SemiBold); Text("Add an activity whenever you want. Blank days stay blank on the calendar.", color = Muted, fontSize = 13.sp) }
        } else items(entries) { entry ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.name, color = Color.White, fontWeight = FontWeight.Bold)
                        if (entry.note.isNotBlank()) Text(entry.note, color = Muted, fontSize = 12.sp)
                    }
                    Text("${entry.minutes} min", color = Purple, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Your data stays on this device.", color = Muted.copy(.75f), fontSize = 11.sp) }
    }
}

@Composable
private fun MiniStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    GlassCard(modifier) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(8.dp))
        Text(value, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
    }
}

private fun dayColor(minutes: Int): Color = when {
    minutes <= 0 -> Color.Transparent
    minutes < 20 -> PoorRed
    minutes < 45 -> MidYellow
    minutes < 75 -> GoodBlue
    else -> ExcellentGreen
}

@Composable
private fun CalendarScreen(month: YearMonth, selected: LocalDate, activities: List<ActivityEntry>, onMonth: (Long) -> Unit, onSelect: (LocalDate) -> Unit) {
    val totals = activities.groupBy { it.date }.mapValues { (_, v) -> v.sumOf { it.minutes } }
    val first = month.atDay(1)
    val offset = first.dayOfWeek.value % 7
    val days: List<LocalDate?> = List(offset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("‹", color = Purple, fontSize = 30.sp, modifier = Modifier.clickable { onMonth(-1) }.padding(horizontal = 10.dp))
            Text("›", color = Purple, fontSize = 30.sp, modifier = Modifier.clickable { onMonth(1) }.padding(horizontal = 10.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            listOf("S","M","T","W","T","F","S").forEach { Text(it, color = Muted, modifier = Modifier.weight(1f), fontSize = 11.sp) }
        }
        Spacer(Modifier.height(8.dp))
        days.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp).clip(RoundedCornerShape(10.dp))
                        .background(day?.let { dayColor(totals[it.toString()] ?: 0) } ?: Color.Transparent)
                        .border(if (day == selected) 1.5.dp else 0.dp, if (day == selected) Purple else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable(enabled = day != null) { day?.let(onSelect) }, contentAlignment = Alignment.Center) {
                        if (day != null) Text(day.dayOfMonth.toString(), color = if ((totals[day.toString()] ?: 0) > 0) Color(0xFF100A18) else Color.White, fontSize = 12.sp, fontWeight = if (day == selected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("ACTIVITY LEVEL · BASED ON TIME LOGGED", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Legend(PoorRed, "Under 20m"); Legend(MidYellow, "20–44m")
        }
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Legend(GoodBlue, "45–74m"); Legend(ExcellentGreen, "75m+")
        }
    }
    Spacer(Modifier.height(12.dp))
    val selectedEntries = activities.filter { it.date == selected.toString() }
    GlassCard {
        Text(selected.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())), color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(if (selectedEntries.isEmpty()) "No activity recorded." else selectedEntries.joinToString("  •  ") { "${it.name} (${it.minutes}m)" }, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp)); Text(label, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun StatsScreen(activities: List<ActivityEntry>, weights: List<WeightEntry>) {
    val total = activities.sumOf { it.minutes }
    val days = activities.map { it.date }.distinct().size
    val best = activities.groupBy { it.date }.maxByOrNull { it.value.sumOf { e -> e.minutes } }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            GlassCard {
                Text("YOUR OVERVIEW", color = Purple, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("TOTAL TIME", "${total / 60}h ${total % 60}m", Icons.Default.Insights, Modifier.weight(1f))
                    MiniStat("ACTIVE DAYS", days.toString(), Icons.Default.CalendarMonth, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text("Entries recorded: ${activities.size}", color = Muted, fontSize = 13.sp)
                Text("Journal entries: ${weights.size}", color = Muted, fontSize = 13.sp)
                if (best != null) Text("Most active day: ${best.key} · ${best.value.sumOf { it.minutes }} minutes", color = Purple, fontSize = 13.sp)
            }
        }
        item {
            GlassCard {
                Text("RECENT ACTIVITY", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (activities.isEmpty()) Text("Your activity history will appear here.", color = Muted, fontSize = 13.sp)
                else activities.takeLast(12).reversed().forEach {
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(it.name, color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Text("${it.date} · ${it.minutes}m", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            GlassCard {
                Text("PRIVATE JOURNAL", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Weight entries are stored privately on this device. This app does not set weight goals, judge entries, or score your body.", color = Muted, fontSize = 12.sp)
                if (weights.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    weights.takeLast(8).reversed().forEach { Text("${it.date}  ·  ${it.value}", color = Purple, fontSize = 13.sp) }
                }
            }
        }
    }
}

@Composable
private fun ActivityDialog(onDismiss: () -> Unit, onSave: (String, Int, String) -> Unit) {
    var name by remember { mutableStateOf("Walking") }
    var minutes by remember { mutableStateOf("20") }
    var note by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel2,
        title = { Text("Log activity", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Activity") }, singleLine = true)
                OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(4) }, label = { Text("Time in minutes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { val m = minutes.toIntOrNull() ?: 0; if (name.isNotBlank() && m > 0) onSave(name.trim(), m, note.trim()) }) { Text("Save", color = Purple) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } })
}

@Composable
private fun WeightDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel2,
        title = { Text("Private journal entry", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Optional. Record a measurement only if it is useful to you. There are no targets or ratings.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(value, { value = it.filter { c -> c.isDigit() || c == '.' }.take(7) }, label = { Text("Measurement (kg or lb)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { if (value.toDoubleOrNull() != null) onSave(value) }) { Text("Save privately", color = Purple) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } })
}

private fun loadActivities(raw: String): List<ActivityEntry> = try {
    val a = JSONArray(raw); (0 until a.length()).map { val o = a.getJSONObject(it); ActivityEntry(o.getString("date"), o.getString("name"), o.getInt("minutes"), o.optString("note")) }
} catch (_: Exception) { emptyList() }

private fun loadWeights(raw: String): List<WeightEntry> = try {
    val a = JSONArray(raw); (0 until a.length()).map { val o = a.getJSONObject(it); WeightEntry(o.getString("date"), o.getString("value")) }
} catch (_: Exception) { emptyList() }
