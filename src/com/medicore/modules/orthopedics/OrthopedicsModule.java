package com.medicore.modules.orthopedics;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Orthopedics department. */
public final class OrthopedicsModule {
    private OrthopedicsModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/orthopedics", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Orthopedics</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/orthopedics/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/orthopedics/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/orthopedics/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/orthopedics/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/orthopedics/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/orthopedics/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/orthopedics/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/orthopedics/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/orthopedics/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/orthopedics/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/orthopedics/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/orthopedics/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/orthopedics/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/orthopedics/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/orthopedics/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/orthopedics/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/orthopedics/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/orthopedics/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/orthopedics/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/orthopedics/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Orthopedics", html.append("</div>").toString()));
        });
        new com.medicore.modules.orthopedics.admission.OrthopedicsAdmissionController(dataDir).register(router);
        new com.medicore.modules.orthopedics.laborder.OrthopedicsLabOrderController(dataDir).register(router);
        new com.medicore.modules.orthopedics.prescription.OrthopedicsPrescriptionController(dataDir).register(router);
        new com.medicore.modules.orthopedics.procedure.OrthopedicsProcedureController(dataDir).register(router);
        new com.medicore.modules.orthopedics.referral.OrthopedicsReferralController(dataDir).register(router);
        new com.medicore.modules.orthopedics.shift.OrthopedicsShiftController(dataDir).register(router);
        new com.medicore.modules.orthopedics.equipment.OrthopedicsEquipmentController(dataDir).register(router);
        new com.medicore.modules.orthopedics.maintenance.OrthopedicsMaintenanceController(dataDir).register(router);
        new com.medicore.modules.orthopedics.stock.OrthopedicsStockController(dataDir).register(router);
        new com.medicore.modules.orthopedics.incident.OrthopedicsIncidentController(dataDir).register(router);
        new com.medicore.modules.orthopedics.discharge.OrthopedicsDischargeController(dataDir).register(router);
        new com.medicore.modules.orthopedics.followup.OrthopedicsFollowUpController(dataDir).register(router);
        new com.medicore.modules.orthopedics.vitalsign.OrthopedicsVitalSignController(dataDir).register(router);
        new com.medicore.modules.orthopedics.dietplan.OrthopedicsDietPlanController(dataDir).register(router);
        new com.medicore.modules.orthopedics.training.OrthopedicsTrainingController(dataDir).register(router);
        new com.medicore.modules.orthopedics.feedback.OrthopedicsFeedbackController(dataDir).register(router);
        new com.medicore.modules.orthopedics.purchaseorder.OrthopedicsPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.orthopedics.claim.OrthopedicsClaimController(dataDir).register(router);
    }
}
