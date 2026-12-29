package com.medicore.modules.oncology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Oncology department. */
public final class OncologyModule {
    private OncologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/oncology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Oncology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/oncology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/oncology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/oncology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/oncology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/oncology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/oncology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/oncology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/oncology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/oncology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/oncology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/oncology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/oncology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/oncology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/oncology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/oncology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/oncology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/oncology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/oncology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/oncology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/oncology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Oncology", html.append("</div>").toString()));
        });
        new com.medicore.modules.oncology.admission.OncologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.oncology.laborder.OncologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.oncology.prescription.OncologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.oncology.procedure.OncologyProcedureController(dataDir).register(router);
        new com.medicore.modules.oncology.referral.OncologyReferralController(dataDir).register(router);
        new com.medicore.modules.oncology.shift.OncologyShiftController(dataDir).register(router);
        new com.medicore.modules.oncology.equipment.OncologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.oncology.maintenance.OncologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.oncology.stock.OncologyStockController(dataDir).register(router);
        new com.medicore.modules.oncology.incident.OncologyIncidentController(dataDir).register(router);
        new com.medicore.modules.oncology.discharge.OncologyDischargeController(dataDir).register(router);
        new com.medicore.modules.oncology.followup.OncologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.oncology.vitalsign.OncologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.oncology.dietplan.OncologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.oncology.training.OncologyTrainingController(dataDir).register(router);
        new com.medicore.modules.oncology.feedback.OncologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.oncology.purchaseorder.OncologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.oncology.claim.OncologyClaimController(dataDir).register(router);
    }
}
