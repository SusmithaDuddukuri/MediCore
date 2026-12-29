package com.medicore.modules.orthopedics;

import java.nio.file.Path;

public final class OrthopedicsTests {
    private OrthopedicsTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.orthopedics.admission.OrthopedicsAdmissionTest.run(dataDir);
        com.medicore.modules.orthopedics.laborder.OrthopedicsLabOrderTest.run(dataDir);
        com.medicore.modules.orthopedics.prescription.OrthopedicsPrescriptionTest.run(dataDir);
        com.medicore.modules.orthopedics.procedure.OrthopedicsProcedureTest.run(dataDir);
        com.medicore.modules.orthopedics.referral.OrthopedicsReferralTest.run(dataDir);
        com.medicore.modules.orthopedics.shift.OrthopedicsShiftTest.run(dataDir);
        com.medicore.modules.orthopedics.equipment.OrthopedicsEquipmentTest.run(dataDir);
        com.medicore.modules.orthopedics.maintenance.OrthopedicsMaintenanceTest.run(dataDir);
        com.medicore.modules.orthopedics.stock.OrthopedicsStockTest.run(dataDir);
        com.medicore.modules.orthopedics.incident.OrthopedicsIncidentTest.run(dataDir);
        com.medicore.modules.orthopedics.discharge.OrthopedicsDischargeTest.run(dataDir);
        com.medicore.modules.orthopedics.followup.OrthopedicsFollowUpTest.run(dataDir);
        com.medicore.modules.orthopedics.vitalsign.OrthopedicsVitalSignTest.run(dataDir);
        com.medicore.modules.orthopedics.dietplan.OrthopedicsDietPlanTest.run(dataDir);
        com.medicore.modules.orthopedics.training.OrthopedicsTrainingTest.run(dataDir);
        com.medicore.modules.orthopedics.feedback.OrthopedicsFeedbackTest.run(dataDir);
        com.medicore.modules.orthopedics.purchaseorder.OrthopedicsPurchaseOrderTest.run(dataDir);
        com.medicore.modules.orthopedics.claim.OrthopedicsClaimTest.run(dataDir);
    }
}
