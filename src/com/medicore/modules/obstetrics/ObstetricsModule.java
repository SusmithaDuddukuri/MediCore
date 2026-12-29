package com.medicore.modules.obstetrics;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Obstetrics department. */
public final class ObstetricsModule {
    private ObstetricsModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/obstetrics", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Obstetrics</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/obstetrics/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/obstetrics/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/obstetrics/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/obstetrics/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/obstetrics/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/obstetrics/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/obstetrics/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/obstetrics/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/obstetrics/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/obstetrics/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/obstetrics/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/obstetrics/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/obstetrics/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/obstetrics/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/obstetrics/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/obstetrics/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/obstetrics/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/obstetrics/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/obstetrics/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/obstetrics/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Obstetrics", html.append("</div>").toString()));
        });
        new com.medicore.modules.obstetrics.admission.ObstetricsAdmissionController(dataDir).register(router);
        new com.medicore.modules.obstetrics.laborder.ObstetricsLabOrderController(dataDir).register(router);
        new com.medicore.modules.obstetrics.prescription.ObstetricsPrescriptionController(dataDir).register(router);
        new com.medicore.modules.obstetrics.procedure.ObstetricsProcedureController(dataDir).register(router);
        new com.medicore.modules.obstetrics.referral.ObstetricsReferralController(dataDir).register(router);
        new com.medicore.modules.obstetrics.shift.ObstetricsShiftController(dataDir).register(router);
        new com.medicore.modules.obstetrics.equipment.ObstetricsEquipmentController(dataDir).register(router);
        new com.medicore.modules.obstetrics.maintenance.ObstetricsMaintenanceController(dataDir).register(router);
        new com.medicore.modules.obstetrics.stock.ObstetricsStockController(dataDir).register(router);
        new com.medicore.modules.obstetrics.incident.ObstetricsIncidentController(dataDir).register(router);
        new com.medicore.modules.obstetrics.discharge.ObstetricsDischargeController(dataDir).register(router);
        new com.medicore.modules.obstetrics.followup.ObstetricsFollowUpController(dataDir).register(router);
        new com.medicore.modules.obstetrics.vitalsign.ObstetricsVitalSignController(dataDir).register(router);
        new com.medicore.modules.obstetrics.dietplan.ObstetricsDietPlanController(dataDir).register(router);
        new com.medicore.modules.obstetrics.training.ObstetricsTrainingController(dataDir).register(router);
        new com.medicore.modules.obstetrics.feedback.ObstetricsFeedbackController(dataDir).register(router);
        new com.medicore.modules.obstetrics.purchaseorder.ObstetricsPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.obstetrics.claim.ObstetricsClaimController(dataDir).register(router);
    }
}
