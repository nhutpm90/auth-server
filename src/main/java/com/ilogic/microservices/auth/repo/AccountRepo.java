package com.ilogic.microservices.auth.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Role;

public interface AccountRepo extends Repository<Account, Long> {
	Account findOne(Long id);
    Optional<Account> findByUsername(String username);
    Account findByReferralCode(String referralCode);
    Account save(Account account);
    
    @Query("SELECT t FROM Account t")
    List<Account> findAll(Pageable pageRequest);
    
    @Query("SELECT t FROM Account t WHERE t.imgKyc IS NOT NULL")
    List<Account> findByKycImage(Pageable pageRequest);
    
    @Query("SELECT COUNT(t) FROM Account t")
    Long countAll();
    
    @Query("SELECT t FROM Account t WHERE LOWER(t.staffCode) = LOWER(:staffCode)")
    Account findByStaffCode(@Param("staffCode") String staffCode);
    
    @Query("SELECT count(distinct t) FROM Account t WHERE EXISTS (SELECT 1 FROM Account aa JOIN aa.roles r WHERE t.id = aa.id AND r IN (:roles))")
    Long countAccounts(@Param("roles") List<Role> roles);
    
    @Query(value = "SELECT max(substring(staff_code, :firstPos, length(staff_code) - :firstPos + 1)) from account where staff_code like %:codePattern%", nativeQuery = true)
    Long nextAccountNumber(@Param("firstPos") int firstPos,
    		@Param("codePattern") String codePattern);
    
    @Query("SELECT t FROM Account t WHERE t.username in :acctList AND t.accountStatus = :acctStatus "
    		+ "AND (EXISTS (SELECT 1 FROM Account aa JOIN aa.roles r WHERE t.id = aa.id AND r = :iLogicDriver) "
            + "     OR (EXISTS (SELECT 1 FROM Account aa JOIN aa.roles r WHERE t.id = aa.id AND r = :sharedEcoDriver) AND ((t.balance + t.iLogicWallet - t.holdAmount) >= :hAmount)))")
    List<Account> findDriver(@Param("acctList") List<String> acctList,
    		@Param("iLogicDriver") Role iLogicDriver,
    		@Param("sharedEcoDriver") Role sharedEcoDriver,
    		@Param("acctStatus") AccountStatus acctStatus,
    		@Param("hAmount") Long hAmount);
    
    @Query("SELECT t FROM Account t WHERE t.accountNonLocked = TRUE AND t.enabled = TRUE AND EXISTS (SELECT 1 FROM Account aa JOIN aa.roles r WHERE t.id = aa.id AND r = :role) AND EXISTS (SELECT 1 FROM Account ab JOIN ab.workingZone w WHERE t.id = ab.id AND w = :zone)")
    List<Account> findbyWorkingZone(
    		@Param("role") Role role,
    		@Param("zone") String zone);
    
    @Query("SELECT t FROM Account t WHERE t.accountNonLocked = TRUE AND t.enabled = TRUE AND EXISTS (SELECT 1 FROM Account aa JOIN aa.roles r WHERE t.id = aa.id AND r = :role) AND EXISTS (SELECT 1 FROM Account ab JOIN ab.workingHub h WHERE t.id = ab.id AND h = :hubCode)")
    List<Account> findbyWorkingHub(
    		@Param("role") Role role,
    		@Param("hubCode") String hubCode);
}