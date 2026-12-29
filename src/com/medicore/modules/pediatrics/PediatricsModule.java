package com.medicore.modules.pediatrics;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Pediatrics department. */
public final class PediatricsModule {
    private PediatricsModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/pediatrics", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Pediatrics</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/pediatrics/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/pediatrics/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/pediatrics/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/pediatrics/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/pediatrics/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/pediatrics/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/pediatrics/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/pediatrics/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/pediatrics/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/pediatrics/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/pediatrics/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/pediatrics/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/pediatrics/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/pediatrics/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/pediatrics/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/pediatrics/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/pediatrics/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/pediatrics/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/pediatrics/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/pediatrics/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Pediatrics", html.append("</div>").toString()));
        });
        new com.medicore.modules.pediatrics.admission.PediatricsAdmissionController(dataDir).register(router);
        new com.medicore.modules.pediatrics.laborder.PediatricsLabOrderController(dataDir).register(router);
        new com.medicore.modules.pediatrics.prescription.PediatricsPrescriptionController(dataDir).register(router);
        new com.medicore.modules.pediatrics.procedure.PediatricsProcedureController(dataDir).register(router);
        new com.medicore.modules.pediatrics.referral.PediatricsReferralController(dataDir).register(router);
        new com.medicore.modules.pediatrics.shift.PediatricsShiftController(dataDir).register(router);
        new com.medicore.modules.pediatrics.equipment.PediatricsEquipmentController(dataDir).register(router);
        new com.medicore.modules.pediatrics.maintenance.PediatricsMaintenanceController(dataDir).register(router);
        new com.medicore.modules.pediatrics.stock.PediatricsStockController(dataDir).register(router);
        new com.medicore.modules.pediatrics.incident.PediatricsIncidentController(dataDir).register(router);
        new com.medicore.modules.pediatrics.discharge.PediatricsDischargeController(dataDir).register(router);
        new com.medicore.modules.pediatrics.followup.PediatricsFollowUpController(dataDir).register(router);
        new com.medicore.modules.pediatrics.vitalsign.PediatricsVitalSignController(dataDir).register(router);
        new com.medicore.modules.pediatrics.dietplan.PediatricsDietPlanController(dataDir).register(router);
        new com.medicore.modules.pediatrics.training.PediatricsTrainingController(dataDir).register(router);
        new com.medicore.modules.pediatrics.feedback.PediatricsFeedbackController(dataDir).register(router);
        new com.medicore.modules.pediatrics.purchaseorder.PediatricsPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.pediatrics.claim.PediatricsClaimController(dataDir).register(router);
    }
}
