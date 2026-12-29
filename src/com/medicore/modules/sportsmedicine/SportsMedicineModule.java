package com.medicore.modules.sportsmedicine;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;

/** Routes for the Sports Medicine department. */
public final class SportsMedicineModule {
    private SportsMedicineModule() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments/sports-medicine", request -> {
            StringBuilder html = new StringBuilder("<p><a href=\"/departments\">All departments</a></p><h1>Sports Medicine</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter registers\"></p><div class=\"grid\">");
            if (Access.canSee(request.session(), "/departments/sports-medicine/admissions")) {
                html.append("<a class=\"card tile\" data-name=\"Admissions\" href=\"/departments/sports-medicine/admissions\">Admissions</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/lab-orders")) {
                html.append("<a class=\"card tile\" data-name=\"Lab orders\" href=\"/departments/sports-medicine/lab-orders\">Lab orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/prescriptions")) {
                html.append("<a class=\"card tile\" data-name=\"Prescriptions\" href=\"/departments/sports-medicine/prescriptions\">Prescriptions</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/procedures")) {
                html.append("<a class=\"card tile\" data-name=\"Procedures\" href=\"/departments/sports-medicine/procedures\">Procedures</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/referrals")) {
                html.append("<a class=\"card tile\" data-name=\"Referrals\" href=\"/departments/sports-medicine/referrals\">Referrals</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/staff-roster")) {
                html.append("<a class=\"card tile\" data-name=\"Staff roster\" href=\"/departments/sports-medicine/staff-roster\">Staff roster</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/equipment")) {
                html.append("<a class=\"card tile\" data-name=\"Equipment\" href=\"/departments/sports-medicine/equipment\">Equipment</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/maintenance")) {
                html.append("<a class=\"card tile\" data-name=\"Maintenance requests\" href=\"/departments/sports-medicine/maintenance\">Maintenance requests</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/inventory")) {
                html.append("<a class=\"card tile\" data-name=\"Inventory\" href=\"/departments/sports-medicine/inventory\">Inventory</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/incidents")) {
                html.append("<a class=\"card tile\" data-name=\"Incident reports\" href=\"/departments/sports-medicine/incidents\">Incident reports</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/discharges")) {
                html.append("<a class=\"card tile\" data-name=\"Discharges\" href=\"/departments/sports-medicine/discharges\">Discharges</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/follow-ups")) {
                html.append("<a class=\"card tile\" data-name=\"Follow-ups\" href=\"/departments/sports-medicine/follow-ups\">Follow-ups</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/vitals")) {
                html.append("<a class=\"card tile\" data-name=\"Vital signs\" href=\"/departments/sports-medicine/vitals\">Vital signs</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/diet-plans")) {
                html.append("<a class=\"card tile\" data-name=\"Diet plans\" href=\"/departments/sports-medicine/diet-plans\">Diet plans</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/trainings")) {
                html.append("<a class=\"card tile\" data-name=\"Staff trainings\" href=\"/departments/sports-medicine/trainings\">Staff trainings</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/feedback")) {
                html.append("<a class=\"card tile\" data-name=\"Patient feedback\" href=\"/departments/sports-medicine/feedback\">Patient feedback</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/purchases")) {
                html.append("<a class=\"card tile\" data-name=\"Purchase orders\" href=\"/departments/sports-medicine/purchases\">Purchase orders</a>");
            }
            if (Access.canSee(request.session(), "/departments/sports-medicine/insurance-claims")) {
                html.append("<a class=\"card tile\" data-name=\"Insurance claims\" href=\"/departments/sports-medicine/insurance-claims\">Insurance claims</a>");
            }
            return Response.html(Html.page(request, "Sports Medicine", html.append("</div>").toString()));
        });
        new com.medicore.modules.sportsmedicine.admission.SportsMedicineAdmissionController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.laborder.SportsMedicineLabOrderController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.prescription.SportsMedicinePrescriptionController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.procedure.SportsMedicineProcedureController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.referral.SportsMedicineReferralController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.shift.SportsMedicineShiftController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.equipment.SportsMedicineEquipmentController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.maintenance.SportsMedicineMaintenanceController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.stock.SportsMedicineStockController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.incident.SportsMedicineIncidentController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.discharge.SportsMedicineDischargeController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.followup.SportsMedicineFollowUpController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.vitalsign.SportsMedicineVitalSignController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.dietplan.SportsMedicineDietPlanController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.training.SportsMedicineTrainingController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.feedback.SportsMedicineFeedbackController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.purchaseorder.SportsMedicinePurchaseOrderController(dataDir).register(router);
        new com.medicore.modules.sportsmedicine.claim.SportsMedicineClaimController(dataDir).register(router);
    }
}
