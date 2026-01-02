package com.premiumtodo.ink.brush

/**
 * 笔刷纹理数据类
 * 用于存储笔刷的纹理信息
 */
data class BrushTexture(
    val textureId: String,
    val width: Int,
    val height: Int,
    val data: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BrushTexture

        if (textureId != other.textureId) return false
        if (width != other.width) return false
        if (height != other.height) return false
        if (data != null) {
            if (other.data == null) return false
            if (!data.contentEquals(other.data)) return false
        } else if (other.data != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result = textureId.hashCode()
        result = 31 * result + width
        result = 31 * result + height
        result = 31 * result + (data?.contentHashCode() ?: 0)
        return result
    }

    companion object {
        val NONE = BrushTexture("none", 0, 0, null)
    }
}
