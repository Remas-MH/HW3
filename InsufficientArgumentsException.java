/*
 used if the user does not provide
 enough command line arguments
*/
public class InsufficientArgumentsException extends BookCatalogException {

    public InsufficientArgumentsException(String message) {
        super(message);
    }
}
