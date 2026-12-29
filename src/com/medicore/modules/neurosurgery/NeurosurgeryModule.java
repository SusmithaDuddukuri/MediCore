package com.medicore.modules.neurosurgery;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Neurosurgery department. */
public final class NeurosurgeryModule {
    private NeurosurgeryModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/neurosurgery", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Neurosurgery</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/neurosurgery/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/neurosurgery/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/neurosurgery/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/neurosurgery/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/neurosurgery/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/neurosurgery/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/neurosurgery/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/neurosurgery/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/neurosurgery/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/neurosurgery/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/neurosurgery/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/neurosurgery/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/neurosurgery/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/neurosurgery/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/neurosurgery/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/neurosurgery/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/neurosurgery/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/neurosurgery/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/neurosurgery/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/neurosurgery/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Neurosurgery", html.append("</div>").toString()));
        });
        new com.medicore.modules.neurosurgery.admission.NeurosurgeryAdmissionController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.laborder.NeurosurgeryLabOrderController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.prescription.NeurosurgeryPrescriptionController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.procedure.NeurosurgeryProcedureController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.referral.NeurosurgeryReferralController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.shift.NeurosurgeryShiftController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.equipment.NeurosurgeryEquipmentController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.maintenance.NeurosurgeryMaintenanceController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.stock.NeurosurgeryStockController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.incident.NeurosurgeryIncidentController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.discharge.NeurosurgeryDischargeController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.followup.NeurosurgeryFollowUpController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.vitalsign.NeurosurgeryVitalSignController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.dietplan.NeurosurgeryDietPlanController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.training.NeurosurgeryTrainingController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.feedback.NeurosurgeryFeedbackController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.purchaseorder.NeurosurgeryPurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.neurosurgery.claim.NeurosurgeryClaimController(dataDir).register(router);
    }
}
