import java.util.ArrayList;
import java.util.Collections;

/** Owns the clinic schedule and all operations on the appointment collection. */
public class AppointmentManager {
    /** The schedule required by the brief: 08:00-16:00 in 30-minute intervals. */
    private static final int DEFAULT_OPENING_HOUR = 8;
    private static final int DEFAULT_CLOSING_HOUR = 16;
    private static final int DEFAULT_SLOT_MINUTES = 30;

    private final ArrayList<Appointment> appointments;
    private final ArrayList<String> validTimeSlots;
    private final int openingHour;
    private final int closingHour;
    private final int slotLengthMinutes;

    /** Creates the required 08:00-16:00 schedule with 30-minute slots. */
    public AppointmentManager() {
        this(DEFAULT_OPENING_HOUR, DEFAULT_CLOSING_HOUR, DEFAULT_SLOT_MINUTES);
    }

    /** True when the three schedule settings describe a workable clinic day. */
    public static boolean isValidSchedule(int openingHour, int closingHour,
            int slotLengthMinutes) {
        return openingHour >= 0 && openingHour <= 23
                && closingHour >= 0 && closingHour <= 23
                && openingHour < closingHour
                && slotLengthMinutes > 0 && slotLengthMinutes <= 60;
    }

    /**
     * Allows the fixed clinic schedule to be changed without changing booking logic.
     */
    public AppointmentManager(int openingHour, int closingHour, int slotLengthMinutes) {
        if (!isValidSchedule(openingHour, closingHour, slotLengthMinutes)) {
            openingHour = DEFAULT_OPENING_HOUR;
            closingHour = DEFAULT_CLOSING_HOUR;
            slotLengthMinutes = DEFAULT_SLOT_MINUTES;
        }

        this.openingHour = openingHour;
        this.closingHour = closingHour;
        this.slotLengthMinutes = slotLengthMinutes;
        this.appointments = new ArrayList<Appointment>();
        this.validTimeSlots = buildTimeSlots();
    }

    public String addAppointment(Appointment appointment) {
        if (appointment == null) {
            return "WARNING: Appointment was not added because all details are required.";
        }
        if (!isValidTimeSlot(appointment.getTime())) {
            return "WARNING: " + appointment.getTime()
                    + " is not one of the clinic's available time slots.";
        }
        if (isProfessionalDoubleBooked(appointment)) {
            return "WARNING: " + appointment.getProfessional().getSummary()
                    + " is already booked at " + appointment.getTime() + ".";
        }

        appointments.add(appointment);
        return "SUCCESS: Appointment added for " + appointment.getPatient().getName()
                + " at " + appointment.getTime() + ".";
    }

    /**
     * Checks every detail before an Appointment object is created, so an
     * appointment can never exist in an incomplete or invalid state. Each
     * problem is reported back to the caller as a warning message.
     *
     * @param patientName the patient's name
     * @param patientPhone the patient's mobile number, digits only
     * @param professional any type of health professional
     * @param time the requested slot in HH:mm form
     * @return a SUCCESS or WARNING message describing the outcome
     */
    public String addAppointment(String patientName, String patientPhone,
            HealthProfessional professional, String time) {
        if (professional == null) {
            return "WARNING: Appointment was not added. A health professional is required.";
        }
        if (!Patient.isValidName(patientName)) {
            return "WARNING: Appointment was not added. A patient name is required.";
        }
        if (!Patient.isValidMobilePhone(patientPhone)) {
            return "WARNING: Appointment was not added. The mobile number must be "
                    + "8 to 15 digits, digits only.";
        }
        if (!Appointment.isValidTime(time)) {
            return "WARNING: Appointment was not added. The time must be a real "
                    + "clock time in HH:mm format.";
        }

        return addAppointment(
                new Appointment(patientName, patientPhone, professional, time));
    }

    public ArrayList<Appointment> getAllAppointments() {
        return new ArrayList<Appointment>(appointments);
    }

    public ArrayList<Appointment> findByProfessionalId(int professionalId) {
        ArrayList<Appointment> matches = new ArrayList<Appointment>();
        for (Appointment appointment : appointments) {
            if (appointment.getProfessional().getId() == professionalId) {
                matches.add(appointment);
            }
        }
        return matches;
    }

    public ArrayList<Appointment> findByPatientPhone(String patientPhone) {
        ArrayList<Appointment> matches = new ArrayList<Appointment>();
        if (patientPhone == null) {
            return matches;
        }

        for (Appointment appointment : appointments) {
            if (appointment.getPatient().getMobilePhone().equals(patientPhone.trim())) {
                matches.add(appointment);
            }
        }
        return matches;
    }

    /** Sorts a copy, leaving the caller's list and the stored collection unchanged. */
    public ArrayList<Appointment> sortAppointments(ArrayList<Appointment> appointmentsToSort) {
        ArrayList<Appointment> sortedAppointments = new ArrayList<Appointment>();
        if (appointmentsToSort != null) {
            sortedAppointments.addAll(appointmentsToSort);
        }
        Collections.sort(sortedAppointments);
        return sortedAppointments;
    }

    public String cancelAppointment(int professionalId, String time) {
        for (int index = 0; index < appointments.size(); index++) {
            Appointment appointment = appointments.get(index);
            if (appointment.getProfessional().getId() == professionalId
                    && appointment.getTime().equals(time)) {
                appointments.remove(index);
                return "SUCCESS: Appointment with professional ID " + professionalId
                        + " at " + time + " was cancelled.";
            }
        }

        return "WARNING: No appointment exists for professional ID "
                + professionalId + " at " + time + ".";
    }

    /** Cancels the first appointment matching the supplied patient phone number. */
    public String cancelAppointment(String patientPhone) {
        if (patientPhone != null) {
            for (int index = 0; index < appointments.size(); index++) {
                Appointment appointment = appointments.get(index);
                if (appointment.getPatient().getMobilePhone().equals(patientPhone.trim())) {
                    appointments.remove(index);
                    return "SUCCESS: Appointment for patient phone "
                            + patientPhone.trim() + " was cancelled.";
                }
            }
        }

        return "WARNING: No appointment exists for patient phone "
                + String.valueOf(patientPhone) + ".";
    }

    public String[] getValidTimeSlots() {
        return validTimeSlots.toArray(new String[validTimeSlots.size()]);
    }

    public String getScheduleDescription() {
        return formatTime(openingHour * 60) + "-" + formatTime(closingHour * 60)
                + " in " + slotLengthMinutes + "-minute intervals";
    }

    private boolean isProfessionalDoubleBooked(Appointment newAppointment) {
        for (Appointment existingAppointment : appointments) {
            boolean sameProfessional = existingAppointment.getProfessional()
                    .equals(newAppointment.getProfessional());
            boolean sameTime = existingAppointment.getTimeInMinutes()
                    == newAppointment.getTimeInMinutes();

            if (sameProfessional && sameTime) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidTimeSlot(String time) {
        return validTimeSlots.contains(time);
    }

    /**
     * Builds the fixed daily schedule from the opening hour, closing hour and
     * slot length rather than hard-coding the times. Changing the three
     * constructor arguments changes the whole booking system's set of legal
     * slots, and every other operation keeps working unchanged.
     *
     * The closing time is included as a bookable start time, so the default
     * 08:00-16:00 schedule produces 17 slots from 08:00 through to 16:00.
     */
    private ArrayList<String> buildTimeSlots() {
        ArrayList<String> slots = new ArrayList<String>();
        int openingMinutes = openingHour * 60;
        int closingMinutes = closingHour * 60;

        for (int time = openingMinutes; time <= closingMinutes; time += slotLengthMinutes) {
            slots.add(formatTime(time));
        }
        return slots;
    }

    private String formatTime(int timeInMinutes) {
        int hours = timeInMinutes / 60;
        int minutes = timeInMinutes % 60;
        String hourText = hours < 10 ? "0" + hours : String.valueOf(hours);
        String minuteText = minutes < 10 ? "0" + minutes : String.valueOf(minutes);
        return hourText + ":" + minuteText;
    }
}

