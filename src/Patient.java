/** Immutable basic patient details used by an appointment. */
public class Patient {
    private final String name;
    private final String mobilePhone;

    public Patient(String name, String mobilePhone) {
        this.name = requireText(name, "Patient name");
        this.mobilePhone = validateMobilePhone(mobilePhone);
    }

    public String getName() {
        return name;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private String validateMobilePhone(String phone) {
        String checkedPhone = requireText(phone, "Patient mobile phone");
        if (checkedPhone.length() < 8 || checkedPhone.length() > 15) {
            throw new IllegalArgumentException(
                    "Patient mobile phone must contain 8 to 15 digits.");
        }

        for (int index = 0; index < checkedPhone.length(); index++) {
            if (!Character.isDigit(checkedPhone.charAt(index))) {
                throw new IllegalArgumentException(
                        "Patient mobile phone must contain digits only.");
            }
        }
        return checkedPhone;
    }

    @Override
    public String toString() {
        return name + " (mobile " + mobilePhone + ")";
    }
}

