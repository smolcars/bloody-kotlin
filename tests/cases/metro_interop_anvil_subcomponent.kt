// PLUGIN: metro
// OPTIONS: -P $METRO:interop-include-anvil-annotations=true
// WITH: KC_METRO_INTEROP_CP KC_ANVIL_JAR
// UNSUPPORTED: kc can't compile Anvil's @ContributesSubcomponent
import com.squareup.anvil.annotations.*
abstract class S private constructor()
@ContributesSubcomponent(S::class, parentScope = Unit::class) interface Child
