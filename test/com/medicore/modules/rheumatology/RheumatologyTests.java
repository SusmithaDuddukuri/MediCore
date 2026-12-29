package com.medicore.modules.rheumatology;

import java.nio.file.Path;

public final class RheumatologyTests {
    private RheumatologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.rheumatology.admission.RheumatologyAdmissionTest.run(dataDir);
        com.medicore.modules.rheumatology.laborder.RheumatologyLabOrderTest.run(dataDir);
        com.medicore.modules.rheumatology.prescription.RheumatologyPrescriptionTest.run(dataDir);
        com.medicore.modules.rheumatology.procedure.RheumatologyProcedureTest.run(dataDir);
        com.medicore.modules.rheumatology.referral.RheumatologyReferralTest.run(dataDir);
        com.medicore.modules.rheumatology.shift.RheumatologyShiftTest.run(dataDir);
        com.medicore.modules.rheumatology.equipment.RheumatologyEquipmentTest.run(dataDir);
        com.medicore.modules.rheumatology.maintenance.RheumatologyMaintenanceTest.run(dataDir);
        com.medicore.modules.rheumatology.stock.RheumatologyStockTest.run(dataDir);
        com.medicore.modules.rheumatology.incident.RheumatologyIncidentTest.run(dataDir);
        com.medicore.modules.rheumatology.discharge.RheumatologyDischargeTest.run(dataDir);
        com.medicore.modules.rheumatology.followup.RheumatologyFollowUpTest.run(dataDir);
        com.medicore.modules.rheumatology.vitalsign.RheumatologyVitalSignTest.run(dataDir);
        com.medicore.modules.rheumatology.dietplan.RheumatologyDietPlanTest.run(dataDir);
        com.medicore.modules.rheumatology.training.RheumatologyTrainingTest.run(dataDir);
        com.medicore.modules.rheumatology.feedback.RheumatologyFeedbackTest.run(dataDir);
        com.medicore.modules.rheumatology.purchaseorder.RheumatologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.rheumatology.claim.RheumatologyClaimTest.run(dataDir);
    }
}
