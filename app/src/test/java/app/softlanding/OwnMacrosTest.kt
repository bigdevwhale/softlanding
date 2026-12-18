package app.softlanding

import app.softlanding.domain.Norm
import app.softlanding.domain.Profile
import org.junit.Assert.assertEquals
import org.junit.Test

/** One's own grams take the place of the worked-out ones (#13). */
class OwnMacrosTest {
    @Test fun ownGramsReplaceTheFormula() {
        val p = Profile(weight = 70.0, goal = 65.0)
        val auto = Norm.of(p, 1800)
        assertEquals(maxOf(20, 1800 * 14 / 1000), auto.fiber)
        val own = Norm.of(p.copy(myFiber = 35, myP = 100), 1800)
        assertEquals(35, own.fiber)
        assertEquals(100, own.protein)
        assertEquals(auto.fat, own.fat)
        // carbs not set fill what protein and fat leave
        assertEquals((1800 - 100 * 4 - auto.fat * 9) / 4, own.carbs)
        assertEquals(1800, own.kcal)
        assertEquals(150, Norm.of(p.copy(myC = 150), 1800).carbs)
    }
}
