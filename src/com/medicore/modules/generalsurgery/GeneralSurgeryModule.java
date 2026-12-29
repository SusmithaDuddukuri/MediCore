package com.medicore.modules.generalsurgery;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the General Surgery department. */
public final class GeneralSurgeryModule {
    private GeneralSurgeryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/general-surgery", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>General Surgery</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/general-surgery/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/general-surgery/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/general-surgery/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/general-surgery/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/general-surgery/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/general-surgery/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/general-surgery/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/general-surgery/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/general-surgery/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/general-surgery/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/general-surgery/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/general-surgery/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/general-surgery/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/general-surgery/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/general-surgery/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/general-surgery/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/general-surgery/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/general-surgery/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/general-surgery/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/general-surgery/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "General Surgery", html.append("</div>").toString()));
        });
        new com.medicore.modules.generalsurgery.admission.GeneralSurgeryAdmissionController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.laborder.GeneralSurgeryLabOrderController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.prescription.GeneralSurgeryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.procedure.GeneralSurgeryProcedureController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.referral.GeneralSurgeryReferralController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.shift.GeneralSurgeryShiftController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.equipment.GeneralSurgeryEquipmentController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.maintenance.GeneralSurgeryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.stock.GeneralSurgeryStockController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.incident.GeneralSurgeryIncidentController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.discharge.GeneralSurgeryDischargeController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.followup.GeneralSurgeryFollowUpController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.vitalsign.GeneralSurgeryVitalSignController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.dietplan.GeneralSurgeryDietPlanController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.training.GeneralSurgeryTrainingController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.feedback.GeneralSurgeryFeedbackController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.purchaseorder.GeneralSurgeryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.generalsurgery.claim.GeneralSurgeryClaimController(dataDir).register(router);
    }
}
