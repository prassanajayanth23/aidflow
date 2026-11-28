public class ResourceRequest {
    private int id, needed, delivered;
    private Neighborhood area;
    private String item, sentFrom;

    public ResourceRequest(Neighborhood area, String item, int needed) {
        this(0, area, item, needed, 0, "");
    }

    public ResourceRequest(int id, Neighborhood area, String item, int needed, int delivered, String sentFrom) {
        this.id = id; this.area = area; this.item = item; this.needed = needed;
        this.delivered = delivered; this.sentFrom = sentFrom == null ? "" : sentFrom;
    }

    public void recordDelivery(String warehouse, int amount) {
        if (amount <= 0) return;
        delivered += amount;
        sentFrom = sentFrom.isEmpty() ? warehouse + " (" + amount + ")"
                : sentFrom + " + " + warehouse + " (" + amount + ")";
    }

    public int getRemaining() { return needed - delivered; }

    public String getStatus() {
        if (!area.isRoadOpen() && getRemaining() > 0) return "BLOCKED";
        if (delivered == 0) return "WAITING";
        if (delivered < needed) return "PARTIAL";
        return "DONE";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Neighborhood getArea() { return area; }
    public String getItem() { return item; }
    public int getNeeded() { return needed; }
    public int getDelivered() { return delivered; }
    public String getSentFrom() { return sentFrom; }
}