package com.medicore.modules.generalsurgery;

import java.nio.file.Path;

public final class GeneralSurgeryTests {
    private GeneralSurgeryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.generalsurgery.admission.GeneralSurgeryAdmissionTest.run(dataDir);
        com.medicore.modules.generalsurgery.laborder.GeneralSurgeryLabOrderTest.run(dataDir);
        com.medicore.modules.generalsurgery.prescription.GeneralSurgeryPrescriptionTest.run(dataDir);
        com.medicore.modules.generalsurgery.procedure.GeneralSurgeryProcedureTest.run(dataDir);
        com.medicore.modules.generalsurgery.referral.GeneralSurgeryReferralTest.run(dataDir);
        com.medicore.modules.generalsurgery.shift.GeneralSurgeryShiftTest.run(dataDir);
        com.medicore.modules.generalsurgery.equipment.GeneralSurgeryEquipmentTest.run(dataDir);
        com.medicore.modules.generalsurgery.maintenance.GeneralSurgeryMaintenanceTest.run(dataDir);
        com.medicore.modules.generalsurgery.stock.GeneralSurgeryStockTest.run(dataDir);
        com.medicore.modules.generalsurgery.incident.GeneralSurgeryIncidentTest.run(dataDir);
        com.medicore.modules.generalsurgery.discharge.GeneralSurgeryDischargeTest.run(dataDir);
        com.medicore.modules.generalsurgery.followup.GeneralSurgeryFollowUpTest.run(dataDir);
        com.medicore.modules.generalsurgery.vitalsign.GeneralSurgeryVitalSignTest.run(dataDir);
        com.medicore.modules.generalsurgery.dietplan.GeneralSurgeryDietPlanTest.run(dataDir);
        com.medicore.modules.generalsurgery.training.GeneralSurgeryTrainingTest.run(dataDir);
        com.medicore.modules.generalsurgery.feedback.GeneralSurgeryFeedbackTest.run(dataDir);
        com.medicore.modules.generalsurgery.purchaseorder.GeneralSurgeryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.generalsurgery.claim.GeneralSurgeryClaimTest.run(dataDir);
    }
}
