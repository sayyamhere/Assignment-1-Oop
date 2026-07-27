/** A doctor who practises in a specific medical specialty. */
public class Specialist extends HealthProfessional {
    private final String specialty;
    private final String hospitalUnit;

    public Specialist(int id, String name, String[] workDays,
            String specialty, String hospitalUnit) {
        super(id, name, workDays);
        this.specialty = requireText(specialty, "Specialty");
        this.hospitalUnit = requireText(hospitalUnit, "Hospital unit");
    }

    public Specialist(int id, String name, String[] workDays, String specialty) {
        this(id, name, workDays, specialty, "Outpatient Unit");
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getHospitalUnit() {
        return hospitalUnit;
    }

    public String reviewReferral(String referralReason) {
        return getName() + " reviews a " + specialty.toLowerCase()
                + " referral for " + requireText(referralReason, "Referral reason") + ".";
    }

    @Override
    public String getProfessionalType() {
        return "Specialist";
    }

    @Override
    public String performDuty() {
        return getName() + " conducts a " + specialty.toLowerCase()
                + " specialist consultation.";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nSpecialty: " + specialty
                + "\nHospital unit: " + hospitalUnit;
    }
}

