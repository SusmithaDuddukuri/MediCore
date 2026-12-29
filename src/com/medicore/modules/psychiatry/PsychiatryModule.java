package com.medicore.modules.psychiatry;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Psychiatry department. */
public final class PsychiatryModule {
    private PsychiatryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/psychiatry", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Psychiatry</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/psychiatry/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/psychiatry/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/psychiatry/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/psychiatry/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/psychiatry/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/psychiatry/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/psychiatry/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/psychiatry/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/psychiatry/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/psychiatry/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/psychiatry/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/psychiatry/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/psychiatry/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/psychiatry/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/psychiatry/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/psychiatry/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/psychiatry/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/psychiatry/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/psychiatry/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/psychiatry/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Psychiatry", html.append("</div>").toString()));
        });
        new com.medicore.modules.psychiatry.admission.PsychiatryAdmissionController(dataDir).register(router);
        new com.medicore.modules.psychiatry.laborder.PsychiatryLabOrderController(dataDir).register(router);
        new com.medicore.modules.psychiatry.prescription.PsychiatryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.psychiatry.procedure.PsychiatryProcedureController(dataDir).register(router);
        new com.medicore.modules.psychiatry.referral.PsychiatryReferralController(dataDir).register(router);
        new com.medicore.modules.psychiatry.shift.PsychiatryShiftController(dataDir).register(router);
        new com.medicore.modules.psychiatry.equipment.PsychiatryEquipmentController(dataDir).register(router);
        new com.medicore.modules.psychiatry.maintenance.PsychiatryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.psychiatry.stock.PsychiatryStockController(dataDir).register(router);
        new com.medicore.modules.psychiatry.incident.PsychiatryIncidentController(dataDir).register(router);
        new com.medicore.modules.psychiatry.discharge.PsychiatryDischargeController(dataDir).register(router);
        new com.medicore.modules.psychiatry.followup.PsychiatryFollowUpController(dataDir).register(router);
        new com.medicore.modules.psychiatry.vitalsign.PsychiatryVitalSignController(dataDir).register(router);
        new com.medicore.modules.psychiatry.dietplan.PsychiatryDietPlanController(dataDir).register(router);
        new com.medicore.modules.psychiatry.training.PsychiatryTrainingController(dataDir).register(router);
        new com.medicore.modules.psychiatry.feedback.PsychiatryFeedbackController(dataDir).register(router);
        new com.medicore.modules.psychiatry.purchaseorder.PsychiatryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.psychiatry.claim.PsychiatryClaimController(dataDir).register(router);
    }
}
