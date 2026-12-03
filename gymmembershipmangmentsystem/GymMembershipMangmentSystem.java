/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package gymmembershipmangmentsystem;

/**
 *
 * @author user
 */


import gymmembershipmangmentsystem.admin.ui.AdminDashboardFrame;
import javax.swing.SwingUtilities;

public class GymMembershipMangmentSystem {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminDashboardFrame().setVisible(true);
        });
    }
}