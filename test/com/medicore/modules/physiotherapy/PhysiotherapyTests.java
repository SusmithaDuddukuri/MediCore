package com.medicore.modules.physiotherapy;

import java.nio.file.Path;

public final class PhysiotherapyTests {
    private PhysiotherapyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.physiotherapy.admission.PhysiotherapyAdmissionTest.run(dataDir);
        com.medicore.modules.physiotherapy.laborder.PhysiotherapyLabOrderTest.run(dataDir);
        com.medicore.modules.physiotherapy.prescription.PhysiotherapyPrescriptionTest.run(dataDir);
        com.medicore.modules.physiotherapy.procedure.PhysiotherapyProcedureTest.run(dataDir);
        com.medicore.modules.physiotherapy.referral.PhysiotherapyReferralTest.run(dataDir);
        com.medicore.modules.physiotherapy.shift.PhysiotherapyShiftTest.run(dataDir);
        com.medicore.modules.physiotherapy.equipment.PhysiotherapyEquipmentTest.run(dataDir);
        com.medicore.modules.physiotherapy.maintenance.PhysiotherapyMaintenanceTest.run(dataDir);
        com.medicore.modules.physiotherapy.stock.PhysiotherapyStockTest.run(dataDir);
        com.medicore.modules.physiotherapy.incident.PhysiotherapyIncidentTest.run(dataDir);
        com.medicore.modules.physiotherapy.discharge.PhysiotherapyDischargeTest.run(dataDir);
        com.medicore.modules.physiotherapy.followup.PhysiotherapyFollowUpTest.run(dataDir);
        com.medicore.modules.physiotherapy.vitalsign.PhysiotherapyVitalSignTest.run(dataDir);
        com.medicore.modules.physiotherapy.dietplan.PhysiotherapyDietPlanTest.run(dataDir);
        com.medicore.modules.physiotherapy.training.PhysiotherapyTrainingTest.run(dataDir);
        com.medicore.modules.physiotherapy.feedback.PhysiotherapyFeedbackTest.run(dataDir);
        com.medicore.modules.physiotherapy.purchaseorder.PhysiotherapyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.physiotherapy.claim.PhysiotherapyClaimTest.run(dataDir);
    }
}
