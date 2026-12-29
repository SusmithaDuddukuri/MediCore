package com.medicore.modules.otolaryngology;

import java.nio.file.Path;

public final class OtolaryngologyTests {
    private OtolaryngologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.otolaryngology.admission.OtolaryngologyAdmissionTest.run(dataDir);
        com.medicore.modules.otolaryngology.laborder.OtolaryngologyLabOrderTest.run(dataDir);
        com.medicore.modules.otolaryngology.prescription.OtolaryngologyPrescriptionTest.run(dataDir);
        com.medicore.modules.otolaryngology.procedure.OtolaryngologyProcedureTest.run(dataDir);
        com.medicore.modules.otolaryngology.referral.OtolaryngologyReferralTest.run(dataDir);
        com.medicore.modules.otolaryngology.shift.OtolaryngologyShiftTest.run(dataDir);
        com.medicore.modules.otolaryngology.equipment.OtolaryngologyEquipmentTest.run(dataDir);
        com.medicore.modules.otolaryngology.maintenance.OtolaryngologyMaintenanceTest.run(dataDir);
        com.medicore.modules.otolaryngology.stock.OtolaryngologyStockTest.run(dataDir);
        com.medicore.modules.otolaryngology.incident.OtolaryngologyIncidentTest.run(dataDir);
        com.medicore.modules.otolaryngology.discharge.OtolaryngologyDischargeTest.run(dataDir);
        com.medicore.modules.otolaryngology.followup.OtolaryngologyFollowUpTest.run(dataDir);
        com.medicore.modules.otolaryngology.vitalsign.OtolaryngologyVitalSignTest.run(dataDir);
        com.medicore.modules.otolaryngology.dietplan.OtolaryngologyDietPlanTest.run(dataDir);
        com.medicore.modules.otolaryngology.training.OtolaryngologyTrainingTest.run(dataDir);
        com.medicore.modules.otolaryngology.feedback.OtolaryngologyFeedbackTest.run(dataDir);
        com.medicore.modules.otolaryngology.purchaseorder.OtolaryngologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.otolaryngology.claim.OtolaryngologyClaimTest.run(dataDir);
    }
}
