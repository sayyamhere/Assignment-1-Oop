/**
 * Links one patient, one health professional and one appointment time.
 * Appointments have a natural ordering from earliest to latest.
 */
public class Appointment implements Comparable<Appointment> {
    /**
     * Shared by the whole class rather than by each object, so every
     * appointment created during a run receives a different reference number.
     */
    private static int appointmentsCreated = 0;

    private final String reference;
    private final Patient patient;
    private final HealthProfessional professional;
    private final int timeInMinutes;

    public Appointment(Patient patient, HealthProfessional professional, String time) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }
        if (professional == null) {
            throw new IllegalArgumentException("Health professional is required.");
        }

        // parseTime is called before the counter changes so that a rejected
        // time does not consume a reference number.
        this.timeInMinutes = parseTime(time);
        this.patient = patient;
        this.professional = professional;

        appointmentsCreated++;
        this.reference = "APT-" + appointmentsCreated;
    }

    /** Convenience constructor when patient details are supplied directly. */
    public Appointment(String patientName, String patientPhone,
            HealthProfessional professional, String time) {
        this(new Patient(patientName, patientPhone), professional, time);
    }

    public String getReference() {
        return reference;
    }

    /** Total appointments created so far, across all appointment objects. */
    public static int getAppointmentsCreated() {
        return appointmentsCreated;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthProfessional getProfessional() {
        return professional;
    }

    public String getTime() {
        int hours = timeInMinutes / 60;
        int minutes = timeInMinutes % 60;
        return twoDigits(hours) + ":" + twoDigits(minutes);
    }

    public int getTimeInMinutes() {
        return timeInMinutes;
    }

    private int parseTime(String time) {
        if (time == null || time.length() != 5 || time.charAt(2) != ':') {
            throw new IllegalArgumentException("Appointment time must use HH:mm format.");
        }

        for (int index = 0; index < time.length(); index++) {
            if (index != 2 && !Character.isDigit(time.charAt(index))) {
                throw new IllegalArgumentException("Appointment time must use HH:mm format.");
            }
        }

        int hours = Integer.parseInt(time.substring(0, 2));
        int minutes = Integer.parseInt(time.substring(3, 5));
        if (hours > 23 || minutes > 59) {
            throw new IllegalArgumentException("Appointment time is not a valid clock time.");
        }
        return hours * 60 + minutes;
    }

    private String twoDigits(int value) {
        if (value < 10) {
            return "0" + value;
        }
        return String.valueOf(value);
    }

    @Override
    public int compareTo(Appointment otherAppointment) {
        if (otherAppointment == null) {
            throw new IllegalArgumentException("Cannot compare with a null appointment.");
        }
        return timeInMinutes - otherAppointment.timeInMinutes;
    }

    @Override
    public String toString() {
        return "Reference: " + reference
                + "\nTime: " + getTime()
                + "\nPatient: " + patient
                + "\nProfessional details:\n" + professional;
    }
}
