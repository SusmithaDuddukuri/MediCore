package com.medicore.modules.nephrology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Nephrology department. */
public final class NephrologyModule {
    private NephrologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/nephrology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Nephrology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/nephrology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/nephrology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/nephrology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/nephrology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/nephrology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/nephrology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/nephrology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/nephrology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/nephrology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/nephrology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/nephrology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/nephrology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/nephrology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/nephrology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/nephrology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/nephrology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/nephrology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/nephrology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/nephrology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/nephrology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Nephrology", html.append("</div>").toString()));
        });
        new com.medicore.modules.nephrology.admission.NephrologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.nephrology.laborder.NephrologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.nephrology.prescription.NephrologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.nephrology.procedure.NephrologyProcedureController(dataDir).register(router);
        new com.medicore.modules.nephrology.referral.NephrologyReferralController(dataDir).register(router);
        new com.medicore.modules.nephrology.shift.NephrologyShiftController(dataDir).register(router);
        new com.medicore.modules.nephrology.equipment.NephrologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.nephrology.maintenance.NephrologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.nephrology.stock.NephrologyStockController(dataDir).register(router);
        new com.medicore.modules.nephrology.incident.NephrologyIncidentController(dataDir).register(router);
        new com.medicore.modules.nephrology.discharge.NephrologyDischargeController(dataDir).register(router);
        new com.medicore.modules.nephrology.followup.NephrologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.nephrology.vitalsign.NephrologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.nephrology.dietplan.NephrologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.nephrology.training.NephrologyTrainingController(dataDir).register(router);
        new com.medicore.modules.nephrology.feedback.NephrologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.nephrology.purchaseorder.NephrologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.nephrology.claim.NephrologyClaimController(dataDir).register(router);
    }
}
