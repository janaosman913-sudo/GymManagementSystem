/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author user
 */
package gymmembershipmangmentsystem.admin.service;

import gymmembershipmangmentsystem.admin.auth.AuthContext;
import gymmembershipmangmentsystem.admin.model.Member;
import gymmembershipmangmentsystem.admin.model.MembershipPlan;
import gymmembershipmangmentsystem.admin.model.Trainer;
import gymmembershipmangmentsystem.admin.storage.CsvStorage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminService {
    private final AuthContext authContext;
    private final CsvStorage storage;

    private final List<Member> members;
    private final List<Trainer> trainers;
    private final List<MembershipPlan> plans;

    public AdminService(AuthContext authContext, CsvStorage storage) {
        this.authContext = authContext;
        this.storage = storage;

       
        this.members = new ArrayList<>(storage.loadMembers());
        this.trainers = new ArrayList<>(storage.loadTrainers());
        this.plans = new ArrayList<>(storage.loadPlans());
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Member> searchMembers(String query) {
        String q = query == null ? "" : query.toLowerCase().trim();
        if (q.isEmpty()) return getMembers();

        List<Member> matches = new ArrayList<>();
        for (Member m : members) {
            if (m.getId().toLowerCase().contains(q)
                    || m.getFullName().toLowerCase().contains(q)
                    || m.getPhone().toLowerCase().contains(q)
                    || m.getEmail().toLowerCase().contains(q)) {
                matches.add(m);
            }
        }
        return matches;
    }

    public void addMember(Member m) {
        authContext.requireAdmin("addMember");
        members.add(m);
        storage.saveMembers(members);
    }

    public void updateMember(Member target, String id, String fullName, String phone, String email) {
        authContext.requireAdmin("updateMember");
        target.setId(id);
        target.setFullName(fullName);
        target.setPhone(phone);
        target.setEmail(email);
        storage.saveMembers(members);
    }

    public void deleteMember(Member m) {
        authContext.requireAdmin("deleteMember");
        members.remove(m);
        storage.saveMembers(members);
    }

    public List<Trainer> getTrainers() {
        return Collections.unmodifiableList(trainers);
    }

    public List<Trainer> searchTrainers(String query) {
        String q = query == null ? "" : query.toLowerCase().trim();
        if (q.isEmpty()) return getTrainers();

        List<Trainer> matches = new ArrayList<>();
        for (Trainer t : trainers) {
            if (t.getId().toLowerCase().contains(q)
                    || t.getName().toLowerCase().contains(q)
                    || t.getSpecialty().toLowerCase().contains(q)
                    || t.getPhone().toLowerCase().contains(q)) {
                matches.add(t);
            }
        }
        return matches;
    }

    public void addTrainer(Trainer t) {
        authContext.requireAdmin("addTrainer");
        trainers.add(t);
        storage.saveTrainers(trainers);
    }

    public void updateTrainer(Trainer target, String id, String name, String specialty, String phone) {
        authContext.requireAdmin("updateTrainer");
        target.setId(id);
        target.setName(name);
        target.setSpecialty(specialty);
        target.setPhone(phone);
        storage.saveTrainers(trainers);
    }

    public void deleteTrainer(Trainer t) {
        authContext.requireAdmin("deleteTrainer");
        trainers.remove(t);
        storage.saveTrainers(trainers);
    }

    public List<MembershipPlan> getPlans() {
        return Collections.unmodifiableList(plans);
    }

    public void createPlan(MembershipPlan p) {
        authContext.requireAdmin("createPlan");
        plans.add(p);
        storage.savePlans(plans);
    }

    public void updatePlan(MembershipPlan target, String planId, String planName, double price, int durationMonths) {
        authContext.requireAdmin("updatePlan");
        target.setPlanId(planId);
        target.setPlanName(planName);
        target.setPrice(price);
        target.setDurationMonths(durationMonths);
        storage.savePlans(plans);
    }
}