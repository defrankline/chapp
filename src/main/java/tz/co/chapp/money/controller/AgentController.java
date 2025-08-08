package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.service.FloatWalletService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
public class AgentController {

    private final FloatWalletService floatWalletService;

    /**
     * 💰 Deposit float to agent from system
     */
    @PostMapping("/{agentId}/float/deposit")
    public ResponseEntity<ChapMoneyTransaction> depositToAgent(
            @PathVariable Long agentId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String reason
    ) {
        ChapMoneyTransaction txn = floatWalletService.depositToAgent(agentId, amount, reason);
        return ResponseEntity.ok(txn);
    }

    /**
     * 🔁 Withdraw float from agent to system
     */
    @PostMapping("/{agentId}/float/withdraw")
    public ResponseEntity<ChapMoneyTransaction> withdrawFromAgent(
            @PathVariable Long agentId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String reason
    ) {
        ChapMoneyTransaction txn = floatWalletService.withdrawFromAgent(agentId, amount, reason);
        return ResponseEntity.ok(txn);
    }

    /**
     * 📊 Get current agent float balance (requires auth)
     */
    @GetMapping("/me/float/balance")
    public ResponseEntity<BigDecimal> getMyFloatBalance() {
        return ResponseEntity.ok(floatWalletService.getFloatBalance());
    }

    /**
     * 📜 Get current agent float transactions
     */
    @GetMapping("/me/float/transactions")
    public ResponseEntity<List<ChapMoneyTransaction>> getMyFloatTransactions() {
        return ResponseEntity.ok(floatWalletService.getFloatTransactions());
    }

    /**
     * 💸 Agent sends float to user wallet
     */
    @PostMapping("/me/float/transfer")
    public ResponseEntity<ChapMoneyTransaction> transferFloatToUser(
            @RequestParam Long userWalletId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description
    ) {
        ChapMoneyTransaction txn = floatWalletService.transferFloatToUser(userWalletId, amount, description);
        return ResponseEntity.ok(txn);
    }
}
