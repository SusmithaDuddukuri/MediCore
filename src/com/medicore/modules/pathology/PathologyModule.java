package com.medicore.modules.pathology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Pathology department. */
public final class PathologyModule {
    private PathologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/pathology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Pathology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/pathology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/pathology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/pathology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/pathology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/pathology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/pathology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/pathology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/pathology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/pathology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/pathology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/pathology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/pathology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/pathology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/pathology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/pathology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/pathology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/pathology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/pathology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/pathology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/pathology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Pathology", html.append("</div>").toString()));
        });
        new com.medicore.modules.pathology.admission.PathologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.pathology.laborder.PathologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.pathology.prescription.PathologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.pathology.procedure.PathologyProcedureController(dataDir).register(router);
        new com.medicore.modules.pathology.referral.PathologyReferralController(dataDir).register(router);
        new com.medicore.modules.pathology.shift.PathologyShiftController(dataDir).register(router);
        new com.medicore.modules.pathology.equipment.PathologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.pathology.maintenance.PathologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.pathology.stock.PathologyStockController(dataDir).register(router);
        new com.medicore.modules.pathology.incident.PathologyIncidentController(dataDir).register(router);
        new com.medicore.modules.pathology.discharge.PathologyDischargeController(dataDir).register(router);
        new com.medicore.modules.pathology.followup.PathologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.pathology.vitalsign.PathologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.pathology.dietplan.PathologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.pathology.training.PathologyTrainingController(dataDir).register(router);
        new com.medicore.modules.pathology.feedback.PathologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.pathology.purchaseorder.PathologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.pathology.claim.PathologyClaimController(dataDir).register(router);
    }
}
