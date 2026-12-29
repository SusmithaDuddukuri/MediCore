package com.medicore.modules.physiotherapy;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Physiotherapy department. */
public final class PhysiotherapyModule {
    private PhysiotherapyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/physiotherapy", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Physiotherapy</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/physiotherapy/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/physiotherapy/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/physiotherapy/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/physiotherapy/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/physiotherapy/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/physiotherapy/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/physiotherapy/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/physiotherapy/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/physiotherapy/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/physiotherapy/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/physiotherapy/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/physiotherapy/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/physiotherapy/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/physiotherapy/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/physiotherapy/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/physiotherapy/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/physiotherapy/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/physiotherapy/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/physiotherapy/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/physiotherapy/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Physiotherapy", html.append("</div>").toString()));
        });
        new com.medicore.modules.physiotherapy.admission.PhysiotherapyAdmissionController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.laborder.PhysiotherapyLabOrderController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.prescription.PhysiotherapyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.procedure.PhysiotherapyProcedureController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.referral.PhysiotherapyReferralController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.shift.PhysiotherapyShiftController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.equipment.PhysiotherapyEquipmentController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.maintenance.PhysiotherapyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.stock.PhysiotherapyStockController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.incident.PhysiotherapyIncidentController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.discharge.PhysiotherapyDischargeController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.followup.PhysiotherapyFollowUpController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.vitalsign.PhysiotherapyVitalSignController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.dietplan.PhysiotherapyDietPlanController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.training.PhysiotherapyTrainingController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.feedback.PhysiotherapyFeedbackController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.purchaseorder.PhysiotherapyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.physiotherapy.claim.PhysiotherapyClaimController(dataDir).register(router);
    }
}
