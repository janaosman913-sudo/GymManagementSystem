/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gymmembershipmangmentsystem.admin.storage;

/**
 *
 * @author user
 */


import gymmembershipmangmentsystem.admin.model.Member;
import gymmembershipmangmentsystem.admin.model.MembershipPlan;
import gymmembershipmangmentsystem.admin.model.Trainer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path MEMBERS_FILE = DATA_DIR.resolve("members.csv");
    private static final Path TRAINERS_FILE = DATA_DIR.resolve("trainers.csv");
    private static final Path PLANS_FILE = DATA_DIR.resolve("plans.csv");

    public CsvStorage() {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create data directory: " + DATA_DIR, e);
        }
    }

    public List<Member> loadMembers() {
        if (!Files.exists(MEMBERS_FILE)) {
            List<Member> defaults = List.of(
                new Member("M001", "Ahmed Hassan", "01012345678", "ahmed@example.com"),
                new Member("M002", "Sara Mahmoud", "01198765432", "sara@example.com")
            );
            saveMembers(defaults);
            return new ArrayList<>(defaults);
        }

        List<Member> result = new ArrayList<>();
        for (String line : readLinesSkipHeader(MEMBERS_FILE)) {
            String[] cols = parseCsvLine(line);
            if (cols.length >= 4) {
                result.add(new Member(cols[0], cols[1], cols[2], cols[3]));
            }
        }
        return result;
    }

    public void saveMembers(List<Member> members) {
        List<String> lines = new ArrayList<>();
        lines.add("id,fullName,phone,email");
        for (Member m : members) {
            lines.add(toCsvRow(m.getId(), m.getFullName(), m.getPhone(), m.getEmail()));
        }
        writeLines(MEMBERS_FILE, lines);
    }

    public List<Trainer> loadTrainers() {
        if (!Files.exists(TRAINERS_FILE)) {
            List<Trainer> defaults = List.of(
                new Trainer("T001", "Coach Omar", "Strength & Conditioning", "01234567890"),
                new Trainer("T002", "Coach Nada", "Cardio & HIIT", "01555667788")
            );
            saveTrainers(defaults);
            return new ArrayList<>(defaults);
        }

        List<Trainer> result = new ArrayList<>();
        for (String line : readLinesSkipHeader(TRAINERS_FILE)) {
            String[] cols = parseCsvLine(line);
            if (cols.length >= 4) {
                result.add(new Trainer(cols[0], cols[1], cols[2], cols[3]));
            }
        }
        return result;
    }

    public void saveTrainers(List<Trainer> trainers) {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,specialty,phone");
        for (Trainer t : trainers) {
            lines.add(toCsvRow(t.getId(), t.getName(), t.getSpecialty(), t.getPhone()));
        }
        writeLines(TRAINERS_FILE, lines);
    }

    public List<MembershipPlan> loadPlans() {
        if (!Files.exists(PLANS_FILE)) {
            List<MembershipPlan> defaults = List.of(
                new MembershipPlan("P001", "Monthly Basic", 500.0, 1),
                new MembershipPlan("P002", "Quarterly Pro", 1350.0, 3),
                new MembershipPlan("P003", "Annual VIP", 4800.0, 12)
            );
            savePlans(defaults);
            return new ArrayList<>(defaults);
        }

        List<MembershipPlan> result = new ArrayList<>();
        for (String line : readLinesSkipHeader(PLANS_FILE)) {
            String[] cols = parseCsvLine(line);
            if (cols.length >= 4) {
                double price = Double.parseDouble(cols[2]);
                int duration = Integer.parseInt(cols[3]);
                result.add(new MembershipPlan(cols[0], cols[1], price, duration));
            }
        }
        return result;
    }

    public void savePlans(List<MembershipPlan> plans) {
        List<String> lines = new ArrayList<>();
        lines.add("planId,planName,price,durationMonths");
        for (MembershipPlan p : plans) {
            lines.add(toCsvRow(
                p.getPlanId(),
                p.getPlanName(),
                String.valueOf(p.getPrice()),
                String.valueOf(p.getDurationMonths())
            ));
        }
        writeLines(PLANS_FILE, lines);
    }

    private List<String> readLinesSkipHeader(Path file) {
        try {
            List<String> all = Files.readAllLines(file, StandardCharsets.UTF_8);
            if (all.size() <= 1) return List.of();
            return all.subList(1, all.size());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read CSV file: " + file, e);
        }
    }

    private void writeLines(Path file, List<String> lines) {
        try {
            Files.write(file, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write CSV file: " + file, e);
        }
    }

    private String toCsvRow(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            String val = fields[i] == null ? "" : fields[i];
            String escaped = val.replace("\"", "\"\"");
            sb.append('"').append(escaped).append('"');
        }
        return sb.toString();
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}