package com.medicore.modules;

import com.medicore.core.Access;
import com.medicore.web.Html;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.List;

public final class Registry {
    public static final List<String> DEPARTMENTS = List.of(
            "Cardiology",
            "Neurology",
            "Orthopedics",
            "Pediatrics",
            "Oncology",
            "Radiology",
            "Pathology",
            "Dermatology",
            "Psychiatry",
            "Nephrology",
            "Urology",
            "Gastroenterology",
            "Pulmonology",
            "Endocrinology",
            "Rheumatology",
            "Ophthalmology",
            "Otolaryngology",
            "Gynecology",
            "Obstetrics",
            "Anesthesiology",
            "Emergency",
            "Intensive Care",
            "General Surgery",
            "Plastic Surgery",
            "Neurosurgery",
            "Hematology",
            "Geriatrics",
            "Physiotherapy",
            "Dentistry",
            "Neonatology",
            "Infectious Disease",
            "Immunology",
            "Vascular Surgery",
            "Thoracic Surgery",
            "Palliative Care",
            "Sports Medicine");

    private Registry() { }

    public static void register(Router router, Path dataDir) {
        router.get("/departments", request -> {
            StringBuilder html = new StringBuilder("<h1>Departments</h1>"
                    + "<p><input id=\"filter\" placeholder=\"Filter departments\"></p><div class=\"grid\">");
            for (String name : DEPARTMENTS) {
                String slug = name.toLowerCase().replace(' ', '-');
                if (Access.inDepartment(request.session(), slug)) {
                    html.append("<a class=\"card tile\" data-name=\"").append(name)
                            .append("\" href=\"/departments/").append(slug).append("\">")
                            .append(name).append("</a>");
                }
            }
            return Response.html(Html.page(request, "Departments", html.append("</div>").toString()));
        });
        com.medicore.modules.cardiology.CardiologyModule.register(router, dataDir);
        com.medicore.modules.neurology.NeurologyModule.register(router, dataDir);
        com.medicore.modules.orthopedics.OrthopedicsModule.register(router, dataDir);
        com.medicore.modules.pediatrics.PediatricsModule.register(router, dataDir);
        com.medicore.modules.oncology.OncologyModule.register(router, dataDir);
        com.medicore.modules.radiology.RadiologyModule.register(router, dataDir);
        com.medicore.modules.pathology.PathologyModule.register(router, dataDir);
        com.medicore.modules.dermatology.DermatologyModule.register(router, dataDir);
        com.medicore.modules.psychiatry.PsychiatryModule.register(router, dataDir);
        com.medicore.modules.nephrology.NephrologyModule.register(router, dataDir);
        com.medicore.modules.urology.UrologyModule.register(router, dataDir);
        com.medicore.modules.gastroenterology.GastroenterologyModule.register(router, dataDir);
        com.medicore.modules.pulmonology.PulmonologyModule.register(router, dataDir);
        com.medicore.modules.endocrinology.EndocrinologyModule.register(router, dataDir);
        com.medicore.modules.rheumatology.RheumatologyModule.register(router, dataDir);
        com.medicore.modules.ophthalmology.OphthalmologyModule.register(router, dataDir);
        com.medicore.modules.otolaryngology.OtolaryngologyModule.register(router, dataDir);
        com.medicore.modules.gynecology.GynecologyModule.register(router, dataDir);
        com.medicore.modules.obstetrics.ObstetricsModule.register(router, dataDir);
        com.medicore.modules.anesthesiology.AnesthesiologyModule.register(router, dataDir);
        com.medicore.modules.emergency.EmergencyModule.register(router, dataDir);
        com.medicore.modules.intensivecare.IntensiveCareModule.register(router, dataDir);
        com.medicore.modules.generalsurgery.GeneralSurgeryModule.register(router, dataDir);
        com.medicore.modules.plasticsurgery.PlasticSurgeryModule.register(router, dataDir);
        com.medicore.modules.neurosurgery.NeurosurgeryModule.register(router, dataDir);
        com.medicore.modules.hematology.HematologyModule.register(router, dataDir);
        com.medicore.modules.geriatrics.GeriatricsModule.register(router, dataDir);
        com.medicore.modules.physiotherapy.PhysiotherapyModule.register(router, dataDir);
        com.medicore.modules.dentistry.DentistryModule.register(router, dataDir);
        com.medicore.modules.neonatology.NeonatologyModule.register(router, dataDir);
        com.medicore.modules.infectiousdisease.InfectiousDiseaseModule.register(router, dataDir);
        com.medicore.modules.immunology.ImmunologyModule.register(router, dataDir);
        com.medicore.modules.vascularsurgery.VascularSurgeryModule.register(router, dataDir);
        com.medicore.modules.thoracicsurgery.ThoracicSurgeryModule.register(router, dataDir);
        com.medicore.modules.palliativecare.PalliativeCareModule.register(router, dataDir);
        com.medicore.modules.sportsmedicine.SportsMedicineModule.register(router, dataDir);
    }
}
