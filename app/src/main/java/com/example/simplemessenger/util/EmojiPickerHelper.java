package com.example.simplemessenger.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmojiPickerHelper {

    public static Map<String, List<String>> getEmojiCategories() {
        Map<String, List<String>> categories = new HashMap<>();

        // Smileys & People
        categories.put("😊 Smileys", Arrays.asList(
                "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃",
                "😉", "😊", "😇", "🥰", "😍", "🤩", "😘", "😗", "😚", "😙",
                "😋", "😛", "😜", "🤪", "😝", "🤑", "🤗", "🤭", "🤫", "🤔",
                "🤐", "🤨", "😐", "😑", "😶", "😏", "😒", "🙄", "😬", "🤥",
                "😌", "😔", "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🤮",
                "🤧", "🥵", "🥶", "😵", "🤯", "🤠", "🥳", "😎", "🤓", "🧐"
        ));

        // Gestures & Body Parts
        categories.put("👋 Gestures", Arrays.asList(
                "👋", "🤚", "🖐", "✋", "🖖", "👌", "🤏", "✌", "🤞", "🤟",
                "🤘", "🤙", "👈", "👉", "👆", "🖕", "👇", "☝", "👍", "👎",
                "✊", "👊", "🤛", "🤜", "👏", "🙌", "👐", "🤲", "🤝", "🙏",
                "💪", "🦾", "🦿", "🦵", "🦶", "👂", "🦻", "👃", "🧠", "🦷"
        ));

        // Animals & Nature
        categories.put("🐶 Animals", Arrays.asList(
                "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
                "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧", "🐦", "🐤", "🦆",
                "🦅", "🦉", "🦇", "🐺", "🐗", "🐴", "🦄", "🐝", "🐛", "🦋",
                "🐌", "🐞", "🐜", "🦟", "🦗", "🕷", "🦂", "🐢", "🐍", "🦎"
        ));

        // Food & Drink
        categories.put("🍕 Food", Arrays.asList(
                "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🍈",
                "🍒", "🍑", "🥭", "🍍", "🥥", "🥝", "🍅", "🍆", "🥑", "🥦",
                "🥬", "🥒", "🌶", "🌽", "🥕", "🧄", "🧅", "🥔", "🍠", "🥐",
                "🥯", "🍞", "🥖", "🥨", "🧀", "🥚", "🍳", "🧈", "🥞", "🧇",
                "🥓", "🥩", "🍗", "🍖", "🦴", "🌭", "🍔", "🍟", "🍕", "🥪"
        ));

        // Activities & Sports
        categories.put("⚽ Sports", Arrays.asList(
                "⚽", "🏀", "🏈", "⚾", "🥎", "🎾", "🏐", "🏉", "🥏", "🎱",
                "🏓", "🏸", "🏒", "🏑", "🥍", "🏏", "🥅", "⛳", "🏹", "🎣",
                "🤿", "🥊", "🥋", "🎽", "🛹", "🛷", "⛸", "🥌", "🎿", "⛷",
                "🏂", "🪂", "🏋", "🤼", "🤸", "🤺", "⛹", "🤾", "🏌", "🏇"
        ));

        // Travel & Places
        categories.put("✈️ Travel", Arrays.asList(
                "🚗", "🚕", "🚙", "🚌", "🚎", "🏎", "🚓", "🚑", "🚒", "🚐",
                "🚚", "🚛", "🚜", "🦯", "🦽", "🦼", "🛴", "🚲", "🛵", "🏍",
                "🛺", "🚨", "🚔", "🚍", "🚘", "🚖", "🚡", "🚠", "🚟", "🚃",
                "🚋", "🚞", "🚝", "🚄", "🚅", "🚈", "🚂", "🚆", "🚇", "🚊"
        ));

        // Objects
        categories.put("💡 Objects", Arrays.asList(
                "⌚", "📱", "📲", "💻", "⌨", "🖥", "🖨", "🖱", "🖲", "🕹",
                "🗜", "💽", "💾", "💿", "📀", "📼", "📷", "📸", "📹", "🎥",
                "📽", "🎞", "📞", "☎", "📟", "📠", "📺", "📻", "🎙", "🎚",
                "🎛", "🧭", "⏱", "⏲", "⏰", "🕰", "⌛", "⏳", "📡", "🔋"
        ));

        // Symbols & Hearts
        categories.put("❤️ Hearts", Arrays.asList(
                "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔",
                "❣️", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟", "☮️",
                "✝️", "☪️", "🕉", "☸️", "✡️", "🔯", "🕎", "☯️", "☦️", "🛐",
                "⛎", "♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐"
        ));

        return categories;
    }

    public static List<String> getAllEmojis() {
        List<String> allEmojis = new ArrayList<>();
        Map<String, List<String>> categories = getEmojiCategories();
        for (List<String> emojis : categories.values()) {
            allEmojis.addAll(emojis);
        }
        return allEmojis;
    }

    public static List<String> getRecentEmojis() {
        // For now, return some popular emojis
        // In a real app, you'd store and retrieve user's recent emojis from SharedPreferences
        return Arrays.asList(
                "😀", "😂", "❤️", "😍", "🔥", "👍", "😊", "🎉",
                "💯", "✨", "🙏", "👏", "💪", "🎊", "🥳", "😎"
        );
    }
}

