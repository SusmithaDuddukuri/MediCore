package com.medicore.modules.vascularsurgery;

import java.nio.file.Path;

public final class VascularSurgeryTests {
    private VascularSurgeryTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.vascularsurgery.admission.VascularSurgeryAdmissionTest.run(dataDir);
        com.medicore.modules.vascularsurgery.laborder.VascularSurgeryLabOrderTest.run(dataDir);
        com.medicore.modules.vascularsurgery.prescription.VascularSurgeryPrescriptionTest.run(dataDir);
        com.medicore.modules.vascularsurgery.procedure.VascularSurgeryProcedureTest.run(dataDir);
        com.medicore.modules.vascularsurgery.referral.VascularSurgeryReferralTest.run(dataDir);
        com.medicore.modules.vascularsurgery.shift.VascularSurgeryShiftTest.run(dataDir);
        com.medicore.modules.vascularsurgery.equipment.VascularSurgeryEquipmentTest.run(dataDir);
        com.medicore.modules.vascularsurgery.maintenance.VascularSurgeryMaintenanceTest.run(dataDir);
        com.medicore.modules.vascularsurgery.stock.VascularSurgeryStockTest.run(dataDir);
        com.medicore.modules.vascularsurgery.incident.VascularSurgeryIncidentTest.run(dataDir);
        com.medicore.modules.vascularsurgery.discharge.VascularSurgeryDischargeTest.run(dataDir);
        com.medicore.modules.vascularsurgery.followup.VascularSurgeryFollowUpTest.run(dataDir);
        com.medicore.modules.vascularsurgery.vitalsign.VascularSurgeryVitalSignTest.run(dataDir);
        com.medicore.modules.vascularsurgery.dietplan.VascularSurgeryDietPlanTest.run(dataDir);
        com.medicore.modules.vascularsurgery.training.VascularSurgeryTrainingTest.run(dataDir);
        com.medicore.modules.vascularsurgery.feedback.VascularSurgeryFeedbackTest.run(dataDir);
        com.medicore.modules.vascularsurgery.purchaseorder.VascularSurgeryPurchaseOrderTest.run(dataDir);
        com.medicore.modules.vascularsurgery.claim.VascularSurgeryClaimTest.run(dataDir);
    }
}
