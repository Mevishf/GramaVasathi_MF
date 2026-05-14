package com.mevish.gramavasathi;

/**
 * ChatMessage — represents a single chat bubble in the AI assistant screen.
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class ChatMessage {

    public static final int TYPE_USER = 0;  // User's message (right bubble)
    public static final int TYPE_AI   = 1;  // AI response  (left bubble)

    private String text;
    private int type;  // TYPE_USER or TYPE_AI

    public ChatMessage(String text, int type) {
        this.text = text;
        this.type = type;
    }

    public String getText() { return text; }
    public int    getType() { return type; }
}
