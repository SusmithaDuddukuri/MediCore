package com.medicore.modules.infectiousdisease;

import java.nio.file.Path;

public final class InfectiousDiseaseTests {
    private InfectiousDiseaseTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.infectiousdisease.admission.InfectiousDiseaseAdmissionTest.run(dataDir);
        com.medicore.modules.infectiousdisease.laborder.InfectiousDiseaseLabOrderTest.run(dataDir);
        com.medicore.modules.infectiousdisease.prescription.InfectiousDiseasePrescriptionTest.run(dataDir);
        com.medicore.modules.infectiousdisease.procedure.InfectiousDiseaseProcedureTest.run(dataDir);
        com.medicore.modules.infectiousdisease.referral.InfectiousDiseaseReferralTest.run(dataDir);
        com.medicore.modules.infectiousdisease.shift.InfectiousDiseaseShiftTest.run(dataDir);
        com.medicore.modules.infectiousdisease.equipment.InfectiousDiseaseEquipmentTest.run(dataDir);
        com.medicore.modules.infectiousdisease.maintenance.InfectiousDiseaseMaintenanceTest.run(dataDir);
        com.medicore.modules.infectiousdisease.stock.InfectiousDiseaseStockTest.run(dataDir);
        com.medicore.modules.infectiousdisease.incident.InfectiousDiseaseIncidentTest.run(dataDir);
        com.medicore.modules.infectiousdisease.discharge.InfectiousDiseaseDischargeTest.run(dataDir);
        com.medicore.modules.infectiousdisease.followup.InfectiousDiseaseFollowUpTest.run(dataDir);
        com.medicore.modules.infectiousdisease.vitalsign.InfectiousDiseaseVitalSignTest.run(dataDir);
        com.medicore.modules.infectiousdisease.dietplan.InfectiousDiseaseDietPlanTest.run(dataDir);
        com.medicore.modules.infectiousdisease.training.InfectiousDiseaseTrainingTest.run(dataDir);
        com.medicore.modules.infectiousdisease.feedback.InfectiousDiseaseFeedbackTest.run(dataDir);
        com.medicore.modules.infectiousdisease.purchaseorder.InfectiousDiseasePurchaseOrderTest.run(dataDir);
        com.medicore.modules.infectiousdisease.claim.InfectiousDiseaseClaimTest.run(dataDir);
    }
}
