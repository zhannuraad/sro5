import java.util.*;

class Person {
    protected String id;
    protected String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

class Passenger extends Person implements Comparable<Passenger> {
    private String passportNumber;
    private int loyaltyPoints;

    public Passenger(String id, String name, String passportNumber, int loyaltyPoints) {
        super(id, name);
        this.passportNumber = passportNumber;
        this.loyaltyPoints = loyaltyPoints;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    @Override
    public int compareTo(Passenger other) {
        return Integer.compare(other.loyaltyPoints, this.loyaltyPoints);
    }

    @Override
    public String toString() {
        return name + " (" + passportNumber + "), баллы: " + loyaltyPoints;
    }
}

class Employee extends Person {
    private String role;
    private double salary;

    public Employee(String id, String name, String role, double salary) {
        super(id, name);
        this.role = role;
        this.salary = salary;
    }
}

class Flight {
    private String flightNumber;
    private String departure;
    private String destination;
    private int capacity;
    private List<Passenger> passengers = new ArrayList<>();

    public Flight(String flightNumber, String departure, String destination, int capacity) {
        this.flightNumber = flightNumber;
        this.departure = departure;
        this.destination = destination;
        this.capacity = capacity;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public boolean addPassenger(Passenger p) {
        if (passengers.size() >= capacity) return false;
        return passengers.add(p);
    }

    public boolean removePassenger(Passenger p) {
        return passengers.remove(p);
    }

    public List<Passenger> getPassengers() {
        return passengers;
    }
}

class BookingSystem {
    private Map<String, Flight> flights = new HashMap<>();

    public void addFlight(Flight f) {
        flights.put(f.getFlightNumber(), f);
    }

    public void bookTicket(Passenger p, String flightNumber) {
        Flight f = flights.get(flightNumber);
        if (f == null) {
            System.out.println(" Рейс не найден!");
            return;
        }
        if (f.addPassenger(p)) {
            System.out.println(" Билет забронирован: " + p.getName());
        } else {
            System.out.println("Мест нет на рейсе " + flightNumber);
        }
    }

    public void cancelTicket(Passenger p, String flightNumber) {
        Flight f = flights.get(flightNumber);
        if (f == null) {
            System.out.println(" Рейс не найден!");
            return;
        }
        if (f.removePassenger(p)) {
            System.out.println(" Бронирование отменено: " + p.getName());
        } else {
            System.out.println(" Этот пассажир не найден в списке рейса.");
        }
    }

    public List<Passenger> getPassengers(String flightNumber) {
        Flight f = flights.get(flightNumber);
        if (f != null) return f.getPassengers();
        return Collections.emptyList();
    }

    public List<Passenger> getTopPassengers(int n) {
        PriorityQueue<Passenger> pq = new PriorityQueue<>(Comparator.comparingInt(Passenger::getLoyaltyPoints).reversed());
        for (Flight f : flights.values()) {
            pq.addAll(f.getPassengers());
        }
        List<Passenger> top = new ArrayList<>();
        for (int i = 0; i < n && !pq.isEmpty(); i++) {
            top.add(pq.poll());
        }
        return top;
    }
}

public class MainBooking{
    public static void main(String[] args) {
        BookingSystem system = new BookingSystem();

        Flight f1 = new Flight("KZ101", "Almaty", "Astana", 2);
        system.addFlight(f1);

        Passenger p1 = new Passenger("1", "Жаннур", "A12345", 1200);
        Passenger p2 = new Passenger("2", "Айдар", "B67890", 800);
        Passenger p3 = new Passenger("3", "Мадина", "C11111", 300);

        system.bookTicket(p1, "KZ101");
        system.bookTicket(p2, "KZ101");
        system.bookTicket(p3, "KZ101"); // рейс толы

        System.out.println("\n Пассажиры рейса KZ101:");
        for (Passenger p : system.getPassengers("KZ101")) {
            System.out.println(" - " + p);
        }

        System.out.println("\n Топ пассажиров по баллам:");
        for (Passenger p : system.getTopPassengers(2)) {
            System.out.println(" - " + p);
        }
    }
}
