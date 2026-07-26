package com.ecompilot.service;

import com.ecompilot.entity.AgentShift;
import com.ecompilot.entity.Merchant;
import com.ecompilot.entity.Order;
import com.ecompilot.entity.User;
import com.ecompilot.repository.AgentShiftRepository;
import com.ecompilot.repository.MerchantRepository;
import com.ecompilot.repository.OrderRepository;
import com.ecompilot.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.*;

@Service
public class TeamService {

    private final UserRepository userRepository;
    private final MerchantRepository merchantRepository;
    private final AgentShiftRepository agentShiftRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public TeamService(UserRepository userRepository,
                       MerchantRepository merchantRepository,
                       AgentShiftRepository agentShiftRepository,
                       OrderRepository orderRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.merchantRepository = merchantRepository;
        this.agentShiftRepository = agentShiftRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createAgent(String fullName, String email, String password, String wilayas, Long merchantId) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        User agent = User.builder()
                .fullName(fullName)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role("CALL_CENTER_AGENT")
                .merchant(merchant)
                .isActive(true)
                .availabilityStatus("OFFLINE")
                .wilayas(wilayas != null ? wilayas : "Toutes les wilayas")
                .build();

        return userRepository.save(agent);
    }

    @Transactional
    public void deleteMember(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found"));
        user.setIsActive(false);
        userRepository.save(user);
    }

    @Transactional
    public void updateAgentShifts(Long userId, List<Integer> days, LocalTime start, LocalTime end) {
        agentShiftRepository.deleteByUserId(userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        for (Integer day : days) {
            AgentShift shift = AgentShift.builder()
                    .user(user)
                    .dayOfWeek(day)
                    .startTime(start)
                    .endTime(end)
                    .build();
            agentShiftRepository.save(shift);
        }
    }

    public List<User> listAgentsByMerchant(Long merchantId) {
        return userRepository.findByMerchantIdAndRole(merchantId, "CALL_CENTER_AGENT");
    }

    public boolean isEmailTaken(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @Transactional
    public void updateAvailability(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setAvailabilityStatus(status);
        userRepository.save(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public void setProfitRate(Long userId, BigDecimal rate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setProfitPerDelivery(rate);
        userRepository.save(user);
    }

    public BigDecimal getProfitRate(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getProfitPerDelivery() != null ? user.getProfitPerDelivery() : BigDecimal.ZERO;
    }

    public Map<String, Object> getAgentStats(Long agentId, String range) {
        long total = orderRepository.countByAssignedAgentId(agentId);
        long confirmed = orderRepository.countByAssignedAgentIdAndOrderType(agentId, "CONFIRMED");
        long delivered = orderRepository.countByAssignedAgentIdAndSubStatus(agentId, "delivered");
        long returned = orderRepository.countByAssignedAgentIdAndSubStatus(agentId, "returned");
        long cancelled = orderRepository.countByAssignedAgentIdAndOrderType(agentId, "CANCELLED");
        long pending = orderRepository.countByAssignedAgentIdAndOrderType(agentId, "PENDING");

        User agent = userRepository.findById(agentId).orElseThrow();
        BigDecimal profitRate = agent.getProfitPerDelivery() != null ? agent.getProfitPerDelivery() : BigDecimal.ZERO;
        BigDecimal totalEarnings = profitRate.multiply(BigDecimal.valueOf(delivered));

        double confirmRate = total > 0 ? (double) confirmed / total * 100 : 0;
        double deliverRate = total > 0 ? (double) delivered / total * 100 : 0;

        List<Object[]> wilayaData = orderRepository.countByAgentGroupByWilaya(agentId);
        List<Map<String, Object>> wilayaBreakdown = new ArrayList<>();
        for (Object[] row : wilayaData) {
            if (wilayaBreakdown.size() >= 8) break;
            Map<String, Object> entry = new HashMap<>();
            entry.put("wilaya", row[0] != null ? row[0] : "Non défini");
            entry.put("count", row[1]);
            wilayaBreakdown.add(entry);
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("confirmed", confirmed);
        stats.put("delivered", delivered);
        stats.put("returned", returned);
        stats.put("cancelled", cancelled);
        stats.put("pending", pending);
        stats.put("confirmRate", Math.round(confirmRate * 10.0) / 10.0);
        stats.put("deliverRate", Math.round(deliverRate * 10.0) / 10.0);
        stats.put("profitPerDelivery", profitRate);
        stats.put("totalEarnings", totalEarnings);
        stats.put("wilayaBreakdown", wilayaBreakdown);

        return stats;
    }

    public List<Map<String, Object>> getAgentRecentOrders(Long agentId, int page, int size) {
        var orders = orderRepository.findByAssignedAgentIdOrderByCreatedAtDesc(agentId, PageRequest.of(page, size));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order o : orders.getContent()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", o.getId());
            map.put("clientName", o.getClientName());
            map.put("wilaya", o.getWilaya());
            map.put("orderType", o.getOrderType());
            map.put("subStatus", o.getSubStatus());
            map.put("totalAmount", o.getTotalAmount());
            map.put("createdAt", o.getCreatedAt() != null ? o.getCreatedAt().toString() : null);
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> getAgentEarnings(Long agentId, String range) {
        User agent = userRepository.findById(agentId).orElseThrow();
        BigDecimal profitRate = agent.getProfitPerDelivery() != null ? agent.getProfitPerDelivery() : BigDecimal.ZERO;
        long delivered = orderRepository.countByAssignedAgentIdAndSubStatus(agentId, "delivered");
        BigDecimal totalEarnings = profitRate.multiply(BigDecimal.valueOf(delivered));

        Map<String, Object> earnings = new HashMap<>();
        earnings.put("profitPerDelivery", profitRate);
        earnings.put("deliveredCount", delivered);
        earnings.put("totalEarnings", totalEarnings);

        return earnings;
    }
}
