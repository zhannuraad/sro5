
import java.util.*;
import java.util.stream.Collectors;

abstract class Item {
    protected String id;
    protected String title;
    protected int year;

    public Item(String id, String title, int year) {
        this.id = id;
        this.title = title;
        this.year = year;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getYear() { return year; }

    @Override
    public String toString() {
        return title + " (" + year + ")";
    }
}

interface Borrowable {
    void borrow(String userId);
    void returnItem();
    boolean isAvailable();
}

class Book extends Item implements Borrowable {
    private String author;
    private String genre;
    private boolean available = true;
    private String borrowedBy = null;

    public Book(String id, String title, int year, String author, String genre) {
        super(id, title, year);
        this.author = author;
        this.genre = genre;
    }

    @Override
    public void borrow(String userId) {
        if (!available) {
            System.out.println("Кітап қазір бос емес: " + title);
            return;
        }
        available = false;
        borrowedBy = userId;
        System.out.println(" " + title + " пайдаланушыға берілді: " + userId);
    }

    @Override
    public void returnItem() {
        available = true;
        borrowedBy = null;
        System.out.println(" Кітап қайтарылды: " + title);
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return super.toString() + " — " + author + " [" + genre + "]";
    }
}

class Magazine extends Item {
    private int issueNumber;

    public Magazine(String id, String title, int year, int issueNumber) {
        super(id, title, year);
        this.issueNumber = issueNumber;
    }

    @Override
    public String toString() {
        return super.toString() + " (выпуск №" + issueNumber + ")";
    }
}

class Library {
    private Map<String, Item> items = new HashMap<>();
    private Map<String, List<Item>> borrowedByUser = new HashMap<>();
    private Set<String> userIds = new HashSet<>();

    public void addItem(Item item) {
        items.put(item.getId(), item);
    }

    public void removeItem(String id) {
        items.remove(id);
    }

    public List<Item> searchByTitle(String keyword) {
        return items.values().stream()
                .filter(i -> i.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public void borrowItem(String itemId, String userId) {
        Item item = items.get(itemId);
        if (!(item instanceof Borrowable)) {
            System.out.println(" Бұл зат үйге берілмейді!");
            return;
        }
        Borrowable book = (Borrowable) item;
        List<Item> userItems = borrowedByUser.getOrDefault(userId, new ArrayList<>());
        if (userItems.size() >= 3) {
            System.out.println("Пайдаланушы 3 кітаптан артық ала алмайды!");
            return;
        }
        if (book.isAvailable()) {
            book.borrow(userId);
            userItems.add(item);
            borrowedByUser.put(userId, userItems);
            userIds.add(userId);
        }
    }

    public void returnItem(String itemId, String userId) {
        Item item = items.get(itemId);
        if (item instanceof Borrowable) {
            ((Borrowable) item).returnItem();
            borrowedByUser.getOrDefault(userId, new ArrayList<>()).remove(item);
        }
    }

    public void sortBooksByYear() {
        TreeSet<Book> sorted = new TreeSet<>(Comparator.comparingInt(Book::getYear));
        for (Item item : items.values()) {
            if (item instanceof Book) sorted.add((Book) item);
        }
        System.out.println("\n Кітаптар (жыл бойынша):");
        for (Book b : sorted) {
            System.out.println(" - " + b);
        }
    }
}
public class LibraryApp {
    public static void main(String[] args) {
        Library lib = new Library();

        Book b1 = new Book("1", "Java Basics", 2020, "Smith", "Programming");
        Book b2 = new Book("2", "Algorithms", 2018, "Knuth", "CS");
        Book b3 = new Book("3", "Database Systems", 2021, "Elmasri", "IT");
        Magazine m1 = new Magazine("4", "Science Today", 2024, 15);

        lib.addItem(b1);
        lib.addItem(b2);
        lib.addItem(b3);
        lib.addItem(m1);

        lib.borrowItem("1", "user01");
        lib.borrowItem("2", "user01");
        lib.borrowItem("3", "user01");
        lib.borrowItem("4", "user01"); // журнал нельзя брать

        lib.returnItem("1", "user01");

        System.out.println("\n Іздеу нәтижесі ('java'):");
        for (Item i : lib.searchByTitle("java")) {
            System.out.println(" - " + i);
        }

        lib.sortBooksByYear();
    }
}
