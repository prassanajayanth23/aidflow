public class Neighborhood {
    private String name, situation, danger, nearestWarehouse;
    private int population;
    private boolean roadOpen = true;

    public Neighborhood(String name, String situation, int population, String danger, String nearestWarehouse) {
        this.name = name; this.situation = situation; this.population = population;
        this.danger = danger; this.nearestWarehouse = nearestWarehouse;
    }

    public int getPriorityScore() {
        int base = danger.equals("CRITICAL") ? 4000 : danger.equals("HIGH") ? 3000
                : danger.equals("MEDIUM") ? 2000 : 1000;
        return base + population;
    }

    public void setDanger(String d) { danger = d; }
    public void setRoadOpen(boolean o) { roadOpen = o; }
    public boolean isRoadOpen() { return roadOpen; }
    public String getName() { return name; }
    public String getSituation() { return situation; }
    public int getPopulation() { return population; }
    public String getDanger() { return danger; }
    public String getNearestWarehouse() { return nearestWarehouse; }
}