package com.medicore.modules.ophthalmology;

import java.nio.file.Path;

public final class OphthalmologyTests {
    private OphthalmologyTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.ophthalmology.admission.OphthalmologyAdmissionTest.run(dataDir);
        com.medicore.modules.ophthalmology.laborder.OphthalmologyLabOrderTest.run(dataDir);
        com.medicore.modules.ophthalmology.prescription.OphthalmologyPrescriptionTest.run(dataDir);
        com.medicore.modules.ophthalmology.procedure.OphthalmologyProcedureTest.run(dataDir);
        com.medicore.modules.ophthalmology.referral.OphthalmologyReferralTest.run(dataDir);
        com.medicore.modules.ophthalmology.shift.OphthalmologyShiftTest.run(dataDir);
        com.medicore.modules.ophthalmology.equipment.OphthalmologyEquipmentTest.run(dataDir);
        com.medicore.modules.ophthalmology.maintenance.OphthalmologyMaintenanceTest.run(dataDir);
        com.medicore.modules.ophthalmology.stock.OphthalmologyStockTest.run(dataDir);
        com.medicore.modules.ophthalmology.incident.OphthalmologyIncidentTest.run(dataDir);
        com.medicore.modules.ophthalmology.discharge.OphthalmologyDischargeTest.run(dataDir);
        com.medicore.modules.ophthalmology.followup.OphthalmologyFollowUpTest.run(dataDir);
        com.medicore.modules.ophthalmology.vitalsign.OphthalmologyVitalSignTest.run(dataDir);
        com.medicore.modules.ophthalmology.dietplan.OphthalmologyDietPlanTest.run(dataDir);
        com.medicore.modules.ophthalmology.training.OphthalmologyTrainingTest.run(dataDir);
        com.medicore.modules.ophthalmology.feedback.OphthalmologyFeedbackTest.run(dataDir);
        com.medicore.modules.ophthalmology.purchaseorder.OphthalmologyPurchaseOrderTest.run(dataDir);
        com.medicore.modules.ophthalmology.claim.OphthalmologyClaimTest.run(dataDir);
    }
}
