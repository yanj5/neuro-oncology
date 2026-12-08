package com.uchealth.braintumor.service;

import com.uchealth.braintumor.model.DiagnosisPathology;
import com.uchealth.braintumor.model.Patient;                // ASSUMED class name
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SimilarPatientService {

    /** What the user typed in. Empty fields are null and are ignored. */
    public record Query(Integer age, String histology, String grade, String idh,
                        String mgmt, String location, Double ki67, Double sizeCm) {
        public boolean isEmpty() {
            return age == null && histology == null && grade == null && idh == null
                && mgmt == null && location == null && ki67 == null && sizeCm == null;
        }
    }

    public record Result(int patientId, double similarity, Integer age, String gender,
                         String histology, String grade, String idh, String mgmt,
                         String location, double ki67, double sizeCm,
                         boolean deceased, LocalDate lastFollowUp) {}

    public record Options(List<String> histology, List<String> grade, List<String> idh,
                          List<String> mgmt, List<String> location) {}

    private final PatientService patients;
    private final DiagnosisPathologyService pathology;

    public SimilarPatientService(PatientService patients, DiagnosisPathologyService pathology) {
        this.patients = patients;
        this.pathology = pathology;
    }

    /** Values for the drop-downs, taken from the data. */
    public Options options() {
        List<DiagnosisPathology> all = pathology.getAll();
        return new Options(
                distinct(all, DiagnosisPathology::getWhoHistologicalClass),
                distinct(all, DiagnosisPathology::getWhoTumorGrade),
                distinct(all, DiagnosisPathology::getIdhMutationStatus),
                distinct(all, DiagnosisPathology::getMgmtStatus),                 // ASSUMED getter
                distinct(all, DiagnosisPathology::getTumorLocationPrimary));      // ASSUMED getter
    }

    public List<Result> findSimilar(Query q, int k) {
        Map<Integer, Patient> byId = patients.getAll().stream()
                .collect(Collectors.toMap(Patient::getId, p -> p, (a, b) -> a));  // ASSUMED: id is int/Integer

        List<Result> out = new ArrayList<>();
        for (DiagnosisPathology d : pathology.getAll()) {
            Patient p = byId.get(d.getPatientId());
            if (p == null) continue;
            Integer age = ageAtDiagnosis(p, d);

            Score s = new Score();
            s.num(q.age() == null ? null : q.age().doubleValue(), age == null ? null : age.doubleValue(), 40, 1.5);
            s.cat(q.histology(), d.getWhoHistologicalClass(), 3);
            s.cat(q.grade(), d.getWhoTumorGrade(), 2);
            s.cat(q.idh(), d.getIdhMutationStatus(), 2);
            s.cat(q.mgmt(), d.getMgmtStatus(), 1);
            s.cat(q.location(), d.getTumorLocationPrimary(), 1.5);
            s.num(q.ki67(), (double) d.getMlbKi67ImmunostainPercentage(), 60, 1);
            s.num(q.sizeCm(), (double) d.getTumorSizeMaxCm(), 6, 1);
            if (s.weight == 0) continue;

            boolean deceased = p.getDeathDate() != null
                    || "deceased".equalsIgnoreCase(p.getVitalStatus());           // ASSUMED getters
            out.add(new Result(p.getId(), s.value(), age, p.getGender(),
                    d.getWhoHistologicalClass(), d.getWhoTumorGrade(), d.getIdhMutationStatus(),
                    d.getMgmtStatus(), d.getTumorLocationPrimary(),
                    d.getMlbKi67ImmunostainPercentage(), d.getTumorSizeMaxCm(),
                    deceased, p.getLastFollowUpDate()));                          // ASSUMED getter
        }
        out.sort(Comparator.comparingDouble(Result::similarity).reversed());
        return out.stream().limit(k).toList();
    }

    // ---- helpers ----

    static Integer ageAtDiagnosis(Patient p, DiagnosisPathology d) {
        if (p.getAgeFirstDiagnosis() != null) return p.getAgeFirstDiagnosis();    // ASSUMED: Integer
        if (p.getDob() != null && d.getDiagnosisDate() != null) {                 // ASSUMED: LocalDate
            return Period.between(p.getDob(), d.getDiagnosisDate()).getYears();
        }
        return null;
    }

    private static List<String> distinct(List<DiagnosisPathology> rows,
                                         java.util.function.Function<DiagnosisPathology, String> f) {
        return rows.stream().map(f).filter(v -> v != null && !v.isBlank())
                .distinct().sorted().toList();
    }

    /** Weighted average of per-field matches. A field the user left empty, or the patient lacks, is skipped. */
    private static final class Score {
        double sum, weight;

        void num(Double wanted, Double actual, double range, double w) {
            if (wanted == null || actual == null) return;
            sum += w * (1 - Math.min(1, Math.abs(wanted - actual) / range));
            weight += w;
        }

        void cat(String wanted, String actual, double w) {
            if (wanted == null || actual == null || actual.isBlank()) return;
            sum += w * (wanted.equalsIgnoreCase(actual) ? 1 : 0);
            weight += w;
        }

        double value() { return weight == 0 ? 0 : sum / weight; }
    }
}