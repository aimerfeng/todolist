package com.premiumtodo.domain.model

/**
 * Domain model representing a notebook.
 * 
 * @property coverColor ARGB color value as Int
 */
data class Notebook(
    val id: String,
    val name: String,
    val coverColor: Int,
    val createdAt: Long
)
