/*
 used if more than one book
 has the same isbn
*/
public class DuplicateISBNException extends BookCatalogException {

    public DuplicateISBNException(String message) {
        super(message);
    }
}
