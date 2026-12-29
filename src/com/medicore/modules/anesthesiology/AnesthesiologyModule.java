package com.medicore.modules.anesthesiology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Anesthesiology department. */
public final class AnesthesiologyModule {
    private AnesthesiologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/anesthesiology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Anesthesiology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/anesthesiology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/anesthesiology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/anesthesiology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/anesthesiology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/anesthesiology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/anesthesiology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/anesthesiology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/anesthesiology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/anesthesiology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/anesthesiology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/anesthesiology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/anesthesiology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/anesthesiology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/anesthesiology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/anesthesiology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/anesthesiology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/anesthesiology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/anesthesiology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/anesthesiology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/anesthesiology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Anesthesiology", html.append("</div>").toString()));
        });
        new com.medicore.modules.anesthesiology.admission.AnesthesiologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.laborder.AnesthesiologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.prescription.AnesthesiologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.procedure.AnesthesiologyProcedureController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.referral.AnesthesiologyReferralController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.shift.AnesthesiologyShiftController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.equipment.AnesthesiologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.maintenance.AnesthesiologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.stock.AnesthesiologyStockController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.incident.AnesthesiologyIncidentController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.discharge.AnesthesiologyDischargeController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.followup.AnesthesiologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.vitalsign.AnesthesiologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.dietplan.AnesthesiologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.training.AnesthesiologyTrainingController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.feedback.AnesthesiologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.purchaseorder.AnesthesiologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.anesthesiology.claim.AnesthesiologyClaimController(dataDir).register(router);
    }
}
