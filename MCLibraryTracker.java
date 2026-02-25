import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/*
 this is the multi threaded version of my library tracker
 one thread reads the file and fills the list
 the second thread waits then performs the operation
 I used join so they do not run at the same time
 after everything finishes I print statistics
*/
public class MCLibraryTracker {

    // counters to track what happened during execution
    private static int validRecords = 0;
    private static int searchResults = 0;
    private static int booksAdded = 0;
    private static int errorsCount = 0;

    /*
     args 0 is the catalog file
     args 1 is the operation search or add
    */
    public static void main(String[] args) {

        Path catalogPath = null;
        List<Book> catalog = new ArrayList<>();

        try {

            if (args == null || args.length < 2) {
                throw new InsufficientArgumentsException("At least 2 arguments are required");
            }

            catalogPath = Paths.get(args[0]);

            if (!args[0].toLowerCase().endsWith(".txt")) {
                throw new InvalidFileNameException("Catalog file must end with txt");
            }

            if (!Files.exists(catalogPath)) {
                Files.createFile(catalogPath);
            }

            String operation = args[1].trim();

            Thread fileThread = new Thread(new FileReaderTask(catalogPath, catalog));
            Thread opThread   = new Thread(new OperationAnalyzerTask(catalogPath, catalog, operation));

            fileThread.start();
            fileThread.join();

            opThread.start();
            opThread.join();

        } catch (BookCatalogException e) {

            errorsCount++;
            System.out.println(e.getClass().getSimpleName() + " " + e.getMessage());

            logError(catalogPath,
                    e.getClass().getSimpleName(),
                    e.getMessage(),
                    (args != null && args.length > 1) ? args[1] : "invalid input");

        } catch (Exception e) {

            errorsCount++;
            System.out.println("UnexpectedError " + e.getMessage());
        }

        printStatistics();
    }

    /*
     this thread reads the file and builds the shared list
    */
    private static class FileReaderTask implements Runnable {

        private final Path path;
        private final List<Book> catalog;

        public FileReaderTask(Path path, List<Book> catalog) {
            this.path = path;
            this.catalog = catalog;
        }

        @Override
        public void run() {

            try {

                List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

                for (String line : lines) {

                    if (line == null) continue;

                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) continue;

                    try {
                        Book b = parseLine(trimmed);
                        catalog.add(b);
                        validRecords++;
                    } catch (BookCatalogException e) {
                        errorsCount++;
                        logError(path, e.getClass().getSimpleName(), e.getMessage(), trimmed);
                    }
                }

            } catch (Exception e) {

                errorsCount++;
                logError(path, "FileReadError", e.getMessage(), "reading catalog");
            }
        }
    }

    /*
     this thread performs the operation after the file is ready
     it either adds a book or searche
    */
    private static class OperationAnalyzerTask implements Runnable {

        private final Path path;
        private final List<Book> catalog;
        private final String operation;

        public OperationAnalyzerTask(Path path, List<Book> catalog, String operation) {
            this.path = path;
            this.catalog = catalog;
            this.operation = operation;
        }

        @Override
        public void run() {

            try {

                if (operation.split(":").length == 4) {

                    Book newBook = parseLine(operation);
                    catalog.add(newBook);

                    catalog.sort(Comparator.comparing(Book::getTitle,
                            String.CASE_INSENSITIVE_ORDER));

                    writeCatalogToFile(path, catalog);

                    booksAdded++;
                    printSingle(newBook);
                    return;
                }

                if (operation.length() == 13) {

                    if (!isDigits(operation)) {
                        throw new InvalidISBNException("ISBN must contain only digits");
                    }

                    Book result = searchByISBNInList(catalog, operation);

                    if (result != null) searchResults = 1;

                    printSingle(result);
                    return;
                }

                List<Book> results = searchByTitleInList(catalog, operation);
                searchResults = results.size();
                printList(results);

            } catch (BookCatalogException e) {

                errorsCount++;
                System.out.println(e.getClass().getSimpleName() + " " + e.getMessage());
                logError(path, e.getClass().getSimpleName(), e.getMessage(), operation);

            } catch (Exception e) {

                errorsCount++;
                System.out.println("UnexpectedError " + e.getMessage());
                logError(path, "UnexpectedError", e.getMessage(), operation);
            }
        }
    }

    /*
     checks if string contins only digits
    */
    private static boolean isDigits(String s) {
        for (char c : s.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return true;
    }

    /*
     validat one line and builds a Book object
    */
    private static Book parseLine(String line) throws BookCatalogException {

        String[] parts = line.split(":");

        if (parts.length != 4)
            throw new MalformedBookEntryException("Invalid record format");

        String title = parts[0].trim();
        String author = parts[1].trim();
        String isbn = parts[2].trim();
        String copiesStr = parts[3].trim();

        if (title.isEmpty() || author.isEmpty())
            throw new MalformedBookEntryException("Title or author cannot be empty");

        if (isbn.length() != 13 || !isDigits(isbn))
            throw new InvalidISBNException("ISBN must be exactly 13 digits");

        int copies;

        try {
            copies = Integer.parseInt(copiesStr);
        } catch (Exception e) {
            throw new MalformedBookEntryException("Copies must be a positive number");
        }

        if (copies <= 0)
            throw new MalformedBookEntryException("Copies must be greater than zero");

        return new Book(title, author, isbn, copies);
    }

    private static void writeCatalogToFile(Path path, List<Book> catalog) throws Exception {

        List<String> output = new ArrayList<>();

        for (Book b : catalog)
            output.add(b.toFileLine());

        Files.write(path, output, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
    }

    private static Book searchByISBNInList(List<Book> catalog, String isbn)
            throws DuplicateISBNException {

        Book found = null;
        int count = 0;

        for (Book b : catalog) {
            if (b.getIsbn().equals(isbn)) {
                found = b;
                count++;
            }
        }

        if (count > 1)
            throw new DuplicateISBNException("Duplicate ISBN found");

        return found;
    }

    private static List<Book> searchByTitleInList(List<Book> catalog, String keyword) {

        List<Book> results = new ArrayList<>();

        for (Book b : catalog) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(b);
            }
        }

        results.sort(Comparator.comparing(Book::getTitle,
                String.CASE_INSENSITIVE_ORDER));

        return results;
    }

    private static void printHeader() {
        System.out.printf("%-30s %-20s %-13s %s%n",
                "Title", "Author", "ISBN", "Copies");
        System.out.println("--------------------------------------------------------------");
    }

    private static void printSingle(Book b) {

        printHeader();

        if (b == null) {
            System.out.println("(no results)");
            return;
        }

        System.out.printf("%-30s %-20s %-13s %d%n",
                b.getTitle(),
                b.getAuthor(),
                b.getIsbn(),
                b.getCopies());
    }

    private static void printList(List<Book> books) {

        printHeader();

        if (books == null || books.isEmpty()) {
            System.out.println("(no results)");
            return;
        }

        for (Book b : books) {
            System.out.printf("%-30s %-20s %-13s %d%n",
                    b.getTitle(),
                    b.getAuthor(),
                    b.getIsbn(),
                    b.getCopies());
        }
    }

    private static void logError(Path path, String type, String message, String input) {

        try {

            Path logPath;

            if (path != null && path.getParent() != null) {
                logPath = path.getParent().resolve("errors.log");
            } else {
                logPath = Paths.get("errors.log");
            }

            String line = type + " | " + message + " | " + input + System.lineSeparator();

            Files.writeString(
                    logPath,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (Exception ignored) {
        }
    }

    private static void printStatistics() {

        System.out.println();
        System.out.println("Statistics");
        System.out.println("Valid records processed " + validRecords);
        System.out.println("Search results " + searchResults);
        System.out.println("Books added " + booksAdded);
        System.out.println("Errors encountered " + errorsCount);
        System.out.println("Thank you for using MC Library Tracker");
    }
}