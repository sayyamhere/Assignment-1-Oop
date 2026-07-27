import java.util.ArrayList;

/**
 * A small self-contained check suite for the appointment system.
 *
 * No external testing library is used, and the class deliberately sticks to
 * plain classes, static methods, loops and if statements so that it relies
 * only on the concepts covered in Modules 1-3. Run it with:
 *
 *     java -cp out AppointmentSystemTest
 */
public class AppointmentSystemTest {
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        testProfessionalValidation();
        testDefensiveCopyOfWorkDays();
        testProfessionalEquality();
        testAppointmentValidation();
        testAppointmentOrdering();
        testAddingAndDoubleBooking();
        testFilteringAndSorting();
        testCancellationOverloads();
        testConfigurableSchedule();

        System.out.println();
        System.out.println("Tests passed: " + passedTests);
        System.out.println("Tests failed: " + failedTests);

        if (failedTests > 0) {
            System.out.println("RESULT: One or more checks failed.");
        } else {
            System.out.println("RESULT: All checks passed.");
        }
    }

    /** Helper that builds a valid GP so each test reads clearly. */
    private static GeneralPractitioner makeGp(int id, String name) {
        return new GeneralPractitioner(
                id, name, new String[] {"Monday", "Wednesday"}, "Room 1");
    }

    private static void testProfessionalValidation() {
        check("rejects a non-positive professional ID",
                !HealthProfessional.isValidId(0)
                        && !HealthProfessional.isValidId(-5));
        check("accepts a positive professional ID",
                HealthProfessional.isValidId(1001));
        check("rejects a blank professional name",
                !HealthProfessional.isValidName("   ")
                        && !HealthProfessional.isValidName(null));
        check("rejects a duplicate work day",
                !HealthProfessional.isValidWorkDays(
                        new String[] {"Monday", "monday"}));
        check("rejects an invalid work day name",
                !HealthProfessional.isValidWorkDays(new String[] {"Someday"}));
        check("rejects an empty work day list",
                !HealthProfessional.isValidWorkDays(new String[] {}));
        check("accepts a valid work day list",
                HealthProfessional.isValidWorkDays(
                        new String[] {"Monday", "Wednesday", "Friday"}));

        // Invalid details fall back to a safe value rather than crashing.
        GeneralPractitioner fallback = new GeneralPractitioner(
                1001, "   ", new String[] {"Someday"}, "  ");
        check("a blank name falls back to a stand-in",
                fallback.getName().equals("Unknown"));
        check("invalid work days fall back to the default roster",
                fallback.getWorkDays().length == 5 && fallback.worksOn("Monday"));
        check("a blank room falls back to the default",
                fallback.getConsultationRoom().equals("Room to be allocated"));
    }

    private static void testDefensiveCopyOfWorkDays() {
        String[] days = {"Monday", "Tuesday"};
        GeneralPractitioner gp = new GeneralPractitioner(1001, "Dr Valid", days, "Room 1");

        // Changing the caller's array must not change the object.
        days[0] = "Sunday";

        // Changing the returned array must not change the object either.
        String[] returnedDays = gp.getWorkDays();
        returnedDays[0] = "Saturday";

        check("work days are protected by defensive copies",
                gp.worksOn("Monday") && !gp.worksOn("Sunday") && !gp.worksOn("Saturday"));
    }

    private static void testProfessionalEquality() {
        GeneralPractitioner first = makeGp(1001, "Dr First");
        Specialist sameId = new Specialist(1001, "Dr Second",
                new String[] {"Tuesday"}, "Cardiology");

        check("professionals with the same ID are equal", first.equals(sameId));
        check("equal professionals share a hash code",
                first.hashCode() == sameId.hashCode());
        check("professionals with different IDs are not equal",
                !first.equals(makeGp(1002, "Dr Other")));
    }

    private static void testAppointmentValidation() {
        check("rejects an invalid clock time",
                !Appointment.isValidTime("25:00")
                        && !Appointment.isValidTime("09:70"));
        check("rejects a badly formatted time",
                !Appointment.isValidTime("9:00")
                        && !Appointment.isValidTime("0900")
                        && !Appointment.isValidTime(null));
        check("accepts a real clock time", Appointment.isValidTime("08:30"));
        check("converts a time to minutes since midnight",
                Appointment.timeToMinutes("14:30") == 870);

        check("rejects a missing patient name",
                !Patient.isValidName("") && !Patient.isValidName(null));
        check("rejects a non-numeric phone number",
                !Patient.isValidMobilePhone("not-a-number"));
        check("rejects a phone number of the wrong length",
                !Patient.isValidMobilePhone("0412")
                        && !Patient.isValidMobilePhone("0412345678901234"));
        check("accepts a valid phone number",
                Patient.isValidMobilePhone("0412345678"));
    }

    private static void testAppointmentOrdering() {
        GeneralPractitioner gp = makeGp(1001, "Dr Test");
        Appointment early = new Appointment("Early", "0412345678", gp, "08:30");
        Appointment late = new Appointment("Late", "0423456789", gp, "14:00");

        check("an earlier appointment compares as less", early.compareTo(late) < 0);
        check("a later appointment compares as greater", late.compareTo(early) > 0);
        check("appointments at the same time compare as equal",
                early.compareTo(
                        new Appointment("Same", "0434567890", gp, "08:30")) == 0);
    }

    private static void testAddingAndDoubleBooking() {
        AppointmentManager manager = new AppointmentManager();
        GeneralPractitioner firstGp = makeGp(1001, "Dr First");
        GeneralPractitioner secondGp = makeGp(1002, "Dr Second");

        check("adds a valid appointment", manager.addAppointment(
                "Patient One", "0412345678", firstGp, "09:00").startsWith("SUCCESS"));
        check("rejects a professional double-booking", manager.addAppointment(
                "Patient Two", "0423456789", firstGp, "09:00").startsWith("WARNING"));
        check("allows two professionals at the same time", manager.addAppointment(
                "Patient Two", "0423456789", secondGp, "09:00").startsWith("SUCCESS"));
        check("rejects a time outside the fixed slots", manager.addAppointment(
                "Patient Three", "0434567890", firstGp, "09:15").startsWith("WARNING"));
        check("rejects a time before the clinic opens", manager.addAppointment(
                "Patient Four", "0445678901", firstGp, "07:30").startsWith("WARNING"));
        check("turns a missing patient name into a warning", manager.addAppointment(
                "", "0412345678", firstGp, "09:30").startsWith("WARNING"));
        check("turns a bad phone number into a warning", manager.addAppointment(
                "Patient Five", "abc", firstGp, "09:30").startsWith("WARNING"));
        check("turns a missing professional into a warning", manager.addAppointment(
                "Patient Six", "0412345678", null, "09:30").startsWith("WARNING"));
        check("only the valid appointments were stored",
                manager.getAllAppointments().size() == 2);
    }

    private static void testFilteringAndSorting() {
        AppointmentManager manager = new AppointmentManager();
        GeneralPractitioner gp = makeGp(1001, "Dr Test");
        Specialist specialist = new Specialist(2001, "Dr Specialist",
                new String[] {"Tuesday"}, "Paediatrics");

        manager.addAppointment("Same Patient", "0412345678", gp, "14:00");
        manager.addAppointment("Other Patient", "0423456789", gp, "08:30");
        manager.addAppointment("Same Patient", "0412345678", specialist, "10:00");

        check("filters by professional ID",
                manager.findByProfessionalId(1001).size() == 2);
        check("filters by patient phone",
                manager.findByPatientPhone("0412345678").size() == 2);
        check("a filter with no match returns an empty list",
                manager.findByProfessionalId(9999).isEmpty());

        ArrayList<Appointment> sorted = manager.sortAppointments(
                manager.getAllAppointments());
        check("sorts appointments earliest to latest",
                sorted.get(0).getTime().equals("08:30")
                        && sorted.get(1).getTime().equals("10:00")
                        && sorted.get(2).getTime().equals("14:00"));

        ArrayList<Appointment> sortedSubset = manager.sortAppointments(
                manager.findByPatientPhone("0412345678"));
        check("sorts a filtered subset earliest to latest",
                sortedSubset.size() == 2
                        && sortedSubset.get(0).getTime().equals("10:00")
                        && sortedSubset.get(1).getTime().equals("14:00"));

        check("sorting does not reorder the stored collection",
                manager.getAllAppointments().get(0).getTime().equals("14:00"));
    }

    private static void testCancellationOverloads() {
        AppointmentManager manager = new AppointmentManager();
        GeneralPractitioner gp = makeGp(1001, "Dr Test");
        manager.addAppointment("Patient One", "0412345678", gp, "09:00");
        manager.addAppointment("Patient Two", "0423456789", gp, "10:00");

        check("cancels by professional ID and time",
                manager.cancelAppointment(1001, "09:00").startsWith("SUCCESS"));
        check("warns when that slot is cancelled twice",
                manager.cancelAppointment(1001, "09:00").startsWith("WARNING"));
        check("cancels by patient phone",
                manager.cancelAppointment("0423456789").startsWith("SUCCESS"));
        check("warns when cancellation cannot be performed",
                manager.cancelAppointment("0400000000").startsWith("WARNING"));
        check("appointments were removed", manager.getAllAppointments().isEmpty());
    }

    private static void testConfigurableSchedule() {
        AppointmentManager manager = new AppointmentManager(9, 12, 60);
        GeneralPractitioner gp = makeGp(1001, "Dr Test");

        check("custom schedule accepts a generated slot", manager.addAppointment(
                "Patient", "0412345678", gp, "11:00").startsWith("SUCCESS"));
        check("custom schedule rejects a non-generated slot", manager.addAppointment(
                "Patient", "0412345678", gp, "11:30").startsWith("WARNING"));
        check("custom schedule builds the expected number of slots",
                manager.getValidTimeSlots().length == 4);
        check("an impossible schedule is rejected",
                !AppointmentManager.isValidSchedule(16, 8, 30)
                        && !AppointmentManager.isValidSchedule(8, 16, 0));

        // An impossible schedule falls back to the clinic's standard day.
        AppointmentManager fallback = new AppointmentManager(16, 8, 30);
        check("an impossible schedule falls back to 08:00-16:00",
                fallback.getValidTimeSlots().length == 17);
    }

    /** Records the outcome of a single check and prints it. */
    private static void check(String testName, boolean condition) {
        if (condition) {
            passedTests++;
            System.out.println("PASS: " + testName);
        } else {
            failedTests++;
            System.out.println("FAIL: " + testName);
        }
    }
}
