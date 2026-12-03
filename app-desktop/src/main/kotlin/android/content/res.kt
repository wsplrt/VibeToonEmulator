package android.content.res
class Configuration(var screenWidthDp:Int=1920, var screenHeightDp:Int=1080, var densityDpi:Int=160, var smallestScreenWidthDp:Int=600) {
    constructor(other: Configuration): this(other.screenWidthDp, other.screenHeightDp, other.densityDpi, other.smallestScreenWidthDp)
}
class Resources { val configuration = Configuration() }
