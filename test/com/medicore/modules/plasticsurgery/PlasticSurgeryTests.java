package com.medicore.modules.plasticsurgery;

import java.nio.file.Path;

public final class PlasticSurgeryTests {
    private PlasticSurgeryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.plasticsurgery.admission.PlasticSurgeryAdmissionTest.run(dataDir);
        com.medicore.modules.plasticsurgery.laborder.PlasticSurgeryLabOrderTest.run(dataDir);
        com.medicore.modules.plasticsurgery.prescription.PlasticSurgeryPrescriptionTest.run(dataDir);
        com.medicore.modules.plasticsurgery.procedure.PlasticSurgeryProcedureTest.run(dataDir);
        com.medicore.modules.plasticsurgery.referral.PlasticSurgeryReferralTest.run(dataDir);
        com.medicore.modules.plasticsurgery.shift.PlasticSurgeryShiftTest.run(dataDir);
        com.medicore.modules.plasticsurgery.equipment.PlasticSurgeryEquipmentTest.run(dataDir);
        com.medicore.modules.plasticsurgery.maintenance.PlasticSurgeryMaintenanceTest.run(dataDir);
        com.medicore.modules.plasticsurgery.stock.PlasticSurgeryStockTest.run(dataDir);
        com.medicore.modules.plasticsurgery.incident.PlasticSurgeryIncidentTest.run(dataDir);
        com.medicore.modules.plasticsurgery.discharge.PlasticSurgeryDischargeTest.run(dataDir);
        com.medicore.modules.plasticsurgery.followup.PlasticSurgeryFollowUpTest.run(dataDir);
        com.medicore.modules.plasticsurgery.vitalsign.PlasticSurgeryVitalSignTest.run(dataDir);
        com.medicore.modules.plasticsurgery.dietplan.PlasticSurgeryDietPlanTest.run(dataDir);
        com.medicore.modules.plasticsurgery.training.PlasticSurgeryTrainingTest.run(dataDir);
        com.medicore.modules.plasticsurgery.feedback.PlasticSurgeryFeedbackTest.run(dataDir);
        com.medicore.modules.plasticsurgery.purchaseorder.PlasticSurgeryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.plasticsurgery.claim.PlasticSurgeryClaimTest.run(dataDir);
    }
}
