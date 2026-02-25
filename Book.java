/*
 simple book class
 just stores the basic info
 title author isbn copies
 nothing complicated here
*/
public class Book {

    private final String title;
    private final String author;
    private final String isbn;
    private final int copies;

    /*
     constructor
     saves the values we pass
    */
    public Book(String title, String author, String isbn, int copies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.copies = copies;
    }

    // simple getters

    public String getTitle() { return title; }

    public String getAuthor() { return author; }

    public String getIsbn() { return isbn; }

    public int getCopies() { return copies; }

    /*
     this helps me write the book back to the file
    */
    public String toFileLine() {
        return title + ":" + author + ":" + isbn + ":" + copies;
    }
}