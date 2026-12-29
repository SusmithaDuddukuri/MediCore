package com.medicore.modules.gynecology;

import java.nio.file.Path;

public final class GynecologyTests {
    private GynecologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.gynecology.admission.GynecologyAdmissionTest.run(dataDir);
        com.medicore.modules.gynecology.laborder.GynecologyLabOrderTest.run(dataDir);
        com.medicore.modules.gynecology.prescription.GynecologyPrescriptionTest.run(dataDir);
        com.medicore.modules.gynecology.procedure.GynecologyProcedureTest.run(dataDir);
        com.medicore.modules.gynecology.referral.GynecologyReferralTest.run(dataDir);
        com.medicore.modules.gynecology.shift.GynecologyShiftTest.run(dataDir);
        com.medicore.modules.gynecology.equipment.GynecologyEquipmentTest.run(dataDir);
        com.medicore.modules.gynecology.maintenance.GynecologyMaintenanceTest.run(dataDir);
        com.medicore.modules.gynecology.stock.GynecologyStockTest.run(dataDir);
        com.medicore.modules.gynecology.incident.GynecologyIncidentTest.run(dataDir);
        com.medicore.modules.gynecology.discharge.GynecologyDischargeTest.run(dataDir);
        com.medicore.modules.gynecology.followup.GynecologyFollowUpTest.run(dataDir);
        com.medicore.modules.gynecology.vitalsign.GynecologyVitalSignTest.run(dataDir);
        com.medicore.modules.gynecology.dietplan.GynecologyDietPlanTest.run(dataDir);
        com.medicore.modules.gynecology.training.GynecologyTrainingTest.run(dataDir);
        com.medicore.modules.gynecology.feedback.GynecologyFeedbackTest.run(dataDir);
        com.medicore.modules.gynecology.purchaseorder.GynecologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.gynecology.claim.GynecologyClaimTest.run(dataDir);
    }
}
