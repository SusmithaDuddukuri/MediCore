package com.medicore.modules.neurology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Neurology department. */
public final class NeurologyModule {
    private NeurologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/neurology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Neurology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/neurology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/neurology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/neurology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/neurology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/neurology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/neurology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/neurology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/neurology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/neurology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/neurology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/neurology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/neurology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/neurology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/neurology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/neurology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/neurology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/neurology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/neurology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/neurology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Neurology", html.append("</div>").toString()));
        });
        new com.medicore.modules.neurology.admission.NeurologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.neurology.laborder.NeurologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.neurology.prescription.NeurologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.neurology.procedure.NeurologyProcedureController(dataDir).register(router);
        new com.medicore.modules.neurology.referral.NeurologyReferralController(dataDir).register(router);
        new com.medicore.modules.neurology.shift.NeurologyShiftController(dataDir).register(router);
        new com.medicore.modules.neurology.equipment.NeurologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.neurology.maintenance.NeurologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.neurology.stock.NeurologyStockController(dataDir).register(router);
        new com.medicore.modules.neurology.incident.NeurologyIncidentController(dataDir).register(router);
        new com.medicore.modules.neurology.discharge.NeurologyDischargeController(dataDir).register(router);
        new com.medicore.modules.neurology.followup.NeurologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.neurology.vitalsign.NeurologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.neurology.dietplan.NeurologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.neurology.training.NeurologyTrainingController(dataDir).register(router);
        new com.medicore.modules.neurology.feedback.NeurologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.neurology.purchaseorder.NeurologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.neurology.claim.NeurologyClaimController(dataDir).register(router);
    }
}
