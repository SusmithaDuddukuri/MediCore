package com.medicore.modules.gastroenterology;

import java.nio.file.Path;

public final class GastroenterologyTests {
    private GastroenterologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.gastroenterology.admission.GastroenterologyAdmissionTest.run(dataDir);
        com.medicore.modules.gastroenterology.laborder.GastroenterologyLabOrderTest.run(dataDir);
        com.medicore.modules.gastroenterology.prescription.GastroenterologyPrescriptionTest.run(dataDir);
        com.medicore.modules.gastroenterology.procedure.GastroenterologyProcedureTest.run(dataDir);
        com.medicore.modules.gastroenterology.referral.GastroenterologyReferralTest.run(dataDir);
        com.medicore.modules.gastroenterology.shift.GastroenterologyShiftTest.run(dataDir);
        com.medicore.modules.gastroenterology.equipment.GastroenterologyEquipmentTest.run(dataDir);
        com.medicore.modules.gastroenterology.maintenance.GastroenterologyMaintenanceTest.run(dataDir);
        com.medicore.modules.gastroenterology.stock.GastroenterologyStockTest.run(dataDir);
        com.medicore.modules.gastroenterology.incident.GastroenterologyIncidentTest.run(dataDir);
        com.medicore.modules.gastroenterology.discharge.GastroenterologyDischargeTest.run(dataDir);
        com.medicore.modules.gastroenterology.followup.GastroenterologyFollowUpTest.run(dataDir);
        com.medicore.modules.gastroenterology.vitalsign.GastroenterologyVitalSignTest.run(dataDir);
        com.medicore.modules.gastroenterology.dietplan.GastroenterologyDietPlanTest.run(dataDir);
        com.medicore.modules.gastroenterology.training.GastroenterologyTrainingTest.run(dataDir);
        com.medicore.modules.gastroenterology.feedback.GastroenterologyFeedbackTest.run(dataDir);
        com.medicore.modules.gastroenterology.purchaseorder.GastroenterologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.gastroenterology.claim.GastroenterologyClaimTest.run(dataDir);
    }
}
