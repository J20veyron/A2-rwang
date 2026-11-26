import java.util.Objects;

/**
 * Abstract base class representing a person in the theme park (either staff or visitor).
 * Encapsulates common identity and validation rules so no Person object can enter an invalid state.
 */
public abstract class Person {

    /** Minimum valid age for any person in the park system. */
    private static final int MIN_AGE = 1;
    /** Maximum valid age for any person in the park system. */
    private static final int MAX_AGE = 120;

    private final int id;
    private String name;
    private int age;

    /**
     * Constructs a Person after validating their numeric ID, name, and age.
     *
     * @param id   unique positive numeric identifier
     * @param name full name (non-blank and free of ',' or ';' delimiters)
     * @param age  age in years (1 to 120 inclusive)
     * @throws IllegalArgumentException if any argument violates validation constraints
     */
    protected Person(int id, String name, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException("Person ID must be a positive number, got: " + id);
        }
        this.id = id;
        this.name = validateName(name);
        this.age = validateAge(age);
    }

    /**
     * Validates a person's name so it is non-null, non-blank, and safe for CSV serialization.
     *
     * @param rawName candidate name string
     * @return trimmed valid name
     */
    private static String validateName(String rawName) {
        Objects.requireNonNull(rawName, "Person name cannot be null.");
        String trimmed = rawName.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException("Person name cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    /**
     * Validates a person's age within [1, 120].
     *
     * @param candidateAge candidate age value
     * @return valid age
     */
    private static int validateAge(int candidateAge) {
        if (candidateAge < MIN_AGE || candidateAge > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Person age must be between " + MIN_AGE + " and " + MAX_AGE + ", got: " + candidateAge);
        }
        return candidateAge;
    }

    /**
     * Returns the unique numeric identifier of this person.
     *
     * @return numeric ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the full name of this person.
     *
     * @return person name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates this person's name after validation and logs the state change.
     *
     * @param name new valid name
     */
    public void setName(String name) {
        String oldName = this.name;
        this.name = validateName(name);
        System.out.println("[Person] Updated name for ID " + id + ": '" + oldName + "' -> '" + this.name + "'.");
    }

    /**
     * Returns the age of this person.
     *
     * @return age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Updates this person's age after validation and logs the state change.
     *
     * @param age new valid age (1 to 120)
     */
    public void setAge(int age) {
        int oldAge = this.age;
        this.age = validateAge(age);
        System.out.println("[Person] Updated age for " + name + " (ID " + id + "): " + oldAge + " -> " + this.age + ".");
    }

    /**
     * Returns a concise role label implemented by each concrete subclass.
     *
     * @return role summary string
     */
    public abstract String getRoleSummary();

    /**
     * Returns a formatted string showing all common details of this person.
     *
     * @return readable summary of ID, name, age, and role
     */
    @Override
    public String toString() {
        return "[" + getRoleSummary() + "] ID: " + id + " | Name: " + name + " | Age: " + age;
    }
}
