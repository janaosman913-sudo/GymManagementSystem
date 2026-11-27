/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gymmanagmentsystem;

/**
 *
 * @author Jana Ismail
 */

public class MemberManager {
    private Member[] members = new Member[100];
    private int count = 0;
    public void addMember(Member m) {
        members[count] = m;
        count++;
        System.out.println("added member " + m.getName());
    }
    public void viewMembers() {
        if (count == 0) {
            System.out.println("no members");
        }
        for (int i = 0; i < count; i++) {
            System.out.println(members[i]);
        }
    }
    public Member findMemberById(String id) {
        for (int i = 0; i < count; i++) {
            if (members[i].getId().equals(id)) {
                return members[i];
            }
        }
        return null;
    }
    public Member[] searchMembersByName(String name) {
        Member[] arr = new Member[count];
        int c = 0;
        for (int i = 0; i < count; i++) {
            if (members[i].getName().contains(name)) {
                arr[c] = members[i];
                c++;
            }
        }
        Member[] res = new Member[c];
        for (int i = 0; i < c; i++) {
            res[i] = arr[i];
        }
        return res;
    }
    public void updateMember(String id, String name, String phone, String email, String planId, String status) {
        Member m = findMemberById(id);
        if (m != null) {
            if (!name.equals("")) m.setName(name);
            if (!phone.equals("")) m.setPhone(phone);
            if (!email.equals("")) m.setEmail(email);
            if (!planId.equals("")) m.setPlanId(planId);
            if (!status.equals("")) m.setStatus(status);
            System.out.println("updated");
        } else {
            System.out.println("not found");
        }
    }
    public void deleteMember(String id) {
        int idx = -1;
        for (int i = 0; i < count; i++) {
            if (members[i].getId().equals(id)) {
                idx = i;
            }
        }
        if (idx != -1) {
            for (int i = idx; i < count - 1; i++) {
                members[i] = members[i + 1];
            }
            count--;
            System.out.println("deleted");
        } else {
            System.out.println("not found");
        }
    }
    public Member[] getMembers() {
        return members;
    }
}