package com.medicore.modules.sportsmedicine;

import java.nio.file.Path;

public final class SportsMedicineTests {
    private SportsMedicineTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.sportsmedicine.admission.SportsMedicineAdmissionTest.run(dataDir);
        com.medicore.modules.sportsmedicine.laborder.SportsMedicineLabOrderTest.run(dataDir);
        com.medicore.modules.sportsmedicine.prescription.SportsMedicinePrescriptionTest.run(dataDir);
        com.medicore.modules.sportsmedicine.procedure.SportsMedicineProcedureTest.run(dataDir);
        com.medicore.modules.sportsmedicine.referral.SportsMedicineReferralTest.run(dataDir);
        com.medicore.modules.sportsmedicine.shift.SportsMedicineShiftTest.run(dataDir);
        com.medicore.modules.sportsmedicine.equipment.SportsMedicineEquipmentTest.run(dataDir);
        com.medicore.modules.sportsmedicine.maintenance.SportsMedicineMaintenanceTest.run(dataDir);
        com.medicore.modules.sportsmedicine.stock.SportsMedicineStockTest.run(dataDir);
        com.medicore.modules.sportsmedicine.incident.SportsMedicineIncidentTest.run(dataDir);
        com.medicore.modules.sportsmedicine.discharge.SportsMedicineDischargeTest.run(dataDir);
        com.medicore.modules.sportsmedicine.followup.SportsMedicineFollowUpTest.run(dataDir);
        com.medicore.modules.sportsmedicine.vitalsign.SportsMedicineVitalSignTest.run(dataDir);
        com.medicore.modules.sportsmedicine.dietplan.SportsMedicineDietPlanTest.run(dataDir);
        com.medicore.modules.sportsmedicine.training.SportsMedicineTrainingTest.run(dataDir);
        com.medicore.modules.sportsmedicine.feedback.SportsMedicineFeedbackTest.run(dataDir);
        com.medicore.modules.sportsmedicine.purchaseorder.SportsMedicinePurchaseOrderTest.run(dataDir);
        com.medicore.modules.sportsmedicine.claim.SportsMedicineClaimTest.run(dataDir);
    }
}
