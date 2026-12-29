package com.medicore.modules.palliativecare;

import java.nio.file.Path;

public final class PalliativeCareTests {
    private PalliativeCareTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.palliativecare.admission.PalliativeCareAdmissionTest.run(dataDir);
        com.medicore.modules.palliativecare.laborder.PalliativeCareLabOrderTest.run(dataDir);
        com.medicore.modules.palliativecare.prescription.PalliativeCarePrescriptionTest.run(dataDir);
        com.medicore.modules.palliativecare.procedure.PalliativeCareProcedureTest.run(dataDir);
        com.medicore.modules.palliativecare.referral.PalliativeCareReferralTest.run(dataDir);
        com.medicore.modules.palliativecare.shift.PalliativeCareShiftTest.run(dataDir);
        com.medicore.modules.palliativecare.equipment.PalliativeCareEquipmentTest.run(dataDir);
        com.medicore.modules.palliativecare.maintenance.PalliativeCareMaintenanceTest.run(dataDir);
        com.medicore.modules.palliativecare.stock.PalliativeCareStockTest.run(dataDir);
        com.medicore.modules.palliativecare.incident.PalliativeCareIncidentTest.run(dataDir);
        com.medicore.modules.palliativecare.discharge.PalliativeCareDischargeTest.run(dataDir);
        com.medicore.modules.palliativecare.followup.PalliativeCareFollowUpTest.run(dataDir);
        com.medicore.modules.palliativecare.vitalsign.PalliativeCareVitalSignTest.run(dataDir);
        com.medicore.modules.palliativecare.dietplan.PalliativeCareDietPlanTest.run(dataDir);
        com.medicore.modules.palliativecare.training.PalliativeCareTrainingTest.run(dataDir);
        com.medicore.modules.palliativecare.feedback.PalliativeCareFeedbackTest.run(dataDir);
        com.medicore.modules.palliativecare.purchaseorder.PalliativeCarePurchaseOrderTest.run(dataDir);
        com.medicore.modules.palliativecare.claim.PalliativeCareClaimTest.run(dataDir);
    }
}
