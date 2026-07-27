/** A doctor who provides general medical care. */
public class GeneralPractitioner extends HealthProfessional {
    private final String consultationRoom;

    public GeneralPractitioner(int id, String name, String[] workDays,
            String consultationRoom) {
        super(id, name, workDays);
        this.consultationRoom = requireText(consultationRoom, "Consultation room");
    }

    public GeneralPractitioner(int id, String name, String[] workDays) {
        this(id, name, workDays, "Room to be allocated");
    }

    public String getConsultationRoom() {
        return consultationRoom;
    }

    public String prescribeMedication(String medication) {
        return getName() + " prescribes "
                + requireText(medication, "Medication") + ".";
    }

    @Override
    public String getProfessionalType() {
        return "General Practitioner";
    }

    @Override
    public String performDuty() {
        return getName() + " provides a general medical consultation.";
    }

    @Override
    public String toString() {
        return super.toString() + "\nConsultation room: " + consultationRoom;
    }
}

