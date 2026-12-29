package com.medicore.modules.dermatology;

import java.nio.file.Path;

public final class DermatologyTests {
    private DermatologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.dermatology.admission.DermatologyAdmissionTest.run(dataDir);
        com.medicore.modules.dermatology.laborder.DermatologyLabOrderTest.run(dataDir);
        com.medicore.modules.dermatology.prescription.DermatologyPrescriptionTest.run(dataDir);
        com.medicore.modules.dermatology.procedure.DermatologyProcedureTest.run(dataDir);
        com.medicore.modules.dermatology.referral.DermatologyReferralTest.run(dataDir);
        com.medicore.modules.dermatology.shift.DermatologyShiftTest.run(dataDir);
        com.medicore.modules.dermatology.equipment.DermatologyEquipmentTest.run(dataDir);
        com.medicore.modules.dermatology.maintenance.DermatologyMaintenanceTest.run(dataDir);
        com.medicore.modules.dermatology.stock.DermatologyStockTest.run(dataDir);
        com.medicore.modules.dermatology.incident.DermatologyIncidentTest.run(dataDir);
        com.medicore.modules.dermatology.discharge.DermatologyDischargeTest.run(dataDir);
        com.medicore.modules.dermatology.followup.DermatologyFollowUpTest.run(dataDir);
        com.medicore.modules.dermatology.vitalsign.DermatologyVitalSignTest.run(dataDir);
        com.medicore.modules.dermatology.dietplan.DermatologyDietPlanTest.run(dataDir);
        com.medicore.modules.dermatology.training.DermatologyTrainingTest.run(dataDir);
        com.medicore.modules.dermatology.feedback.DermatologyFeedbackTest.run(dataDir);
        com.medicore.modules.dermatology.purchaseorder.DermatologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.dermatology.claim.DermatologyClaimTest.run(dataDir);
    }
}
