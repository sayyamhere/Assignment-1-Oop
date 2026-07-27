/** A doctor who provides general medical care. */
public class GeneralPractitioner extends HealthProfessional {
    /** Used when the caller does not nominate a room. */
    private static final String DEFAULT_ROOM = "Room to be allocated";

    private final String consultationRoom;

    public GeneralPractitioner(int id, String name, String[] workDays,
            String consultationRoom) {
        super(id, name, workDays);
        this.consultationRoom = isValidText(consultationRoom)
                ? consultationRoom.trim() : DEFAULT_ROOM;
    }

    /** Overloaded constructor: the room can be allocated later. */
    public GeneralPractitioner(int id, String name, String[] workDays) {
        this(id, name, workDays, DEFAULT_ROOM);
    }

    public String getConsultationRoom() {
        return consultationRoom;
    }

    public String prescribeMedication(String medication) {
        if (!isValidText(medication)) {
            return "WARNING: a medication name is required for a prescription.";
        }
        return getName() + " prescribes " + medication.trim() + ".";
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

