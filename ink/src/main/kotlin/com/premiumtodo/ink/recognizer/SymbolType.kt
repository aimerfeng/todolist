package com.premiumtodo.ink.recognizer

/**
 * Enum representing the types of symbols that can be recognized.
 */
enum class SymbolType {
    /** Square/rectangle shape → creates a todo checkbox */
    CHECKBOX,
    
    /** Horizontal line through text → completes a task */
    STRIKETHROUGH,
    
    /** Star symbol → marks content as important */
    STAR,
    
    /** Wavy underline → moves task to tomorrow */
    WAVY_LINE,
    
    /** Arrow pointing right → indents content */
    ARROW,
    
    /** Circle around text → creates a tag */
    CIRCLE
}
