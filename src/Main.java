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

        // First run seeding
        if (areas.length == 0) {
            areas = new Neighborhood[] {
                    new Neighborhood("Harbor District", "Coastal flooding, homes submerged", 500, "CRITICAL", "Bayport Central"),
                    new Neighborhood("Old Town",        "Power outage, roads blocked",     700, "HIGH",     "Bayport Central"),
                    new Neighborhood("Market Square",   "Water rising in lower streets",    450, "MEDIUM",   "Bayport Central"),
                    new Neighborhood("Hillview",        "Safe high ground, sheltering evacuees", 350, "LOW", "Hillview Depot")
            };
            warehouses = new ReliefCenter[] {
                    new ReliefCenter("Bayport Central", 300, 350, 25),
                    new ReliefCenter("Hillview Depot",  200, 250, 15)
            };
            try {
                for (int i = 0; i < areas.length; i++) repo.saveNeighborhood(areas[i]);
                for (int i = 0; i < warehouses.length; i++) repo.saveWarehouse(warehouses[i]);
            } catch (DatabaseException e) {
                System.out.println("FATAL: seed failed — " + e.getMessage()); return;
            }
        }

        ResourceRequest[] requests = new ResourceRequest[500];
        int count;
        try { count = repo.loadRequests(areas, requests); }
        catch (DatabaseException e) { count = 0; }

        while (true) {
            ConsoleUI.clear();
            int totalFood = 0, totalWater = 0, totalMed = 0;
            for (int i = 0; i < warehouses.length; i++) {
                totalFood += warehouses[i].getFood();
                totalWater += warehouses[i].getWater();
                totalMed += warehouses[i].getMedical();
            }

            System.out.println(ConsoleUI.SLATE + "  ╭──────────────────────────────────────────────────────────────────────────╮" + ConsoleUI.RESET);
            System.out.println(ConsoleUI.SLATE + "  │ " + ConsoleUI.RESET + ConsoleUI.BOLD + "AIDFLOW DISPATCH OS" + ConsoleUI.RESET + ConsoleUI.GRAY + "                                      v1.0.4 │" + ConsoleUI.RESET);
            System.out.println(ConsoleUI.SLATE + "  ╰──────────────────────────────────────────────────────────────────────────╯" + ConsoleUI.RESET);

            System.out.printf("  %s FOOD %s %s %d%n", ConsoleUI.BOLD, ConsoleUI.RESET, ConsoleUI.bar(totalFood, 1000, 30), totalFood);
            System.out.printf("  %s WATER%s %s %d%n", ConsoleUI.BOLD, ConsoleUI.RESET, ConsoleUI.bar(totalWater, 1000, 30), totalWater);
            System.out.printf("  %s MED  %s %s %d%n", ConsoleUI.BOLD, ConsoleUI.RESET, ConsoleUI.bar(totalMed, 100, 30), totalMed);

            System.out.println(ConsoleUI.GRAY + "  ────────────────────────────────────────────────────────────────────────────" + ConsoleUI.RESET);
            System.out.println("  [" + ConsoleUI.SLATE + "1" + ConsoleUI.RESET + "] Overview Map      [" + ConsoleUI.SLATE + "2" + ConsoleUI.RESET + "] Add Request       [" + ConsoleUI.SLATE + "3" + ConsoleUI.RESET + "] " + ConsoleUI.CORAL + "RUN DISPATCH" + ConsoleUI.RESET);
            System.out.println("  [" + ConsoleUI.SLATE + "4" + ConsoleUI.RESET + "] Restock Depot     [" + ConsoleUI.SLATE + "5" + ConsoleUI.RESET + "] Change Danger     [" + ConsoleUI.SLATE + "6" + ConsoleUI.RESET + "] Toggle Roads");
            System.out.println("  [" + ConsoleUI.SLATE + "7" + ConsoleUI.RESET + "] Advance Time      [" + ConsoleUI.SLATE + "8" + ConsoleUI.RESET + "] Add Area          [" + ConsoleUI.SLATE + "9" + ConsoleUI.RESET + "] Add Warehouse");
            System.out.println("  [" + ConsoleUI.SLATE + "0" + ConsoleUI.RESET + "] Exit System");
            System.out.println(ConsoleUI.GRAY + "  ────────────────────────────────────────────────────────────────────────────" + ConsoleUI.RESET);

            int choice = readInt(sc, "  " + ConsoleUI.SLATE + "❯" + ConsoleUI.RESET + " Command: ", 0, 9);

            if (choice == 1) {
                ConsoleUI.clear();
                System.out.println(ConsoleUI.BOLD + "\n  CITY STATUS & LOGISTICS" + ConsoleUI.RESET);
                System.out.println(ConsoleUI.GRAY + "  ────────────────────────────────────────────────────────────────────────────" + ConsoleUI.RESET);
                System.out.println("  " + ConsoleUI.GRAY + ConsoleUI.pad("AREA", 17) + ConsoleUI.pad("DANGER", 14) + ConsoleUI.pad("POP", 7) + ConsoleUI.pad("SCORE", 7) + ConsoleUI.pad("ROAD", 9) + "DEPOT" + ConsoleUI.RESET);

                for (int i = 0; i < areas.length; i++) {
                    System.out.print("  " + ConsoleUI.pad(areas[i].getName(), 17));
                    System.out.print(ConsoleUI.pad(ConsoleUI.tagDanger(areas[i].getDanger()), 14));
                    System.out.print(ConsoleUI.pad(String.valueOf(areas[i].getPopulation()), 7));
                    System.out.print(ConsoleUI.pad(String.valueOf(areas[i].getPriorityScore()), 7));
                    System.out.print(ConsoleUI.pad(ConsoleUI.tagRoad(areas[i].isRoadOpen()), 9));
                    System.out.println(areas[i].getNearestWarehouse());
                }

                System.out.println(ConsoleUI.GRAY + "\n  ────────────────────────────────────────────────────────────────────────────" + ConsoleUI.RESET);
                System.out.println(ConsoleUI.BOLD + "  ACTIVE REQUESTS (" + count + ")" + ConsoleUI.RESET);
                System.out.println(ConsoleUI.GRAY + "  ────────────────────────────────────────────────────────────────────────────" + ConsoleUI.RESET);

                if (count == 0) {
                    System.out.println(ConsoleUI.GRAY + "  No active requests." + ConsoleUI.RESET);
                } else {
                    System.out.println("  " + ConsoleUI.GRAY + ConsoleUI.pad("AREA", 17) + ConsoleUI.pad("ITEM", 10) + ConsoleUI.pad("PROGRESS", 16) + "STATUS" + ConsoleUI.RESET);
                    for (int i = 0; i < count; i++) {
                        ResourceRequest r = requests[i];
                        System.out.print("  " + ConsoleUI.pad(r.getArea().getName(), 17));
                        System.out.print(ConsoleUI.pad(r.getItem(), 10));
                        System.out.print(ConsoleUI.pad(r.getDelivered() + " / " + r.getNeeded(), 16));
                        System.out.println(ConsoleUI.tagStatus(r.getStatus()));
                    }
                }
                pause(sc);

            } else if (choice == 2) {
                for (int i = 0; i < areas.length; i++)
                    System.out.println("    " + (i + 1) + ". " + areas[i].getName());
                int a = readInt(sc, "  Area (0-" + areas.length + "): ", 0, areas.length);
                if (a == 0) continue;

                int r = readInt(sc, "  Item (1.Food 2.Water 3.Medical 0.Back): ", 0, 3);
                if (r == 0) continue;
                String item = (r == 1) ? "FOOD" : (r == 2) ? "WATER" : "MEDICAL";
                int qty = readInt(sc, "  Units (1-5000): ", 1, 5000);

                if (count < requests.length) {
                    ResourceRequest newReq = new ResourceRequest(areas[a - 1], item, qty);
                    try { repo.saveRequest(newReq); requests[count++] = newReq; }
                    catch (DatabaseException e) { System.out.println("  Error: " + e.getMessage()); }
                }
                pause(sc);

            } else if (choice == 3) {
                if (count > 0) {
                    service.dispatch(requests, count, warehouses);
                    try {
                        for (int i = 0; i < warehouses.length; i++) repo.saveWarehouse(warehouses[i]);
                        for (int i = 0; i < count; i++) repo.updateRequest(requests[i]);
                    } catch (DatabaseException e) {}
                } else System.out.println("\n  No requests to dispatch.");
                pause(sc);

            } else if (choice == 4) {
                for (int i = 0; i < warehouses.length; i++) System.out.println("    " + (i + 1) + ". " + warehouses[i].getName());
                int w = readInt(sc, "  Warehouse (0-" + warehouses.length + "): ", 0, warehouses.length);
                if (w == 0) continue;
                int r = readInt(sc, "  Item (1.Food 2.Water 3.Medical): ", 1, 3);
                String item = (r == 1) ? "FOOD" : (r == 2) ? "WATER" : "MEDICAL";
                int qty = readInt(sc, "  Units: ", 1, 5000);
                warehouses[w - 1].restock(item, qty);
                try { repo.saveWarehouse(warehouses[w - 1]); } catch (DatabaseException e) {}
                pause(sc);

            } else if (choice == 5) {
                for (int i = 0; i < areas.length; i++) System.out.println("    " + (i + 1) + ". " + areas[i].getName());
                int a = readInt(sc, "  Area (0-" + areas.length + "): ", 0, areas.length);
                if (a == 0) continue;
                int d = readInt(sc, "  Level (1.CRITICAL 2.HIGH 3.MEDIUM 4.LOW): ", 1, 4);
                areas[a - 1].setDanger((d == 1) ? "CRITICAL" : (d == 2) ? "HIGH" : (d == 3) ? "MEDIUM" : "LOW");
                try { repo.saveNeighborhood(areas[a - 1]); } catch (DatabaseException e) {}
                pause(sc);

            } else if (choice == 6) {
                for (int i = 0; i < areas.length; i++)
                    System.out.println("    " + (i + 1) + ". " + areas[i].getName() + (areas[i].isRoadOpen() ? " [OPEN]" : " [CLOSED]"));
                int a = readInt(sc, "  Toggle area (0-" + areas.length + "): ", 0, areas.length);
                if (a == 0) continue;
                areas[a - 1].setRoadOpen(!areas[a - 1].isRoadOpen());
                try { repo.saveNeighborhood(areas[a - 1]); } catch (DatabaseException e) {}
                pause(sc);

            } else if (choice == 7) {
                System.out.println("\n  [ SIMULATING NEXT DAY ]");
                java.util.Random rand = new java.util.Random();

                for (int i = 0; i < areas.length; i++) {
                    Neighborhood n = areas[i];
                    int risk = n.getName().equals("Harbor District") ? 40 : n.getName().equals("Old Town") ? 10 : 0;
                    int roll = rand.nextInt(100);
                    if (roll < risk && n.isRoadOpen()) {
                        n.setRoadOpen(false);
                        try { repo.saveNeighborhood(n); } catch (DatabaseException e) {}
                        System.out.println("  ! Storm surge flooded " + n.getName() + "!");
                    } else if (roll > 90 && !n.isRoadOpen()) {
                        n.setRoadOpen(true);
                        try { repo.saveNeighborhood(n); } catch (DatabaseException e) {}
                        System.out.println("  ! Roads to " + n.getName() + " cleared.");
                    }
                }

                int newReqs = 0;
                for (int i = 0; i < areas.length && count < requests.length; i++) {
                    Neighborhood n = areas[i];
                    boolean hasPending = false;
                    for (int j = 0; j < count; j++) if (requests[j].getArea() == n && requests[j].getRemaining() > 0) hasPending = true;

                    if (!hasPending) {
                        int amt = n.getPopulation() / 5;
                        String item = rand.nextBoolean() ? "FOOD" : "WATER";
                        ResourceRequest newReq = new ResourceRequest(n, item, amt);
                        try { repo.saveRequest(newReq); requests[count++] = newReq; newReqs++; } catch (DatabaseException e) {}
                    }
                }
                if (newReqs > 0) System.out.println("  ! " + newReqs + " new requests received.");

                if (count > 0) {
                    System.out.println("  [ AUTO-DISPATCHING... ]");
                    service.dispatch(requests, count, warehouses);
                    try {
                        for (int i = 0; i < warehouses.length; i++) repo.saveWarehouse(warehouses[i]);
                        for (int i = 0; i < count; i++) repo.updateRequest(requests[i]);
                    } catch (DatabaseException e) {}
                }
                pause(sc);

            } else if (choice == 8) {
                System.out.println("\n  ADD NEW NEIGHBORHOOD");
                System.out.print("  Name: "); String newName = sc.nextLine();
                System.out.print("  Situation: "); String newSit = sc.nextLine();
                int newPop = readInt(sc, "  Population: ", 1, 100000);
                int d = readInt(sc, "  Danger (1.CRITICAL 2.HIGH 3.MEDIUM 4.LOW): ", 1, 4);
                String newDanger = (d == 1) ? "CRITICAL" : (d == 2) ? "HIGH" : (d == 3) ? "MEDIUM" : "LOW";

                for (int i = 0; i < warehouses.length; i++) System.out.println("    " + (i + 1) + ". " + warehouses[i].getName());
                int w = readInt(sc, "  Nearest Warehouse (1-" + warehouses.length + "): ", 1, warehouses.length);

                Neighborhood newArea = new Neighborhood(newName, newSit, newPop, newDanger, warehouses[w - 1].getName());
                try {
                    repo.saveNeighborhood(newArea);
                    Neighborhood[] biggerAreas = new Neighborhood[areas.length + 1];
                    for (int i = 0; i < areas.length; i++) biggerAreas[i] = areas[i];
                    biggerAreas[areas.length] = newArea;
                    areas = biggerAreas;
                    System.out.println("  Success: " + newName + " added.");
                } catch (DatabaseException e) {}
                pause(sc);

            } else if (choice == 9) {
                System.out.println("\n  ADD NEW WAREHOUSE");
                System.out.print("  Name: "); String wName = sc.nextLine();
                int f = readInt(sc, "  Initial Food: ", 0, 100000);
                int wa = readInt(sc, "  Initial Water: ", 0, 100000);
                int m = readInt(sc, "  Initial Medical: ", 0, 100000);

                ReliefCenter newWarehouse = new ReliefCenter(wName, f, wa, m);
                try {
                    repo.saveWarehouse(newWarehouse);
                    ReliefCenter[] biggerWarehouses = new ReliefCenter[warehouses.length + 1];
                    for (int i = 0; i < warehouses.length; i++) biggerWarehouses[i] = warehouses[i];
                    biggerWarehouses[warehouses.length] = newWarehouse;
                    warehouses = biggerWarehouses;
                    System.out.println("  Success: " + wName + " added.");
                } catch (DatabaseException e) {}
                pause(sc);

            } else if (choice == 0) {
                System.out.println("  Exited AidFlow.");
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
        System.out.print(ConsoleUI.GRAY + "\n  Press Enter..." + ConsoleUI.RESET);
        sc.nextLine();
    }
}