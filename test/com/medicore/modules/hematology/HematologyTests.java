package com.medicore.modules.hematology;

import java.nio.file.Path;

public final class HematologyTests {
    private HematologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.hematology.admission.HematologyAdmissionTest.run(dataDir);
        com.medicore.modules.hematology.laborder.HematologyLabOrderTest.run(dataDir);
        com.medicore.modules.hematology.prescription.HematologyPrescriptionTest.run(dataDir);
        com.medicore.modules.hematology.procedure.HematologyProcedureTest.run(dataDir);
        com.medicore.modules.hematology.referral.HematologyReferralTest.run(dataDir);
        com.medicore.modules.hematology.shift.HematologyShiftTest.run(dataDir);
        com.medicore.modules.hematology.equipment.HematologyEquipmentTest.run(dataDir);
        com.medicore.modules.hematology.maintenance.HematologyMaintenanceTest.run(dataDir);
        com.medicore.modules.hematology.stock.HematologyStockTest.run(dataDir);
        com.medicore.modules.hematology.incident.HematologyIncidentTest.run(dataDir);
        com.medicore.modules.hematology.discharge.HematologyDischargeTest.run(dataDir);
        com.medicore.modules.hematology.followup.HematologyFollowUpTest.run(dataDir);
        com.medicore.modules.hematology.vitalsign.HematologyVitalSignTest.run(dataDir);
        com.medicore.modules.hematology.dietplan.HematologyDietPlanTest.run(dataDir);
        com.medicore.modules.hematology.training.HematologyTrainingTest.run(dataDir);
        com.medicore.modules.hematology.feedback.HematologyFeedbackTest.run(dataDir);
        com.medicore.modules.hematology.purchaseorder.HematologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.hematology.claim.HematologyClaimTest.run(dataDir);
    }
}
