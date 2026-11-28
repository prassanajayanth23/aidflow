public class ConsoleUI {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String CORAL = "\u001B[38;5;203m";
    public static final String AMBER = "\u001B[38;5;214m";
    public static final String MINT  = "\u001B[38;5;114m";
    public static final String SLATE = "\u001B[38;5;61m";
    public static final String GRAY  = "\u001B[38;5;246m";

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
        String color = (filled > width / 2) ? MINT : (filled > width / 4) ? AMBER : CORAL;
        return color + sb.toString() + RESET;
    }

    public static String tagDanger(String danger) {
        if (danger.equals("CRITICAL")) return CORAL + BOLD + "● CRITICAL" + RESET;
        if (danger.equals("HIGH"))     return AMBER + "● HIGH    " + RESET;
        if (danger.equals("MEDIUM"))   return SLATE + "● MEDIUM  " + RESET;
        return GRAY + "● LOW     " + RESET;
    }

    public static String tagStatus(String status) {
        if (status.equals("DONE"))    return MINT + "DONE" + RESET;
        if (status.equals("BLOCKED")) return CORAL + "BLOCKED" + RESET;
        if (status.equals("WAITING")) return AMBER + "WAITING" + RESET;
        return SLATE + "PARTIAL" + RESET;
    }

    public static String tagRoad(boolean isOpen) {
        return isOpen ? MINT + "OPEN  " + RESET : CORAL + "CLOSED" + RESET;
    }
}