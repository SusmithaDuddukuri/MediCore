package com.medicore.modules.pathology;

import java.nio.file.Path;

public final class PathologyTests {
    private PathologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.pathology.admission.PathologyAdmissionTest.run(dataDir);
        com.medicore.modules.pathology.laborder.PathologyLabOrderTest.run(dataDir);
        com.medicore.modules.pathology.prescription.PathologyPrescriptionTest.run(dataDir);
        com.medicore.modules.pathology.procedure.PathologyProcedureTest.run(dataDir);
        com.medicore.modules.pathology.referral.PathologyReferralTest.run(dataDir);
        com.medicore.modules.pathology.shift.PathologyShiftTest.run(dataDir);
        com.medicore.modules.pathology.equipment.PathologyEquipmentTest.run(dataDir);
        com.medicore.modules.pathology.maintenance.PathologyMaintenanceTest.run(dataDir);
        com.medicore.modules.pathology.stock.PathologyStockTest.run(dataDir);
        com.medicore.modules.pathology.incident.PathologyIncidentTest.run(dataDir);
        com.medicore.modules.pathology.discharge.PathologyDischargeTest.run(dataDir);
        com.medicore.modules.pathology.followup.PathologyFollowUpTest.run(dataDir);
        com.medicore.modules.pathology.vitalsign.PathologyVitalSignTest.run(dataDir);
        com.medicore.modules.pathology.dietplan.PathologyDietPlanTest.run(dataDir);
        com.medicore.modules.pathology.training.PathologyTrainingTest.run(dataDir);
        com.medicore.modules.pathology.feedback.PathologyFeedbackTest.run(dataDir);
        com.medicore.modules.pathology.purchaseorder.PathologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.pathology.claim.PathologyClaimTest.run(dataDir);
    }
}
