package app.softlanding.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.softlanding.domain.Activity
import app.softlanding.domain.Plan
import app.softlanding.domain.Profile
import app.softlanding.domain.Sex
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

data class Settings(
    val onboarded: Boolean = false,
    /** The flight day the journey began on. */
    val started: Long = 0,
    val profile: Profile = Profile(),
    /** A norm set by hand; 0 means it is worked out from the profile. */
    val manualKcal: Int = 0,
    /** The hour a new day begins: a late snack before it still belongs to yesterday. */
    val dayStart: Int = 4,
    /** The envelope pattern chosen in the hangar. */
    val envelope: Int = 0,
    /** Evening reminder while the balloon is still in the air with nothing logged. */
    val remind: Boolean = true,
    /** The online catalogue (Open Food Facts) may be asked about barcodes and names. */
    val online: Boolean = true,
    /** The last plate chosen on the scales, kept for the next weighing. */
    val plate: Long = 0,
    /** The last flight day whose landing has been shown; later ones get their ceremony on the next open. */
    val seen: Long = 0,
    /** The meals of the day, in one's own order (#16). */
    val meals: List<MealSlot> = Meals.USUAL,
    /** How the norm bends over the week, each change with the day it began (#17). */
    val plans: List<Plan> = emptyList(),
)

class SettingsStore(context: Context) {
    private val store = context.applicationContext.dataStore

    val settings: Flow<Settings> = store.data.map { it.read() }

    private fun Preferences.read() = Settings(
        onboarded = this[ONBOARDED] ?: false,
        started = this[STARTED] ?: 0L,
        profile = Profile(
            sex = runCatching { Sex.valueOf(this[SEX] ?: "") }.getOrDefault(Sex.F),
            age = this[AGE] ?: 30,
            height = this[HEIGHT] ?: 168,
            weight = this[WEIGHT] ?: 70.0,
            goal = this[GOAL] ?: 65.0,
            activity = runCatching { Activity.valueOf(this[ACT] ?: "") }.getOrDefault(Activity.LIGHT),
            pace = this[PACE] ?: 0.5,
            start = this[START_KG] ?: 0.0,
            myP = this[MY_P] ?: 0, myF = this[MY_F] ?: 0, myC = this[MY_C] ?: 0, myFiber = this[MY_FIBER] ?: 0,
        ),
        manualKcal = this[MANUAL] ?: 0,
        dayStart = this[DAY_START] ?: 4,
        envelope = this[ENVELOPE] ?: 0,
        remind = this[REMIND] ?: true,
        online = this[ONLINE] ?: true,
        plate = this[PLATE] ?: 0L,
        seen = this[SEEN] ?: 0L,
        meals = this[MEALS]?.let(Meals::parse) ?: Meals.USUAL,
        plans = this[PLANS]?.let(Plan::parse).orEmpty(),
    )

    suspend fun now(): Settings = settings.first()

    suspend fun update(change: (Settings) -> Settings) {
        store.edit {
            val s = change(it.read())
            it[ONBOARDED] = s.onboarded
            it[STARTED] = s.started
            it[SEX] = s.profile.sex.name
            it[AGE] = s.profile.age
            it[HEIGHT] = s.profile.height
            it[WEIGHT] = s.profile.weight
            it[GOAL] = s.profile.goal
            it[START_KG] = s.profile.start
            it[ACT] = s.profile.activity.name
            it[PACE] = s.profile.pace
            it[MY_P] = s.profile.myP; it[MY_F] = s.profile.myF; it[MY_C] = s.profile.myC; it[MY_FIBER] = s.profile.myFiber
            it[MANUAL] = s.manualKcal
            it[DAY_START] = s.dayStart
            it[ENVELOPE] = s.envelope
            it[REMIND] = s.remind
            it[ONLINE] = s.online
            it[PLATE] = s.plate
            it[SEEN] = s.seen
            it[MEALS] = Meals.join(s.meals)
            it[PLANS] = Plan.join(s.plans)
        }
    }

    private companion object {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val STARTED = longPreferencesKey("started")
        val SEX = stringPreferencesKey("sex")
        val AGE = intPreferencesKey("age")
        val HEIGHT = intPreferencesKey("height")
        val WEIGHT = doublePreferencesKey("weight")
        val GOAL = doublePreferencesKey("goal")
        val START_KG = doublePreferencesKey("start_kg")
        val ACT = stringPreferencesKey("activity")
        val PACE = doublePreferencesKey("pace")
        val MY_P = intPreferencesKey("my_p"); val MY_F = intPreferencesKey("my_f"); val MY_C = intPreferencesKey("my_c"); val MY_FIBER = intPreferencesKey("my_fiber")
        val MANUAL = intPreferencesKey("manual")
        val DAY_START = intPreferencesKey("day_start")
        val ENVELOPE = intPreferencesKey("envelope")
        val REMIND = booleanPreferencesKey("remind")
        val ONLINE = booleanPreferencesKey("online")
        val PLATE = longPreferencesKey("plate")
        val SEEN = longPreferencesKey("seen")
        val MEALS = stringPreferencesKey("meals")
        val PLANS = stringPreferencesKey("plans")
    }
}
