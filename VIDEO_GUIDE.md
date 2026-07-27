# Five-minute OOP video guide

Use this as a rehearsal outline, not as words to read without understanding.
Open the named files while recording and explain the ideas in your own words.

## 0:00-0:20 - Introduction

- State that the project is a same-day health-service appointment model.
- Explain that the demonstration is scripted because the brief excludes a UI.

## 0:20-1:15 - Encapsulation

- Show `HealthProfessional`, `Patient`, and `Appointment` private final fields.
- Explain that constructors validate required values, so incomplete objects are
  rejected immediately.
- Show `HealthProfessional.getWorkDays()`. Explain that returning a clone stops
  external code from changing the internal array.
- Justification: clinic records must remain valid and should only be accessed
  through controlled public methods.

## 1:15-2:10 - Abstraction

- Show the abstract `HealthProfessional` class and its abstract
  `getProfessionalType()` and `performDuty()` methods.
- Explain that the base class captures only details common to every role and
  cannot be instantiated as a meaningless generic professional.
- Show how `Appointment` stores a `HealthProfessional`, not a particular role.
- Justification: appointment logic depends on the common contract and stays
  unchanged if another professional type is introduced.

## 2:10-3:05 - Inheritance

- Show one or two `extends HealthProfessional` declarations and constructor
  calls to `super(...)`.
- Explain how the four roles reuse ID, name, work days, validation, equality,
  getters, and base display behaviour while adding their own fields/methods.
- Justification: it avoids duplicate common code while preserving real role
  differences.

## 3:05-4:00 - Polymorphism

- Show the `HealthProfessional[]` in `AssignmentOne` containing every subtype.
- Show the loop calling `professional.performDuty()` and printing each object.
- Explain that Java selects the overridden method for the object's real type.
- Show that `Appointment` and `AppointmentManager.addAppointment` accept any
  subtype through the base type.
- Justification: adding a future subtype needs little or no change to the shared
  processing code.

## 4:00-4:45 - Appointment management

- Show ID-based `equals`, the double-booking check, configurable slot creation,
  filters, `Comparable<Appointment>`, and overloaded cancellation methods.
- Run `AssignmentOne` and point out a successful add, rejected double-booking,
  sorted output, successful cancellation, and missing-cancellation warning.

## 4:45-5:00 - Close

- Summarise that the four pillars work together to keep the model valid,
  reusable, extensible, and able to treat different professional roles safely.

