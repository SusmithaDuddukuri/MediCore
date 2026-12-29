package com.medicore.modules.thoracicsurgery;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Thoracic Surgery department. */
public final class ThoracicSurgeryModule {
    private ThoracicSurgeryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/thoracic-surgery", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Thoracic Surgery</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/thoracic-surgery/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/thoracic-surgery/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/thoracic-surgery/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/thoracic-surgery/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/thoracic-surgery/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/thoracic-surgery/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/thoracic-surgery/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/thoracic-surgery/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/thoracic-surgery/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/thoracic-surgery/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/thoracic-surgery/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/thoracic-surgery/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/thoracic-surgery/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/thoracic-surgery/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/thoracic-surgery/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/thoracic-surgery/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/thoracic-surgery/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/thoracic-surgery/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/thoracic-surgery/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Thoracic Surgery", html.append("</div>").toString()));
        });
        new com.medicore.modules.thoracicsurgery.admission.ThoracicSurgeryAdmissionController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.laborder.ThoracicSurgeryLabOrderController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.prescription.ThoracicSurgeryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.procedure.ThoracicSurgeryProcedureController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.referral.ThoracicSurgeryReferralController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.shift.ThoracicSurgeryShiftController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.equipment.ThoracicSurgeryEquipmentController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.maintenance.ThoracicSurgeryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.stock.ThoracicSurgeryStockController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.incident.ThoracicSurgeryIncidentController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.discharge.ThoracicSurgeryDischargeController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.followup.ThoracicSurgeryFollowUpController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.vitalsign.ThoracicSurgeryVitalSignController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.dietplan.ThoracicSurgeryDietPlanController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.training.ThoracicSurgeryTrainingController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.feedback.ThoracicSurgeryFeedbackController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.purchaseorder.ThoracicSurgeryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.thoracicsurgery.claim.ThoracicSurgeryClaimController(dataDir).register(router);
    }
}
