package com.medicore.modules.hematology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Hematology department. */
public final class HematologyModule {
    private HematologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/hematology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Hematology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/hematology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/hematology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/hematology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/hematology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/hematology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/hematology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/hematology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/hematology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/hematology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/hematology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/hematology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/hematology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/hematology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/hematology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/hematology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/hematology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/hematology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/hematology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/hematology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/hematology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Hematology", html.append("</div>").toString()));
        });
        new com.medicore.modules.hematology.admission.HematologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.hematology.laborder.HematologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.hematology.prescription.HematologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.hematology.procedure.HematologyProcedureController(dataDir).register(router);
        new com.medicore.modules.hematology.referral.HematologyReferralController(dataDir).register(router);
        new com.medicore.modules.hematology.shift.HematologyShiftController(dataDir).register(router);
        new com.medicore.modules.hematology.equipment.HematologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.hematology.maintenance.HematologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.hematology.stock.HematologyStockController(dataDir).register(router);
        new com.medicore.modules.hematology.incident.HematologyIncidentController(dataDir).register(router);
        new com.medicore.modules.hematology.discharge.HematologyDischargeController(dataDir).register(router);
        new com.medicore.modules.hematology.followup.HematologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.hematology.vitalsign.HematologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.hematology.dietplan.HematologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.hematology.training.HematologyTrainingController(dataDir).register(router);
        new com.medicore.modules.hematology.feedback.HematologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.hematology.purchaseorder.HematologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.hematology.claim.HematologyClaimController(dataDir).register(router);
    }
}
