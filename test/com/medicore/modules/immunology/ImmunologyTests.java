package com.medicore.modules.immunology;

import java.nio.file.Path;

public final class ImmunologyTests {
    private ImmunologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.immunology.admission.ImmunologyAdmissionTest.run(dataDir);
        com.medicore.modules.immunology.laborder.ImmunologyLabOrderTest.run(dataDir);
        com.medicore.modules.immunology.prescription.ImmunologyPrescriptionTest.run(dataDir);
        com.medicore.modules.immunology.procedure.ImmunologyProcedureTest.run(dataDir);
        com.medicore.modules.immunology.referral.ImmunologyReferralTest.run(dataDir);
        com.medicore.modules.immunology.shift.ImmunologyShiftTest.run(dataDir);
        com.medicore.modules.immunology.equipment.ImmunologyEquipmentTest.run(dataDir);
        com.medicore.modules.immunology.maintenance.ImmunologyMaintenanceTest.run(dataDir);
        com.medicore.modules.immunology.stock.ImmunologyStockTest.run(dataDir);
        com.medicore.modules.immunology.incident.ImmunologyIncidentTest.run(dataDir);
        com.medicore.modules.immunology.discharge.ImmunologyDischargeTest.run(dataDir);
        com.medicore.modules.immunology.followup.ImmunologyFollowUpTest.run(dataDir);
        com.medicore.modules.immunology.vitalsign.ImmunologyVitalSignTest.run(dataDir);
        com.medicore.modules.immunology.dietplan.ImmunologyDietPlanTest.run(dataDir);
        com.medicore.modules.immunology.training.ImmunologyTrainingTest.run(dataDir);
        com.medicore.modules.immunology.feedback.ImmunologyFeedbackTest.run(dataDir);
        com.medicore.modules.immunology.purchaseorder.ImmunologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.immunology.claim.ImmunologyClaimTest.run(dataDir);
    }
}
