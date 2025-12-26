package com.parking.dao;

import com.parking.bean.PermitHolder;
import com.parking.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PermitHolderDAO {

    public PermitHolder findPermitHolder(String permitHolderID) {
        String sql = "SELECT * FROM PERMIT_HOLDER_TBL WHERE PERMIT_HOLDER_ID = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permitHolderID);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                PermitHolder holder = new PermitHolder();
                holder.setPermitHolderID(rs.getString("PERMIT_HOLDER_ID"));
                holder.setFullName(rs.getString("FULL_NAME"));
                holder.setHolderType(rs.getString("HOLDER_TYPE"));
                holder.setAddressLine1(rs.getString("ADDRESS_LINE1"));
                holder.setAddressLine2(rs.getString("ADDRESS_LINE2"));
                holder.setWardCode(rs.getString("WARD_CODE"));
                holder.setMobile(rs.getString("MOBILE"));
                holder.setEmail(rs.getString("EMAIL"));
                holder.setStatus(rs.getString("STATUS"));
                return holder;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<PermitHolder> viewAllPermitHolders() {
        List<PermitHolder> list = new ArrayList<>();
        String sql = "SELECT * FROM PERMIT_HOLDER_TBL";
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                PermitHolder holder = new PermitHolder();
                holder.setPermitHolderID(rs.getString("PERMIT_HOLDER_ID"));
                holder.setFullName(rs.getString("FULL_NAME"));
                holder.setHolderType(rs.getString("HOLDER_TYPE"));
                holder.setAddressLine1(rs.getString("ADDRESS_LINE1"));
                holder.setAddressLine2(rs.getString("ADDRESS_LINE2"));
                holder.setWardCode(rs.getString("WARD_CODE"));
                holder.setMobile(rs.getString("MOBILE"));
                holder.setEmail(rs.getString("EMAIL"));
                holder.setStatus(rs.getString("STATUS"));
                list.add(holder);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertPermitHolder(PermitHolder holder) {
        String sql = "INSERT INTO PERMIT_HOLDER_TBL(PERMIT_HOLDER_ID,FULL_NAME,HOLDER_TYPE,ADDRESS_LINE1,ADDRESS_LINE2,WARD_CODE,MOBILE,EMAIL,STATUS) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, holder.getPermitHolderID());
            pst.setString(2, holder.getFullName());
            pst.setString(3, holder.getHolderType());
            pst.setString(4, holder.getAddressLine1());
            pst.setString(5, holder.getAddressLine2());
            pst.setString(6, holder.getWardCode());
            pst.setString(7, holder.getMobile());
            pst.setString(8, holder.getEmail());
            pst.setString(9, holder.getStatus());
            int n = pst.executeUpdate();
            return n > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePermitHolderStatus(String permitHolderID, String status) {
        String sql = "UPDATE PERMIT_HOLDER_TBL SET STATUS=? WHERE PERMIT_HOLDER_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, status);
            pst.setString(2, permitHolderID);
            int n = pst.executeUpdate();
            return n > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deletePermitHolder(String permitHolderID) {
        String sql = "DELETE FROM PERMIT_HOLDER_TBL WHERE PERMIT_HOLDER_ID=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, permitHolderID);
            int n = pst.executeUpdate();
            return n > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

