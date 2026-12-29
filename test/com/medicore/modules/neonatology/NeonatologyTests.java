package com.medicore.modules.neonatology;

import java.nio.file.Path;

public final class NeonatologyTests {
    private NeonatologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.neonatology.admission.NeonatologyAdmissionTest.run(dataDir);
        com.medicore.modules.neonatology.laborder.NeonatologyLabOrderTest.run(dataDir);
        com.medicore.modules.neonatology.prescription.NeonatologyPrescriptionTest.run(dataDir);
        com.medicore.modules.neonatology.procedure.NeonatologyProcedureTest.run(dataDir);
        com.medicore.modules.neonatology.referral.NeonatologyReferralTest.run(dataDir);
        com.medicore.modules.neonatology.shift.NeonatologyShiftTest.run(dataDir);
        com.medicore.modules.neonatology.equipment.NeonatologyEquipmentTest.run(dataDir);
        com.medicore.modules.neonatology.maintenance.NeonatologyMaintenanceTest.run(dataDir);
        com.medicore.modules.neonatology.stock.NeonatologyStockTest.run(dataDir);
        com.medicore.modules.neonatology.incident.NeonatologyIncidentTest.run(dataDir);
        com.medicore.modules.neonatology.discharge.NeonatologyDischargeTest.run(dataDir);
        com.medicore.modules.neonatology.followup.NeonatologyFollowUpTest.run(dataDir);
        com.medicore.modules.neonatology.vitalsign.NeonatologyVitalSignTest.run(dataDir);
        com.medicore.modules.neonatology.dietplan.NeonatologyDietPlanTest.run(dataDir);
        com.medicore.modules.neonatology.training.NeonatologyTrainingTest.run(dataDir);
        com.medicore.modules.neonatology.feedback.NeonatologyFeedbackTest.run(dataDir);
        com.medicore.modules.neonatology.purchaseorder.NeonatologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.neonatology.claim.NeonatologyClaimTest.run(dataDir);
    }
}
