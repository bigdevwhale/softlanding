package app.softlanding.domain

import app.softlanding.data.Nutr
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

enum class Sex { F, M }

enum class Activity(val k: Double) { SITTING(1.2), LIGHT(1.375), ACTIVE(1.55), SPORT(1.725) }

/** Who is flying: enough to work out a daily norm. [pace] is kilograms a week towards [goal]. */
data class Profile(
    val sex: Sex = Sex.F,
    val age: Int = 30,
    val height: Int = 168,
    val weight: Double = 70.0,
    val goal: Double = 65.0,
    val activity: Activity = Activity.LIGHT,
    val pace: Double = 0.5,
    /** The weight the flight is counted from; 0 takes the first weigh-in. */
    val start: Double = 0.0,
    /** Grams a day set by hand (#13), 0 – worked out: protein, fat, carbs, fiber. */
    val myP: Int = 0, val myF: Int = 0, val myC: Int = 0, val myFiber: Int = 0,
) {
    val ownMacros get() = myP > 0 || myF > 0 || myC > 0 || myFiber > 0
    /** -1 to lose, 0 to keep, 1 to gain. */
    val direction get() = when {
        abs(goal - weight) < 0.5 -> 0
        goal < weight -> -1
        else -> 1
    }
}

/** The day's norm and the meadow around it: land anywhere between [lo] and [hi] and it's a soft landing. */
data class Norm(val kcal: Int, val protein: Int, val fat: Int, val carbs: Int, val lo: Int, val hi: Int, val bmr: Int, val tdee: Int, val myFiber: Int = 0,
                /** Kilocalories in [kcal] that the weekday adds or takes, and that came over from earlier in the week (#17). */
                val shift: Int = 0, val carry: Int = 0) {
    /** Fiber to aim at (#2): 14 g per 1000 kcal, as dietary guidelines put it, and at least 20 – or one's own (#13). */
    val fiber: Int get() = if (myFiber > 0) myFiber else maxOf(20, kcal * 14 / 1000)
    fun soft(eaten: Double) = eaten >= lo && eaten <= hi

    companion object {
        /** Mifflin–St Jeor, an activity factor and 7700 kcal per kilogram, never below a safe floor. [delta] bends it for one day, by the same floor. */
        fun of(p: Profile, manual: Int = 0, weight: Double = p.weight, delta: Int = 0): Norm {
            val bmr = 10 * weight + 6.25 * p.height - 5 * p.age + if (p.sex == Sex.M) 5 else -161
            val tdee = bmr * p.activity.k
            val shift = p.pace * 7700 / 7 * p.direction
            val floor = if (p.sex == Sex.M) 1500.0 else 1200.0
            val usual = if (manual > 0) manual.toDouble() else max(floor, tdee + shift)
            val kcal = if (delta == 0) usual else max(minOf(usual, floor), usual + delta)
            return split(kcal.roundToInt(), weight, p.direction, bmr.roundToInt(), tdee.roundToInt()).own(p)
        }

        /** Grams set by hand take the place of the worked-out ones (#13); carbs not set fill what protein and fat leave. */
        private fun Norm.own(p: Profile): Norm {
            if (!p.ownMacros) return this
            val pr = if (p.myP > 0) p.myP else protein
            val ft = if (p.myF > 0) p.myF else fat
            val cb = if (p.myC > 0) p.myC else max(0, (kcal - pr * 4 - ft * 9) / 4)
            return copy(protein = pr, fat = ft, carbs = cb, myFiber = p.myFiber)
        }

        fun split(kcal: Int, weight: Double, direction: Int, bmr: Int = 0, tdee: Int = 0): Norm {
            // Protein holds the muscle while losing: 1.6 g per kilo, a little less when keeping, capped for big bodies.
            val perKg = when (direction) { -1 -> 1.6; 1 -> 1.7; else -> 1.4 }
            val protein = minOf(weight * perKg, kcal * .35 / 4, 200.0)
            val fat = kcal * .3 / 9
            val carbs = max(0.0, (kcal - protein * 4 - fat * 9) / 4)
            val (l, h) = if (direction == 0) .92 to 1.08 else .9 to 1.05
            return Norm(kcal, protein.roundToInt(), fat.roundToInt(), carbs.roundToInt(), (kcal * l).roundToInt(), (kcal * h).roundToInt(), bmr, tdee)
        }
    }
}

/** How a day's macros sit against the norm: each gauge 0..1+ of its target. */
data class Gauges(val p: Double, val f: Double, val c: Double) {
    /** Enough protein and fat in reason: a tailwind. */
    val wind get() = p >= .9 && f <= 1.25

    companion object {
        fun of(n: Nutr, norm: Norm) = Gauges(n.p / max(1, norm.protein), n.f / max(1, norm.fat), n.c / max(1, norm.carbs))
    }
}
