import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AllocationService service = new AllocationService();

        try { Database.initialize(); } catch (DatabaseException e) {
            System.out.println("FATAL: DB init failed — " + e.getMessage()); return;
        }

        Repository repo = new Repository();
        Neighborhood[] areas;
        ReliefCenter[] warehouses;

        try {
            areas = repo.loadNeighborhoods();
            warehouses = repo.loadWarehouses();
        } catch (DatabaseException e) {
            System.out.println("FATAL: load failed — " + e.getMessage()); return;
        }

        if (areas.length == 0) {
            areas = new Neighborhood[] {
                    new Neighborhood("Harbor District", "Coastal flooding, homes submerged", 500, "CRITICAL", "Bayport Central"),
                    new Neighborhood("Old Town",        "Power outage, roads blocked",     700, "HIGH",     "Bayport Central")
            };
            warehouses = new ReliefCenter[] {
                    new ReliefCenter("Bayport Central", 300, 350, 25)
            };
            for (Neighborhood n : areas) repo.saveNeighborhood(n);
            for (ReliefCenter w : warehouses) repo.saveWarehouse(w);
        }

        ResourceRequest[] requests = new ResourceRequest[500];
        int count = repo.loadRequests(areas, requests);

        while (true) {
            ConsoleUI.clear();
            int totalFood = 0, totalWater = 0, totalMed = 0;
            for (int i = 0; i < warehouses.length; i++) {
                totalFood += warehouses[i].getFood();
                totalWater += warehouses[i].getWater();
                totalMed += warehouses[i].getMedical();
            }

            System.out.println("\n  " + ConsoleUI.BOLD + "AIDFLOW DISPATCH OS (CONSOLE MODE)" + ConsoleUI.RESET);
            System.out.println(ConsoleUI.GRAY + "  ─────────────────────────────────────────────────────────────" + ConsoleUI.RESET);
            System.out.printf("  " + ConsoleUI.GRAY + "FOOD " + ConsoleUI.RESET + " %s %d%n", ConsoleUI.bar(totalFood, 1000, 30), totalFood);
            System.out.printf("  " + ConsoleUI.GRAY + "WATER" + ConsoleUI.RESET + " %s %d%n", ConsoleUI.bar(totalWater, 1000, 30), totalWater);
            System.out.println(ConsoleUI.GRAY + "  ─────────────────────────────────────────────────────────────" + ConsoleUI.RESET);

            System.out.println("  " + ConsoleUI.BOLD + "1" + ConsoleUI.RESET + " Overview       " + ConsoleUI.BOLD + "3" + ConsoleUI.RESET + " " + ConsoleUI.GREEN + "Run Dispatch" + ConsoleUI.RESET);
            System.out.println("  " + ConsoleUI.BOLD + "0" + ConsoleUI.RESET + " Exit");
            System.out.println(ConsoleUI.GRAY + "  ─────────────────────────────────────────────────────────────" + ConsoleUI.RESET);

            int choice = readInt(sc, ConsoleUI.GRAY + "  ❯ " + ConsoleUI.RESET + "Command: ", 0, 3);

            if (choice == 1) {
                System.out.println("\n  AREAS:");
                for (Neighborhood a : areas) {
                    System.out.println("  - " + a.getName() + " [" + a.getDanger() + "] Score: " + a.getPriorityScore());
                }
                pause(sc);
            } else if (choice == 3) {
                service.dispatch(requests, count, warehouses);
                for (ReliefCenter w : warehouses) repo.saveWarehouse(w);
                for (int i = 0; i < count; i++) repo.updateRequest(requests[i]);
                pause(sc);
            } else if (choice == 0) {
                break;
            }
        }
        sc.close();
    }

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextInt()) {
                int v = sc.nextInt();
                sc.nextLine();
                if (v >= min && v <= max) return v;
                System.out.println("  Enter " + min + " to " + max + ".");
            } else {
                System.out.println("  Numbers only.");
                sc.nextLine();
            }
        }
    }

    private static void pause(Scanner sc) {
        System.out.print(ConsoleUI.GRAY + "\n  Press Enter to continue..." + ConsoleUI.RESET);
        sc.nextLine();
    }
}