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

    /** Returned by timeToMinutes when the text is not a real clock time. */
    public static final int INVALID_TIME = -1;

    private final String reference;
    private final Patient patient;
    private final HealthProfessional professional;
    private final int timeInMinutes;

    /**
     * Creates an appointment. Callers check the details first with
     * {@link #isValidTime(String)} and the Patient validators, which is what
     * AppointmentManager does before it ever calls this constructor.
     *
     * @param patient the patient being seen
     * @param professional any type of health professional
     * @param time the slot in HH:mm form
     */
    public Appointment(Patient patient, HealthProfessional professional, String time) {
        this.patient = patient;
        this.professional = professional;
        this.timeInMinutes = timeToMinutes(time);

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

    /**
     * Converts an HH:mm string into minutes since midnight, or returns
     * INVALID_TIME if the text is not a real clock time. Storing the time as a
     * single number is what lets compareTo order appointments correctly.
     *
     * @param time the text to convert
     * @return minutes since midnight, or INVALID_TIME
     */
    public static int timeToMinutes(String time) {
        if (time == null || time.length() != 5 || time.charAt(2) != ':') {
            return INVALID_TIME;
        }

        for (int index = 0; index < time.length(); index++) {
            if (index != 2 && !Character.isDigit(time.charAt(index))) {
                return INVALID_TIME;
            }
        }

        int hours = Integer.parseInt(time.substring(0, 2));
        int minutes = Integer.parseInt(time.substring(3, 5));
        if (hours > 23 || minutes > 59) {
            return INVALID_TIME;
        }
        return hours * 60 + minutes;
    }

    /** True when the text is a real clock time in HH:mm form. */
    public static boolean isValidTime(String time) {
        return timeToMinutes(time) != INVALID_TIME;
    }

    private String twoDigits(int value) {
        if (value < 10) {
            return "0" + value;
        }
        return String.valueOf(value);
    }

    /**
     * Orders appointments from earliest to latest. Because the time is held as
     * a single number, this is a plain integer comparison. Collections.sort
     * uses this method to sort any list of appointments.
     */
    @Override
    public int compareTo(Appointment otherAppointment) {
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
