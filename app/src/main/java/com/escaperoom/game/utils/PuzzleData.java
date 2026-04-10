package com.escaperoom.game.utils;


public class PuzzleData {

    public static final int SET_COUNT = 3;

    // Level 1 riddles
    public static final String[] L1_QUESTIONS = {
        "I have cities but no houses, mountains but no trees,\nwater but no fish, roads but no cars.\nWhat am I?",
        "The more you take, the more you leave behind.\nWhat am I?",
        "I am always in front of you but cannot be seen.\nWhat am I?"
    };
    public static final String[] L1_ANSWERS = { "map", "footsteps", "future" };
    public static final String[] L1_CLUES = {
        "Something you unfold to find your way — it shows roads and cities on paper!",
        "Think about what you leave behind when walking in sand or snow!",
        "Think about something that hasn't happened yet but is always approaching!"
    };

    // Level 2 ciphers
    public static final String[] L2_QUESTIONS = {
        "Decode (each letter shifted +3):\n\n\"Wkh dqvzhu lv: PDSB\"\n\nHint: The year humans first walked on the moon...",
        "Decode (each letter shifted +2):\n\n\"Vjg rcuuyqtf ku: HKTG\"\n\nHint: The temperature water boils at in Celsius...",
        "Decode (each letter shifted +1):\n\n\"Sgd zmsver hr: BKNTC\"\n\nHint: The number of hours in a single day..."
    };
    public static final String[] L2_PASSWORDS = { "1969", "100", "24" };
    public static final String[] L2_ANSWERS   = { "maps", "fire", "cloud" };
    public static final String[] L2_CLUES = {
        "Clue: The year humanity first walked on the moon — 1969!",
        "Clue: Water boils at exactly 100 degrees Celsius!",
        "Clue: There are exactly 24 hours in every single day!"
    };

    // Level 3 final riddles
    public static final String[] L3_QUESTIONS = {
        "I speak without a mouth, hear without ears,\nI have no body but come alive with wind.\nWhat am I?",
        "I have hands but cannot clap, I have a face but no eyes.\nPeople follow me all day.\nWhat am I?",
        "I can fly without wings, I can cry without eyes.\nWherever I go, darkness follows.\nWhat am I?"
    };
    public static final String[] L3_ANSWERS = { "echo", "clock", "cloud" };
    public static final String[] L3_CLUES = {
        "Your clues: Key, Map, Torch — all collected!",
        "Your clues: Key, Map, Torch — all collected!",
        "Your clues: Key, Map, Torch — all collected!"
    };
}
