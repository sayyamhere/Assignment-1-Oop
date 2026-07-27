/** A doctor who practises in a specific medical specialty. */
public class Specialist extends HealthProfessional {
    /** Used when the caller does not nominate a unit or a specialty. */
    private static final String DEFAULT_UNIT = "Outpatient Unit";
    private static final String UNKNOWN_SPECIALTY = "General";

    private final String specialty;
    private final String hospitalUnit;

    public Specialist(int id, String name, String[] workDays,
            String specialty, String hospitalUnit) {
        super(id, name, workDays);
        this.specialty = isValidText(specialty)
                ? specialty.trim() : UNKNOWN_SPECIALTY;
        this.hospitalUnit = isValidText(hospitalUnit)
                ? hospitalUnit.trim() : DEFAULT_UNIT;
    }

    /** Overloaded constructor: the specialist works in the outpatient unit. */
    public Specialist(int id, String name, String[] workDays, String specialty) {
        this(id, name, workDays, specialty, DEFAULT_UNIT);
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getHospitalUnit() {
        return hospitalUnit;
    }

    public String reviewReferral(String referralReason) {
        if (!isValidText(referralReason)) {
            return "WARNING: a referral reason is required for a review.";
        }
        return getName() + " reviews a " + specialty.toLowerCase()
                + " referral for " + referralReason.trim() + ".";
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

