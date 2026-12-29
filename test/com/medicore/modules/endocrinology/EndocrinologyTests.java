package com.medicore.modules.endocrinology;

import java.nio.file.Path;

public final class EndocrinologyTests {
    private EndocrinologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.endocrinology.admission.EndocrinologyAdmissionTest.run(dataDir);
        com.medicore.modules.endocrinology.laborder.EndocrinologyLabOrderTest.run(dataDir);
        com.medicore.modules.endocrinology.prescription.EndocrinologyPrescriptionTest.run(dataDir);
        com.medicore.modules.endocrinology.procedure.EndocrinologyProcedureTest.run(dataDir);
        com.medicore.modules.endocrinology.referral.EndocrinologyReferralTest.run(dataDir);
        com.medicore.modules.endocrinology.shift.EndocrinologyShiftTest.run(dataDir);
        com.medicore.modules.endocrinology.equipment.EndocrinologyEquipmentTest.run(dataDir);
        com.medicore.modules.endocrinology.maintenance.EndocrinologyMaintenanceTest.run(dataDir);
        com.medicore.modules.endocrinology.stock.EndocrinologyStockTest.run(dataDir);
        com.medicore.modules.endocrinology.incident.EndocrinologyIncidentTest.run(dataDir);
        com.medicore.modules.endocrinology.discharge.EndocrinologyDischargeTest.run(dataDir);
        com.medicore.modules.endocrinology.followup.EndocrinologyFollowUpTest.run(dataDir);
        com.medicore.modules.endocrinology.vitalsign.EndocrinologyVitalSignTest.run(dataDir);
        com.medicore.modules.endocrinology.dietplan.EndocrinologyDietPlanTest.run(dataDir);
        com.medicore.modules.endocrinology.training.EndocrinologyTrainingTest.run(dataDir);
        com.medicore.modules.endocrinology.feedback.EndocrinologyFeedbackTest.run(dataDir);
        com.medicore.modules.endocrinology.purchaseorder.EndocrinologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.endocrinology.claim.EndocrinologyClaimTest.run(dataDir);
    }
}
