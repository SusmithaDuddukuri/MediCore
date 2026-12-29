# Hospital Equipment Register

**Feature number:** 36  
**Module:** `hospital-equipment-register.js`

## Purpose

Maintain equipment details, locations, ownership, and operational status.

## Main capabilities

- Create a new feature record.
- Retrieve a record using its identifier.
- List all records managed by this module.
- Update an existing record.
- Remove a record.
- Search records using a supplied predicate.
- Count stored records.

## Implementation

The module exports the `HospitalEquipmentRegister` class.

Records are held in an in-memory JavaScript `Map`. Each record receives an identifier, creation timestamp, and update timestamp.

## Example

``javascript
const HospitalEquipmentRegister = require("./hospital-equipment-register");

const manager = new HospitalEquipmentRegister();

const record = manager.create({
    name: "Example record",
    status: "pending"
});

console.log(manager.getById(record.id));
``

## Integration note

This is a standalone feature module. Connecting it to MediCore application screens, APIs, authentication, database storage, and clinical workflows requires separate integration and validation.

## Validation

The module checks that records and update payloads are objects. Feature-specific clinical validation, authorization, and regulatory safeguards must be implemented before production use.
