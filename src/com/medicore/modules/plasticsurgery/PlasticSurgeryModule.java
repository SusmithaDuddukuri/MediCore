package com.medicore.modules.plasticsurgery;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Plastic Surgery department. */
public final class PlasticSurgeryModule {
    private PlasticSurgeryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/plastic-surgery", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Plastic Surgery</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/plastic-surgery/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/plastic-surgery/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/plastic-surgery/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/plastic-surgery/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/plastic-surgery/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/plastic-surgery/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/plastic-surgery/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/plastic-surgery/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/plastic-surgery/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/plastic-surgery/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/plastic-surgery/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/plastic-surgery/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/plastic-surgery/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/plastic-surgery/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/plastic-surgery/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/plastic-surgery/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/plastic-surgery/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/plastic-surgery/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/plastic-surgery/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/plastic-surgery/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Plastic Surgery", html.append("</div>").toString()));
        });
        new com.medicore.modules.plasticsurgery.admission.PlasticSurgeryAdmissionController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.laborder.PlasticSurgeryLabOrderController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.prescription.PlasticSurgeryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.procedure.PlasticSurgeryProcedureController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.referral.PlasticSurgeryReferralController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.shift.PlasticSurgeryShiftController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.equipment.PlasticSurgeryEquipmentController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.maintenance.PlasticSurgeryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.stock.PlasticSurgeryStockController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.incident.PlasticSurgeryIncidentController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.discharge.PlasticSurgeryDischargeController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.followup.PlasticSurgeryFollowUpController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.vitalsign.PlasticSurgeryVitalSignController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.dietplan.PlasticSurgeryDietPlanController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.training.PlasticSurgeryTrainingController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.feedback.PlasticSurgeryFeedbackController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.purchaseorder.PlasticSurgeryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.plasticsurgery.claim.PlasticSurgeryClaimController(dataDir).register(router);
    }
}
