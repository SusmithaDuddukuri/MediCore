package com.medicore.modules.anesthesiology;

import java.nio.file.Path;

public final class AnesthesiologyTests {
    private AnesthesiologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.anesthesiology.admission.AnesthesiologyAdmissionTest.run(dataDir);
        com.medicore.modules.anesthesiology.laborder.AnesthesiologyLabOrderTest.run(dataDir);
        com.medicore.modules.anesthesiology.prescription.AnesthesiologyPrescriptionTest.run(dataDir);
        com.medicore.modules.anesthesiology.procedure.AnesthesiologyProcedureTest.run(dataDir);
        com.medicore.modules.anesthesiology.referral.AnesthesiologyReferralTest.run(dataDir);
        com.medicore.modules.anesthesiology.shift.AnesthesiologyShiftTest.run(dataDir);
        com.medicore.modules.anesthesiology.equipment.AnesthesiologyEquipmentTest.run(dataDir);
        com.medicore.modules.anesthesiology.maintenance.AnesthesiologyMaintenanceTest.run(dataDir);
        com.medicore.modules.anesthesiology.stock.AnesthesiologyStockTest.run(dataDir);
        com.medicore.modules.anesthesiology.incident.AnesthesiologyIncidentTest.run(dataDir);
        com.medicore.modules.anesthesiology.discharge.AnesthesiologyDischargeTest.run(dataDir);
        com.medicore.modules.anesthesiology.followup.AnesthesiologyFollowUpTest.run(dataDir);
        com.medicore.modules.anesthesiology.vitalsign.AnesthesiologyVitalSignTest.run(dataDir);
        com.medicore.modules.anesthesiology.dietplan.AnesthesiologyDietPlanTest.run(dataDir);
        com.medicore.modules.anesthesiology.training.AnesthesiologyTrainingTest.run(dataDir);
        com.medicore.modules.anesthesiology.feedback.AnesthesiologyFeedbackTest.run(dataDir);
        com.medicore.modules.anesthesiology.purchaseorder.AnesthesiologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.anesthesiology.claim.AnesthesiologyClaimTest.run(dataDir);
    }
}
