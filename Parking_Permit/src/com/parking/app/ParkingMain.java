package com.parking.app;
import com.parking.bean.PermitHolder;
import com.parking.bean.ParkingPermit;
import com.parking.service.ParkingService;
import com.parking.util.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Scanner;
public class ParkingMain {
    private static ParkingService service = new ParkingService();
    private static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Municipal Parking Permit System ---");
            System.out.println("1. Register Permit Holder");
            System.out.println("2. View Permit Holder");
            System.out.println("3. View All Permit Holders");
            System.out.println("4. Apply for New Permit");
            System.out.println("5. Renew Permit");
            System.out.println("6. Record Violation");
            System.out.println("7. View Permits by Holder");
            System.out.println("8. Deactivate/Remove Holder");
            System.out.println("9. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); 
            try {
                switch (choice) {
                    case 1 -> registerHolder();
                    case 2 -> viewHolder();
                    case 3 -> viewAllHolders();
                    case 4 -> applyPermit();
                    case 5 -> renewPermit();
                    case 6 -> recordViolation();
                    case 7 -> viewPermitsByHolder();
                    case 8 -> deactivateHolder();
                    case 9 -> { System.out.println("Exiting..."); System.exit(0); }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }} }
    private static void registerHolder() throws ValidationException {
        PermitHolder h = new PermitHolder();
        System.out.print("Permit Holder ID: "); h.setPermitHolderID(sc.nextLine());
        System.out.print("Full Name: "); h.setFullName(sc.nextLine());
        System.out.print("Holder Type: "); h.setHolderType(sc.nextLine());
        System.out.print("Address Line1: "); h.setAddressLine1(sc.nextLine());
        System.out.print("Address Line2: "); h.setAddressLine2(sc.nextLine());
        System.out.print("Ward Code: "); h.setWardCode(sc.nextLine());
        System.out.print("Mobile: "); h.setMobile(sc.nextLine());
        System.out.print("Email: "); h.setEmail(sc.nextLine());
        h.setStatus("ACTIVE");
        boolean ok = service.registerNewPermitHolder(h);
        System.out.println(ok ? "HOLDER REGISTERED" : "REGISTRATION FAILED");
    }
    private static void viewHolder() throws ValidationException {
        System.out.print("Enter Permit Holder ID: ");
        PermitHolder h = service.viewPermitHolderDetails(sc.nextLine());
        if (h != null) {
            System.out.println("Name: " + h.getFullName() + ", Status: " + h.getStatus() + ", Mobile: " + h.getMobile());
        } else System.out.println("Holder not found.");
    }
    private static void viewAllHolders() {
        List<PermitHolder> list = service.viewAllPermitHolders();
        for (PermitHolder h : list) {
            System.out.println(h.getPermitHolderID() + " | " + h.getFullName() + " | " + h.getStatus());
        }
    }
    private static void applyPermit() throws ValidationException, java.sql.SQLException {
        ParkingPermit p = new ParkingPermit();
        System.out.print("Permit ID: "); p.setPermitID(sc.nextLine());
        System.out.print("Holder ID: "); p.setPermitHolderID(sc.nextLine());
        System.out.print("Vehicle Reg No: "); p.setVehicleRegNo(sc.nextLine());
        System.out.print("Vehicle Type: "); p.setVehicleType(sc.nextLine());
        System.out.print("Zone Code: "); p.setZoneCode(sc.nextLine());
        Date start = new Date(System.currentTimeMillis());
        System.out.print("Permit Duration in Days: "); int days = sc.nextInt(); sc.nextLine();
        Date end = new Date(System.currentTimeMillis() + (long)days*24*60*60*1000);
        p.setPermitStartDate(start); p.setPermitEndDate(end); p.setPermitStatus("ACTIVE");
        p.setViolationCount(0); p.setOutstandingFineAmount(new BigDecimal("0.00"));
        boolean ok = service.applyForNewPermit(p);
        System.out.println(ok ? "PERMIT CREATED" : "PERMIT CREATION FAILED");
    }
    private static void renewPermit() throws ValidationException, java.sql.SQLException {
        System.out.print("Permit ID: "); String pid = sc.nextLine();
        System.out.print("Additional Days to Renew: "); int days = sc.nextInt(); sc.nextLine();
        ParkingPermit p = service.viewParkingPermitDetails(pid);
        if (p == null) { System.out.println("Permit not found."); return; }
        Date newEnd = new Date(p.getPermitEndDate().getTime() + (long)days*24*60*60*1000);
        boolean ok = service.renewPermit(pid, newEnd);
        System.out.println(ok ? "PERMIT RENEWED" : "RENEWAL FAILED");
    }

    private static void recordViolation() throws ValidationException, FineProcessingException, java.sql.SQLException {
        System.out.print("Permit ID: "); String pid = sc.nextLine();
        System.out.print("Fine Amount: "); BigDecimal fine = sc.nextBigDecimal(); sc.nextLine();
        boolean ok = service.recordViolation(pid, fine);
        System.out.println(ok ? "VIOLATION RECORDED" : "FAILED");
    }
    private static void viewPermitsByHolder() throws ValidationException {
        System.out.print("Permit Holder ID: "); String hid = sc.nextLine();
        List<ParkingPermit> list = service.viewPermitsByHolder(hid);
        for (ParkingPermit p : list) {
            System.out.println(p.getPermitID() + " | " + p.getVehicleRegNo() + " | " + p.getPermitStatus());
        } }
    private static void deactivateHolder() throws ValidationException, ActivePermitOrFineExistsException {
        System.out.print("Permit Holder ID: "); String hid = sc.nextLine();
        boolean ok = service.deactivateOrRemovePermitHolder(hid);
        System.out.println(ok ? "HOLDER DEACTIVATED" : "DEACTIVATION FAILED");
    }}
