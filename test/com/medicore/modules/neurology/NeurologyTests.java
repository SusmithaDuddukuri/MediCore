package com.medicore.modules.neurology;

import java.nio.file.Path;

public final class NeurologyTests {
    private NeurologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.neurology.admission.NeurologyAdmissionTest.run(dataDir);
        com.medicore.modules.neurology.laborder.NeurologyLabOrderTest.run(dataDir);
        com.medicore.modules.neurology.prescription.NeurologyPrescriptionTest.run(dataDir);
        com.medicore.modules.neurology.procedure.NeurologyProcedureTest.run(dataDir);
        com.medicore.modules.neurology.referral.NeurologyReferralTest.run(dataDir);
        com.medicore.modules.neurology.shift.NeurologyShiftTest.run(dataDir);
        com.medicore.modules.neurology.equipment.NeurologyEquipmentTest.run(dataDir);
        com.medicore.modules.neurology.maintenance.NeurologyMaintenanceTest.run(dataDir);
        com.medicore.modules.neurology.stock.NeurologyStockTest.run(dataDir);
        com.medicore.modules.neurology.incident.NeurologyIncidentTest.run(dataDir);
        com.medicore.modules.neurology.discharge.NeurologyDischargeTest.run(dataDir);
        com.medicore.modules.neurology.followup.NeurologyFollowUpTest.run(dataDir);
        com.medicore.modules.neurology.vitalsign.NeurologyVitalSignTest.run(dataDir);
        com.medicore.modules.neurology.dietplan.NeurologyDietPlanTest.run(dataDir);
        com.medicore.modules.neurology.training.NeurologyTrainingTest.run(dataDir);
        com.medicore.modules.neurology.feedback.NeurologyFeedbackTest.run(dataDir);
        com.medicore.modules.neurology.purchaseorder.NeurologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.neurology.claim.NeurologyClaimTest.run(dataDir);
    }
}
