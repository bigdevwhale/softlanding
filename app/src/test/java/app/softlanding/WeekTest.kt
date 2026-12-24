package app.softlanding

import app.softlanding.data.Entry
import app.softlanding.data.Meal
import app.softlanding.data.MealSlot
import app.softlanding.data.Meals
import app.softlanding.domain.Journey
import app.softlanding.domain.Landing
import app.softlanding.domain.Norm
import app.softlanding.domain.Norms
import app.softlanding.domain.Plan
import app.softlanding.domain.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** The norm across the week (#17) and one's own meals (#16). */
class WeekTest {
    private val p = Profile()
    private val mon = LocalDate.of(2026, 12, 14).toEpochDay()
    private fun e(day: Long, kcal: Double) = Entry(day = day, meal = Meal.LUNCH, at = 0, name = "x", grams = 100.0, kcal = kcal)
    private fun norms(plans: List<Plan>, es: List<Entry> = emptyList(), fairs: Set<Long> = emptySet(), manual: Int = 2000) =
        Norms.of(p, manual, emptyList(), plans, fairs, es, mon + 6)
    private val carry = listOf(Plan(mon, carry = true))

    @Test fun weekdaysHaveTheirOwnNorm() {
        val n = norms(listOf(Plan(mon, Plan.WEEKEND)))
        assertEquals(1880, n.of(mon).kcal); assertEquals(-120, n.of(mon).shift)
        assertEquals(2300, n.of(mon + 5).kcal); assertEquals(2300, n.of(mon + 6).kcal)
        assertEquals(14000, (0..6).sumOf { n.of(mon + it).kcal })
        // the days before the change are as they were
        assertEquals(2000, n.of(mon - 1).kcal)
    }

    @Test fun theFloorHolds() {
        val low = Norm.of(p, 1300, delta = -400)
        assertEquals(1200, low.kcal)
        // a norm set lower by hand isn't raised by going down
        assertEquals(1100, Norm.of(p, 1100, delta = -100).kcal)
        assertEquals(1400, Norm.of(p, 1100, delta = 300).kcal)
    }

    @Test fun leftoversComeTomorrow() {
        val n = norms(carry, listOf(e(mon, 1700.0)))
        assertEquals(2300, n.of(mon + 1).kcal); assertEquals(300, n.of(mon + 1).carry)
        // the addition may be left alone: the usual lower edge still lands softly
        assertEquals(Norm.of(p, 2000).lo, n.of(mon + 1).lo)
        // once eaten, it is gone
        assertEquals(2000, norms(carry, listOf(e(mon, 1700.0), e(mon + 1, 2300.0))).of(mon + 2).kcal)
    }

    @Test fun oneDayMovesByFifteenPercentAtMost() {
        // an almost empty day counts up to 600, and gives 300 a day
        val n = norms(carry, listOf(e(mon, 200.0)))
        assertEquals(2300, n.of(mon + 1).kcal)
        assertEquals(2300, norms(carry, listOf(e(mon, 200.0), e(mon + 1, 2300.0))).of(mon + 2).kcal)
        assertEquals(2000, norms(carry, listOf(e(mon, 200.0), e(mon + 1, 2300.0), e(mon + 2, 2300.0))).of(mon + 3).kcal)
        assertEquals(1700, norms(carry, listOf(e(mon, 9000.0))).of(mon + 1).kcal)
    }

    @Test fun overeatingIsSpreadToSunday() {
        val n = norms(carry, listOf(e(mon, 2600.0)))
        assertEquals(1900, n.of(mon + 1).kcal); assertEquals(-100, n.of(mon + 1).carry)
        assertEquals(1700, norms(carry, listOf(e(mon + 5, 2600.0))).of(mon + 6).kcal)
        assertEquals(2000, norms(carry, listOf(e(mon + 5, 2600.0))).of(mon + 7).kcal)
    }

    @Test fun fogFairsAndTriflesDontCarry() {
        assertEquals(2000, norms(carry).of(mon + 1).kcal)
        assertEquals(2000, norms(carry, listOf(e(mon, 5000.0)), setOf(mon)).of(mon + 1).kcal)
        assertEquals(2000, norms(carry, listOf(e(mon, 1980.0))).of(mon + 1).kcal)
        // switched on midweek: what was before doesn't count
        assertEquals(2000, norms(listOf(Plan(mon + 2, carry = true)), listOf(e(mon, 1500.0))).of(mon + 3).kcal)
        assertEquals(2000, norms(listOf(Plan(mon), Plan(mon + 3, carry = true)), listOf(e(mon, 1500.0))).of(mon + 1).kcal)
    }

    @Test fun journeyLandsByTheDaysNorm() {
        val es = listOf(e(mon, 1700.0), e(mon + 1, 2300.0))
        fun land(plans: List<Plan>) = Journey.replay(es, emptySet(), emptyList(), p, 2000, mon, mon + 2, plans).flights.map { it.landing }
        assertEquals(listOf(Landing.DRIFT, Landing.EARLY), land(emptyList()))
        assertEquals(listOf(Landing.DRIFT, Landing.SOFT), land(carry))
        // a plan made later doesn't touch them
        assertEquals(land(emptyList()), land(listOf(Plan(mon + 2, Plan.WEEKEND, true))))
    }

    @Test fun plansKeepTheirHistory() {
        var ps = Plan.change(emptyList(), 10) { it.copy(shifts = Plan.WEEKEND) }
        ps = Plan.change(ps, 10) { it.copy(carry = true) }
        assertEquals(1, ps.size)
        ps = Plan.change(ps, 20) { it.copy(shifts = Plan.FLAT) }
        assertEquals(2, ps.size)
        assertEquals(Plan.WEEKEND, Plan.at(ps, 19)!!.shifts); assertTrue(Plan.at(ps, 25)!!.carry)
        assertEquals(null, Plan.at(ps, 9))
        assertEquals(ps, Plan.parse(Plan.join(ps)))
        assertEquals(emptyList<Plan>(), Plan.parse(""))
    }

    @Test fun mealsAddMoveRemove() {
        val own = Meals.new(5, "Второй  перекус|\n2")
        assertEquals("Второй перекус| 2", own.name)
        var xs = Meals.USUAL + own
        assertEquals(xs, Meals.parse(Meals.join(xs)))
        xs = Meals.move(xs, own.meal, -1)
        assertEquals(listOf("BREAKFAST", "LUNCH", "DINNER", "M5", "SNACK"), xs.map { it.meal.name })
        assertEquals(xs, Meals.move(xs, Meal.BREAKFAST, -1))
        // empty – gone; with records – kept aside and brought back
        assertEquals(4, Meals.remove(xs, own.meal, false).size)
        val off = Meals.remove(xs, own.meal, true)
        assertEquals(false, off.first { it.meal == own.meal }.on)
        assertEquals(own.copy(name = own.name), Meals.back(off, own.meal).last { it.on })
        assertEquals(1, Meals.remove(listOf(MealSlot(Meal.LUNCH)), Meal.LUNCH, false).count { it.on })
    }

    @Test fun mealsFitTheClock() {
        assertEquals(Meal.DINNER, Meals.fit(Meals.USUAL, Meal.DINNER))
        val xs = Meals.remove(Meals.remove(Meals.USUAL, Meal.SNACK, false), Meal.BREAKFAST, false)
        assertEquals(Meal.LUNCH, Meals.fit(xs, Meal.BREAKFAST)); assertEquals(Meal.DINNER, Meals.fit(xs, Meal.SNACK))
        assertEquals(Meals.USUAL, Meals.parse("")); assertEquals(4, Meals.parse("LUNCH|1|Обед дома").size)
    }
}
