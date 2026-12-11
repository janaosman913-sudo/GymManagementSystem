package javaoop;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

class Membership {
    private String memberId;
    private String memberName;
    private String planName;
    private String status;

    public Membership(String memberId, String memberName, String planName, String status) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.planName = planName;
        this.status = status;
    }

    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getPlanName() { return planName; }
    public String getStatus() { return status; }
}

class Payment {
    private String paymentId;
    private String memberId;
    private double amount;
    private LocalDate paymentDate;

    public Payment(String paymentId, String memberId, double amount, LocalDate paymentDate) {
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public String getPaymentId() { return paymentId; }
    public String getMemberId() { return memberId; }
    public double getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
}

class TrainingSession {
    private String sessionId;
    private String trainerId;
    private String trainerName;
    private String memberId;

    public TrainingSession(String sessionId, String trainerId, String trainerName, String memberId) {
        this.sessionId = sessionId;
        this.trainerId = trainerId;
        this.trainerName = trainerName;
        this.memberId = memberId;
    }

    public String getSessionId() { return sessionId; }
    public String getTrainerId() { return trainerId; }
    public String getTrainerName() { return trainerName; }
    public String getMemberId() { return memberId; }
}

public class Reporting {
    private List<Membership> memberships;
    private List<Payment> payments;
    private List<TrainingSession> sessions;

    public Reporting() {
        this.memberships = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.sessions = new ArrayList<>();
    }

    public Reporting(List<Membership> memberships, List<Payment> payments, List<TrainingSession> sessions) {
        this.memberships = memberships;
        this.payments = payments;
        this.sessions = sessions;
    }

    public void loadMembershipsFromFile(String filePath) throws IOException {
        memberships.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    memberships.add(new Membership(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim()));
                }
            }
        }
    }

    public void loadPaymentsFromFile(String filePath) throws IOException {
        payments.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    payments.add(new Payment(parts[0].trim(), parts[1].trim(), Double.parseDouble(parts[2].trim()), LocalDate.parse(parts[3].trim())));
                }
            }
        }
    }

    public void loadSessionsFromFile(String filePath) throws IOException {
        sessions.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    sessions.add(new TrainingSession(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim()));
                }
            }
        }
    }

    public String generateMembershipReport(String userRole, String statusFilter) {
        if (!"ADMIN".equalsIgnoreCase(userRole)) {
            return "Access Denied: Admin privileges required.";
        }

        StringBuilder report = new StringBuilder();
        int count = 0;
        for (Membership m : memberships) {
            if (statusFilter.equalsIgnoreCase("ALL") || m.getStatus().equalsIgnoreCase(statusFilter)) {
                report.append(m.getMemberId()).append(" | ")
                      .append(m.getMemberName()).append(" | ")
                      .append(m.getPlanName()).append(" | ")
                      .append(m.getStatus()).append("\n");
                count++;
            }
        }
        report.append("Total: ").append(count);
        return report.toString();
    }

    public String generatePaymentReportByDate(String userRole, LocalDate startDate, LocalDate endDate) {
        if (!"ADMIN".equalsIgnoreCase(userRole)) {
            return "Access Denied: Admin privileges required.";
        }

        StringBuilder report = new StringBuilder();
        double totalAmount = 0;
        for (Payment p : payments) {
            if (!p.getPaymentDate().isBefore(startDate) && !p.getPaymentDate().isAfter(endDate)) {
                report.append(p.getPaymentId()).append(" | ")
                      .append(p.getMemberId()).append(" | ")
                      .append(p.getAmount()).append(" | ")
                      .append(p.getPaymentDate()).append("\n");
                totalAmount += p.getAmount();
            }
        }
        report.append("Total Revenue: ").append(totalAmount);
        return report.toString();
    }

    public String generateTrainerReport(String userRole) {
        if (!"ADMIN".equalsIgnoreCase(userRole)) {
            return "Access Denied: Admin privileges required.";
        }

        Map<String, Integer> sessionCount = new LinkedHashMap<>();
        for (TrainingSession s : sessions) {
            String key = s.getTrainerId() + " - " + s.getTrainerName();
            sessionCount.put(key, sessionCount.getOrDefault(key, 0) + 1);
        }

        StringBuilder report = new StringBuilder();
        for (Map.Entry<String, Integer> entry : sessionCount.entrySet()) {
            report.append(entry.getKey()).append(" : ").append(entry.getValue()).append(" sessions\n");
        }
        return report.toString();
    }

    public void exportReportToFile(String filePath, String reportContent) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write(reportContent);
        }
    }
} 
