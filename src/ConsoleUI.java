public class ConsoleUI {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";

    // Standard, muted terminal colors
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String GRAY = "\u001B[90m";

    public static void clear() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static String pad(String text, int width) {
        String cleanText = text.replaceAll("\u001B\\[[;\\d]*m", "");
        int padding = width - cleanText.length();
        if (padding < 0) padding = 0;
        StringBuilder sb = new StringBuilder(text);
        for (int i = 0; i < padding; i++) sb.append(" ");
        return sb.toString();
    }

    public static String bar(int current, int max, int width) {
        if (max <= 0) max = 1;
        int filled = (int) Math.round((double) current / max * width);
        if (filled > width) filled = width;
        if (filled < 0) filled = 0;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < filled; i++) sb.append("█");
        for (int i = 0; i < width - filled; i++) sb.append("░");

        String color = (filled > width / 2) ? GREEN : (filled > width / 4) ? YELLOW : RED;
        return color + sb.toString() + RESET;
    }

    public static String tagDanger(String danger) {
        if (danger.equals("CRITICAL")) return RED + BOLD + "CRITICAL" + RESET;
        if (danger.equals("HIGH"))     return YELLOW + "HIGH" + RESET;
        if (danger.equals("MEDIUM"))   return BLUE + "MEDIUM" + RESET;
        return GRAY + "LOW" + RESET;
    }

    public static String tagStatus(String status) {
        if (status.equals("DONE"))    return GREEN + "DONE" + RESET;
        if (status.equals("BLOCKED")) return RED + "BLOCKED" + RESET;
        if (status.equals("WAITING")) return YELLOW + "WAITING" + RESET;
        return BLUE + "PARTIAL" + RESET;
    }

    public static String tagRoad(boolean isOpen) {
        return isOpen ? GREEN + "OPEN" + RESET : RED + "CLOSED" + RESET;
    }
}