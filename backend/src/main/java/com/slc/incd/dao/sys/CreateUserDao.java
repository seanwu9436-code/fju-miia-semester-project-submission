
package com.slc.incd.dao.sys;

import java.util.List;
import java.util.Map;

import com.slc.incd.entity.sys.CreateUserForm;

public interface CreateUserDao {
    public List getUserListData(String s_username,String s_first_name,String s_middle_name,String s_surname,String s_facility_id);
    public Map getUserData(String username);
    public boolean insertReport(CreateUserForm createUserForm);
    public boolean insertLogReport(Map reportData);
    public boolean updateReport(CreateUserForm createUserForm,String change_pwd);
    public Map getUserRole(String username);
    public boolean insertUserRoleLog(Map userRoleData);
    public boolean deleteUserRole(String username);
    public boolean insertUserRole(String sys_use_username,String username,String role);
}
