package com.medicore.modules.dentistry;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Dentistry department. */
public final class DentistryModule {
    private DentistryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/dentistry", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Dentistry</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/dentistry/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/dentistry/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/dentistry/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/dentistry/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/dentistry/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/dentistry/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/dentistry/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/dentistry/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/dentistry/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/dentistry/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/dentistry/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/dentistry/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/dentistry/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/dentistry/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/dentistry/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/dentistry/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/dentistry/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/dentistry/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/dentistry/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/dentistry/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Dentistry", html.append("</div>").toString()));
        });
        new com.medicore.modules.dentistry.admission.DentistryAdmissionController(dataDir).register(router);
        new com.medicore.modules.dentistry.laborder.DentistryLabOrderController(dataDir).register(router);
        new com.medicore.modules.dentistry.prescription.DentistryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.dentistry.procedure.DentistryProcedureController(dataDir).register(router);
        new com.medicore.modules.dentistry.referral.DentistryReferralController(dataDir).register(router);
        new com.medicore.modules.dentistry.shift.DentistryShiftController(dataDir).register(router);
        new com.medicore.modules.dentistry.equipment.DentistryEquipmentController(dataDir).register(router);
        new com.medicore.modules.dentistry.maintenance.DentistryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.dentistry.stock.DentistryStockController(dataDir).register(router);
        new com.medicore.modules.dentistry.incident.DentistryIncidentController(dataDir).register(router);
        new com.medicore.modules.dentistry.discharge.DentistryDischargeController(dataDir).register(router);
        new com.medicore.modules.dentistry.followup.DentistryFollowUpController(dataDir).register(router);
        new com.medicore.modules.dentistry.vitalsign.DentistryVitalSignController(dataDir).register(router);
        new com.medicore.modules.dentistry.dietplan.DentistryDietPlanController(dataDir).register(router);
        new com.medicore.modules.dentistry.training.DentistryTrainingController(dataDir).register(router);
        new com.medicore.modules.dentistry.feedback.DentistryFeedbackController(dataDir).register(router);
        new com.medicore.modules.dentistry.purchaseorder.DentistryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.dentistry.claim.DentistryClaimController(dataDir).register(router);
    }
}
