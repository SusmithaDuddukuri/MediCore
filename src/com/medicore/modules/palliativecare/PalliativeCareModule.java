package com.medicore.modules.palliativecare;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Palliative Care department. */
public final class PalliativeCareModule {
    private PalliativeCareModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/palliative-care", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Palliative Care</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/palliative-care/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/palliative-care/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/palliative-care/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/palliative-care/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/palliative-care/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/palliative-care/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/palliative-care/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/palliative-care/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/palliative-care/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/palliative-care/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/palliative-care/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/palliative-care/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/palliative-care/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/palliative-care/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/palliative-care/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/palliative-care/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/palliative-care/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/palliative-care/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/palliative-care/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/palliative-care/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Palliative Care", html.append("</div>").toString()));
        });
        new com.medicore.modules.palliativecare.admission.PalliativeCareAdmissionController(dataDir).register(router);
        new com.medicore.modules.palliativecare.laborder.PalliativeCareLabOrderController(dataDir).register(router);
        new com.medicore.modules.palliativecare.prescription.PalliativeCarePrescriptionController(dataDir).register(router);
        new com.medicore.modules.palliativecare.procedure.PalliativeCareProcedureController(dataDir).register(router);
        new com.medicore.modules.palliativecare.referral.PalliativeCareReferralController(dataDir).register(router);
        new com.medicore.modules.palliativecare.shift.PalliativeCareShiftController(dataDir).register(router);
        new com.medicore.modules.palliativecare.equipment.PalliativeCareEquipmentController(dataDir).register(router);
        new com.medicore.modules.palliativecare.maintenance.PalliativeCareMaintenanceController(dataDir).register(router);
        new com.medicore.modules.palliativecare.stock.PalliativeCareStockController(dataDir).register(router);
        new com.medicore.modules.palliativecare.incident.PalliativeCareIncidentController(dataDir).register(router);
        new com.medicore.modules.palliativecare.discharge.PalliativeCareDischargeController(dataDir).register(router);
        new com.medicore.modules.palliativecare.followup.PalliativeCareFollowUpController(dataDir).register(router);
        new com.medicore.modules.palliativecare.vitalsign.PalliativeCareVitalSignController(dataDir).register(router);
        new com.medicore.modules.palliativecare.dietplan.PalliativeCareDietPlanController(dataDir).register(router);
        new com.medicore.modules.palliativecare.training.PalliativeCareTrainingController(dataDir).register(router);
        new com.medicore.modules.palliativecare.feedback.PalliativeCareFeedbackController(dataDir).register(router);
        new com.medicore.modules.palliativecare.purchaseorder.PalliativeCarePurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.palliativecare.claim.PalliativeCareClaimController(dataDir).register(router);
    }
}
