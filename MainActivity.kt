package com.fresh.school

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

private val names=listOf("ПН","ВТ","СР","ЧТ","ПТ","СБ","ВС")
private val accents=listOf(Color(0xFFFF6FAE),Color(0xFFAD8BFF),Color(0xFF56C7F2),Color(0xFF62D6A4),Color(0xFFFFA45B),Color(0xFFB8BEC9))
private val themeNames=listOf("Розовая","Фиолетовая","Голубая","Зелёная","Оранжевая","Светлая")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { Screen() } }
    @Composable fun Screen() {
        var day by remember { mutableIntStateOf((Calendar.getInstance().get(Calendar.DAY_OF_WEEK)+5)%7) }
        var theme by remember { mutableIntStateOf(Store.theme(this)) }
        var lessons by remember(day) { mutableStateOf(Store.get(this,day)) }
        var editing by remember { mutableIntStateOf(-1) }
        var add by remember { mutableStateOf(false) }
        val light=theme==5
        val bg=if(light) Color(0xFFF1F2F6) else Color(0xFF101015)
        val panel=if(light) Color.White else Color(0xFF1B1B23)
        val fg=if(light) Color(0xFF191923) else Color(0xFFF5F5FA)
        val muted=if(light) Color(0xFF777987) else Color(0xFF9999A8)
        val accent=accents[theme]
        MaterialTheme {
            Surface(Modifier.fillMaxSize(),color=bg) {
                Column(Modifier.fillMaxSize().padding(horizontal=20.dp, vertical=22.dp)) {
                    Text("МОЁ РАСПИСАНИЕ",color=muted,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Школьная неделя",color=fg,fontSize=28.sp,fontWeight=FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(7.dp), modifier=Modifier.fillMaxWidth()) {
                        names.forEachIndexed { i,n ->
                            Box(Modifier.weight(1f).height(42.dp).background(if(day==i) accent else panel,RoundedCornerShape(14.dp)).clickable { day=i; lessons=Store.get(this@MainActivity,i) },contentAlignment=Alignment.Center) {
                                Text(n,color=if(day==i) Color(0xFF17171D) else muted,fontWeight=FontWeight.Bold,fontSize=12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Column {
                            Text("ПЛАН НА ДЕНЬ",color=muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
                            Text("${lessons.size} урока",color=fg,fontSize=20.sp,fontWeight=FontWeight.Bold)
                        }
                        Button(onClick={add=true},colors=ButtonDefaults.buttonColors(containerColor=accent,contentColor=Color(0xFF17171D)),shape=RoundedCornerShape(14.dp)) { Text("+ Добавить") }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(lessons) { index,l ->
                            Row(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(18.dp)).clickable { editing=index }.padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.width(4.dp).height(44.dp).background(accent,RoundedCornerShape(4.dp)))
                                Spacer(Modifier.width(13.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(l.name,color=fg,fontWeight=FontWeight.SemiBold,fontSize=16.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text("${l.start} — ${l.end}",color=muted,fontSize=12.sp)
                                }
                                Text("Изменить",color=accent,fontSize=11.sp)
                            }
                        }
                        if(lessons.isEmpty()) item { Text("Свободный день ✨",color=muted,modifier=Modifier.padding(24.dp)) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("ЦВЕТОВАЯ ТЕМА",color=muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
                    Spacer(Modifier.height(9.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        accents.forEachIndexed { i,c ->
                            Box(Modifier.weight(1f).height(34.dp).background(c,RoundedCornerShape(12.dp)).clickable { theme=i; Store.setTheme(this@MainActivity,i) },contentAlignment=Alignment.Center) {
                                if(theme==i) Text("✓",color=Color(0xFF17171D),fontWeight=FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(themeNames[theme],color=muted,fontSize=11.sp)
                }
            }
        }
        if(add || editing>=0) {
            val current=if(editing>=0) lessons[editing] else Lesson("","08:30","09:15")
            var n by remember(add,editing) { mutableStateOf(current.name) }
            var s by remember(add,editing) { mutableStateOf(current.start) }
            var e by remember(add,editing) { mutableStateOf(current.end) }
            AlertDialog(onDismissRequest={add=false;editing=-1},containerColor=panel,title={Text(if(editing>=0) "Изменить урок" else "Новый урок",color=fg)},text={
                Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(n,{n=it},label={Text("Предмет")})
                    OutlinedTextField(s,{s=it},label={Text("Начало (ЧЧ:ММ)")})
                    OutlinedTextField(e,{e=it},label={Text("Конец (ЧЧ:ММ)")})
                }
            },confirmButton={TextButton(onClick={
                val updated=lessons.toMutableList()
                val item=Lesson(n.ifBlank{"Новый урок"},s,e)
                if(editing>=0) updated[editing]=item else updated.add(item)
                lessons=updated; Store.put(this@MainActivity,day,updated); add=false;editing=-1
            }) { Text("Сохранить") }},dismissButton={
                Row {
                    if(editing>=0) TextButton(onClick={ val updated=lessons.toMutableList();updated.removeAt(editing);lessons=updated;Store.put(this@MainActivity,day,updated);editing=-1 }) { Text("Удалить") }
                    TextButton(onClick={add=false;editing=-1}) { Text("Отмена") }
                }
            })
        }
    }
}
