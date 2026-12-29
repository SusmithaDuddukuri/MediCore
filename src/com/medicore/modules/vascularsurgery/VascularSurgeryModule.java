package com.medicore.modules.vascularsurgery;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Vascular Surgery department. */
public final class VascularSurgeryModule {
    private VascularSurgeryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/vascular-surgery", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Vascular Surgery</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/vascular-surgery/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/vascular-surgery/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/vascular-surgery/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/vascular-surgery/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/vascular-surgery/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/vascular-surgery/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/vascular-surgery/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/vascular-surgery/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/vascular-surgery/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/vascular-surgery/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/vascular-surgery/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/vascular-surgery/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/vascular-surgery/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/vascular-surgery/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/vascular-surgery/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/vascular-surgery/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/vascular-surgery/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/vascular-surgery/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/vascular-surgery/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/vascular-surgery/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Vascular Surgery", html.append("</div>").toString()));
        });
        new com.medicore.modules.vascularsurgery.admission.VascularSurgeryAdmissionController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.laborder.VascularSurgeryLabOrderController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.prescription.VascularSurgeryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.procedure.VascularSurgeryProcedureController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.referral.VascularSurgeryReferralController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.shift.VascularSurgeryShiftController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.equipment.VascularSurgeryEquipmentController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.maintenance.VascularSurgeryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.stock.VascularSurgeryStockController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.incident.VascularSurgeryIncidentController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.discharge.VascularSurgeryDischargeController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.followup.VascularSurgeryFollowUpController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.vitalsign.VascularSurgeryVitalSignController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.dietplan.VascularSurgeryDietPlanController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.training.VascularSurgeryTrainingController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.feedback.VascularSurgeryFeedbackController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.purchaseorder.VascularSurgeryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.vascularsurgery.claim.VascularSurgeryClaimController(dataDir).register(router);
    }
}
