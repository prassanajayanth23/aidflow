public class AllocationService {

    public void dispatch(ResourceRequest[] requests, int count, ReliefCenter[] warehouses) {
        // Bubble sort
        for (int i = 0; i < count - 1; i++)
            for (int j = 0; j < count - 1 - i; j++)
                if (requests[j].getArea().getPriorityScore() < requests[j + 1].getArea().getPriorityScore()) {
                    ResourceRequest t = requests[j]; requests[j] = requests[j + 1]; requests[j + 1] = t;
                }

        // Allocation
        for (int i = 0; i < count; i++) {
            ResourceRequest r = requests[i];
            if (!r.getArea().isRoadOpen()) continue;
            int remaining = r.getRemaining();

            for (int j = 0; j < warehouses.length && remaining > 0; j++) {
                if (!warehouses[j].getName().equals(r.getArea().getNearestWarehouse())) continue;
                int g = warehouses[j].allocate(r.getItem(), remaining);
                r.recordDelivery(warehouses[j].getName(), g); remaining -= g;
            }
            for (int j = 0; j < warehouses.length && remaining > 0; j++) {
                if (warehouses[j].getName().equals(r.getArea().getNearestWarehouse())) continue;
                int g = warehouses[j].allocate(r.getItem(), remaining);
                r.recordDelivery(warehouses[j].getName(), g); remaining -= g;
            }
        }
        printReport(requests, count);
    }

    private void printReport(ResourceRequest[] requests, int count) {
        int totalNeeded = 0, totalDelivered = 0;

        System.out.println("\n" + ConsoleUI.SLATE + "  ╭──────────────────────────────────────────────────────────────────────────╮" + ConsoleUI.RESET);
        System.out.println(ConsoleUI.SLATE + "  │ " + ConsoleUI.RESET + ConsoleUI.BOLD + "OFFICIAL DISPATCH REPORT" + ConsoleUI.RESET + ConsoleUI.GRAY + "                                        │" + ConsoleUI.RESET);
        System.out.println(ConsoleUI.SLATE + "  ╰──────────────────────────────────────────────────────────────────────────╯" + ConsoleUI.RESET);

        System.out.println("  " + ConsoleUI.GRAY + ConsoleUI.pad("AREA", 17) + ConsoleUI.pad("DANGER", 14) + ConsoleUI.pad("ITEM", 9) + ConsoleUI.pad("DELIVERED", 12) + ConsoleUI.pad("STATUS", 12) + "SENT FROM" + ConsoleUI.RESET);

        for (int i = 0; i < count; i++) {
            ResourceRequest r = requests[i];
            totalNeeded += r.getNeeded();
            totalDelivered += r.getDelivered();
            String status = r.getStatus();

            System.out.print("  " + ConsoleUI.pad(r.getArea().getName(), 17));
            System.out.print(ConsoleUI.pad(ConsoleUI.tagDanger(r.getArea().getDanger()), 14));
            System.out.print(ConsoleUI.pad(r.getItem(), 9));
            System.out.print(ConsoleUI.pad(r.getDelivered() + " / " + r.getNeeded(), 12));
            System.out.print(ConsoleUI.pad(ConsoleUI.tagStatus(status), 12));

            String src = r.getSentFrom().isEmpty() ? ConsoleUI.GRAY + "-" + ConsoleUI.RESET : r.getSentFrom();
            System.out.println(src);

            if (status.equals("BLOCKED")) {
                ResourceRequest t = suggestReroute(r, requests, count);
                if (t != null) {
                    System.out.println(ConsoleUI.GRAY + "     └─> " + ConsoleUI.RESET + "Suggest reroute to " + ConsoleUI.BOLD + t.getArea().getName() + ConsoleUI.RESET + ConsoleUI.GRAY + " (needs " + t.getRemaining() + " " + t.getItem() + ")" + ConsoleUI.RESET);
                } else {
                    System.out.println(ConsoleUI.GRAY + "     └─> No reachable area needs " + r.getItem() + " right now." + ConsoleUI.RESET);
                }
            }
        }

        System.out.println(ConsoleUI.GRAY + "  ────────────────────────────────────────────────────────────────────────────" + ConsoleUI.RESET);
        System.out.printf("  TOTAL DELIVERED: %s%d / %d%s%n", ConsoleUI.BOLD, totalDelivered, totalNeeded, ConsoleUI.RESET);
        double rate = (totalNeeded == 0) ? 100 : ((double) totalDelivered / totalNeeded) * 100;
        System.out.printf("  EFFICIENCY RATE: %s %.1f%%%n", ConsoleUI.bar(totalDelivered, totalNeeded, 30), rate);
        System.out.println();
    }

    private ResourceRequest suggestReroute(ResourceRequest blocked, ResourceRequest[] requests, int count) {
        for (int i = 0; i < count; i++) {
            ResourceRequest r = requests[i];
            if (r == blocked || !r.getArea().isRoadOpen()) continue;
            if (!r.getItem().equals(blocked.getItem()) || r.getRemaining() <= 0) continue;
            return r;
        }
        return null;
    }
}