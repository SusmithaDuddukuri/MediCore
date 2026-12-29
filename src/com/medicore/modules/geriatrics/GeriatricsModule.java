package com.medicore.modules.geriatrics;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Geriatrics department. */
public final class GeriatricsModule {
    private GeriatricsModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/geriatrics", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Geriatrics</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/geriatrics/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/geriatrics/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/geriatrics/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/geriatrics/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/geriatrics/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/geriatrics/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/geriatrics/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/geriatrics/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/geriatrics/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/geriatrics/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/geriatrics/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/geriatrics/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/geriatrics/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/geriatrics/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/geriatrics/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/geriatrics/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/geriatrics/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/geriatrics/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/geriatrics/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/geriatrics/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Geriatrics", html.append("</div>").toString()));
        });
        new com.medicore.modules.geriatrics.admission.GeriatricsAdmissionController(dataDir).register(router);
        new com.medicore.modules.geriatrics.laborder.GeriatricsLabOrderController(dataDir).register(router);
        new com.medicore.modules.geriatrics.prescription.GeriatricsPrescriptionController(dataDir).register(router);
        new com.medicore.modules.geriatrics.procedure.GeriatricsProcedureController(dataDir).register(router);
        new com.medicore.modules.geriatrics.referral.GeriatricsReferralController(dataDir).register(router);
        new com.medicore.modules.geriatrics.shift.GeriatricsShiftController(dataDir).register(router);
        new com.medicore.modules.geriatrics.equipment.GeriatricsEquipmentController(dataDir).register(router);
        new com.medicore.modules.geriatrics.maintenance.GeriatricsMaintenanceController(dataDir).register(router);
        new com.medicore.modules.geriatrics.stock.GeriatricsStockController(dataDir).register(router);
        new com.medicore.modules.geriatrics.incident.GeriatricsIncidentController(dataDir).register(router);
        new com.medicore.modules.geriatrics.discharge.GeriatricsDischargeController(dataDir).register(router);
        new com.medicore.modules.geriatrics.followup.GeriatricsFollowUpController(dataDir).register(router);
        new com.medicore.modules.geriatrics.vitalsign.GeriatricsVitalSignController(dataDir).register(router);
        new com.medicore.modules.geriatrics.dietplan.GeriatricsDietPlanController(dataDir).register(router);
        new com.medicore.modules.geriatrics.training.GeriatricsTrainingController(dataDir).register(router);
        new com.medicore.modules.geriatrics.feedback.GeriatricsFeedbackController(dataDir).register(router);
        new com.medicore.modules.geriatrics.purchaseorder.GeriatricsPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.geriatrics.claim.GeriatricsClaimController(dataDir).register(router);
    }
}
