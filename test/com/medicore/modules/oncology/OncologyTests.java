package com.medicore.modules.oncology;

import java.nio.file.Path;

public final class OncologyTests {
    private OncologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.oncology.admission.OncologyAdmissionTest.run(dataDir);
        com.medicore.modules.oncology.laborder.OncologyLabOrderTest.run(dataDir);
        com.medicore.modules.oncology.prescription.OncologyPrescriptionTest.run(dataDir);
        com.medicore.modules.oncology.procedure.OncologyProcedureTest.run(dataDir);
        com.medicore.modules.oncology.referral.OncologyReferralTest.run(dataDir);
        com.medicore.modules.oncology.shift.OncologyShiftTest.run(dataDir);
        com.medicore.modules.oncology.equipment.OncologyEquipmentTest.run(dataDir);
        com.medicore.modules.oncology.maintenance.OncologyMaintenanceTest.run(dataDir);
        com.medicore.modules.oncology.stock.OncologyStockTest.run(dataDir);
        com.medicore.modules.oncology.incident.OncologyIncidentTest.run(dataDir);
        com.medicore.modules.oncology.discharge.OncologyDischargeTest.run(dataDir);
        com.medicore.modules.oncology.followup.OncologyFollowUpTest.run(dataDir);
        com.medicore.modules.oncology.vitalsign.OncologyVitalSignTest.run(dataDir);
        com.medicore.modules.oncology.dietplan.OncologyDietPlanTest.run(dataDir);
        com.medicore.modules.oncology.training.OncologyTrainingTest.run(dataDir);
        com.medicore.modules.oncology.feedback.OncologyFeedbackTest.run(dataDir);
        com.medicore.modules.oncology.purchaseorder.OncologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.oncology.claim.OncologyClaimTest.run(dataDir);
    }
}
