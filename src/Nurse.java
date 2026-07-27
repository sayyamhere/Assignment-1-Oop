/** A nurse who provides clinical care in a nominated ward. */
public class Nurse extends HealthProfessional {
    /** Used when the caller does not nominate a ward or registration level. */
    private static final String DEFAULT_REGISTRATION = "Registered Nurse";
    private static final String UNASSIGNED_WARD = "Ward to be assigned";

    private final String ward;
    private final String registrationLevel;

    public Nurse(int id, String name, String[] workDays,
            String ward, String registrationLevel) {
        super(id, name, workDays);
        this.ward = isValidText(ward) ? ward.trim() : UNASSIGNED_WARD;
        this.registrationLevel = isValidText(registrationLevel)
                ? registrationLevel.trim() : DEFAULT_REGISTRATION;
    }

    /** Overloaded constructor: the nurse holds the standard registration. */
    public Nurse(int id, String name, String[] workDays, String ward) {
        this(id, name, workDays, ward, DEFAULT_REGISTRATION);
    }

    public String getWard() {
        return ward;
    }

    public String getRegistrationLevel() {
        return registrationLevel;
    }

    public String takeBloodSample(String patientName) {
        if (!isValidText(patientName)) {
            return "WARNING: a patient name is required to take a blood sample.";
        }
        return getName() + " takes a blood sample from " + patientName.trim() + ".";
    }

    @Override
    public String getProfessionalType() {
        return "Nurse";
    }

    @Override
    public String performDuty() {
        return getName() + " performs observations in " + ward + ".";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nWard: " + ward
                + "\nRegistration level: " + registrationLevel;
    }
}

