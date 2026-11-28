public class AllocationService {

    public void dispatch(ResourceRequest[] requests, int count, ReliefCenter[] warehouses) {
        // Bubble sort by priority score
        for (int i = 0; i < count - 1; i++)
            for (int j = 0; j < count - 1 - i; j++)
                if (requests[j].getArea().getPriorityScore() < requests[j + 1].getArea().getPriorityScore()) {
                    ResourceRequest t = requests[j]; requests[j] = requests[j + 1]; requests[j + 1] = t;
                }

        // Allocate: nearest first, then fallback to others
        for (int i = 0; i < count; i++) {
            ResourceRequest r = requests[i];
            if (!r.getArea().isRoadOpen()) continue;
            int remaining = r.getRemaining();

            for (int j = 0; j < warehouses.length && remaining > 0; j++) {
                if (!warehouses[j].getName().equals(r.getArea().getNearestWarehouse())) continue;
                int g = warehouses[j].allocate(r.getItem(), remaining);
                r.recordDelivery(warehouses[j].getName(), g);
                remaining -= g;
            }
            for (int j = 0; j < warehouses.length && remaining > 0; j++) {
                if (warehouses[j].getName().equals(r.getArea().getNearestWarehouse())) continue;
                int g = warehouses[j].allocate(r.getItem(), remaining);
                r.recordDelivery(warehouses[j].getName(), g);
                remaining -= g;
            }
        }

        printReport(requests, count);
    }

    private void printReport(ResourceRequest[] requests, int count) {
        int totalNeeded = 0, totalDelivered = 0, blockedCount = 0;
        int missingFood = 0, missingWater = 0, missingMed = 0;

        System.out.println("\n  ==================================================================================");
        System.out.println("    DISPATCH REPORT - BAYPORT");
        System.out.println("  ==================================================================================");
        System.out.printf("  %-4s %-17s %-10s %-9s %-11s %-10s %s%n",
                "#", "AREA", "DANGER", "ITEM", "DELIVERED", "STATUS", "SENT FROM");
        System.out.println("  ----------------------------------------------------------------------------------");

        for (int i = 0; i < count; i++) {
            ResourceRequest r = requests[i];
            totalNeeded += r.getNeeded();
            totalDelivered += r.getDelivered();
            String status = r.getStatus();

            if (status.equals("BLOCKED")) {
                blockedCount++;
            } else {
                int missing = r.getRemaining();
                if (missing > 0) {
                    if (r.getItem().equals("FOOD")) missingFood += missing;
                    else if (r.getItem().equals("WATER")) missingWater += missing;
                    else missingMed += missing;
                }
            }

            String src = r.getSentFrom().isEmpty() ? "-" : r.getSentFrom();
            System.out.printf("  %-4d %-17s %-10s %-9s %-11s %-10s %s%n",
                    (i + 1), r.getArea().getName(), r.getArea().getDanger(),
                    r.getItem(), r.getDelivered() + "/" + r.getNeeded(), status, src);

            if (status.equals("BLOCKED")) {
                ResourceRequest t = suggestReroute(r, requests, count);
                if (t != null)
                    System.out.printf("       -> suggest reroute to %s (%s, needs %d %s)%n",
                            t.getArea().getName(), t.getArea().getDanger(), t.getRemaining(), t.getItem());
                else
                    System.out.println("       -> no reachable area needs " + r.getItem() + " right now.");
            }
        }

        System.out.println("  ----------------------------------------------------------------------------------");
        System.out.println("  Delivered : " + totalDelivered + " / " + totalNeeded + " units");
        if (blockedCount > 0)
            System.out.println("  Road Alert: " + blockedCount + " request(s) blocked by flooded roads.");
        if (missingFood > 0 || missingWater > 0 || missingMed > 0) {
            System.out.print("  Shortage  : ");
            if (missingFood > 0) System.out.print(missingFood + " FOOD  ");
            if (missingWater > 0) System.out.print(missingWater + " WATER  ");
            if (missingMed > 0) System.out.print(missingMed + " MEDICAL");
            System.out.println();
        } else if (blockedCount == 0) {
            System.out.println("  Status    : All requests fulfilled");
        }
        System.out.println("  ==================================================================================");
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