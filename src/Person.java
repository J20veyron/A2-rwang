import java.util.Objects;

/**
 * Abstract base class representing a person in the theme park (staff or visitor).
 * Encapsulates common identity and validation rules so no Person enters an invalid state.
 */
public abstract class Person {

    private static final int MIN_AGE = 1;
    private static final int MAX_AGE = 120;

    private final int id;
    private String name;
    private int age;

    /** Constructs a Person after validating numeric ID, name, and age. */
    protected Person(int id, String name, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException("Person ID must be a positive number, got: " + id);
        }
        this.id = id;
        this.name = validateCsvText(name, "Person name");
        this.age = validateAge(age);
    }

    /** Validates that a text field is non-null, non-blank, and free of ',' or ';' delimiters. */
    protected static String validateCsvText(String raw, String fieldLabel) {
        Objects.requireNonNull(raw, fieldLabel + " cannot be null.");
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException(fieldLabel + " cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    private static int validateAge(int candidateAge) {
        if (candidateAge < MIN_AGE || candidateAge > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Person age must be between " + MIN_AGE + " and " + MAX_AGE + ", got: " + candidateAge);
        }
        return candidateAge;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    /** Updates this person's name after validation and logs the state change. */
    public void setName(String name) {
        String oldName = this.name;
        this.name = validateCsvText(name, "Person name");
        System.out.println("[Person] Updated name for ID " + id + ": '" + oldName + "' -> '" + this.name + "'.");
    }

    public int getAge() { return age; }

    /** Updates this person's age after validation and logs the state change. */
    public void setAge(int age) {
        int oldAge = this.age;
        this.age = validateAge(age);
        System.out.println("[Person] Updated age for " + name + " (ID " + id + "): " + oldAge + " -> " + this.age + ".");
    }

    /** Returns a concise role label implemented by each concrete subclass. */
    public abstract String getRoleSummary();

    @Override
    public String toString() {
        return "[" + getRoleSummary() + "] ID: " + id + " | Name: " + name + " | Age: " + age;
    }
}
