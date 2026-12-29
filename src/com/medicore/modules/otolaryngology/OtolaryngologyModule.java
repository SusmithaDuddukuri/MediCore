package com.medicore.modules.otolaryngology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Otolaryngology department. */
public final class OtolaryngologyModule {
    private OtolaryngologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/otolaryngology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Otolaryngology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/otolaryngology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/otolaryngology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/otolaryngology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/otolaryngology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/otolaryngology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/otolaryngology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/otolaryngology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/otolaryngology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/otolaryngology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/otolaryngology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/otolaryngology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/otolaryngology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/otolaryngology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/otolaryngology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/otolaryngology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/otolaryngology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/otolaryngology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/otolaryngology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/otolaryngology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/otolaryngology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Otolaryngology", html.append("</div>").toString()));
        });
        new com.medicore.modules.otolaryngology.admission.OtolaryngologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.laborder.OtolaryngologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.prescription.OtolaryngologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.procedure.OtolaryngologyProcedureController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.referral.OtolaryngologyReferralController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.shift.OtolaryngologyShiftController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.equipment.OtolaryngologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.maintenance.OtolaryngologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.stock.OtolaryngologyStockController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.incident.OtolaryngologyIncidentController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.discharge.OtolaryngologyDischargeController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.followup.OtolaryngologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.vitalsign.OtolaryngologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.dietplan.OtolaryngologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.training.OtolaryngologyTrainingController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.feedback.OtolaryngologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.purchaseorder.OtolaryngologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.otolaryngology.claim.OtolaryngologyClaimController(dataDir).register(router);
    }
}
