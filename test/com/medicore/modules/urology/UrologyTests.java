package com.medicore.modules.urology;

import java.nio.file.Path;

public final class UrologyTests {
    private UrologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.urology.admission.UrologyAdmissionTest.run(dataDir);
        com.medicore.modules.urology.laborder.UrologyLabOrderTest.run(dataDir);
        com.medicore.modules.urology.prescription.UrologyPrescriptionTest.run(dataDir);
        com.medicore.modules.urology.procedure.UrologyProcedureTest.run(dataDir);
        com.medicore.modules.urology.referral.UrologyReferralTest.run(dataDir);
        com.medicore.modules.urology.shift.UrologyShiftTest.run(dataDir);
        com.medicore.modules.urology.equipment.UrologyEquipmentTest.run(dataDir);
        com.medicore.modules.urology.maintenance.UrologyMaintenanceTest.run(dataDir);
        com.medicore.modules.urology.stock.UrologyStockTest.run(dataDir);
        com.medicore.modules.urology.incident.UrologyIncidentTest.run(dataDir);
        com.medicore.modules.urology.discharge.UrologyDischargeTest.run(dataDir);
        com.medicore.modules.urology.followup.UrologyFollowUpTest.run(dataDir);
        com.medicore.modules.urology.vitalsign.UrologyVitalSignTest.run(dataDir);
        com.medicore.modules.urology.dietplan.UrologyDietPlanTest.run(dataDir);
        com.medicore.modules.urology.training.UrologyTrainingTest.run(dataDir);
        com.medicore.modules.urology.feedback.UrologyFeedbackTest.run(dataDir);
        com.medicore.modules.urology.purchaseorder.UrologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.urology.claim.UrologyClaimTest.run(dataDir);
    }
}
