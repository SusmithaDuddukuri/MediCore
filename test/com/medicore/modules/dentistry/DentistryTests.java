package com.medicore.modules.dentistry;

import java.nio.file.Path;

public final class DentistryTests {
    private DentistryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.dentistry.admission.DentistryAdmissionTest.run(dataDir);
        com.medicore.modules.dentistry.laborder.DentistryLabOrderTest.run(dataDir);
        com.medicore.modules.dentistry.prescription.DentistryPrescriptionTest.run(dataDir);
        com.medicore.modules.dentistry.procedure.DentistryProcedureTest.run(dataDir);
        com.medicore.modules.dentistry.referral.DentistryReferralTest.run(dataDir);
        com.medicore.modules.dentistry.shift.DentistryShiftTest.run(dataDir);
        com.medicore.modules.dentistry.equipment.DentistryEquipmentTest.run(dataDir);
        com.medicore.modules.dentistry.maintenance.DentistryMaintenanceTest.run(dataDir);
        com.medicore.modules.dentistry.stock.DentistryStockTest.run(dataDir);
        com.medicore.modules.dentistry.incident.DentistryIncidentTest.run(dataDir);
        com.medicore.modules.dentistry.discharge.DentistryDischargeTest.run(dataDir);
        com.medicore.modules.dentistry.followup.DentistryFollowUpTest.run(dataDir);
        com.medicore.modules.dentistry.vitalsign.DentistryVitalSignTest.run(dataDir);
        com.medicore.modules.dentistry.dietplan.DentistryDietPlanTest.run(dataDir);
        com.medicore.modules.dentistry.training.DentistryTrainingTest.run(dataDir);
        com.medicore.modules.dentistry.feedback.DentistryFeedbackTest.run(dataDir);
        com.medicore.modules.dentistry.purchaseorder.DentistryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.dentistry.claim.DentistryClaimTest.run(dataDir);
    }
}
