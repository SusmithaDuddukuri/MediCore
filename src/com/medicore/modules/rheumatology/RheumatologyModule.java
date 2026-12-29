package com.medicore.modules.rheumatology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Rheumatology department. */
public final class RheumatologyModule {
    private RheumatologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/rheumatology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Rheumatology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/rheumatology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/rheumatology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/rheumatology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/rheumatology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/rheumatology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/rheumatology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/rheumatology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/rheumatology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/rheumatology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/rheumatology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/rheumatology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/rheumatology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/rheumatology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/rheumatology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/rheumatology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/rheumatology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/rheumatology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/rheumatology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/rheumatology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/rheumatology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Rheumatology", html.append("</div>").toString()));
        });
        new com.medicore.modules.rheumatology.admission.RheumatologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.rheumatology.laborder.RheumatologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.rheumatology.prescription.RheumatologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.rheumatology.procedure.RheumatologyProcedureController(dataDir).register(router);
        new com.medicore.modules.rheumatology.referral.RheumatologyReferralController(dataDir).register(router);
        new com.medicore.modules.rheumatology.shift.RheumatologyShiftController(dataDir).register(router);
        new com.medicore.modules.rheumatology.equipment.RheumatologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.rheumatology.maintenance.RheumatologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.rheumatology.stock.RheumatologyStockController(dataDir).register(router);
        new com.medicore.modules.rheumatology.incident.RheumatologyIncidentController(dataDir).register(router);
        new com.medicore.modules.rheumatology.discharge.RheumatologyDischargeController(dataDir).register(router);
        new com.medicore.modules.rheumatology.followup.RheumatologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.rheumatology.vitalsign.RheumatologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.rheumatology.dietplan.RheumatologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.rheumatology.training.RheumatologyTrainingController(dataDir).register(router);
        new com.medicore.modules.rheumatology.feedback.RheumatologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.rheumatology.purchaseorder.RheumatologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.rheumatology.claim.RheumatologyClaimController(dataDir).register(router);
    }
}
