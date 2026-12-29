package com.medicore.modules.gastroenterology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Gastroenterology department. */
public final class GastroenterologyModule {
    private GastroenterologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/gastroenterology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Gastroenterology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/gastroenterology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/gastroenterology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/gastroenterology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/gastroenterology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/gastroenterology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/gastroenterology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/gastroenterology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/gastroenterology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/gastroenterology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/gastroenterology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/gastroenterology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/gastroenterology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/gastroenterology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/gastroenterology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/gastroenterology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/gastroenterology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/gastroenterology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/gastroenterology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/gastroenterology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/gastroenterology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Gastroenterology", html.append("</div>").toString()));
        });
        new com.medicore.modules.gastroenterology.admission.GastroenterologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.laborder.GastroenterologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.prescription.GastroenterologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.procedure.GastroenterologyProcedureController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.referral.GastroenterologyReferralController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.shift.GastroenterologyShiftController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.equipment.GastroenterologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.maintenance.GastroenterologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.stock.GastroenterologyStockController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.incident.GastroenterologyIncidentController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.discharge.GastroenterologyDischargeController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.followup.GastroenterologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.vitalsign.GastroenterologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.dietplan.GastroenterologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.training.GastroenterologyTrainingController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.feedback.GastroenterologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.purchaseorder.GastroenterologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.gastroenterology.claim.GastroenterologyClaimController(dataDir).register(router);
    }
}
