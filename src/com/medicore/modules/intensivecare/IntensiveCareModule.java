package com.medicore.modules.intensivecare;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Intensive Care department. */
public final class IntensiveCareModule {
    private IntensiveCareModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/intensive-care", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Intensive Care</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/intensive-care/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/intensive-care/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/intensive-care/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/intensive-care/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/intensive-care/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/intensive-care/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/intensive-care/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/intensive-care/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/intensive-care/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/intensive-care/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/intensive-care/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/intensive-care/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/intensive-care/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/intensive-care/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/intensive-care/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/intensive-care/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/intensive-care/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/intensive-care/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/intensive-care/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/intensive-care/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Intensive Care", html.append("</div>").toString()));
        });
        new com.medicore.modules.intensivecare.admission.IntensiveCareAdmissionController(dataDir).register(router);
        new com.medicore.modules.intensivecare.laborder.IntensiveCareLabOrderController(dataDir).register(router);
        new com.medicore.modules.intensivecare.prescription.IntensiveCarePrescriptionController(dataDir).register(router);
        new com.medicore.modules.intensivecare.procedure.IntensiveCareProcedureController(dataDir).register(router);
        new com.medicore.modules.intensivecare.referral.IntensiveCareReferralController(dataDir).register(router);
        new com.medicore.modules.intensivecare.shift.IntensiveCareShiftController(dataDir).register(router);
        new com.medicore.modules.intensivecare.equipment.IntensiveCareEquipmentController(dataDir).register(router);
        new com.medicore.modules.intensivecare.maintenance.IntensiveCareMaintenanceController(dataDir).register(router);
        new com.medicore.modules.intensivecare.stock.IntensiveCareStockController(dataDir).register(router);
        new com.medicore.modules.intensivecare.incident.IntensiveCareIncidentController(dataDir).register(router);
        new com.medicore.modules.intensivecare.discharge.IntensiveCareDischargeController(dataDir).register(router);
        new com.medicore.modules.intensivecare.followup.IntensiveCareFollowUpController(dataDir).register(router);
        new com.medicore.modules.intensivecare.vitalsign.IntensiveCareVitalSignController(dataDir).register(router);
        new com.medicore.modules.intensivecare.dietplan.IntensiveCareDietPlanController(dataDir).register(router);
        new com.medicore.modules.intensivecare.training.IntensiveCareTrainingController(dataDir).register(router);
        new com.medicore.modules.intensivecare.feedback.IntensiveCareFeedbackController(dataDir).register(router);
        new com.medicore.modules.intensivecare.purchaseorder.IntensiveCarePurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.intensivecare.claim.IntensiveCareClaimController(dataDir).register(router);
    }
}
