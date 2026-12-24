package app.softlanding.domain

import app.softlanding.data.Entry
import app.softlanding.data.Weigh
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * How the norm bends over the week (#17), in force from the day [from]: so many kcal more or less on each weekday
 * (Monday first), and whether what was left or overeaten moves on to the rest of the week.
 * Every change begins a new plan, so the days already flown keep the norm they were flown by.
 */
data class Plan(val from: Long, val shifts: List<Int> = FLAT, val carry: Boolean = false) {
    companion object {
        val FLAT = List(7) { 0 }
        const val STEP = 50
        const val MOST = 800
        /** Weekends a little richer, paid for by the weekdays: over the week it comes to the same. */
        val WEEKEND = listOf(-120, -120, -120, -120, -120, 300, 300)

        /** Monday is 0. */
        fun weekday(day: Long) = Days.date(day).dayOfWeek.value - 1

        fun at(plans: List<Plan>, day: Long): Plan? = plans.lastOrNull { it.from <= day }

        /** The plan changed today; a change made earlier the same day is written over. */
        fun change(plans: List<Plan>, today: Long, f: (Plan) -> Plan): List<Plan> {
            val was = at(plans, today) ?: Plan(today)
            return (plans.filter { it.from < today } + f(was).copy(from = today)).sortedBy { it.from }
        }

        fun join(plans: List<Plan>) = plans.joinToString(";") { "${it.from}:${it.shifts.joinToString(",")}:${if (it.carry) 1 else 0}" }

        fun parse(s: String): List<Plan> = s.split(';').mapNotNull { p ->
            val x = p.split(':')
            val shifts = x.getOrNull(1)?.split(',')?.mapNotNull { it.toIntOrNull() }
            val from = x[0].toLongOrNull()
            if (from == null || shifts?.size != 7) null else Plan(from, shifts, x.getOrNull(2) == "1")
        }.sortedBy { it.from }
    }
}

/** The norm of every day: the profile, the weekday's own addition, and what the week brought along. */
class Norms(
    private val profile: Profile, private val manual: Int, private val trend: List<Pair<Long, Double>>, private val plans: List<Plan>,
    private val fairs: Set<Long>, private val byDay: Map<Long, List<Entry>>, private val today: Long,
) {
    private val plannedOf = HashMap<Long, Norm>()
    private val normOf = HashMap<Long, Norm>()

    private fun weight(day: Long) = if (day >= today) profile.weight else Weights.at(trend, day) ?: profile.weight

    /** The norm by the weekday, before anything is carried over. */
    fun planned(day: Long): Norm = plannedOf.getOrPut(day) {
        val base = Norm.of(profile, manual, weight(day))
        val shift = Plan.at(plans, day)?.shifts?.get(Plan.weekday(day)) ?: 0
        if (shift == 0) base else Norm.of(profile, manual, weight(day), shift).let { it.copy(shift = it.kcal - base.kcal) }
    }

    fun of(day: Long): Norm = normOf.getOrPut(day) {
        val plan = planned(day)
        val x = carried(day, plan.kcal)
        if (x == 0) plan else Norm.of(profile, manual, weight(day), plan.shift + x).let {
            // what's left of the week may be eaten, but doesn't have to be: the lower edge stays where it was
            it.copy(shift = plan.shift, carry = it.kcal - plan.kcal, lo = min(it.lo, plan.lo))
        }
    }

    /**
     * What the earlier days of this week (Monday to Sunday) leave for [day]. Something left comes back at once, something
     * overeaten is spread over the days that remain; neither moves a day by more than [CAP] of its norm.
     * Days in fog and fairs don't count, and an almost empty day counts only up to [THIN]: it is more likely half written down.
     */
    private fun carried(day: Long, kcal: Int): Int {
        if (Plan.at(plans, day)?.carry != true) return 0
        val wd = Plan.weekday(day)
        var left = 0.0
        for (d in day - wd until day) {
            if (d in fairs || Plan.at(plans, d)?.carry != true) continue
            val es = byDay[d].orEmpty()
            if (es.isEmpty()) continue
            val n = planned(d).kcal
            left += min(n - es.sumOf { it.kcal }, n * THIN)
        }
        val most = kcal * CAP
        val x = if (left > 0) min(left, most) else max(left / (7 - wd), -most)
        return if (abs(x) < 30) 0 else (x / 10).roundToInt() * 10
    }

    companion object {
        const val CAP = .15
        const val THIN = .3

        fun of(profile: Profile, manual: Int, weighs: List<Weigh>, plans: List<Plan>, fairs: Set<Long>, entries: List<Entry>, today: Long) =
            Norms(profile, manual, Weights.trend(weighs), plans, fairs, entries.groupBy { it.day }, today)
    }
}
