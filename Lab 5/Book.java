public class Book {
    private String author;
    private String[] chapter;

    Book() {
        author = null;
        chapter = null;
    }

    Book(String author,String[] chapter) {
        this.author = author;
        this.chapter = chapter;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }
    
    public void setChapter(String[] chapter) {
        this.chapter = chapter;
    }

    public String[] getChapter() {
        return chapter;
    }

    public boolean compare_author(Book book) {
        if (this.author == book.author) {
            return true;
        }
        return false;       
    }

    public Book comapre_chapter(Book book){
        if (this.chapter.length >= book.chapter.length) {
            return this;
        }else {
            return book;
        }

    }
    

}
