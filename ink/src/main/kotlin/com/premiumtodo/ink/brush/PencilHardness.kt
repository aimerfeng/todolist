package com.premiumtodo.ink.brush

/**
 * 铅笔硬度等级
 * 从硬到软: 2H -> H -> HB -> B -> 2B -> 4B -> 6B
 * 
 * 硬度影响：
 * - 较硬的铅笔产生较细、较浅的线条
 * - 较软的铅笔产生较粗、较深的线条
 */
enum class PencilHardness(
    val displayName: String,
    val softnessFactor: Float,  // 0.0 = 最硬, 1.0 = 最软
    val baseOpacity: Float      // 基础透明度
) {
    H2("2H", 0.0f, 0.4f),
    H("H", 0.15f, 0.5f),
    HB("HB", 0.3f, 0.6f),
    B("B", 0.5f, 0.7f),
    B2("2B", 0.65f, 0.8f),
    B4("4B", 0.8f, 0.85f),
    B6("6B", 1.0f, 0.9f)
}
