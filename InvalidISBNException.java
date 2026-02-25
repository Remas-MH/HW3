/*
 used when isbn is wrong
 either not 13 digits
 or contains letters
*/
public class InvalidISBNException extends BookCatalogException {

    public InvalidISBNException(String message) {
        super(message);
    }
}
