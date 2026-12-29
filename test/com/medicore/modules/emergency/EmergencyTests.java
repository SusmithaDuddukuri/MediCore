package com.medicore.modules.emergency;

import java.nio.file.Path;

public final class EmergencyTests {
    private EmergencyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.emergency.admission.EmergencyAdmissionTest.run(dataDir);
        com.medicore.modules.emergency.laborder.EmergencyLabOrderTest.run(dataDir);
        com.medicore.modules.emergency.prescription.EmergencyPrescriptionTest.run(dataDir);
        com.medicore.modules.emergency.procedure.EmergencyProcedureTest.run(dataDir);
        com.medicore.modules.emergency.referral.EmergencyReferralTest.run(dataDir);
        com.medicore.modules.emergency.shift.EmergencyShiftTest.run(dataDir);
        com.medicore.modules.emergency.equipment.EmergencyEquipmentTest.run(dataDir);
        com.medicore.modules.emergency.maintenance.EmergencyMaintenanceTest.run(dataDir);
        com.medicore.modules.emergency.stock.EmergencyStockTest.run(dataDir);
        com.medicore.modules.emergency.incident.EmergencyIncidentTest.run(dataDir);
        com.medicore.modules.emergency.discharge.EmergencyDischargeTest.run(dataDir);
        com.medicore.modules.emergency.followup.EmergencyFollowUpTest.run(dataDir);
        com.medicore.modules.emergency.vitalsign.EmergencyVitalSignTest.run(dataDir);
        com.medicore.modules.emergency.dietplan.EmergencyDietPlanTest.run(dataDir);
        com.medicore.modules.emergency.training.EmergencyTrainingTest.run(dataDir);
        com.medicore.modules.emergency.feedback.EmergencyFeedbackTest.run(dataDir);
        com.medicore.modules.emergency.purchaseorder.EmergencyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.emergency.claim.EmergencyClaimTest.run(dataDir);
    }
}
