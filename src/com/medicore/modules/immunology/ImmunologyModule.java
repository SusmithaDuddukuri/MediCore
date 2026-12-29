package com.medicore.modules.immunology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Immunology department. */
public final class ImmunologyModule {
    private ImmunologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/immunology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Immunology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/immunology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/immunology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/immunology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/immunology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/immunology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/immunology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/immunology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/immunology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/immunology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/immunology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/immunology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/immunology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/immunology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/immunology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/immunology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/immunology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/immunology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/immunology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/immunology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/immunology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Immunology", html.append("</div>").toString()));
        });
        new com.medicore.modules.immunology.admission.ImmunologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.immunology.laborder.ImmunologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.immunology.prescription.ImmunologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.immunology.procedure.ImmunologyProcedureController(dataDir).register(router);
        new com.medicore.modules.immunology.referral.ImmunologyReferralController(dataDir).register(router);
        new com.medicore.modules.immunology.shift.ImmunologyShiftController(dataDir).register(router);
        new com.medicore.modules.immunology.equipment.ImmunologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.immunology.maintenance.ImmunologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.immunology.stock.ImmunologyStockController(dataDir).register(router);
        new com.medicore.modules.immunology.incident.ImmunologyIncidentController(dataDir).register(router);
        new com.medicore.modules.immunology.discharge.ImmunologyDischargeController(dataDir).register(router);
        new com.medicore.modules.immunology.followup.ImmunologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.immunology.vitalsign.ImmunologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.immunology.dietplan.ImmunologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.immunology.training.ImmunologyTrainingController(dataDir).register(router);
        new com.medicore.modules.immunology.feedback.ImmunologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.immunology.purchaseorder.ImmunologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.immunology.claim.ImmunologyClaimController(dataDir).register(router);
    }
}
