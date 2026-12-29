package com.medicore.modules.thoracicsurgery;

import java.nio.file.Path;

public final class ThoracicSurgeryTests {
    private ThoracicSurgeryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.thoracicsurgery.admission.ThoracicSurgeryAdmissionTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.laborder.ThoracicSurgeryLabOrderTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.prescription.ThoracicSurgeryPrescriptionTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.procedure.ThoracicSurgeryProcedureTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.referral.ThoracicSurgeryReferralTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.shift.ThoracicSurgeryShiftTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.equipment.ThoracicSurgeryEquipmentTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.maintenance.ThoracicSurgeryMaintenanceTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.stock.ThoracicSurgeryStockTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.incident.ThoracicSurgeryIncidentTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.discharge.ThoracicSurgeryDischargeTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.followup.ThoracicSurgeryFollowUpTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.vitalsign.ThoracicSurgeryVitalSignTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.dietplan.ThoracicSurgeryDietPlanTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.training.ThoracicSurgeryTrainingTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.feedback.ThoracicSurgeryFeedbackTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.purchaseorder.ThoracicSurgeryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.thoracicsurgery.claim.ThoracicSurgeryClaimTest.run(dataDir);
    }
}
