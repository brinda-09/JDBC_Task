package com.parking.dao;

import com.parking.bean.ParkingPermit;
import com.parking.util.DBUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingPermitDAO {

    public ParkingPermit findParkingPermit(String permitID) {
        String sql = "SELECT * FROM PARKING_PERMIT_TBL WHERE PERMIT_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permitID);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                ParkingPermit p = new ParkingPermit();
                p.setPermitID(rs.getString("PERMIT_ID"));
                p.setPermitHolderID(rs.getString("PERMIT_HOLDER_ID"));
                p.setVehicleRegNo(rs.getString("VEHICLE_REG_NO"));
                p.setVehicleType(rs.getString("VEHICLE_TYPE"));
                p.setZoneCode(rs.getString("ZONE_CODE"));
                p.setPermitStartDate(rs.getDate("PERMIT_START_DATE"));
                p.setPermitEndDate(rs.getDate("PERMIT_END_DATE"));
                p.setPermitStatus(rs.getString("PERMIT_STATUS"));
                p.setViolationCount(rs.getInt("VIOLATION_COUNT"));
                p.setOutstandingFineAmount(rs.getBigDecimal("OUTSTANDING_FINE_AMOUNT"));
                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<ParkingPermit> findPermitsByHolder(String permitHolderID) {
        List<ParkingPermit> list = new ArrayList<>();
        String sql = "SELECT * FROM PARKING_PERMIT_TBL WHERE PERMIT_HOLDER_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permitHolderID);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                ParkingPermit p = new ParkingPermit();
                p.setPermitID(rs.getString("PERMIT_ID"));
                p.setPermitHolderID(rs.getString("PERMIT_HOLDER_ID"));
                p.setVehicleRegNo(rs.getString("VEHICLE_REG_NO"));
                p.setVehicleType(rs.getString("VEHICLE_TYPE"));
                p.setZoneCode(rs.getString("ZONE_CODE"));
                p.setPermitStartDate(rs.getDate("PERMIT_START_DATE"));
                p.setPermitEndDate(rs.getDate("PERMIT_END_DATE"));
                p.setPermitStatus(rs.getString("PERMIT_STATUS"));
                p.setViolationCount(rs.getInt("VIOLATION_COUNT"));
                p.setOutstandingFineAmount(rs.getBigDecimal("OUTSTANDING_FINE_AMOUNT"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ParkingPermit> findActivePermitsByHolder(String permitHolderID) {
        List<ParkingPermit> list = new ArrayList<>();
        String sql = "SELECT * FROM PARKING_PERMIT_TBL WHERE PERMIT_HOLDER_ID=? AND PERMIT_STATUS='ACTIVE'";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permitHolderID);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                ParkingPermit p = new ParkingPermit();
                p.setPermitID(rs.getString("PERMIT_ID"));
                p.setPermitHolderID(rs.getString("PERMIT_HOLDER_ID"));
                p.setVehicleRegNo(rs.getString("VEHICLE_REG_NO"));
                p.setVehicleType(rs.getString("VEHICLE_TYPE"));
                p.setZoneCode(rs.getString("ZONE_CODE"));
                p.setPermitStartDate(rs.getDate("PERMIT_START_DATE"));
                p.setPermitEndDate(rs.getDate("PERMIT_END_DATE"));
                p.setPermitStatus(rs.getString("PERMIT_STATUS"));
                p.setViolationCount(rs.getInt("VIOLATION_COUNT"));
                p.setOutstandingFineAmount(rs.getBigDecimal("OUTSTANDING_FINE_AMOUNT"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ParkingPermit findActivePermitForVehicleAndZone(String vehicleRegNo, String zoneCode) {
        String sql = "SELECT * FROM PARKING_PERMIT_TBL WHERE VEHICLE_REG_NO=? AND ZONE_CODE=? AND PERMIT_STATUS='ACTIVE'";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, vehicleRegNo);
            pst.setString(2, zoneCode);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                ParkingPermit p = new ParkingPermit();
                p.setPermitID(rs.getString("PERMIT_ID"));
                p.setPermitHolderID(rs.getString("PERMIT_HOLDER_ID"));
                p.setVehicleRegNo(rs.getString("VEHICLE_REG_NO"));
                p.setVehicleType(rs.getString("VEHICLE_TYPE"));
                p.setZoneCode(rs.getString("ZONE_CODE"));
                p.setPermitStartDate(rs.getDate("PERMIT_START_DATE"));
                p.setPermitEndDate(rs.getDate("PERMIT_END_DATE"));
                p.setPermitStatus(rs.getString("PERMIT_STATUS"));
                p.setViolationCount(rs.getInt("VIOLATION_COUNT"));
                p.setOutstandingFineAmount(rs.getBigDecimal("OUTSTANDING_FINE_AMOUNT"));
                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insertParkingPermit(ParkingPermit permit) throws SQLException {
        String sql = "INSERT INTO PARKING_PERMIT_TBL(PERMIT_ID,PERMIT_HOLDER_ID,VEHICLE_REG_NO,VEHICLE_TYPE,ZONE_CODE,PERMIT_START_DATE,PERMIT_END_DATE,PERMIT_STATUS,VIOLATION_COUNT,OUTSTANDING_FINE_AMOUNT) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permit.getPermitID());
            pst.setString(2, permit.getPermitHolderID());
            pst.setString(3, permit.getVehicleRegNo());
            pst.setString(4, permit.getVehicleType());
            pst.setString(5, permit.getZoneCode());
            pst.setDate(6, permit.getPermitStartDate());
            pst.setDate(7, permit.getPermitEndDate());
            pst.setString(8, permit.getPermitStatus());
            pst.setInt(9, permit.getViolationCount());
            pst.setBigDecimal(10, permit.getOutstandingFineAmount());
            int n = pst.executeUpdate();
            return n > 0;
        }
    }

    public boolean updatePermitDatesAndStatus(String permitID, Date newStartDate, Date newEndDate, String newStatus) throws SQLException {
        String sql = "UPDATE PARKING_PERMIT_TBL SET PERMIT_START_DATE=?, PERMIT_END_DATE=?, PERMIT_STATUS=? WHERE PERMIT_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setDate(1, newStartDate);
            pst.setDate(2, newEndDate);
            pst.setString(3, newStatus);
            pst.setString(4, permitID);
            int n = pst.executeUpdate();
            return n > 0;
        }
    }

    public boolean updateViolationAndFine(String permitID, int newViolationCount, BigDecimal newOutstandingFine) throws SQLException {
        String sql = "UPDATE PARKING_PERMIT_TBL SET VIOLATION_COUNT=?, OUTSTANDING_FINE_AMOUNT=? WHERE PERMIT_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, newViolationCount);
            pst.setBigDecimal(2, newOutstandingFine);
            pst.setString(3, permitID);
            int n = pst.executeUpdate();
            return n > 0;
        }
    }

    public BigDecimal calculateTotalOutstandingFineForHolder(String permitHolderID) {
        String sql = "SELECT SUM(OUTSTANDING_FINE_AMOUNT) AS TOTAL_FINE FROM PARKING_PERMIT_TBL WHERE PERMIT_HOLDER_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permitHolderID);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("TOTAL_FINE") != null ? rs.getBigDecimal("TOTAL_FINE") : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }
}
