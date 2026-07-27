/** A dietitian who provides nutrition advice in a particular focus area. */
public class Dietitian extends HealthProfessional {
    /** Used when the caller does not nominate a focus area. */
    private static final String GENERAL_FOCUS = "General nutrition";

    private final String focusArea;
    private final boolean offersTelehealth;

    public Dietitian(int id, String name, String[] workDays,
            String focusArea, boolean offersTelehealth) {
        super(id, name, workDays);
        this.focusArea = isValidText(focusArea) ? focusArea.trim() : GENERAL_FOCUS;
        this.offersTelehealth = offersTelehealth;
    }

    /** Overloaded constructor: the dietitian sees patients in person only. */
    public Dietitian(int id, String name, String[] workDays, String focusArea) {
        this(id, name, workDays, focusArea, false);
    }

    public String getFocusArea() {
        return focusArea;
    }

    public boolean offersTelehealth() {
        return offersTelehealth;
    }

    public String createMealPlan(String patientName) {
        if (!isValidText(patientName)) {
            return "WARNING: a patient name is required to create a meal plan.";
        }
        return getName() + " creates a " + focusArea.toLowerCase()
                + " meal plan for " + patientName.trim() + ".";
    }

    @Override
    public String getProfessionalType() {
        return "Dietitian";
    }

    @Override
    public String performDuty() {
        return getName() + " conducts a nutrition assessment.";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nFocus area: " + focusArea
                + "\nTelehealth available: " + (offersTelehealth ? "Yes" : "No");
    }
}

