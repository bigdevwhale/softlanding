package app.softlanding.data

/** A meal of the day as the person has it (#16): its place in the list, its own name (empty – the usual one), and whether it is in use. */
data class MealSlot(val meal: Meal, val name: String = "", val on: Boolean = true)

object Meals {
    const val MOST = 10
    const val NAME = 28
    val USUAL = Meal.BUILTIN.map { MealSlot(it) }

    fun new(now: Long, name: String) = MealSlot(Meal("M$now"), clean(name))

    fun clean(s: String) = s.replace(Regex("\\s+"), " ").trimStart().take(NAME)

    fun join(xs: List<MealSlot>) = xs.joinToString("\n") { "${it.meal.name}|${if (it.on) 1 else 0}|${clean(it.name).trim()}" }

    /** The kept list; the built-in meals are always in it, if only switched off, and something is always on. */
    fun parse(s: String): List<MealSlot> {
        val xs = s.lines().mapNotNull { l ->
            val p = l.split('|', limit = 3)
            if (p.size < 3 || p[0].isBlank()) null else MealSlot(Meal(p[0]), p[2], p[1] == "1")
        }.distinctBy { it.meal }
        if (xs.none { it.on }) return USUAL
        return xs + USUAL.filter { u -> xs.none { it.meal == u.meal } }.map { it.copy(on = false) }
    }

    /** Moves a meal one place among those in use. */
    fun move(xs: List<MealSlot>, meal: Meal, by: Int): List<MealSlot> {
        val on = xs.filter { it.on }.toMutableList()
        val i = on.indexOfFirst { it.meal == meal }
        if (i < 0 || i + by !in on.indices) return xs
        on.add(i + by, on.removeAt(i))
        return on + xs.filter { !it.on }
    }

    /** Takes a meal off the list. One's own meal with nothing in it goes for good; the others can be brought back. */
    fun remove(xs: List<MealSlot>, meal: Meal, used: Boolean): List<MealSlot> {
        if (xs.count { it.on } < 2) return xs
        return if (meal in Meal.BUILTIN || used) xs.map { if (it.meal == meal) it.copy(on = false) else it } else xs.filter { it.meal != meal }
    }

    fun back(xs: List<MealSlot>, meal: Meal): List<MealSlot> {
        val m = xs.firstOrNull { it.meal == meal } ?: return xs
        return xs.filter { it.on && it.meal != meal } + m.copy(on = true) + xs.filter { !it.on && it.meal != meal }
    }

    /** The meal in use nearest to the one the clock suggests. */
    fun fit(xs: List<MealSlot>, want: Meal): Meal {
        val on = xs.filter { it.on }.map { it.meal }
        return when {
            on.isEmpty() || want in on -> want
            want == Meal.BREAKFAST -> on.first()
            want == Meal.DINNER -> on.last()
            else -> on[on.size / 2]
        }
    }
}
