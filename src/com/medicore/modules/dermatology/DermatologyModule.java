package com.medicore.modules.dermatology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Dermatology department. */
public final class DermatologyModule {
    private DermatologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/dermatology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Dermatology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/dermatology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/dermatology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/dermatology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/dermatology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/dermatology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/dermatology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/dermatology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/dermatology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/dermatology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/dermatology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/dermatology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/dermatology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/dermatology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/dermatology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/dermatology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/dermatology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/dermatology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/dermatology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/dermatology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/dermatology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Dermatology", html.append("</div>").toString()));
        });
        new com.medicore.modules.dermatology.admission.DermatologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.dermatology.laborder.DermatologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.dermatology.prescription.DermatologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.dermatology.procedure.DermatologyProcedureController(dataDir).register(router);
        new com.medicore.modules.dermatology.referral.DermatologyReferralController(dataDir).register(router);
        new com.medicore.modules.dermatology.shift.DermatologyShiftController(dataDir).register(router);
        new com.medicore.modules.dermatology.equipment.DermatologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.dermatology.maintenance.DermatologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.dermatology.stock.DermatologyStockController(dataDir).register(router);
        new com.medicore.modules.dermatology.incident.DermatologyIncidentController(dataDir).register(router);
        new com.medicore.modules.dermatology.discharge.DermatologyDischargeController(dataDir).register(router);
        new com.medicore.modules.dermatology.followup.DermatologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.dermatology.vitalsign.DermatologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.dermatology.dietplan.DermatologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.dermatology.training.DermatologyTrainingController(dataDir).register(router);
        new com.medicore.modules.dermatology.feedback.DermatologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.dermatology.purchaseorder.DermatologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.dermatology.claim.DermatologyClaimController(dataDir).register(router);
    }
}
