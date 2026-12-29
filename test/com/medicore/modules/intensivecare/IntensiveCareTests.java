package com.medicore.modules.intensivecare;

import java.nio.file.Path;

public final class IntensiveCareTests {
    private IntensiveCareTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.intensivecare.admission.IntensiveCareAdmissionTest.run(dataDir);
        com.medicore.modules.intensivecare.laborder.IntensiveCareLabOrderTest.run(dataDir);
        com.medicore.modules.intensivecare.prescription.IntensiveCarePrescriptionTest.run(dataDir);
        com.medicore.modules.intensivecare.procedure.IntensiveCareProcedureTest.run(dataDir);
        com.medicore.modules.intensivecare.referral.IntensiveCareReferralTest.run(dataDir);
        com.medicore.modules.intensivecare.shift.IntensiveCareShiftTest.run(dataDir);
        com.medicore.modules.intensivecare.equipment.IntensiveCareEquipmentTest.run(dataDir);
        com.medicore.modules.intensivecare.maintenance.IntensiveCareMaintenanceTest.run(dataDir);
        com.medicore.modules.intensivecare.stock.IntensiveCareStockTest.run(dataDir);
        com.medicore.modules.intensivecare.incident.IntensiveCareIncidentTest.run(dataDir);
        com.medicore.modules.intensivecare.discharge.IntensiveCareDischargeTest.run(dataDir);
        com.medicore.modules.intensivecare.followup.IntensiveCareFollowUpTest.run(dataDir);
        com.medicore.modules.intensivecare.vitalsign.IntensiveCareVitalSignTest.run(dataDir);
        com.medicore.modules.intensivecare.dietplan.IntensiveCareDietPlanTest.run(dataDir);
        com.medicore.modules.intensivecare.training.IntensiveCareTrainingTest.run(dataDir);
        com.medicore.modules.intensivecare.feedback.IntensiveCareFeedbackTest.run(dataDir);
        com.medicore.modules.intensivecare.purchaseorder.IntensiveCarePurchaseOrderTest.run(dataDir);
        com.medicore.modules.intensivecare.claim.IntensiveCareClaimTest.run(dataDir);
    }
}
