package com.medicore.modules.pediatrics;

import java.nio.file.Path;

public final class PediatricsTests {
    private PediatricsTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.pediatrics.admission.PediatricsAdmissionTest.run(dataDir);
        com.medicore.modules.pediatrics.laborder.PediatricsLabOrderTest.run(dataDir);
        com.medicore.modules.pediatrics.prescription.PediatricsPrescriptionTest.run(dataDir);
        com.medicore.modules.pediatrics.procedure.PediatricsProcedureTest.run(dataDir);
        com.medicore.modules.pediatrics.referral.PediatricsReferralTest.run(dataDir);
        com.medicore.modules.pediatrics.shift.PediatricsShiftTest.run(dataDir);
        com.medicore.modules.pediatrics.equipment.PediatricsEquipmentTest.run(dataDir);
        com.medicore.modules.pediatrics.maintenance.PediatricsMaintenanceTest.run(dataDir);
        com.medicore.modules.pediatrics.stock.PediatricsStockTest.run(dataDir);
        com.medicore.modules.pediatrics.incident.PediatricsIncidentTest.run(dataDir);
        com.medicore.modules.pediatrics.discharge.PediatricsDischargeTest.run(dataDir);
        com.medicore.modules.pediatrics.followup.PediatricsFollowUpTest.run(dataDir);
        com.medicore.modules.pediatrics.vitalsign.PediatricsVitalSignTest.run(dataDir);
        com.medicore.modules.pediatrics.dietplan.PediatricsDietPlanTest.run(dataDir);
        com.medicore.modules.pediatrics.training.PediatricsTrainingTest.run(dataDir);
        com.medicore.modules.pediatrics.feedback.PediatricsFeedbackTest.run(dataDir);
        com.medicore.modules.pediatrics.purchaseorder.PediatricsPurchaseOrderTest.run(dataDir);
        com.medicore.modules.pediatrics.claim.PediatricsClaimTest.run(dataDir);
    }
}
