class Tape extends Publication {
    double playingTime;

    public void setPlayingTime(double playingTime) {
        this.playingTime = playingTime;
    }

    public double getPlayingTime() {
        return playingTime;
    }

    public void display() {
        super.display();
        System.out.println("Playing Time (mins): " + playingTime);
    }
}