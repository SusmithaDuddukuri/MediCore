package com.medicore.modules.urology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Urology department. */
public final class UrologyModule {
    private UrologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/urology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Urology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/urology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/urology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/urology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/urology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/urology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/urology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/urology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/urology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/urology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/urology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/urology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/urology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/urology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/urology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/urology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/urology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/urology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/urology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/urology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/urology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Urology", html.append("</div>").toString()));
        });
        new com.medicore.modules.urology.admission.UrologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.urology.laborder.UrologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.urology.prescription.UrologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.urology.procedure.UrologyProcedureController(dataDir).register(router);
        new com.medicore.modules.urology.referral.UrologyReferralController(dataDir).register(router);
        new com.medicore.modules.urology.shift.UrologyShiftController(dataDir).register(router);
        new com.medicore.modules.urology.equipment.UrologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.urology.maintenance.UrologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.urology.stock.UrologyStockController(dataDir).register(router);
        new com.medicore.modules.urology.incident.UrologyIncidentController(dataDir).register(router);
        new com.medicore.modules.urology.discharge.UrologyDischargeController(dataDir).register(router);
        new com.medicore.modules.urology.followup.UrologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.urology.vitalsign.UrologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.urology.dietplan.UrologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.urology.training.UrologyTrainingController(dataDir).register(router);
        new com.medicore.modules.urology.feedback.UrologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.urology.purchaseorder.UrologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.urology.claim.UrologyClaimController(dataDir).register(router);
    }
}
