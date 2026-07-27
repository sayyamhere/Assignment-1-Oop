/**
 * Represents the information and behaviour shared by every health professional.
 *
 * The class is abstract because the clinic should only create specific kinds of
 * professionals. Its fields are private and immutable so an object cannot be
 * changed into an invalid state after construction.
 */
public abstract class HealthProfessional {
    /** The only day names the clinic accepts. Shared by every professional. */
    private static final String[] VALID_DAYS = {
            "Monday", "Tuesday", "Wednesday", "Thursday",
            "Friday", "Saturday", "Sunday"
    };

    /** Used by the convenience constructor when no days are supplied. */
    private static final String[] DEFAULT_WORK_DAYS = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    };

    private final int id;
    private final String name;
    private final String[] workDays;

    /**
     * Creates a professional who works on the supplied days.
     *
     * @param id positive, numeric professional identifier
     * @param name professional's full name
     * @param workDays one or more valid weekday names
     */
    public HealthProfessional(int id, String name, String[] workDays) {
        if (id <= 0) {
            throw new IllegalArgumentException("Professional ID must be a positive number.");
        }

        this.id = id;
        this.name = requireText(name, "Professional name");
        this.workDays = validateAndCopyWorkDays(workDays);
    }

    /**
     * Convenience constructor for professionals who work Monday to Friday.
     */
    public HealthProfessional(int id, String name) {
        this(id, name, DEFAULT_WORK_DAYS);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Returns a defensive copy so callers cannot modify the object's work days.
     */
    public String[] getWorkDays() {
        return workDays.clone();
    }

    public boolean worksOn(String day) {
        if (day == null) {
            return false;
        }

        for (String workDay : workDays) {
            if (workDay.equalsIgnoreCase(day.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Each subclass supplies its own role name.
     */
    public abstract String getProfessionalType();

    /**
     * Each subclass demonstrates behaviour specific to that role.
     */
    public abstract String performDuty();

    public String getSummary() {
        return getProfessionalType() + " " + name + " (ID " + id + ")";
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private String[] validateAndCopyWorkDays(String[] suppliedDays) {
        if (suppliedDays == null || suppliedDays.length == 0) {
            throw new IllegalArgumentException("At least one work day is required.");
        }

        String[] checkedDays = new String[suppliedDays.length];
        for (int index = 0; index < suppliedDays.length; index++) {
            String canonicalDay = canonicalDay(suppliedDays[index]);

            for (int earlier = 0; earlier < index; earlier++) {
                if (checkedDays[earlier].equals(canonicalDay)) {
                    throw new IllegalArgumentException("Work days must not contain duplicates.");
                }
            }

            checkedDays[index] = canonicalDay;
        }
        return checkedDays;
    }

    private String canonicalDay(String day) {
        String checkedDay = requireText(day, "Work day");

        for (String validDay : VALID_DAYS) {
            if (validDay.equalsIgnoreCase(checkedDay)) {
                return validDay;
            }
        }

        throw new IllegalArgumentException("Invalid work day: " + checkedDay);
    }

    private String workDaysAsText() {
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < workDays.length; index++) {
            if (index > 0) {
                result.append(", ");
            }
            result.append(workDays[index]);
        }
        return result.toString();
    }

    /**
     * Professional IDs uniquely identify professionals throughout the system.
     */
    @Override
    public boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (!(otherObject instanceof HealthProfessional)) {
            return false;
        }

        HealthProfessional otherProfessional = (HealthProfessional) otherObject;
        return id == otherProfessional.id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return "Type: " + getProfessionalType()
                + "\nID: " + id
                + "\nName: " + name
                + "\nWork days: " + workDaysAsText();
    }
}

