import java.util.ArrayList;
import java.util.Collections;

/** Owns the clinic schedule and all operations on the appointment collection. */
public class AppointmentManager {
    private final ArrayList<Appointment> appointments;
    private final ArrayList<String> validTimeSlots;
    private final int openingHour;
    private final int closingHour;
    private final int slotLengthMinutes;

    /** Creates the required 08:00-16:00 schedule with 30-minute slots. */
    public AppointmentManager() {
        this(8, 16, 30);
    }

    /**
     * Allows the fixed clinic schedule to be changed without changing booking logic.
     */
    public AppointmentManager(int openingHour, int closingHour, int slotLengthMinutes) {
        if (openingHour < 0 || openingHour > 23
                || closingHour < 0 || closingHour > 23
                || openingHour >= closingHour) {
            throw new IllegalArgumentException("Clinic opening and closing hours are invalid.");
        }
        if (slotLengthMinutes <= 0 || slotLengthMinutes > 60) {
            throw new IllegalArgumentException("Slot length must be between 1 and 60 minutes.");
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
     * Creates and adds an appointment while converting invalid input into feedback.
     */
    public String addAppointment(String patientName, String patientPhone,
            HealthProfessional professional, String time) {
        try {
            return addAppointment(
                    new Appointment(patientName, patientPhone, professional, time));
        } catch (IllegalArgumentException exception) {
            return "WARNING: Appointment was not added. " + exception.getMessage();
        }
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

