package com.ecompilot.repository;

import com.ecompilot.entity.Wallet;
import com.ecompilot.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    List<Wallet> findAllByMerchant(Merchant merchant);
    Optional<Wallet> findByMerchantAndDeliveryPartner(Merchant merchant, String deliveryPartner);
}
