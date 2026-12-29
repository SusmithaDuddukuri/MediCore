package com.medicore.modules.neonatology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Neonatology department. */
public final class NeonatologyModule {
    private NeonatologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/neonatology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Neonatology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/neonatology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/neonatology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/neonatology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/neonatology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/neonatology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/neonatology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/neonatology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/neonatology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/neonatology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/neonatology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/neonatology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/neonatology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/neonatology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/neonatology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/neonatology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/neonatology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/neonatology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/neonatology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/neonatology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/neonatology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Neonatology", html.append("</div>").toString()));
        });
        new com.medicore.modules.neonatology.admission.NeonatologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.neonatology.laborder.NeonatologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.neonatology.prescription.NeonatologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.neonatology.procedure.NeonatologyProcedureController(dataDir).register(router);
        new com.medicore.modules.neonatology.referral.NeonatologyReferralController(dataDir).register(router);
        new com.medicore.modules.neonatology.shift.NeonatologyShiftController(dataDir).register(router);
        new com.medicore.modules.neonatology.equipment.NeonatologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.neonatology.maintenance.NeonatologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.neonatology.stock.NeonatologyStockController(dataDir).register(router);
        new com.medicore.modules.neonatology.incident.NeonatologyIncidentController(dataDir).register(router);
        new com.medicore.modules.neonatology.discharge.NeonatologyDischargeController(dataDir).register(router);
        new com.medicore.modules.neonatology.followup.NeonatologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.neonatology.vitalsign.NeonatologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.neonatology.dietplan.NeonatologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.neonatology.training.NeonatologyTrainingController(dataDir).register(router);
        new com.medicore.modules.neonatology.feedback.NeonatologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.neonatology.purchaseorder.NeonatologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.neonatology.claim.NeonatologyClaimController(dataDir).register(router);
    }
}
