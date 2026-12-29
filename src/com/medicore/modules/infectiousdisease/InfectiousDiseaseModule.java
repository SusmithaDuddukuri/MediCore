package com.medicore.modules.infectiousdisease;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Infectious Disease department. */
public final class InfectiousDiseaseModule {
    private InfectiousDiseaseModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/infectious-disease", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Infectious Disease</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/infectious-disease/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/infectious-disease/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/infectious-disease/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/infectious-disease/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/infectious-disease/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/infectious-disease/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/infectious-disease/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/infectious-disease/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/infectious-disease/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/infectious-disease/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/infectious-disease/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/infectious-disease/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/infectious-disease/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/infectious-disease/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/infectious-disease/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/infectious-disease/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/infectious-disease/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/infectious-disease/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/infectious-disease/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/infectious-disease/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Infectious Disease", html.append("</div>").toString()));
        });
        new com.medicore.modules.infectiousdisease.admission.InfectiousDiseaseAdmissionController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.laborder.InfectiousDiseaseLabOrderController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.prescription.InfectiousDiseasePrescriptionController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.procedure.InfectiousDiseaseProcedureController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.referral.InfectiousDiseaseReferralController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.shift.InfectiousDiseaseShiftController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.equipment.InfectiousDiseaseEquipmentController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.maintenance.InfectiousDiseaseMaintenanceController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.stock.InfectiousDiseaseStockController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.incident.InfectiousDiseaseIncidentController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.discharge.InfectiousDiseaseDischargeController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.followup.InfectiousDiseaseFollowUpController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.vitalsign.InfectiousDiseaseVitalSignController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.dietplan.InfectiousDiseaseDietPlanController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.training.InfectiousDiseaseTrainingController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.feedback.InfectiousDiseaseFeedbackController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.purchaseorder.InfectiousDiseasePurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.infectiousdisease.claim.InfectiousDiseaseClaimController(dataDir).register(router);
    }
}
