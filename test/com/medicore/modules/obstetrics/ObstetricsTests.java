package com.medicore.modules.obstetrics;

import java.nio.file.Path;

public final class ObstetricsTests {
    private ObstetricsTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.obstetrics.admission.ObstetricsAdmissionTest.run(dataDir);
        com.medicore.modules.obstetrics.laborder.ObstetricsLabOrderTest.run(dataDir);
        com.medicore.modules.obstetrics.prescription.ObstetricsPrescriptionTest.run(dataDir);
        com.medicore.modules.obstetrics.procedure.ObstetricsProcedureTest.run(dataDir);
        com.medicore.modules.obstetrics.referral.ObstetricsReferralTest.run(dataDir);
        com.medicore.modules.obstetrics.shift.ObstetricsShiftTest.run(dataDir);
        com.medicore.modules.obstetrics.equipment.ObstetricsEquipmentTest.run(dataDir);
        com.medicore.modules.obstetrics.maintenance.ObstetricsMaintenanceTest.run(dataDir);
        com.medicore.modules.obstetrics.stock.ObstetricsStockTest.run(dataDir);
        com.medicore.modules.obstetrics.incident.ObstetricsIncidentTest.run(dataDir);
        com.medicore.modules.obstetrics.discharge.ObstetricsDischargeTest.run(dataDir);
        com.medicore.modules.obstetrics.followup.ObstetricsFollowUpTest.run(dataDir);
        com.medicore.modules.obstetrics.vitalsign.ObstetricsVitalSignTest.run(dataDir);
        com.medicore.modules.obstetrics.dietplan.ObstetricsDietPlanTest.run(dataDir);
        com.medicore.modules.obstetrics.training.ObstetricsTrainingTest.run(dataDir);
        com.medicore.modules.obstetrics.feedback.ObstetricsFeedbackTest.run(dataDir);
        com.medicore.modules.obstetrics.purchaseorder.ObstetricsPurchaseOrderTest.run(dataDir);
        com.medicore.modules.obstetrics.claim.ObstetricsClaimTest.run(dataDir);
    }
}
