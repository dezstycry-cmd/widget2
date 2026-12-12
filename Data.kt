package com.fresh.school

import android.content.Context
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import org.json.JSONArray
import org.json.JSONObject

data class Lesson(val name: String, val start: String, val end: String)

object Store {
    private const val PREF = "fresh_schedule"
    private val defaults = listOf(
        listOf(Lesson("Математика","08:30","09:15"), Lesson("Русский язык","09:25","10:10"), Lesson("История","10:20","11:05")),
        listOf(Lesson("Английский","08:30","09:15"), Lesson("Физика","09:25","10:10")),
        listOf(Lesson("Биология","08:30","09:15"), Lesson("Литература","09:25","10:10")),
        listOf(Lesson("География","08:30","09:15"), Lesson("Информатика","09:25","10:10")),
        listOf(Lesson("Химия","08:30","09:15"), Lesson("Физкультура","09:25","10:10")),
        emptyList(), emptyList()
    )
    fun theme(c: Context) = c.getSharedPreferences(PREF,0).getInt("theme",0)
    fun setTheme(c: Context, v: Int) { c.getSharedPreferences(PREF,0).edit().putInt("theme",v).apply(); update(c) }
    fun get(c: Context, day: Int): List<Lesson> {
        val p=c.getSharedPreferences(PREF,0)
        val raw=p.getString("day_$day",null) ?: return defaults[day]
        return try { val a=JSONArray(raw); (0 until a.length()).map { val o=a.getJSONObject(it); Lesson(o.getString("n"),o.getString("s"),o.getString("e")) } } catch (_:Exception) { defaults[day] }
    }
    fun put(c: Context, day: Int, lessons: List<Lesson>) {
        val a=JSONArray()
        lessons.forEach { a.put(JSONObject().put("n",it.name).put("s",it.start).put("e",it.end)) }
        c.getSharedPreferences(PREF,0).edit().putString("day_$day",a.toString()).apply()
        update(c)
    }
    fun update(c: Context) {
        val m=AppWidgetManager.getInstance(c)
        val ids=m.getAppWidgetIds(ComponentName(c,ScheduleWidget::class.java))
        ids.forEach { ScheduleWidget.update(c,m,it) }
    }
}
