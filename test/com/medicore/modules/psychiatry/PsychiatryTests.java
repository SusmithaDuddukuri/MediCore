package com.medicore.modules.psychiatry;

import java.nio.file.Path;

public final class PsychiatryTests {
    private PsychiatryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.psychiatry.admission.PsychiatryAdmissionTest.run(dataDir);
        com.medicore.modules.psychiatry.laborder.PsychiatryLabOrderTest.run(dataDir);
        com.medicore.modules.psychiatry.prescription.PsychiatryPrescriptionTest.run(dataDir);
        com.medicore.modules.psychiatry.procedure.PsychiatryProcedureTest.run(dataDir);
        com.medicore.modules.psychiatry.referral.PsychiatryReferralTest.run(dataDir);
        com.medicore.modules.psychiatry.shift.PsychiatryShiftTest.run(dataDir);
        com.medicore.modules.psychiatry.equipment.PsychiatryEquipmentTest.run(dataDir);
        com.medicore.modules.psychiatry.maintenance.PsychiatryMaintenanceTest.run(dataDir);
        com.medicore.modules.psychiatry.stock.PsychiatryStockTest.run(dataDir);
        com.medicore.modules.psychiatry.incident.PsychiatryIncidentTest.run(dataDir);
        com.medicore.modules.psychiatry.discharge.PsychiatryDischargeTest.run(dataDir);
        com.medicore.modules.psychiatry.followup.PsychiatryFollowUpTest.run(dataDir);
        com.medicore.modules.psychiatry.vitalsign.PsychiatryVitalSignTest.run(dataDir);
        com.medicore.modules.psychiatry.dietplan.PsychiatryDietPlanTest.run(dataDir);
        com.medicore.modules.psychiatry.training.PsychiatryTrainingTest.run(dataDir);
        com.medicore.modules.psychiatry.feedback.PsychiatryFeedbackTest.run(dataDir);
        com.medicore.modules.psychiatry.purchaseorder.PsychiatryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.psychiatry.claim.PsychiatryClaimTest.run(dataDir);
    }
}
