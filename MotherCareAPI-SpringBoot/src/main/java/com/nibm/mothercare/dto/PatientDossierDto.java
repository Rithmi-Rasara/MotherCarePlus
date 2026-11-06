package com.nibm.mothercare.dto;

import com.nibm.mothercare.entity.*;

import java.util.List;

public class PatientDossierDto {
    private MotherDto mother;
    private Pregnancy pregnancy;
    private List<HealthRecord> healthRecords;
    private List<BabyGrowth> babyGrowths;
    private List<DiagnosisDetail> diagnoses;
    private List<MedicalReport> medicalReports;
    private List<Vaccination> vaccinations;
    private List<AppointmentDto> appointments;
    private List<SymptomReport> symptomReports;

    public static class DiagnosisDetail {
        private Diagnosis diagnosis;
        private List<Prescription> prescriptions;

        public DiagnosisDetail(Diagnosis diagnosis, List<Prescription> prescriptions) {
            this.diagnosis = diagnosis;
            this.prescriptions = prescriptions;
        }

        public Diagnosis getDiagnosis() { return diagnosis; }
        public void setDiagnosis(Diagnosis diagnosis) { this.diagnosis = diagnosis; }
        public List<Prescription> getPrescriptions() { return prescriptions; }
        public void setPrescriptions(List<Prescription> prescriptions) { this.prescriptions = prescriptions; }
    }

    public MotherDto getMother() { return mother; }
    public void setMother(MotherDto mother) { this.mother = mother; }
    public Pregnancy getPregnancy() { return pregnancy; }
    public void setPregnancy(Pregnancy pregnancy) { this.pregnancy = pregnancy; }
    public List<HealthRecord> getHealthRecords() { return healthRecords; }
    public void setHealthRecords(List<HealthRecord> healthRecords) { this.healthRecords = healthRecords; }
    public List<BabyGrowth> getBabyGrowths() { return babyGrowths; }
    public void setBabyGrowths(List<BabyGrowth> babyGrowths) { this.babyGrowths = babyGrowths; }
    public List<DiagnosisDetail> getDiagnoses() { return diagnoses; }
    public void setDiagnoses(List<DiagnosisDetail> diagnoses) { this.diagnoses = diagnoses; }
    public List<MedicalReport> getMedicalReports() { return medicalReports; }
    public void setMedicalReports(List<MedicalReport> medicalReports) { this.medicalReports = medicalReports; }
    public List<Vaccination> getVaccinations() { return vaccinations; }
    public void setVaccinations(List<Vaccination> vaccinations) { this.vaccinations = vaccinations; }
    public List<AppointmentDto> getAppointments() { return appointments; }
    public void setAppointments(List<AppointmentDto> appointments) { this.appointments = appointments; }
    public List<SymptomReport> getSymptomReports() { return symptomReports; }
    public void setSymptomReports(List<SymptomReport> symptomReports) { this.symptomReports = symptomReports; }
}
