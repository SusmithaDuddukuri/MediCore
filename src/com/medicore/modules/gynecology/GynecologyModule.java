package com.medicore.modules.gynecology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Gynecology department. */
public final class GynecologyModule {
    private GynecologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/gynecology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Gynecology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/gynecology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/gynecology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/gynecology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/gynecology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/gynecology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/gynecology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/gynecology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/gynecology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/gynecology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/gynecology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/gynecology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/gynecology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/gynecology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/gynecology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/gynecology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/gynecology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/gynecology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/gynecology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/gynecology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/gynecology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Gynecology", html.append("</div>").toString()));
        });
        new com.medicore.modules.gynecology.admission.GynecologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.gynecology.laborder.GynecologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.gynecology.prescription.GynecologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.gynecology.procedure.GynecologyProcedureController(dataDir).register(router);
        new com.medicore.modules.gynecology.referral.GynecologyReferralController(dataDir).register(router);
        new com.medicore.modules.gynecology.shift.GynecologyShiftController(dataDir).register(router);
        new com.medicore.modules.gynecology.equipment.GynecologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.gynecology.maintenance.GynecologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.gynecology.stock.GynecologyStockController(dataDir).register(router);
        new com.medicore.modules.gynecology.incident.GynecologyIncidentController(dataDir).register(router);
        new com.medicore.modules.gynecology.discharge.GynecologyDischargeController(dataDir).register(router);
        new com.medicore.modules.gynecology.followup.GynecologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.gynecology.vitalsign.GynecologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.gynecology.dietplan.GynecologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.gynecology.training.GynecologyTrainingController(dataDir).register(router);
        new com.medicore.modules.gynecology.feedback.GynecologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.gynecology.purchaseorder.GynecologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.gynecology.claim.GynecologyClaimController(dataDir).register(router);
    }
}
