package com.uchealth.braintumor.service;

import com.uchealth.braintumor.model.DiagnosisPathology;
import com.uchealth.braintumor.model.Patient;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ClassifierService {

    public enum Target {
        GRADE("WHO grade"), HISTOLOGY("Histological class");
        private final String label;
        Target(String label) { this.label = label; }
        public String label() { return label; }
    }

    public record Input(Integer age, String idh, String mgmt, String codeletion, String tert,
                        String egfr, String location, Double ki67, Double sizeCm) {
        public boolean isEmpty() {
            return age == null && idh == null && mgmt == null && codeletion == null && tert == null
                && egfr == null && location == null && ki67 == null && sizeCm == null;
        }
    }

    public record Prediction(String label, double probability) {}

    /** accuracy and baseline are fractions from 0 to 1. */
    public record Outcome(List<Prediction> top, double accuracy, double baseline, int rows, int classes) {}

    public record Options(List<String> idh, List<String> mgmt, List<String> codeletion,
                          List<String> tert, List<String> egfr, List<String> location) {}

    private static final int NUM = 3;   // age, Ki-67, size
    private static final int CAT = 6;   // IDH, MGMT, 1p/19q, TERT, EGFR, location

    private final PatientService patients;
    private final DiagnosisPathologyService pathology;

    public ClassifierService(PatientService patients, DiagnosisPathologyService pathology) {
        this.patients = patients;
        this.pathology = pathology;
    }

    public Options options() {
        List<DiagnosisPathology> all = pathology.getAll();
        return new Options(
                distinct(all, DiagnosisPathology::getIdhMutationStatus),
                distinct(all, DiagnosisPathology::getMgmtStatus),                    // ASSUMED getter
                distinct(all, DiagnosisPathology::get_1p19qCodeletionStatus),        // ASSUMED getter name
                distinct(all, DiagnosisPathology::getTertPromoterStatus),            // ASSUMED getter
                distinct(all, DiagnosisPathology::getEgfrAmplificationStatus),       // ASSUMED getter
                distinct(all, DiagnosisPathology::getTumorLocationPrimary));         // ASSUMED getter
    }

    public Outcome classify(Target target, Input in) {
        List<Row> rows = trainingRows(target);
        if (rows.isEmpty()) return new Outcome(List.of(), 0, 0, 0, 0);

        Row q = new Row(null);
        q.num[0] = in.age() == null ? null : in.age().doubleValue();
        q.num[1] = in.ki67();
        q.num[2] = in.sizeCm();
        q.cat[0] = in.idh();  q.cat[1] = in.mgmt(); q.cat[2] = in.codeletion();
        q.cat[3] = in.tert(); q.cat[4] = in.egfr(); q.cat[5] = in.location();

        Map<String, Double> probs = new Model(rows).predict(q);
        List<Prediction> top = probs.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(4).map(e -> new Prediction(e.getKey(), e.getValue())).toList();

        // leave-one-out: train without one patient, predict that patient, count the hits
        int hits = 0;
        for (int i = 0; i < rows.size(); i++) {
            List<Row> rest = new ArrayList<>(rows);
            Row held = rest.remove(i);
            Map<String, Double> p = new Model(rest).predict(held);
            String guess = Collections.max(p.entrySet(), Map.Entry.comparingByValue()).getKey();
            if (guess.equals(held.label)) hits++;
        }
        Map<String, Long> counts = rows.stream().collect(Collectors.groupingBy(r -> r.label, Collectors.counting()));
        double baseline = Collections.max(counts.values()) / (double) rows.size();

        return new Outcome(top, hits / (double) rows.size(), baseline, rows.size(), counts.size());
    }

    // ---- training data ----

    private List<Row> trainingRows(Target target) {
        Map<Integer, Patient> byId = patients.getAll().stream()
                .collect(Collectors.toMap(Patient::getId, p -> p, (a, b) -> a));     // ASSUMED: id is int/Integer
        List<Row> rows = new ArrayList<>();
        for (DiagnosisPathology d : pathology.getAll()) {
            String label = target == Target.GRADE ? d.getWhoTumorGrade() : d.getWhoHistologicalClass();
            if (label == null || label.isBlank()) continue;
            Row r = new Row(label);
            Patient p = byId.get(d.getPatientId());
            Integer age = p == null ? null : SimilarPatientService.ageAtDiagnosis(p, d);
            r.num[0] = age == null ? null : age.doubleValue();
            r.num[1] = (double) d.getMlbKi67ImmunostainPercentage();
            r.num[2] = (double) d.getTumorSizeMaxCm();
            r.cat[0] = d.getIdhMutationStatus();
            r.cat[1] = d.getMgmtStatus();
            r.cat[2] = d.get_1p19qCodeletionStatus();
            r.cat[3] = d.getTertPromoterStatus();
            r.cat[4] = d.getEgfrAmplificationStatus();
            r.cat[5] = d.getTumorLocationPrimary();
            rows.add(r);
        }
        return rows;
    }

    private static List<String> distinct(List<DiagnosisPathology> rows, Function<DiagnosisPathology, String> f) {
        return rows.stream().map(f).filter(v -> v != null && !v.isBlank()).distinct().sorted().toList();
    }

    private static final class Row {
        final String label;
        final Double[] num = new Double[NUM];
        final String[] cat = new String[CAT];
        Row(String label) { this.label = label; }
    }

    /** Naive Bayes: class prior, Gaussian for numbers, smoothed counts for categories. */
    private static final class Model {
        final Map<String, Integer> classN = new HashMap<>();
        final Map<String, double[]> sum = new HashMap<>(), sumSq = new HashMap<>();
        final Map<String, int[]> cnt = new HashMap<>();
        final Map<String, Integer> catCount = new HashMap<>(), catTotal = new HashMap<>();
        final List<Set<String>> vocab = new ArrayList<>();
        final double[] globalVar = new double[NUM];
        final int total;

        Model(List<Row> rows) {
            total = rows.size();
            for (int f = 0; f < CAT; f++) vocab.add(new HashSet<>());
            double[] gs = new double[NUM], gss = new double[NUM]; int[] gc = new int[NUM];

            for (Row r : rows) {
                classN.merge(r.label, 1, Integer::sum);
                double[] s = sum.computeIfAbsent(r.label, k -> new double[NUM]);
                double[] ss = sumSq.computeIfAbsent(r.label, k -> new double[NUM]);
                int[] c = cnt.computeIfAbsent(r.label, k -> new int[NUM]);
                for (int f = 0; f < NUM; f++) {
                    if (r.num[f] == null) continue;
                    s[f] += r.num[f]; ss[f] += r.num[f] * r.num[f]; c[f]++;
                    gs[f] += r.num[f]; gss[f] += r.num[f] * r.num[f]; gc[f]++;
                }
                for (int f = 0; f < CAT; f++) {
                    if (r.cat[f] == null || r.cat[f].isBlank()) continue;
                    vocab.get(f).add(r.cat[f]);
                    catCount.merge(r.label + "|" + f + "|" + r.cat[f], 1, Integer::sum);
                    catTotal.merge(r.label + "|" + f, 1, Integer::sum);
                }
            }
            for (int f = 0; f < NUM; f++) {
                double mean = gc[f] == 0 ? 0 : gs[f] / gc[f];
                globalVar[f] = gc[f] == 0 ? 1 : Math.max(gss[f] / gc[f] - mean * mean, 1e-3);
            }
        }

        Map<String, Double> predict(Row q) {
            Map<String, Double> logp = new LinkedHashMap<>();
            for (String label : classN.keySet()) {
                double lp = Math.log((classN.get(label) + 1.0) / (total + classN.size()));
                for (int f = 0; f < NUM; f++) {
                    int n = cnt.get(label)[f];
                    if (q.num[f] == null || n == 0) continue;
                    double mean = sum.get(label)[f] / n;
                    double var = Math.max(sumSq.get(label)[f] / n - mean * mean, globalVar[f] * 0.1);
                    double d = q.num[f] - mean;
                    lp += -0.5 * Math.log(2 * Math.PI * var) - d * d / (2 * var);
                }
                for (int f = 0; f < CAT; f++) {
                    if (q.cat[f] == null || q.cat[f].isBlank()) continue;
                    int c = catCount.getOrDefault(label + "|" + f + "|" + q.cat[f], 0);
                    int t = catTotal.getOrDefault(label + "|" + f, 0);
                    lp += Math.log((c + 1.0) / (t + vocab.get(f).size() + 1.0));
                }
                logp.put(label, lp);
            }
            double max = Collections.max(logp.values()), norm = 0;
            for (var e : logp.entrySet()) { e.setValue(Math.exp(e.getValue() - max)); norm += e.getValue(); }
            for (var e : logp.entrySet()) e.setValue(e.getValue() / norm);
            return logp;
        }
    }
}