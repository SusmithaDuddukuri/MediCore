package com.medicore.modules.pulmonology;

import java.nio.file.Path;

public final class PulmonologyTests {
    private PulmonologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.pulmonology.admission.PulmonologyAdmissionTest.run(dataDir);
        com.medicore.modules.pulmonology.laborder.PulmonologyLabOrderTest.run(dataDir);
        com.medicore.modules.pulmonology.prescription.PulmonologyPrescriptionTest.run(dataDir);
        com.medicore.modules.pulmonology.procedure.PulmonologyProcedureTest.run(dataDir);
        com.medicore.modules.pulmonology.referral.PulmonologyReferralTest.run(dataDir);
        com.medicore.modules.pulmonology.shift.PulmonologyShiftTest.run(dataDir);
        com.medicore.modules.pulmonology.equipment.PulmonologyEquipmentTest.run(dataDir);
        com.medicore.modules.pulmonology.maintenance.PulmonologyMaintenanceTest.run(dataDir);
        com.medicore.modules.pulmonology.stock.PulmonologyStockTest.run(dataDir);
        com.medicore.modules.pulmonology.incident.PulmonologyIncidentTest.run(dataDir);
        com.medicore.modules.pulmonology.discharge.PulmonologyDischargeTest.run(dataDir);
        com.medicore.modules.pulmonology.followup.PulmonologyFollowUpTest.run(dataDir);
        com.medicore.modules.pulmonology.vitalsign.PulmonologyVitalSignTest.run(dataDir);
        com.medicore.modules.pulmonology.dietplan.PulmonologyDietPlanTest.run(dataDir);
        com.medicore.modules.pulmonology.training.PulmonologyTrainingTest.run(dataDir);
        com.medicore.modules.pulmonology.feedback.PulmonologyFeedbackTest.run(dataDir);
        com.medicore.modules.pulmonology.purchaseorder.PulmonologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.pulmonology.claim.PulmonologyClaimTest.run(dataDir);
    }
}
