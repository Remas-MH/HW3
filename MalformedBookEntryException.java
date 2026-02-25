/*
 used when a line in the file
 does not follow the correct format
 like missing fields
 or invalid copies
*/
public class MalformedBookEntryException extends BookCatalogException {

    public MalformedBookEntryException(String message) {
        super(message);
    }
}