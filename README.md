# PROG2004 Assessment 1 - Health Service Appointment System

A Java model of a health service's same-day appointment system. The project has
no user interface: `AssignmentOne.main` runs a scripted simulation that creates
objects, exercises their behaviour, and prints the results to the console.

> Rename this project folder and the final ZIP to `A1-<yourMySCUusername>`
> before submitting.

## How to run

From the project folder:

```text
javac -d out src/*.java
java -cp out AssignmentOne
```

Run the self-check suite with:

```text
java -cp out AppointmentSystemTest
```

Verified on JDK 21: compiles with `-Xlint:all` and no warnings, the
demonstration runs end to end, and all 50 checks pass.

## Concepts used

Everything here comes from Modules 1-3. The solution deliberately contains no
`throw` statements, lambdas, streams, anonymous inner classes or custom
interfaces, because none of those appear in the unit notes.

| Concept | Module | Where |
| --- | --- | --- |
| Arrays | 1 | `VALID_DAYS`, `workDays`, the `HealthProfessional[]` in `main` |
| Loops and `if` | 1 | Validation methods, filtering, slot generation |
| Static methods and constants | 1, 2 | `isValid...` validators, `DEFAULT_WORK_DAYS`, the appointment counter |
| `ArrayList` | 2 | The appointment collection and every filter result |
| `Comparable` / `Collections.sort` | 2 | `Appointment.compareTo`, `sortAppointments` |
| Encapsulation | 2 | `private final` fields, getters, defensive copies |
| Inheritance and `super` | 2, 3 | The four roles extending `HealthProfessional` |
| Composition (has-a) | 2 | `Appointment` holding a `Patient` and a professional |
| Polymorphism | 2, 3 | One `HealthProfessional[]` processed by one loop |
| Abstract classes | 2, 3 | `HealthProfessional` and its abstract methods |
| `equals` / `hashCode` | 3 | ID-based equality on `HealthProfessional` |
| Constructor overloading with `this(...)` | 3 | Every professional class |
| `toString()` with `super.toString()` | 3 | Every subclass |
| Javadoc | 3 | Throughout |

## Class design

| Class | Responsibility |
| --- | --- |
| `HealthProfessional` | Abstract base type. Holds the ID, name and work days common to every professional, plus validation, equality and display. |
| `GeneralPractitioner` | Adds a consultation room and `prescribeMedication`. |
| `Specialist` | Adds a specialty and hospital unit, plus `reviewReferral`. |
| `Nurse` | Adds a ward and registration level, plus `takeBloodSample`. |
| `Dietitian` | Adds a focus area and telehealth flag, plus `createMealPlan`. |
| `Patient` | Immutable patient name and validated mobile number. |
| `Appointment` | Links one `Patient`, one `HealthProfessional` and one time. Naturally ordered by time. |
| `AppointmentManager` | Owns the appointment collection and the clinic schedule; adds, filters, sorts and cancels. |
| `AssignmentOne` | The scripted demonstration (`main`). |
| `AppointmentSystemTest` | Self-contained checks; not required by the brief, but proves the behaviour. |

## Design decisions and why

These are the choices behind the code. Be ready to explain each one in your own
words.

**`HealthProfessional` is `abstract`.** A "generic health professional" with no
role is not a real thing the clinic employs. Making the class abstract means the
compiler prevents `new HealthProfessional(...)`, and the abstract methods
`getProfessionalType()` and `performDuty()` force every subclass to supply its
own role name and behaviour.

**All fields are `private final`.** Nothing outside a class can reach in and
change it, and because there are no setters, an object cannot be moved into an
invalid state after it is built.

**Validation uses `public static boolean isValid...` methods, not exceptions.**
Each class publishes the rules for its own data: `Patient.isValidMobilePhone`,
`Appointment.isValidTime`, `HealthProfessional.isValidWorkDays`, and so on.
`AppointmentManager.addAppointment` calls these before it constructs anything,
so an appointment can never be created from incomplete or invalid details, and
each failure gets its own `WARNING` message. Constructors fall back to a
documented stand-in value rather than crashing, so the program always keeps
running. This keeps the whole solution inside the concepts taught in Modules
1-3, which contain no `throw` statements.

**Composition as well as inheritance.** The two relationships are used
deliberately: `Nurse is-a HealthProfessional` (inheritance), while
`Appointment has-a Patient` and `has-a HealthProfessional` (composition). An
appointment is not a kind of patient, it owns one. `Appointment.toString()`
delegates to `Patient.toString()` and to the professional's `toString()` rather
than reformatting their details, which is the same delegation chain used in the
Module 2 bank activity.

**`getWorkDays()` returns a clone.** Returning the internal array directly would
let a caller write `professional.getWorkDays()[0] = "Sunday"` and silently
corrupt the roster. A defensive copy keeps encapsulation intact even though the
field is an array. The constructor copies the incoming array for the same
reason.

**Overloaded constructors.** Each class offers a full constructor plus a shorter
one that supplies a sensible default: Monday-Friday work days, "Room to be
allocated", "Outpatient Unit", "Registered Nurse", no telehealth. Callers who do
not care about that detail are not forced to invent a value.

**`equals` and `hashCode` compare IDs.** Part 5 needs to know whether two
appointments belong to the same professional. Because IDs are unique across the
clinic, two professional objects are the same professional when their IDs match.
`hashCode` returns the ID so equal objects always share a hash code, which is
the contract Java expects.

**Time is stored as an `int` number of minutes since midnight.** Comparing
`"14:30"` and `"09:00"` as text happens to work here, but it is fragile and
breaks as soon as a format changes. Minutes are a single number, so ordering is
plain integer comparison. `getTime()` formats it back to `HH:mm` for display.

**`Appointment implements Comparable<Appointment>`.** This gives an appointment
the ability to know how it orders against another, so `Collections.sort` can
order any list of them from earliest to latest without extra code.

**A `static` counter issues appointment references.** `appointmentsCreated`
belongs to the class rather than to any single object, so every appointment
created during a run gets a distinct reference such as `APT-4`.

**`ArrayList<Appointment>` stores the collection.** The number of appointments
changes as bookings are added and cancelled, so a fixed-size array is a poor
fit. `ArrayList` grows and shrinks, and `Collections.sort` works directly on it.

**The schedule is generated, not hard-coded.** `AppointmentManager` builds its
slots from an opening hour, closing hour and slot length. The default
constructor produces the required 08:00-16:00 in 30-minute intervals, and the
three-argument constructor lets the clinic change its schedule with the rest of
the booking system continuing to work unchanged. The closing time is treated as
a bookable start time, giving 17 slots.

**Operations return a feedback `String`, they do not print.** Every manager
operation returns a message beginning `SUCCESS:` or `WARNING:`. The class that
manages data is not the class that decides how output looks, so the manager
stays reusable and `main` stays in charge of formatting.

**Sorting copies first.** `sortAppointments` sorts a copy, so neither the
caller's list nor the stored collection is reordered as a side effect.

## Where the four pillars appear

| Pillar | Where |
| --- | --- |
| Encapsulation | `private final` fields everywhere; constructor validation in `HealthProfessional`, `Patient` and `Appointment`; the defensive copy in `getWorkDays()`. |
| Abstraction | `abstract class HealthProfessional` with abstract `getProfessionalType()` / `performDuty()`; `Appointment` depends on the base type, not on any concrete role. |
| Inheritance | The four roles `extend HealthProfessional` and call `super(...)`, reusing ID, name, work days, validation, equality and getters. |
| Polymorphism | The `HealthProfessional[]` in `AssignmentOne` holds every subtype; one loop calls `performDuty()` and `toString()` and each object responds in its own way. Constructor overloading and the two `cancelAppointment` / `addAppointment` signatures are compile-time polymorphism. |

## Coverage of the brief

| Part | Where it is implemented |
| --- | --- |
| 1 - Model a health professional | `HealthProfessional`: numeric ID, name, fixed set of work days, controlled access, `toString`, overloaded constructor. |
| 2 - Specialise | `GeneralPractitioner`, `Specialist`, `Nurse`, `Dietitian`; each overrides `toString` via `super.toString()` and adds its own state and behaviour. |
| 3 - Work with professionals | `AssignmentOne`: nine objects in one `HealthProfessional[]`, processed by a single polymorphic loop, plus a "rostered on Monday" filter. |
| 4 - Model an appointment | `Patient` and `Appointment`: validated construction, any professional type accepted, `toString`, `Comparable`. |
| 5 - Manage the collection | `AppointmentManager`: add with double-booking rejection, filter by professional ID or patient phone, sort all or a subset, cancel by either key, `SUCCESS`/`WARNING` feedback. |
| 6 - Demonstrate | `AssignmentOne`: eight successful bookings, three rejected operations, four filters, two sorts, two successful and two failed cancellations, and the state afterwards. |

## Before you submit

This repository contains the code. It cannot produce evidence of your own
development activity or understanding, which the rubric also marks. You still
need to:

1. Read every class and be able to explain each design decision above in your
   own words. You may be asked to do this in an interview.
2. Declare your use of generative AI accurately in the submission comments.
3. Track your own time with WakaTime and attach the report.
4. Make genuine commits as you review and improve the project. Do not backdate
   or fabricate history.
5. Record your own video (five minutes maximum) and share it via SCU OneDrive.
6. Zip the project as `A1-<yourMySCUusername>.zip`.
