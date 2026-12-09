class Book extends Publication {
    int pageCount;

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void display() {
        super.display();
        System.out.println("Page Count: " + pageCount);
    }
}
