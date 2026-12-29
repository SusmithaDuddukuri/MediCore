package com.medicore.modules.cardiology;

import java.nio.file.Path;

public final class CardiologyTests {
    private CardiologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.cardiology.admission.CardiologyAdmissionTest.run(dataDir);
        com.medicore.modules.cardiology.laborder.CardiologyLabOrderTest.run(dataDir);
        com.medicore.modules.cardiology.prescription.CardiologyPrescriptionTest.run(dataDir);
        com.medicore.modules.cardiology.procedure.CardiologyProcedureTest.run(dataDir);
        com.medicore.modules.cardiology.referral.CardiologyReferralTest.run(dataDir);
        com.medicore.modules.cardiology.shift.CardiologyShiftTest.run(dataDir);
        com.medicore.modules.cardiology.equipment.CardiologyEquipmentTest.run(dataDir);
        com.medicore.modules.cardiology.maintenance.CardiologyMaintenanceTest.run(dataDir);
        com.medicore.modules.cardiology.stock.CardiologyStockTest.run(dataDir);
        com.medicore.modules.cardiology.incident.CardiologyIncidentTest.run(dataDir);
        com.medicore.modules.cardiology.discharge.CardiologyDischargeTest.run(dataDir);
        com.medicore.modules.cardiology.followup.CardiologyFollowUpTest.run(dataDir);
        com.medicore.modules.cardiology.vitalsign.CardiologyVitalSignTest.run(dataDir);
        com.medicore.modules.cardiology.dietplan.CardiologyDietPlanTest.run(dataDir);
        com.medicore.modules.cardiology.training.CardiologyTrainingTest.run(dataDir);
        com.medicore.modules.cardiology.feedback.CardiologyFeedbackTest.run(dataDir);
        com.medicore.modules.cardiology.purchaseorder.CardiologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.cardiology.claim.CardiologyClaimTest.run(dataDir);
    }
}
