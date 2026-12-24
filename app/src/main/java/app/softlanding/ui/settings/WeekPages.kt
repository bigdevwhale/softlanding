package app.softlanding.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.softlanding.R
import app.softlanding.container
import app.softlanding.data.MealPhotos
import app.softlanding.data.MealSlot
import app.softlanding.data.Meals
import app.softlanding.domain.Norm
import app.softlanding.domain.Plan
import app.softlanding.ui.Home
import app.softlanding.ui.Nav
import app.softlanding.ui.components.Btn
import app.softlanding.ui.components.Card
import app.softlanding.ui.components.Chip
import app.softlanding.ui.components.Field
import app.softlanding.ui.components.Flow
import app.softlanding.ui.components.IconBtn
import app.softlanding.ui.components.Kind
import app.softlanding.ui.components.Page
import app.softlanding.ui.components.RoundS
import app.softlanding.ui.components.Section
import app.softlanding.ui.components.kcal
import app.softlanding.ui.flight.mealName
import app.softlanding.ui.theme.C
import app.softlanding.ui.theme.T
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

private fun loc(ru: Boolean) = if (ru) Locale.forLanguageTag("ru") else Locale.ENGLISH

/** «+300» or «−120»: a real minus, as the numbers around it. */
fun signed(v: Int): String = (if (v > 0) "+" else if (v < 0) "−" else "") + kcal(abs(v).toDouble())

/** The norm across the week (#17): each weekday a little more or less, and what's left moving on to the next days. */
@Composable
fun WeekPage(h: Home, nav: Nav) {
    val c = LocalContext.current.container
    val s = h.s
    val plan = Plan.at(s.plans, h.today) ?: Plan(h.today)
    fun change(f: (Plan) -> Plan) = c.write { settings.update { it.copy(plans = Plan.change(it.plans, h.today, f)) } }
    var sel by remember { mutableIntStateOf(Plan.weekday(h.today)) }
    val base = Norm.of(s.profile, s.manualKcal)
    val norms = plan.shifts.map { if (it == 0) base else Norm.of(s.profile, s.manualKcal, delta = it) }
    val top = norms.maxOf { it.kcal }.toFloat()
    val loc = loc(h.ru)

    Page(stringResource(R.string.wk_title), nav::close) {
        Text(stringResource(R.string.wk_hint), style = T.Small)
        Card(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0..6) {
                    val on = i == sel
                    Column(Modifier.weight(1f).clip(RoundS).background(if (on) C.meadowL else C.card).then(if (on) Modifier.border(1.5.dp, C.meadowD, RoundS) else Modifier)
                        .clickable { sel = i }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.height(72.dp).padding(horizontal = 9.dp).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                            // the difference is what matters, so the bars start from half the norm
                            Box(Modifier.fillMaxWidth().fillMaxHeight(((norms[i].kcal / top - .5f) * 2).coerceIn(.08f, 1f)).clip(RoundS)
                                .background(if (plan.shifts[i] == 0) C.meadow.copy(alpha = .45f) else C.meadow))
                        }
                        Text(DayOfWeek.of(i + 1).getDisplayName(TextStyle.SHORT, loc), style = T.Small.copy(color = C.ink), modifier = Modifier.padding(top = 6.dp))
                        Text(kcal(norms[i].kcal.toDouble()), style = T.Tiny.copy(color = C.muted, letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified), maxLines = 1, softWrap = false)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                val sh = plan.shifts[sel]
                fun by(d: Int) = change { p -> p.copy(shifts = p.shifts.mapIndexed { i, v -> if (i == sel) (v + d).coerceIn(-Plan.MOST, Plan.MOST) else v }) }
                // below the safe floor there is nowhere to go
                val can = sh > -Plan.MOST && Norm.of(s.profile, s.manualKcal, delta = sh - Plan.STEP).kcal < norms[sel].kcal
                IconBtn(Icons.Rounded.Remove, stringResource(R.string.wk_less), { if (can) by(-Plan.STEP) }, bg = C.line, tint = if (can) C.ink else C.faint)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(DayOfWeek.of(sel + 1).getDisplayName(TextStyle.FULL_STANDALONE, loc).replaceFirstChar { it.uppercase() }, style = T.Strong)
                    Text(if (sh == 0) stringResource(R.string.wk_same) else stringResource(R.string.wk_shift, signed(norms[sel].kcal - base.kcal)), style = T.Small, textAlign = TextAlign.Center)
                }
                IconBtn(Icons.Rounded.Add, stringResource(R.string.wk_more), { by(Plan.STEP) }, bg = C.line, tint = if (sh < Plan.MOST) C.ink else C.faint)
            }
            Text(stringResource(R.string.wk_avg, kcal(norms.map { it.kcal }.average())), style = T.Small, modifier = Modifier.padding(top = 12.dp).fillMaxWidth(), textAlign = TextAlign.Center)
        }
        Flow(Modifier.padding(top = 10.dp)) {
            Chip(stringResource(R.string.wk_flat), plan.shifts == Plan.FLAT, { change { it.copy(shifts = Plan.FLAT) } })
            Chip(stringResource(R.string.wk_weekend), plan.shifts == Plan.WEEKEND, { change { it.copy(shifts = Plan.WEEKEND) } })
        }

        Section(stringResource(R.string.wk_carry))
        Text(stringResource(R.string.wk_carry_hint), style = T.Small)
        Flow(Modifier.padding(top = 8.dp)) {
            Chip(stringResource(R.string.on), plan.carry, { change { it.copy(carry = true) } })
            Chip(stringResource(R.string.off), !plan.carry, { change { it.copy(carry = false) } })
        }
        Text(stringResource(R.string.wk_from_today), style = T.Small, modifier = Modifier.padding(top = 14.dp))
    }
}

/** The meals of the day (#16): one's own among them, any name, any order. */
@Composable
fun MealsPage(h: Home, nav: Nav) {
    val ctx = LocalContext.current
    val c = ctx.container
    var slots by remember { mutableStateOf(h.s.meals) }
    fun set(xs: List<MealSlot>) { slots = xs; c.write { settings.update { it.copy(meals = xs) } } }
    val on = slots.filter { it.on }
    val fresh = stringResource(R.string.ml_new)

    Page(stringResource(R.string.ml_title), nav::close) {
        Text(stringResource(R.string.ml_hint), style = T.Small, modifier = Modifier.padding(bottom = 4.dp))
        on.forEachIndexed { i, m ->
            key(m.meal.name) {
                val usual = stringResource(mealName(m.meal))
                var name by remember { mutableStateOf(m.name.ifEmpty { usual }) }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Field(name, { t ->
                        name = Meals.clean(t)
                        // an empty field, or the usual name, goes back to the usual one
                        val own = name.trim().takeIf { it != usual }.orEmpty()
                        set(slots.map { if (it.meal == m.meal) it.copy(name = own) else it })
                    }, usual, Modifier.weight(1f))
                    IconBtn(Icons.Rounded.KeyboardArrowUp, stringResource(R.string.ml_up), { set(Meals.move(slots, m.meal, -1)) }, size = 38.dp, tint = if (i > 0) C.ink else C.faint)
                    IconBtn(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.ml_down), { set(Meals.move(slots, m.meal, 1)) }, size = 38.dp, tint = if (i < on.lastIndex) C.ink else C.faint)
                    IconBtn(Icons.Rounded.DeleteOutline, stringResource(R.string.ml_remove), {
                        set(Meals.remove(slots, m.meal, h.entries.any { it.meal == m.meal } || MealPhotos.any(ctx, m.meal)))
                    }, size = 38.dp, tint = if (on.size > 1) C.red else C.faint)
                }
            }
        }
        if (on.size < Meals.MOST) Btn(stringResource(R.string.ml_add), {
            set(slots.filter { it.on } + Meals.new(System.currentTimeMillis(), fresh) + slots.filter { !it.on })
        }, Modifier.padding(top = 14.dp), kind = Kind.SECONDARY, icon = Icons.Rounded.Add, small = true)
        val off = slots.filter { !it.on }
        if (off.isNotEmpty() && on.size < Meals.MOST) {
            Text(stringResource(R.string.ml_off), style = T.Small, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
            Flow { for (m in off) Chip(m.name.ifEmpty { stringResource(mealName(m.meal)) }, false, { set(Meals.back(slots, m.meal)) }, icon = Icons.Rounded.Add) }
        }
    }
}
