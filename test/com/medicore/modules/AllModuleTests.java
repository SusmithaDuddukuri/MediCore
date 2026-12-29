package com.medicore.modules;

import java.nio.file.Path;

public final class AllModuleTests {
    private AllModuleTests() { }

    public static void run(Path dataDir) {
        com.medicore.modules.cardiology.CardiologyTests.run(dataDir);
        com.medicore.modules.neurology.NeurologyTests.run(dataDir);
        com.medicore.modules.orthopedics.OrthopedicsTests.run(dataDir);
        com.medicore.modules.pediatrics.PediatricsTests.run(dataDir);
        com.medicore.modules.oncology.OncologyTests.run(dataDir);
        com.medicore.modules.radiology.RadiologyTests.run(dataDir);
        com.medicore.modules.pathology.PathologyTests.run(dataDir);
        com.medicore.modules.dermatology.DermatologyTests.run(dataDir);
        com.medicore.modules.psychiatry.PsychiatryTests.run(dataDir);
        com.medicore.modules.nephrology.NephrologyTests.run(dataDir);
        com.medicore.modules.urology.UrologyTests.run(dataDir);
        com.medicore.modules.gastroenterology.GastroenterologyTests.run(dataDir);
        com.medicore.modules.pulmonology.PulmonologyTests.run(dataDir);
        com.medicore.modules.endocrinology.EndocrinologyTests.run(dataDir);
        com.medicore.modules.rheumatology.RheumatologyTests.run(dataDir);
        com.medicore.modules.ophthalmology.OphthalmologyTests.run(dataDir);
        com.medicore.modules.otolaryngology.OtolaryngologyTests.run(dataDir);
        com.medicore.modules.gynecology.GynecologyTests.run(dataDir);
        com.medicore.modules.obstetrics.ObstetricsTests.run(dataDir);
        com.medicore.modules.anesthesiology.AnesthesiologyTests.run(dataDir);
        com.medicore.modules.emergency.EmergencyTests.run(dataDir);
        com.medicore.modules.intensivecare.IntensiveCareTests.run(dataDir);
        com.medicore.modules.generalsurgery.GeneralSurgeryTests.run(dataDir);
        com.medicore.modules.plasticsurgery.PlasticSurgeryTests.run(dataDir);
        com.medicore.modules.neurosurgery.NeurosurgeryTests.run(dataDir);
        com.medicore.modules.hematology.HematologyTests.run(dataDir);
        com.medicore.modules.geriatrics.GeriatricsTests.run(dataDir);
        com.medicore.modules.physiotherapy.PhysiotherapyTests.run(dataDir);
        com.medicore.modules.dentistry.DentistryTests.run(dataDir);
        com.medicore.modules.neonatology.NeonatologyTests.run(dataDir);
        com.medicore.modules.infectiousdisease.InfectiousDiseaseTests.run(dataDir);
        com.medicore.modules.immunology.ImmunologyTests.run(dataDir);
        com.medicore.modules.vascularsurgery.VascularSurgeryTests.run(dataDir);
        com.medicore.modules.thoracicsurgery.ThoracicSurgeryTests.run(dataDir);
        com.medicore.modules.palliativecare.PalliativeCareTests.run(dataDir);
        com.medicore.modules.sportsmedicine.SportsMedicineTests.run(dataDir);
    }
}
