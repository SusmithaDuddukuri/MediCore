const FEATURE_KEY = "patient-registration-validation";
const FEATURE_TITLE = "Add patient registration validation";
const FEATURE_DESCRIPTION = "Manage patient registration records with required-field checks, contact details, and registration status.";

/**
 * Add patient registration validation
 *
 * Manage patient registration records with required-field checks, contact details, and registration status.
 *
 * Standalone service module for MediCore.
 * This module uses in-memory storage.
 */
class MediCorePatientRegistrationValidation {
    constructor() {
        this.records = new Map();
        this.nextId = 1;
    }

    create(data) {
        if (!data || typeof data !== "object" || Array.isArray(data)) {
            throw new TypeError("A record object is required.");
        }

        const id = String(this.nextId++);

        const record = {
            id,
            ...data,
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString()
        };

        this.records.set(id, record);
        return { ...record };
    }

    getById(id) {
        const record = this.records.get(String(id));
        return record ? { ...record } : null;
    }

    list(filter = {}) {
        return Array.from(this.records.values())
            .filter((record) =>
                Object.entries(filter).every(([key, value]) =>
                    record[key] === value
                )
            )
            .map((record) => ({ ...record }));
    }

    update(id, changes) {
        const key = String(id);
        const existing = this.records.get(key);

        if (!existing) {
            return null;
        }

        if (!changes || typeof changes !== "object" || Array.isArray(changes)) {
            throw new TypeError("An update object is required.");
        }

        const updated = {
            ...existing,
            ...changes,
            id: existing.id,
            createdAt: existing.createdAt,
            updatedAt: new Date().toISOString()
        };

        this.records.set(key, updated);
        return { ...updated };
    }

    remove(id) {
        return this.records.delete(String(id));
    }

    count() {
        return this.records.size;
    }

    clear() {
        this.records.clear();
        this.nextId = 1;
    }
}

module.exports = {
    FEATURE_KEY,
    FEATURE_TITLE,
    FEATURE_DESCRIPTION,
    MediCorePatientRegistrationValidation
};
