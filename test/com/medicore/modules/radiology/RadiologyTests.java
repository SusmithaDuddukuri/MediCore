package com.medicore.modules.radiology;

import java.nio.file.Path;

public final class RadiologyTests {
    private RadiologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.radiology.admission.RadiologyAdmissionTest.run(dataDir);
        com.medicore.modules.radiology.laborder.RadiologyLabOrderTest.run(dataDir);
        com.medicore.modules.radiology.prescription.RadiologyPrescriptionTest.run(dataDir);
        com.medicore.modules.radiology.procedure.RadiologyProcedureTest.run(dataDir);
        com.medicore.modules.radiology.referral.RadiologyReferralTest.run(dataDir);
        com.medicore.modules.radiology.shift.RadiologyShiftTest.run(dataDir);
        com.medicore.modules.radiology.equipment.RadiologyEquipmentTest.run(dataDir);
        com.medicore.modules.radiology.maintenance.RadiologyMaintenanceTest.run(dataDir);
        com.medicore.modules.radiology.stock.RadiologyStockTest.run(dataDir);
        com.medicore.modules.radiology.incident.RadiologyIncidentTest.run(dataDir);
        com.medicore.modules.radiology.discharge.RadiologyDischargeTest.run(dataDir);
        com.medicore.modules.radiology.followup.RadiologyFollowUpTest.run(dataDir);
        com.medicore.modules.radiology.vitalsign.RadiologyVitalSignTest.run(dataDir);
        com.medicore.modules.radiology.dietplan.RadiologyDietPlanTest.run(dataDir);
        com.medicore.modules.radiology.training.RadiologyTrainingTest.run(dataDir);
        com.medicore.modules.radiology.feedback.RadiologyFeedbackTest.run(dataDir);
        com.medicore.modules.radiology.purchaseorder.RadiologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.radiology.claim.RadiologyClaimTest.run(dataDir);
    }
}
