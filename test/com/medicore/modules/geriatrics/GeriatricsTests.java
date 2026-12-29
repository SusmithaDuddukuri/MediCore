package com.medicore.modules.geriatrics;

import java.nio.file.Path;

public final class GeriatricsTests {
    private GeriatricsTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.geriatrics.admission.GeriatricsAdmissionTest.run(dataDir);
        com.medicore.modules.geriatrics.laborder.GeriatricsLabOrderTest.run(dataDir);
        com.medicore.modules.geriatrics.prescription.GeriatricsPrescriptionTest.run(dataDir);
        com.medicore.modules.geriatrics.procedure.GeriatricsProcedureTest.run(dataDir);
        com.medicore.modules.geriatrics.referral.GeriatricsReferralTest.run(dataDir);
        com.medicore.modules.geriatrics.shift.GeriatricsShiftTest.run(dataDir);
        com.medicore.modules.geriatrics.equipment.GeriatricsEquipmentTest.run(dataDir);
        com.medicore.modules.geriatrics.maintenance.GeriatricsMaintenanceTest.run(dataDir);
        com.medicore.modules.geriatrics.stock.GeriatricsStockTest.run(dataDir);
        com.medicore.modules.geriatrics.incident.GeriatricsIncidentTest.run(dataDir);
        com.medicore.modules.geriatrics.discharge.GeriatricsDischargeTest.run(dataDir);
        com.medicore.modules.geriatrics.followup.GeriatricsFollowUpTest.run(dataDir);
        com.medicore.modules.geriatrics.vitalsign.GeriatricsVitalSignTest.run(dataDir);
        com.medicore.modules.geriatrics.dietplan.GeriatricsDietPlanTest.run(dataDir);
        com.medicore.modules.geriatrics.training.GeriatricsTrainingTest.run(dataDir);
        com.medicore.modules.geriatrics.feedback.GeriatricsFeedbackTest.run(dataDir);
        com.medicore.modules.geriatrics.purchaseorder.GeriatricsPurchaseOrderTest.run(dataDir);
        com.medicore.modules.geriatrics.claim.GeriatricsClaimTest.run(dataDir);
    }
}
