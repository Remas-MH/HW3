/*
 base exception for this project
 all custom exceptions extend from this
*/
public class BookCatalogException extends Exception {

    public BookCatalogException(String message) {
        super(message);
    }
}