package com.example.simplemessenger.util;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;
import android.widget.TextView;

public class AvatarHelper {

    // Material Design color palette for avatars
    private static final int[] AVATAR_COLORS = {
            Color.parseColor("#E91E63"), // Pink
            Color.parseColor("#9C27B0"), // Purple
            Color.parseColor("#673AB7"), // Deep Purple
            Color.parseColor("#3F51B5"), // Indigo
            Color.parseColor("#2196F3"), // Blue
            Color.parseColor("#03A9F4"), // Light Blue
            Color.parseColor("#00BCD4"), // Cyan
            Color.parseColor("#009688"), // Teal
            Color.parseColor("#4CAF50"), // Green
            Color.parseColor("#8BC34A"), // Light Green
            Color.parseColor("#FF9800"), // Orange
            Color.parseColor("#FF5722"), // Deep Orange
            Color.parseColor("#795548"), // Brown
            Color.parseColor("#607D8B"), // Blue Grey
    };

    /**
     * Get initials from a name (max 2 characters)
     */
    public static String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            // Single word - take first 2 characters
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        } else {
            // Multiple words - take first character of first two words
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
    }

    /**
     * Get a consistent color for a given name
     */
    public static int getColorForName(String name) {
        if (name == null || name.isEmpty()) {
            return AVATAR_COLORS[0];
        }
        
        // Use hashCode to get consistent color for same name
        int hash = Math.abs(name.hashCode());
        return AVATAR_COLORS[hash % AVATAR_COLORS.length];
    }

    /**
     * Set avatar with initials and color
     */
    public static void setAvatar(ImageView imageView, TextView textView, String name) {
        String initials = getInitials(name);
        int color = getColorForName(name);

        // Set initials text
        textView.setText(initials);
        textView.setTextColor(Color.WHITE);

        // Create circular background with color
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        
        imageView.setBackground(drawable);
        imageView.setImageDrawable(null); // Clear any existing image
    }

    /**
     * Create a gradient background for avatar
     */
    public static void setGradientAvatar(ImageView imageView, TextView textView, String name) {
        String initials = getInitials(name);
        int color = getColorForName(name);
        
        // Create a slightly lighter color for gradient
        int lighterColor = lightenColor(color, 0.2f);

        // Set initials text
        textView.setText(initials);
        textView.setTextColor(Color.WHITE);

        // Create circular gradient background
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{lighterColor, color}
        );
        drawable.setShape(GradientDrawable.OVAL);
        
        imageView.setBackground(drawable);
        imageView.setImageDrawable(null);
    }

    /**
     * Lighten a color by a factor (0.0 - 1.0)
     */
    private static int lightenColor(int color, float factor) {
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);

        red = Math.min(255, (int) (red + (255 - red) * factor));
        green = Math.min(255, (int) (green + (255 - green) * factor));
        blue = Math.min(255, (int) (blue + (255 - blue) * factor));

        return Color.rgb(red, green, blue);
    }

    /**
     * Get a lighter shade of the avatar color for online status background
     */
    public static int getLighterShade(String name) {
        int color = getColorForName(name);
        return lightenColor(color, 0.7f);
    }
}

