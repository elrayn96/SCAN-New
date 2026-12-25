package com.intellectus.scwn

internal data class Tone(
    val preset: Int = 0, val brightness: Int = 0, val contrast: Int = 0,
    val saturation: Int = 0, val sharpness: Int = 0, val mix: Int = 100
) {
    init {
        require(preset in 0..7 && brightness in -100..100 && contrast in -100..100 &&
            saturation in -100..100 && sharpness in 0..100 && mix in 0..100)
    }
    fun args() = intArrayOf(preset,brightness,contrast,saturation,sharpness,mix)
    companion object {
        fun read(fields: List<String>): Tone = runCatching {
            val p = fields.map(String::toInt)
            Tone(p[0],p[1],p[2],p[3],p[4],p[5])
        }.getOrDefault(Tone())
    }
}
