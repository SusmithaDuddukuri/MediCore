"use strict";

/**
 * Medication Interaction Review
 *
 * Store medication interaction review records and clinical review outcomes.
 *
 * Standalone feature module for MediCore.
 * This module provides an in-memory management foundation.
 * Persistent storage and application integration are not included.
 */

class MedicationInteractionCheck {
    constructor() {
        this.records = new Map();
        this.nextId = 1;
    }

    create(data) {
        this.validate(data);

        const id = String(this.nextId++);
        const now = new Date().toISOString();

        const record = {
            id,
            ...data,
            createdAt: now,
            updatedAt: now
        };

        this.records.set(id, record);
        return { ...record };
    }

    getById(id) {
        const record = this.records.get(String(id));
        return record ? { ...record } : null;
    }

    getAll() {
        return Array.from(this.records.values()).map(record => ({
            ...record
        }));
    }

    update(id, changes) {
        const key = String(id);
        const existing = this.records.get(key);

        if (!existing) {
            throw new Error("Record not found: " + key);
        }

        if (!changes || typeof changes !== "object" || Array.isArray(changes)) {
            throw new TypeError("Changes must be an object.");
        }

        const updated = {
            ...existing,
            ...changes,
            id: existing.id,
            createdAt: existing.createdAt,
            updatedAt: new Date().toISOString()
        };

        this.validate(updated);
        this.records.set(key, updated);

        return { ...updated };
    }

    remove(id) {
        return this.records.delete(String(id));
    }

    search(predicate) {
        if (typeof predicate !== "function") {
            throw new TypeError("Search predicate must be a function.");
        }

        return this.getAll().filter(predicate);
    }

    count() {
        return this.records.size;
    }

    clear() {
        this.records.clear();
    }

    validate(data) {
        if (!data || typeof data !== "object" || Array.isArray(data)) {
            throw new TypeError("A record object is required.");
        }
    }
}

if (typeof module !== "undefined" && module.exports) {
    module.exports = MedicationInteractionCheck;
}
