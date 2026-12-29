package com.medicore.modules.cardiology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Cardiology department. */
public final class CardiologyModule {
    private CardiologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/cardiology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Cardiology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/cardiology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/cardiology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/cardiology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/cardiology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/cardiology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/cardiology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/cardiology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/cardiology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/cardiology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/cardiology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/cardiology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/cardiology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/cardiology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/cardiology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/cardiology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/cardiology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/cardiology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/cardiology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/cardiology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/cardiology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Cardiology", html.append("</div>").toString()));
        });
        new com.medicore.modules.cardiology.admission.CardiologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.cardiology.laborder.CardiologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.cardiology.prescription.CardiologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.cardiology.procedure.CardiologyProcedureController(dataDir).register(router);
        new com.medicore.modules.cardiology.referral.CardiologyReferralController(dataDir).register(router);
        new com.medicore.modules.cardiology.shift.CardiologyShiftController(dataDir).register(router);
        new com.medicore.modules.cardiology.equipment.CardiologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.cardiology.maintenance.CardiologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.cardiology.stock.CardiologyStockController(dataDir).register(router);
        new com.medicore.modules.cardiology.incident.CardiologyIncidentController(dataDir).register(router);
        new com.medicore.modules.cardiology.discharge.CardiologyDischargeController(dataDir).register(router);
        new com.medicore.modules.cardiology.followup.CardiologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.cardiology.vitalsign.CardiologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.cardiology.dietplan.CardiologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.cardiology.training.CardiologyTrainingController(dataDir).register(router);
        new com.medicore.modules.cardiology.feedback.CardiologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.cardiology.purchaseorder.CardiologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.cardiology.claim.CardiologyClaimController(dataDir).register(router);
    }
}
