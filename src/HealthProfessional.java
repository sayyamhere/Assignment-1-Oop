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

    /** Stand-in values used when a caller supplies details that fail validation. */
    private static final int UNKNOWN_ID = 0;
    private static final String UNKNOWN_NAME = "Unknown";

    private final int id;
    private final String name;
    private final String[] workDays;

    /**
     * Creates a professional who works on the supplied days.
     *
     * Callers should check the details first with {@link #isValidId(int)},
     * {@link #isValidName(String)} and {@link #isValidWorkDays(String[])}.
     * Anything invalid is replaced by a safe default so that a professional
     * object is always complete and consistent.
     *
     * @param id positive, numeric professional identifier
     * @param name professional's full name
     * @param workDays one or more valid weekday names
     */
    public HealthProfessional(int id, String name, String[] workDays) {
        this.id = isValidId(id) ? id : UNKNOWN_ID;
        this.name = isValidName(name) ? name.trim() : UNKNOWN_NAME;
        this.workDays = copyWorkDays(workDays);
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

    /** True when the supplied text is present and not just blank space. */
    public static boolean isValidText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** Professional IDs are numbers only and must be positive. */
    public static boolean isValidId(int id) {
        return id > 0;
    }

    public static boolean isValidName(String name) {
        return isValidText(name);
    }

    /** True when the supplied day matches one of the seven weekday names. */
    public static boolean isValidDay(String day) {
        if (!isValidText(day)) {
            return false;
        }

        for (String validDay : VALID_DAYS) {
            if (validDay.equalsIgnoreCase(day.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * True when the array holds at least one day, every entry names a real
     * weekday, and no day is listed twice.
     */
    public static boolean isValidWorkDays(String[] days) {
        if (days == null || days.length == 0) {
            return false;
        }

        for (int index = 0; index < days.length; index++) {
            if (!isValidDay(days[index])) {
                return false;
            }

            for (int earlier = 0; earlier < index; earlier++) {
                if (canonicalDay(days[earlier]).equals(canonicalDay(days[index]))) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Copies the supplied days into the object, converting each to its
     * standard spelling. Invalid input falls back to the default roster so
     * the object always holds a usable set of days.
     */
    private String[] copyWorkDays(String[] suppliedDays) {
        String[] daysToUse = isValidWorkDays(suppliedDays)
                ? suppliedDays : DEFAULT_WORK_DAYS;

        String[] copiedDays = new String[daysToUse.length];
        for (int index = 0; index < daysToUse.length; index++) {
            copiedDays[index] = canonicalDay(daysToUse[index]);
        }
        return copiedDays;
    }

    /** Returns the standard spelling of a day, for example "monday" to "Monday". */
    private static String canonicalDay(String day) {
        for (String validDay : VALID_DAYS) {
            if (validDay.equalsIgnoreCase(day.trim())) {
                return validDay;
            }
        }
        return day.trim();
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

