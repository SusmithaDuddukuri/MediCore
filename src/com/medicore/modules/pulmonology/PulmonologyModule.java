package com.medicore.modules.pulmonology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Pulmonology department. */
public final class PulmonologyModule {
    private PulmonologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/pulmonology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Pulmonology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/pulmonology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/pulmonology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/pulmonology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/pulmonology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/pulmonology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/pulmonology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/pulmonology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/pulmonology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/pulmonology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/pulmonology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/pulmonology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/pulmonology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/pulmonology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/pulmonology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/pulmonology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/pulmonology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/pulmonology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/pulmonology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/pulmonology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/pulmonology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Pulmonology", html.append("</div>").toString()));
        });
        new com.medicore.modules.pulmonology.admission.PulmonologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.pulmonology.laborder.PulmonologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.pulmonology.prescription.PulmonologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.pulmonology.procedure.PulmonologyProcedureController(dataDir).register(router);
        new com.medicore.modules.pulmonology.referral.PulmonologyReferralController(dataDir).register(router);
        new com.medicore.modules.pulmonology.shift.PulmonologyShiftController(dataDir).register(router);
        new com.medicore.modules.pulmonology.equipment.PulmonologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.pulmonology.maintenance.PulmonologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.pulmonology.stock.PulmonologyStockController(dataDir).register(router);
        new com.medicore.modules.pulmonology.incident.PulmonologyIncidentController(dataDir).register(router);
        new com.medicore.modules.pulmonology.discharge.PulmonologyDischargeController(dataDir).register(router);
        new com.medicore.modules.pulmonology.followup.PulmonologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.pulmonology.vitalsign.PulmonologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.pulmonology.dietplan.PulmonologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.pulmonology.training.PulmonologyTrainingController(dataDir).register(router);
        new com.medicore.modules.pulmonology.feedback.PulmonologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.pulmonology.purchaseorder.PulmonologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.pulmonology.claim.PulmonologyClaimController(dataDir).register(router);
    }
}
