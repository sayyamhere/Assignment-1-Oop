import java.util.ArrayList;

/**
 * A small self-contained check suite for the appointment system.
 *
 * No external testing library is used, and the class deliberately sticks to
 * plain classes, methods, loops and try/catch so that it relies only on the
 * concepts covered in Modules 1-3. Run it with:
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
        try {
            makeGp(0, "Dr Invalid");
            check("rejects a non-positive professional ID", false);
        } catch (IllegalArgumentException exception) {
            check("rejects a non-positive professional ID", true);
        }

        try {
            new GeneralPractitioner(1001, "Dr Invalid",
                    new String[] {"Monday", "monday"}, "Room 1");
            check("rejects a duplicate work day", false);
        } catch (IllegalArgumentException exception) {
            check("rejects a duplicate work day", true);
        }

        try {
            new GeneralPractitioner(1001, "Dr Invalid",
                    new String[] {"Someday"}, "Room 1");
            check("rejects an invalid work day name", false);
        } catch (IllegalArgumentException exception) {
            check("rejects an invalid work day name", true);
        }

        try {
            new GeneralPractitioner(1001, "   ",
                    new String[] {"Monday"}, "Room 1");
            check("rejects a blank professional name", false);
        } catch (IllegalArgumentException exception) {
            check("rejects a blank professional name", true);
        }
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
        GeneralPractitioner gp = makeGp(1001, "Dr Test");

        try {
            new Appointment("Patient", "0412345678", gp, "25:00");
            check("rejects an invalid clock time", false);
        } catch (IllegalArgumentException exception) {
            check("rejects an invalid clock time", true);
        }

        try {
            new Appointment("", "0412345678", gp, "09:00");
            check("rejects a missing patient name", false);
        } catch (IllegalArgumentException exception) {
            check("rejects a missing patient name", true);
        }

        try {
            new Appointment("Patient", "not-a-number", gp, "09:00");
            check("rejects a non-numeric phone number", false);
        } catch (IllegalArgumentException exception) {
            check("rejects a non-numeric phone number", true);
        }

        try {
            new Appointment("Patient", "0412345678", null, "09:00");
            check("rejects a missing health professional", false);
        } catch (IllegalArgumentException exception) {
            check("rejects a missing health professional", true);
        }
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
        check("turns invalid patient details into a warning", manager.addAppointment(
                "", "0412345678", firstGp, "09:30").startsWith("WARNING"));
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
