public class HotDogStand {
    private String stand_id;
    private int sell;
     
    HotDogStand(String stand_id, int sell) {
        this.stand_id = stand_id;
        this.sell = sell;
    }

    public void just_sold() {
        ++sell;
    }
    
    public int getSell() {
        return sell;
    }

    public String getStand_id() {
        return stand_id;
    }
}
