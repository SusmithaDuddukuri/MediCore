package com.medicore.modules.radiology;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Radiology department. */
public final class RadiologyModule {
    private RadiologyModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/radiology", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Radiology</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/radiology/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/radiology/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/radiology/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/radiology/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/radiology/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/radiology/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/radiology/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/radiology/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/radiology/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/radiology/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/radiology/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/radiology/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/radiology/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/radiology/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/radiology/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/radiology/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/radiology/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/radiology/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/radiology/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/radiology/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Radiology", html.append("</div>").toString()));
        });
        new com.medicore.modules.radiology.admission.RadiologyAdmissionController(dataDir).register(router);
        new com.medicore.modules.radiology.laborder.RadiologyLabOrderController(dataDir).register(router);
        new com.medicore.modules.radiology.prescription.RadiologyPrescriptionController(dataDir).register(router);
        new com.medicore.modules.radiology.procedure.RadiologyProcedureController(dataDir).register(router);
        new com.medicore.modules.radiology.referral.RadiologyReferralController(dataDir).register(router);
        new com.medicore.modules.radiology.shift.RadiologyShiftController(dataDir).register(router);
        new com.medicore.modules.radiology.equipment.RadiologyEquipmentController(dataDir).register(router);
        new com.medicore.modules.radiology.maintenance.RadiologyMaintenanceController(dataDir).register(router);
        new com.medicore.modules.radiology.stock.RadiologyStockController(dataDir).register(router);
        new com.medicore.modules.radiology.incident.RadiologyIncidentController(dataDir).register(router);
        new com.medicore.modules.radiology.discharge.RadiologyDischargeController(dataDir).register(router);
        new com.medicore.modules.radiology.followup.RadiologyFollowUpController(dataDir).register(router);
        new com.medicore.modules.radiology.vitalsign.RadiologyVitalSignController(dataDir).register(router);
        new com.medicore.modules.radiology.dietplan.RadiologyDietPlanController(dataDir).register(router);
        new com.medicore.modules.radiology.training.RadiologyTrainingController(dataDir).register(router);
        new com.medicore.modules.radiology.feedback.RadiologyFeedbackController(dataDir).register(router);
        new com.medicore.modules.radiology.purchaseorder.RadiologyPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.radiology.claim.RadiologyClaimController(dataDir).register(router);
    }
}
