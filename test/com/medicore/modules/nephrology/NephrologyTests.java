package com.medicore.modules.nephrology;

import java.nio.file.Path;

public final class NephrologyTests {
    private NephrologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.nephrology.admission.NephrologyAdmissionTest.run(dataDir);
        com.medicore.modules.nephrology.laborder.NephrologyLabOrderTest.run(dataDir);
        com.medicore.modules.nephrology.prescription.NephrologyPrescriptionTest.run(dataDir);
        com.medicore.modules.nephrology.procedure.NephrologyProcedureTest.run(dataDir);
        com.medicore.modules.nephrology.referral.NephrologyReferralTest.run(dataDir);
        com.medicore.modules.nephrology.shift.NephrologyShiftTest.run(dataDir);
        com.medicore.modules.nephrology.equipment.NephrologyEquipmentTest.run(dataDir);
        com.medicore.modules.nephrology.maintenance.NephrologyMaintenanceTest.run(dataDir);
        com.medicore.modules.nephrology.stock.NephrologyStockTest.run(dataDir);
        com.medicore.modules.nephrology.incident.NephrologyIncidentTest.run(dataDir);
        com.medicore.modules.nephrology.discharge.NephrologyDischargeTest.run(dataDir);
        com.medicore.modules.nephrology.followup.NephrologyFollowUpTest.run(dataDir);
        com.medicore.modules.nephrology.vitalsign.NephrologyVitalSignTest.run(dataDir);
        com.medicore.modules.nephrology.dietplan.NephrologyDietPlanTest.run(dataDir);
        com.medicore.modules.nephrology.training.NephrologyTrainingTest.run(dataDir);
        com.medicore.modules.nephrology.feedback.NephrologyFeedbackTest.run(dataDir);
        com.medicore.modules.nephrology.purchaseorder.NephrologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.nephrology.claim.NephrologyClaimTest.run(dataDir);
    }
}
