/*
 used if the catalog file
 does not end with txt
*/
public class InvalidFileNameException extends BookCatalogException {

    public InvalidFileNameException(String message) {
        super(message);
    }
}