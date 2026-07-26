package com.ecompilot.repository;

import com.ecompilot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByMerchantIdAndEmail(Long merchantId, String email);
    Optional<User> findByEmail(String email);
    java.util.List<User> findByMerchantIdAndRole(Long merchantId, String role);
    java.util.List<User> findByMerchantIdAndIdNot(Long merchantId, Long id);
}
