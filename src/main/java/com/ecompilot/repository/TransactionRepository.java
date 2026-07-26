package com.ecompilot.repository;

import com.ecompilot.entity.Transaction;
import com.ecompilot.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findAllByMerchantOrderByTransactionDateDesc(Merchant merchant);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.merchant = :merchant AND t.type = :type AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal sumAmountByTypeAndDate(@Param("merchant") Merchant merchant, @Param("type") String type, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
