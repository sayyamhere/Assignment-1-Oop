/** A dietitian who provides nutrition advice in a particular focus area. */
public class Dietitian extends HealthProfessional {
    private final String focusArea;
    private final boolean offersTelehealth;

    public Dietitian(int id, String name, String[] workDays,
            String focusArea, boolean offersTelehealth) {
        super(id, name, workDays);
        this.focusArea = requireText(focusArea, "Focus area");
        this.offersTelehealth = offersTelehealth;
    }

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
        return getName() + " creates a " + focusArea.toLowerCase()
                + " meal plan for " + requireText(patientName, "Patient name") + ".";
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

