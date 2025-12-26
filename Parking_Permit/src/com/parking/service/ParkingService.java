package com.parking.service;
import com.parking.bean.PermitHolder;
import com.parking.bean.ParkingPermit;
import com.parking.dao.PermitHolderDAO;
import com.parking.dao.ParkingPermitDAO;
import com.parking.util.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class ParkingService {

    private PermitHolderDAO holderDAO = new PermitHolderDAO();
    private ParkingPermitDAO permitDAO = new ParkingPermitDAO();

    // View holder details
    public PermitHolder viewPermitHolderDetails(String permitHolderID) throws ValidationException {
        if (permitHolderID == null || permitHolderID.isEmpty())
            throw new ValidationException("Permit Holder ID cannot be empty.");
        return holderDAO.findPermitHolder(permitHolderID);
    }

    // View all holders
    public List<PermitHolder> viewAllPermitHolders() {
        return holderDAO.viewAllPermitHolders();
    }

    // Register new permit holder
    public boolean registerNewPermitHolder(PermitHolder holder) throws ValidationException {
        if (holder.getPermitHolderID() == null || holder.getPermitHolderID().isEmpty())
            throw new ValidationException("Permit Holder ID is required.");
        if (holder.getFullName() == null || holder.getFullName().isEmpty())
            throw new ValidationException("Full Name is required.");
        if (holder.getHolderType() == null || holder.getHolderType().isEmpty())
            throw new ValidationException("Holder Type is required.");
        if (holder.getAddressLine1() == null || holder.getAddressLine1().isEmpty())
            throw new ValidationException("Address Line1 is required.");
        if (holder.getWardCode() == null || holder.getWardCode().isEmpty())
            throw new ValidationException("Ward Code is required.");
        if (holder.getMobile() == null || !holder.getMobile().matches("\\d{7,15}"))
            throw new ValidationException("Invalid Mobile number.");
        if (holderDAO.findPermitHolder(holder.getPermitHolderID()) != null)
            throw new ValidationException("Permit Holder ID already exists.");

        if (holder.getStatus() == null || holder.getStatus().isEmpty())
            holder.setStatus("ACTIVE");

        return holderDAO.insertPermitHolder(holder);
    }

    // View parking permit
    public ParkingPermit viewParkingPermitDetails(String permitID) throws ValidationException {
        if (permitID == null || permitID.isEmpty())
            throw new ValidationException("Permit ID cannot be empty.");
        return permitDAO.findParkingPermit(permitID);
    }

    // View all permits of a holder
    public List<ParkingPermit> viewPermitsByHolder(String permitHolderID) throws ValidationException {
        if (permitHolderID == null || permitHolderID.isEmpty())
            throw new ValidationException("Permit Holder ID cannot be empty.");
        return permitDAO.findPermitsByHolder(permitHolderID);
    }

    // Apply for new permit
    public boolean applyForNewPermit(ParkingPermit permit) throws ValidationException, SQLException {
        if (permit.getPermitID() == null || permit.getPermitID().isEmpty())
            throw new ValidationException("Permit ID is required.");
        if (permit.getPermitHolderID() == null || permit.getPermitHolderID().isEmpty())
            throw new ValidationException("Permit Holder ID is required.");
        if (permit.getVehicleRegNo() == null || permit.getVehicleRegNo().isEmpty())
            throw new ValidationException("Vehicle Reg No is required.");
        if (permit.getVehicleType() == null || permit.getVehicleType().isEmpty())
            throw new ValidationException("Vehicle Type is required.");
        if (permit.getZoneCode() == null || permit.getZoneCode().isEmpty())
            throw new ValidationException("Zone Code is required.");
        if (permit.getPermitStartDate() == null || permit.getPermitEndDate() == null)
            throw new ValidationException("Permit dates are required.");
        if (permit.getPermitEndDate().before(permit.getPermitStartDate()))
            throw new ValidationException("Permit End Date must be after Start Date.");

        PermitHolder holder = holderDAO.findPermitHolder(permit.getPermitHolderID());
        if (holder == null || !"ACTIVE".equalsIgnoreCase(holder.getStatus()))
            throw new ValidationException("Holder does not exist or is not ACTIVE.");

        if (permitDAO.findActivePermitForVehicleAndZone(permit.getVehicleRegNo(), permit.getZoneCode()) != null)
            throw new ValidationException("An ACTIVE permit already exists for this vehicle and zone.");

        permit.setPermitStatus("ACTIVE");
        permit.setViolationCount(0);
        permit.setOutstandingFineAmount(new BigDecimal("0.00"));

        try (Connection con = DBUtil.getConnection()) {
            try {
                con.setAutoCommit(false);
                boolean inserted = permitDAO.insertParkingPermit(permit);
                con.commit();
                return inserted;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Renew permit
    public boolean renewPermit(String permitID, Date newEndDate) throws ValidationException, SQLException {
        ParkingPermit permit = permitDAO.findParkingPermit(permitID);
        if (permit == null) return false;
        if ("CANCELLED".equalsIgnoreCase(permit.getPermitStatus()))
            throw new ValidationException("Cannot renew a CANCELLED permit.");
        if (newEndDate.before(permit.getPermitEndDate()))
            throw new ValidationException("New End Date must be after current End Date.");

        try (Connection con = DBUtil.getConnection()) {
            try {
                con.setAutoCommit(false);
                boolean updated = permitDAO.updatePermitDatesAndStatus(permitID, permit.getPermitStartDate(), newEndDate, permit.getPermitStatus());
                con.commit();
                return updated;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Record violation
    public boolean recordViolation(String permitID, BigDecimal fineToAdd) throws ValidationException, FineProcessingException, SQLException {
        if (fineToAdd == null || fineToAdd.compareTo(BigDecimal.ZERO) <= 0)
            throw new ValidationException("Fine amount must be positive.");

        ParkingPermit permit = permitDAO.findParkingPermit(permitID);
        if (permit == null) return false;
        if ("CANCELLED".equalsIgnoreCase(permit.getPermitStatus()) || "EXPIRED".equalsIgnoreCase(permit.getPermitStatus()))
            throw new FineProcessingException("Cannot record violation for non-active permit.");

        int newViolations = permit.getViolationCount() + 1;
        BigDecimal newFine = permit.getOutstandingFineAmount().add(fineToAdd);

        try (Connection con = DBUtil.getConnection()) {
            try {
                con.setAutoCommit(false);
                boolean updated = permitDAO.updateViolationAndFine(permitID, newViolations, newFine);
                con.commit();
                return updated;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Deactivate or remove holder
    public boolean deactivateOrRemovePermitHolder(String permitHolderID) throws ValidationException, ActivePermitOrFineExistsException {
        List<ParkingPermit> activePermits = permitDAO.findActivePermitsByHolder(permitHolderID);
        BigDecimal totalFine = permitDAO.calculateTotalOutstandingFineForHolder(permitHolderID);

        if (!activePermits.isEmpty() || totalFine.compareTo(BigDecimal.ZERO) > 0)
            throw new ActivePermitOrFineExistsException("Cannot remove holder: Active permits or unpaid fines exist.");

        return holderDAO.updatePermitHolderStatus(permitHolderID, "INACTIVE");
    }
}

