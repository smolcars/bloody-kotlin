// REJECT: MONDAY
// An annotation on a class isn't in its scope.
import java.util.GregorianCalendar

annotation class At(val day: Int)

@At(MONDAY)
class Day : GregorianCalendar() {
    @At(MONDAY)
    fun f() = 1
}
