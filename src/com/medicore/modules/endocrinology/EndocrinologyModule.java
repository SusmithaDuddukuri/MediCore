package com.medicore.modules.endocrinology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Endocrinology department. */
public final class EndocrinologyModule {
    private EndocrinologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/endocrinology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Endocrinology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/endocrinology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/endocrinology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/endocrinology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/endocrinology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/endocrinology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/endocrinology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/endocrinology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/endocrinology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/endocrinology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/endocrinology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/endocrinology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/endocrinology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/endocrinology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/endocrinology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/endocrinology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/endocrinology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/endocrinology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/endocrinology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/endocrinology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/endocrinology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Endocrinology", html.append("</div>").toString()));
        });
        new com.medicore.modules.endocrinology.admission.EndocrinologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.endocrinology.laborder.EndocrinologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.endocrinology.prescription.EndocrinologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.endocrinology.procedure.EndocrinologyProcedureController(dataDir).register(router);
        new com.medicore.modules.endocrinology.referral.EndocrinologyReferralController(dataDir).register(router);
        new com.medicore.modules.endocrinology.shift.EndocrinologyShiftController(dataDir).register(router);
        new com.medicore.modules.endocrinology.equipment.EndocrinologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.endocrinology.maintenance.EndocrinologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.endocrinology.stock.EndocrinologyStockController(dataDir).register(router);
        new com.medicore.modules.endocrinology.incident.EndocrinologyIncidentController(dataDir).register(router);
        new com.medicore.modules.endocrinology.discharge.EndocrinologyDischargeController(dataDir).register(router);
        new com.medicore.modules.endocrinology.followup.EndocrinologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.endocrinology.vitalsign.EndocrinologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.endocrinology.dietplan.EndocrinologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.endocrinology.training.EndocrinologyTrainingController(dataDir).register(router);
        new com.medicore.modules.endocrinology.feedback.EndocrinologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.endocrinology.purchaseorder.EndocrinologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.endocrinology.claim.EndocrinologyClaimController(dataDir).register(router);
    }
}
