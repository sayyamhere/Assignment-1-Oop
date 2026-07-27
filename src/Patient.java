/**
 * Basic patient details used by an appointment.
 *
 * The class is immutable: both fields are private and final, there are no
 * setters, and the only way to supply the values is through the constructor.
 * Callers check details first with the static isValid... methods, which is how
 * AppointmentManager rejects a booking before any object is created.
 */
public class Patient {
    /** A mobile number is digits only, and this many of them. */
    private static final int MIN_PHONE_DIGITS = 8;
    private static final int MAX_PHONE_DIGITS = 15;

    /** Stand-in values used when a caller supplies details that fail validation. */
    private static final String UNKNOWN_NAME = "Unknown";
    private static final String NO_PHONE = "00000000";

    private final String name;
    private final String mobilePhone;

    /**
     * Creates a patient. Details that fail validation are replaced with a
     * stand-in value, so a Patient object is always complete.
     *
     * @param name the patient's full name
     * @param mobilePhone the patient's mobile number, digits only
     */
    public Patient(String name, String mobilePhone) {
        this.name = isValidName(name) ? name.trim() : UNKNOWN_NAME;
        this.mobilePhone = isValidMobilePhone(mobilePhone)
                ? mobilePhone.trim() : NO_PHONE;
    }

    public String getName() {
        return name;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    /** True when a name has been supplied and is not just blank space. */
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /**
     * True when the number is present, contains only digits, and its length is
     * within the accepted range.
     */
    public static boolean isValidMobilePhone(String phone) {
        if (phone == null) {
            return false;
        }

        String checkedPhone = phone.trim();
        if (checkedPhone.length() < MIN_PHONE_DIGITS
                || checkedPhone.length() > MAX_PHONE_DIGITS) {
            return false;
        }

        for (int index = 0; index < checkedPhone.length(); index++) {
            if (!Character.isDigit(checkedPhone.charAt(index))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return name + " (mobile " + mobilePhone + ")";
    }
}
