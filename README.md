# MediCore - hospital management system (plain Java 21)

No frameworks, no external libraries. You only need **JDK 21 or newer**.

## Run

| | Linux / macOS | Windows |
|---|---|---|
| Start | `sh run.sh` | `run.bat` |
| Test | `sh test.sh` | `test.bat` |

Open http://localhost:8080. The first start compiles the project, which takes a while.
To use another port: `java -Dport=9090 -cp out/main com.medicore.App`

| User | Password | Role |
|---|---|---|
| admin | admin123 | Everything, including users and delete |
| reception | reception123 | Patients, appointments, billing, doctor directory, front-desk registers |
| doctor | doctor123 | Own patients and appointments, clinical registers of Cardiology |
| nurse | nurse123 | Vitals, diet plans and ward registers of Cardiology |

Each role has its own dashboard and menu. The top bar has Notifications, Settings (theme, colour, spacing) and
My profile, and the menu has About.
Every user has a **My profile** page. The admin adds, edits and disables accounts under **Users**.
The exact rights are in `src/com/medicore/core/Access.java`.

In IntelliJ or Eclipse, mark `src` as a source folder and `test` as a test source folder, then run `com.medicore.App`
with the project folder as the working directory.

## What is inside

- **Core (hand-written):** login, dashboard, patients, doctors, appointments (no double booking), billing with tax.
- **Registers (generated):** 36 departments x 18 register types = 648 modules, each with create, view, edit, delete,
  search, sort, filters, paging, report, print view, CSV import/export and REST API.
- **Generator:** `java tools/Generate.java` rewrites the `modules` folders. Change the generator, not its output.

## Size (non-blank Java lines in src and test)

Total 535609, of which 534224 are generated and 1385 hand-written. The generator itself is 884 lines and is not in the total.
The generated modules repeat the same structure, so treat the count as generated code, not as hand-written work.

## REST API (HTTP Basic sign-in)

    curl -u admin:admin123 http://localhost:8080/api/departments/cardiology/lab-orders

GET (list), GET /{id}, POST, PUT /{id}, DELETE /{id} (admin only). Bodies are flat JSON.

## Limits before real use

This is a demo and learning project. Data is stored in text files under `data/` (not a database),
the demo passwords are public, there is no HTTPS, and it has not been reviewed against healthcare privacy rules.
Do not put real patient data in it.
