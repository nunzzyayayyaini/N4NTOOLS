package com.thatsn4n.toolsboxz.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.thatsn4n.toolsboxz.model.Tool
import com.thatsn4n.toolsboxz.viewmodel.MainViewModel
import java.math.BigDecimal
import java.math.MathContext
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import kotlin.math.*

object CoreTools {
    fun supports(id: String) = id.startsWith("Text-") || id in setOf("Daily-0", "Daily-1", "Daily-2", "Daily-3", "Daily-4", "Daily-5", "Daily-6", "Daily-10", "Daily-11")
    @Composable fun Screen(t: Tool, vm: MainViewModel, en: Boolean, back: () -> Unit) {
        var input by rememberSaveable(t.id) { mutableStateOf("") }
        var a by rememberSaveable(t.id) { mutableStateOf("") }
        var b by rememberSaveable(t.id) { mutableStateOf("") }
        var result by rememberSaveable(t.id) { mutableStateOf("") }
        var error by rememberSaveable(t.id) { mutableStateOf("") }
        val ctx = LocalContext.current
        fun copy(value: String) { val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager; cm.setPrimaryClip(ClipData.newPlainText("N4N", value)) }
        fun calculate(block: () -> String) { try { result = block(); error = "" } catch (_: Exception) { result = ""; error = if(en) "Check your input." else "Periksa kembali input." } }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            TextButton(onClick=back) { Text(if(en) "← Back" else "← Kembali") }
            Text(t.name(en), style=MaterialTheme.typography.headlineMedium)
            TextButton(onClick={vm.favorite(t.id)}) { Text(if(en) "Toggle favorite" else "Ubah favorit") }
            when {
                t.id.startsWith("Text-") -> {
                    OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text(if(en) "Text" else "Teks")}, minLines=5)
                    Button(onClick={ calculate { when(t.id) {
                        "Text-0" -> if(input.isBlank()) "0" else input.trim().split(Regex("\\s+")).size.toString()
                        "Text-1" -> input.length.toString()
                        "Text-2" -> input.uppercase()
                        "Text-3" -> input.lowercase()
                        "Text-4" -> input.trim().replace(Regex("\\s+"), " ")
                        "Text-5" -> input.reversed()
                        "Text-6" -> input.filter { it == '\n' || it == '\t' || !it.isISOControl() }.trim().replace(Regex("[ \\t]+"), " ")
                        else -> input
                    } } }) { Text(if(en) "Process" else "Proses") }
                }
                t.id == "Daily-0" || t.id == "Daily-1" -> {
                    OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text(if(en) "Expression" else "Ekspresi")}, supportingText={Text(if(t.id=="Daily-1") "+ − * / ^, sin, cos, tan, sqrt, log, ln, pi; radians" else "+ - * / ( )")})
                    Button(onClick={calculate { Expression(input,t.id=="Daily-1").evaluate() }}) { Text(if(en) "Calculate" else "Hitung") }
                }
                t.id in setOf("Daily-4","Daily-5") -> {
                    OutlinedTextField(a,{a=it},Modifier.fillMaxWidth(),label={Text("Start: YYYY-MM-DD")})
                    OutlinedTextField(b,{b=it},Modifier.fillMaxWidth(),label={Text("End: YYYY-MM-DD")})
                    Button(onClick={calculate { val x=LocalDate.parse(a); val y=LocalDate.parse(b); if(t.id=="Daily-4") { require(!y.isBefore(x)); val p=Period.between(x,y); "${p.years} y, ${p.months} m, ${p.days} d" } else "${ChronoUnit.DAYS.between(x,y)} days" }}) { Text(if(en) "Calculate" else "Hitung") }
                }
                t.id == "Daily-6" -> {
                    var from by rememberSaveable { mutableStateOf("m") }; var to by rememberSaveable { mutableStateOf("cm") }
                    val units=mapOf("mm" to .001,"cm" to .01,"m" to 1.0,"km" to 1000.0,"in" to .0254,"ft" to .3048,"mi" to 1609.344)
                    OutlinedTextField(a,{a=it},Modifier.fillMaxWidth(),label={Text(if(en) "Value" else "Nilai")})
                    Text("From: $from"); units.keys.chunked(4).forEach { row -> Row { row.forEach { u -> TextButton(onClick={from=u}) { Text(u) } } } }
                    Text("To: $to"); units.keys.chunked(4).forEach { row -> Row { row.forEach { u -> TextButton(onClick={to=u}) { Text(u) } } } }
                    Button(onClick={calculate { val n=a.toDouble(); require(n.isFinite()); "${n*units.getValue(from)/units.getValue(to)} $to" }}) { Text(if(en) "Convert" else "Konversi") }
                }
                t.id == "Daily-10" -> {
                    OutlinedTextField(a,{a=it},Modifier.fillMaxWidth(),label={Text("Min")}); OutlinedTextField(b,{b=it},Modifier.fillMaxWidth(),label={Text("Max")})
                    Button(onClick={calculate { val lo=a.toInt(); val hi=b.toInt(); require(lo<=hi); kotlin.random.Random.nextLong(lo.toLong(),hi.toLong()+1).toString() }}) { Text("Random") }
                }
                t.id == "Daily-11" -> {
                    OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text(if(en) "One name per line" else "Satu nama per baris")},minLines=4)
                    Button(onClick={calculate { input.lines().map { it.trim() }.filter { it.isNotEmpty() }.random() }}) { Text(if(en) "Pick" else "Pilih") }
                }
                else -> {
                    OutlinedTextField(a,{a=it},Modifier.fillMaxWidth(),label={Text(when(t.id) { "Daily-2" -> "Price"; "Daily-3" -> "Total"; else -> "Weight (kg)" })})
                    OutlinedTextField(b,{b=it},Modifier.fillMaxWidth(),label={Text(when(t.id) { "Daily-2" -> "Discount (%)"; "Daily-3" -> "People"; else -> "Height (cm)" })})
                    if(t.id=="Daily-7") Text(if(en) "BMI is a general estimate, not a diagnosis. For teens, interpretation requires a health professional." else "BMI adalah perkiraan umum, bukan diagnosis. Untuk remaja, interpretasi memerlukan tenaga kesehatan.")
                    Button(onClick={calculate { val x=a.toDouble(); val y=b.toDouble(); require(x.isFinite() && y.isFinite() && x>=0 && y>0); when(t.id) { "Daily-2" -> { require(y<=100); "${x*(1-y/100)}" }; "Daily-3" -> { require(y%1.0==0.0); "${x/y}" }; else -> "${x/(y/100).pow(2)}" } }}) { Text(if(en) "Calculate" else "Hitung") }
                }
            }
            if(error.isNotEmpty()) Text(error,color=MaterialTheme.colorScheme.error)
            if(result.isNotEmpty()) { Text(result,style=MaterialTheme.typography.titleLarge); OutlinedButton(onClick={copy(result)}) { Text(if(en) "Copy result" else "Salin hasil") } }
        }
    }
}

private class Expression(private val source: String, private val scientific: Boolean) {
    private var pos=0
    private fun skip() { while(pos<source.length && source[pos].isWhitespace()) pos++ }
    private fun take(c: Char): Boolean { skip(); if(pos<source.length && source[pos]==c) { pos++; return true }; return false }
    fun evaluate(): String { require(source.length<=256); val n=sum(); skip(); require(pos==source.length && n.isFinite()); return BigDecimal.valueOf(n).round(MathContext.DECIMAL64).stripTrailingZeros().toPlainString() }
    private fun sum(): Double { var n=product(); while(true) { if(take('+')) n+=product() else if(take('-')) n-=product() else return n } }
    private fun product(): Double { var n=unary(); while(true) { if(take('*')) n*=unary() else if(take('/')) n/=unary() else return n } }
    private fun unary(): Double { if(take('-')) return -unary(); if(take('+')) return unary(); var n=atom(); if(scientific && take('^')) n=n.pow(unary()); return n }
    private fun atom(): Double {
        if(take('(')) { val n=sum(); require(take(')')); return n }
        skip(); val start=pos
        if(scientific && pos<source.length && source[pos].isLetter()) {
            while(pos<source.length && source[pos].isLetter()) pos++
            val name=source.substring(start,pos); if(name=="pi") return PI
            require(take('(')); val n=sum(); require(take(')'))
            return when(name) { "sin" -> sin(n); "cos" -> cos(n); "tan" -> tan(n); "sqrt" -> sqrt(n); "log" -> log10(n); "ln" -> ln(n); else -> error("Unknown function") }
        }
        while(pos<source.length && (source[pos].isDigit() || source[pos]=='.')) pos++
        require(pos>start); return source.substring(start,pos).toDouble()
    }
}
