# Add patient registration validation

## Purpose

Manage patient registration records with required-field checks, contact details, and registration status.

## Module location

``text
feature-modules/medicore30/patient-registration-validation.js
``

## Capabilities

- Create records with generated identifiers.
- Retrieve records using their identifiers.
- List records with exact-field filtering.
- Update existing records.
- Remove records.
- Count records and clear the in-memory collection.

## Data handling

The module currently uses in-memory storage. It does not directly access
patient databases, electronic medical records, or external clinical systems.

## Integration considerations

Before production use, integrate the module with MediCore's approved
persistence layer, access controls, audit logging, and applicable
healthcare data protection requirements.

## Exported members

- Feature key
- Feature title
- Feature description
- MediCorePatientRegistrationValidation service class
