package com.java.address_service.repository;

import com.java.address_service.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Address a SET a.isDefault = false where a.userId = :userId and a.isDefault=true")
    void clearDefaultForUser(Long userId);
    Long countByUserId(Long userId);
    List<Address> getByUserId(Long userId);
    Address findByUserIdAndIsDefaultTrue(Long userId);
    List<Address> findByUserIdAndIsDefaultFalse(Long userId);
}