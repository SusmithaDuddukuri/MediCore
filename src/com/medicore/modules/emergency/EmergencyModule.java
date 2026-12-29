package com.medicore.modules.emergency;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Emergency department. */
public final class EmergencyModule {
    private EmergencyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/emergency", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Emergency</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/emergency/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/emergency/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/emergency/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/emergency/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/emergency/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/emergency/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/emergency/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/emergency/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/emergency/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/emergency/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/emergency/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/emergency/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/emergency/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/emergency/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/emergency/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/emergency/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/emergency/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/emergency/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/emergency/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/emergency/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Emergency", html.append("</div>").toString()));
        });
        new com.medicore.modules.emergency.admission.EmergencyAdmissionController(dataDir).register(router);
        new com.medicore.modules.emergency.laborder.EmergencyLabOrderController(dataDir).register(router);
        new com.medicore.modules.emergency.prescription.EmergencyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.emergency.procedure.EmergencyProcedureController(dataDir).register(router);
        new com.medicore.modules.emergency.referral.EmergencyReferralController(dataDir).register(router);
        new com.medicore.modules.emergency.shift.EmergencyShiftController(dataDir).register(router);
        new com.medicore.modules.emergency.equipment.EmergencyEquipmentController(dataDir).register(router);
        new com.medicore.modules.emergency.maintenance.EmergencyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.emergency.stock.EmergencyStockController(dataDir).register(router);
        new com.medicore.modules.emergency.incident.EmergencyIncidentController(dataDir).register(router);
        new com.medicore.modules.emergency.discharge.EmergencyDischargeController(dataDir).register(router);
        new com.medicore.modules.emergency.followup.EmergencyFollowUpController(dataDir).register(router);
        new com.medicore.modules.emergency.vitalsign.EmergencyVitalSignController(dataDir).register(router);
        new com.medicore.modules.emergency.dietplan.EmergencyDietPlanController(dataDir).register(router);
        new com.medicore.modules.emergency.training.EmergencyTrainingController(dataDir).register(router);
        new com.medicore.modules.emergency.feedback.EmergencyFeedbackController(dataDir).register(router);
        new com.medicore.modules.emergency.purchaseorder.EmergencyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.emergency.claim.EmergencyClaimController(dataDir).register(router);
    }
}
