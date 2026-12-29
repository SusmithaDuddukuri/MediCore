package com.medicore.modules.ophthalmology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Ophthalmology department. */
public final class OphthalmologyModule {
    private OphthalmologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/ophthalmology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Ophthalmology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/ophthalmology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/ophthalmology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/ophthalmology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/ophthalmology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/ophthalmology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/ophthalmology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/ophthalmology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/ophthalmology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/ophthalmology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/ophthalmology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/ophthalmology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/ophthalmology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/ophthalmology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/ophthalmology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/ophthalmology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/ophthalmology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/ophthalmology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/ophthalmology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/ophthalmology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/ophthalmology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Ophthalmology", html.append("</div>").toString()));
        });
        new com.medicore.modules.ophthalmology.admission.OphthalmologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.laborder.OphthalmologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.prescription.OphthalmologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.procedure.OphthalmologyProcedureController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.referral.OphthalmologyReferralController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.shift.OphthalmologyShiftController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.equipment.OphthalmologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.maintenance.OphthalmologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.stock.OphthalmologyStockController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.incident.OphthalmologyIncidentController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.discharge.OphthalmologyDischargeController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.followup.OphthalmologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.vitalsign.OphthalmologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.dietplan.OphthalmologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.training.OphthalmologyTrainingController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.feedback.OphthalmologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.purchaseorder.OphthalmologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.ophthalmology.claim.OphthalmologyClaimController(dataDir).register(router);
    }
}
