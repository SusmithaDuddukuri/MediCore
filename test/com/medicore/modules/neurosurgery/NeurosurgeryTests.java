package com.medicore.modules.neurosurgery;

import java.nio.file.Path;

public final class NeurosurgeryTests {
    private NeurosurgeryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.neurosurgery.admission.NeurosurgeryAdmissionTest.run(dataDir);
        com.medicore.modules.neurosurgery.laborder.NeurosurgeryLabOrderTest.run(dataDir);
        com.medicore.modules.neurosurgery.prescription.NeurosurgeryPrescriptionTest.run(dataDir);
        com.medicore.modules.neurosurgery.procedure.NeurosurgeryProcedureTest.run(dataDir);
        com.medicore.modules.neurosurgery.referral.NeurosurgeryReferralTest.run(dataDir);
        com.medicore.modules.neurosurgery.shift.NeurosurgeryShiftTest.run(dataDir);
        com.medicore.modules.neurosurgery.equipment.NeurosurgeryEquipmentTest.run(dataDir);
        com.medicore.modules.neurosurgery.maintenance.NeurosurgeryMaintenanceTest.run(dataDir);
        com.medicore.modules.neurosurgery.stock.NeurosurgeryStockTest.run(dataDir);
        com.medicore.modules.neurosurgery.incident.NeurosurgeryIncidentTest.run(dataDir);
        com.medicore.modules.neurosurgery.discharge.NeurosurgeryDischargeTest.run(dataDir);
        com.medicore.modules.neurosurgery.followup.NeurosurgeryFollowUpTest.run(dataDir);
        com.medicore.modules.neurosurgery.vitalsign.NeurosurgeryVitalSignTest.run(dataDir);
        com.medicore.modules.neurosurgery.dietplan.NeurosurgeryDietPlanTest.run(dataDir);
        com.medicore.modules.neurosurgery.training.NeurosurgeryTrainingTest.run(dataDir);
        com.medicore.modules.neurosurgery.feedback.NeurosurgeryFeedbackTest.run(dataDir);
        com.medicore.modules.neurosurgery.purchaseorder.NeurosurgeryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.neurosurgery.claim.NeurosurgeryClaimTest.run(dataDir);
    }
}
