/** A nurse who provides clinical care in a nominated ward. */
public class Nurse extends HealthProfessional {
    private final String ward;
    private final String registrationLevel;

    public Nurse(int id, String name, String[] workDays,
            String ward, String registrationLevel) {
        super(id, name, workDays);
        this.ward = requireText(ward, "Ward");
        this.registrationLevel = requireText(registrationLevel, "Registration level");
    }

    public Nurse(int id, String name, String[] workDays, String ward) {
        this(id, name, workDays, ward, "Registered Nurse");
    }

    public String getWard() {
        return ward;
    }

    public String getRegistrationLevel() {
        return registrationLevel;
    }

    public String takeBloodSample(String patientName) {
        return getName() + " takes a blood sample from "
                + requireText(patientName, "Patient name") + ".";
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

