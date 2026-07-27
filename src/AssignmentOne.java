import java.util.ArrayList;

/** Scripted demonstration for PROG2004 Assessment 1. */
public class AssignmentOne {
    public static void main(String[] args) {
        printHeading("PARTS 1-3: HEALTH PROFESSIONALS");

        GeneralPractitioner gpOne = new GeneralPractitioner(
                1001, "Dr Maya Chen", new String[] {"Monday", "Wednesday", "Friday"},
                "Room 1");
        GeneralPractitioner gpTwo = new GeneralPractitioner(
                1002, "Dr Noah Williams", new String[] {"Tuesday", "Thursday"},
                "Room 2");
        GeneralPractitioner gpThree = new GeneralPractitioner(
                1003, "Dr Isla Martin", new String[] {"Monday", "Tuesday", "Thursday"});

        Specialist specialistOne = new Specialist(
                2001, "Dr Arjun Patel", new String[] {"Monday", "Thursday"},
                "Cardiology", "Heart Unit");
        Specialist specialistTwo = new Specialist(
                2002, "Dr Sofia Rossi", new String[] {"Tuesday", "Friday"},
                "Paediatrics");

        Nurse nurseOne = new Nurse(
                3001, "Ava Thompson", new String[] {"Monday", "Tuesday", "Wednesday"},
                "Community Care", "Clinical Nurse");
        Nurse nurseTwo = new Nurse(
                3002, "Liam Nguyen", new String[] {"Thursday", "Friday"},
                "Treatment Room");

        Dietitian dietitianOne = new Dietitian(
                4001, "Emily Brown", new String[] {"Monday", "Wednesday"},
                "Diabetes nutrition", true);
        Dietitian dietitianTwo = new Dietitian(
                4002, "Lucas Wilson", new String[] {"Tuesday", "Thursday"},
                "Sports nutrition");

        // One base-type array stores all concrete types. Calls below are polymorphic.
        HealthProfessional[] professionals = {
                gpOne, gpTwo, gpThree,
                specialistOne, specialistTwo,
                nurseOne, nurseTwo,
                dietitianOne, dietitianTwo
        };

        for (HealthProfessional professional : professionals) {
            System.out.println(professional);
            System.out.println("Role behaviour: " + professional.performDuty());
            printDivider();
        }

        // The same loop answers a question about every type without knowing
        // which concrete class each object actually is.
        printSubheading("Who is rostered on Monday?");
        for (HealthProfessional professional : professionals) {
            if (professional.worksOn("Monday")) {
                System.out.println("  " + professional.getSummary());
            }
        }

        printHeading("PARTS 4-6: APPOINTMENT MANAGEMENT");
        AppointmentManager manager = new AppointmentManager();
        System.out.println("Clinic schedule: " + manager.getScheduleDescription());
        printAvailableSlots(manager.getValidTimeSlots());

        printSubheading("Adding valid appointments");
        printResult(manager.addAppointment(
                "Olivia Jones", "0412345678", gpOne, "09:00"));
        printResult(manager.addAppointment(
                "Jack Taylor", "0423456789", specialistOne, "08:30"));
        printResult(manager.addAppointment(
                "Amelia White", "0434567890", nurseOne, "10:30"));
        printResult(manager.addAppointment(
                "Henry Harris", "0445678901", dietitianOne, "12:00"));
        printResult(manager.addAppointment(
                "Olivia Jones", "0412345678", specialistTwo, "14:30"));
        printResult(manager.addAppointment(
                "Grace Clark", "0456789012", gpTwo, "11:00"));
        printResult(manager.addAppointment(
                "Leo Lewis", "0467890123", nurseTwo, "15:30"));
        printResult(manager.addAppointment(
                "Chloe Walker", "0478901234", dietitianTwo, "08:00"));

        printSubheading("Rejected operations (error cases)");
        // Double-booking the same professional in a slot they already hold.
        printResult(manager.addAppointment(
                "Mia Hall", "0489012345", gpOne, "09:00"));
        // A time that is not one of the clinic's fixed slots.
        printResult(manager.addAppointment(
                "Mason Allen", "0490123456", gpThree, "08:15"));
        // A time that is not a real clock time at all.
        printResult(manager.addAppointment(
                "Ruby Scott", "0401234567", gpThree, "25:99"));
        // Missing patient name.
        printResult(manager.addAppointment(
                "", "0412000000", gpThree, "10:00"));
        // A phone number that is not digits only.
        printResult(manager.addAppointment(
                "Ethan Green", "not-a-number", gpThree, "10:00"));
        // No health professional chosen.
        printResult(manager.addAppointment(
                "Zoe Baker", "0402345678", null, "10:00"));

        printSubheading("Checking details before booking");
        System.out.println("Is \"0412345678\" a valid mobile number? "
                + Patient.isValidMobilePhone("0412345678"));
        System.out.println("Is \"12ab\" a valid mobile number? "
                + Patient.isValidMobilePhone("12ab"));
        System.out.println("Is \"08:30\" a valid time? "
                + Appointment.isValidTime("08:30"));
        System.out.println("Is \"25:99\" a valid time? "
                + Appointment.isValidTime("25:99"));

        printAppointments("All appointments (in insertion order)",
                manager.getAllAppointments());

        printAppointments("Filtered by professional ID 1001",
                manager.findByProfessionalId(1001));
        printAppointments("Filtered by patient phone 0412345678",
                manager.findByPatientPhone("0412345678"));
        printAppointments("Filter with no match (professional ID 9999)",
                manager.findByProfessionalId(9999));

        printAppointments("All appointments sorted earliest to latest",
                manager.sortAppointments(manager.getAllAppointments()));
        printAppointments("Filtered phone results sorted earliest to latest",
                manager.sortAppointments(
                        manager.findByPatientPhone("0412345678")));

        printSubheading("Cancelling appointments");
        printResult(manager.cancelAppointment(2001, "08:30"));
        printResult(manager.cancelAppointment("0478901234"));
        printResult(manager.cancelAppointment(9999, "16:00"));
        printResult(manager.cancelAppointment("0400000000"));

        printAppointments("Appointments after cancellations",
                manager.sortAppointments(manager.getAllAppointments()));

        printSubheading("Examples of type-specific behaviour");
        System.out.println(gpOne.prescribeMedication("antibiotics"));
        System.out.println(specialistOne.reviewReferral("chest pain"));
        System.out.println(nurseOne.takeBloodSample("Amelia White"));
        System.out.println(dietitianOne.createMealPlan("Henry Harris"));

        printSubheading("Run summary");
        System.out.println("Appointment objects created this run: "
                + Appointment.getAppointmentsCreated());
        System.out.println("Appointments still in the collection: "
                + manager.getAllAppointments().size());
    }

    /** Prints the clinic's fixed slots, wrapping the line so it stays readable. */
    private static void printAvailableSlots(String[] slots) {
        System.out.print("Bookable slots (" + slots.length + "): ");
        for (int index = 0; index < slots.length; index++) {
            if (index > 0) {
                System.out.print(", ");
            }
            System.out.print(slots[index]);
        }
        System.out.println();
    }

    private static void printAppointments(String title,
            ArrayList<Appointment> appointments) {
        printSubheading(title);
        if (appointments.isEmpty()) {
            System.out.println("WARNING: No matching appointments were found.");
            return;
        }

        for (Appointment appointment : appointments) {
            System.out.println(appointment);
            printDivider();
        }
    }

    private static void printResult(String result) {
        System.out.println(result);
    }

    private static void printHeading(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }

    private static void printSubheading(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    private static void printDivider() {
        System.out.println("------------------------------------------------------------");
    }
}

