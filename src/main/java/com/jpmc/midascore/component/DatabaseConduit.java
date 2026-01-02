package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.service.IncentiveService;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConduit {

    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final IncentiveService incentiveService;

    // Updated constructor with new dependencies
    public DatabaseConduit(UserRepository userRepository,
                           TransactionRecordRepository transactionRecordRepository,
                           IncentiveService incentiveService) {
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.incentiveService = incentiveService;
    }

    public void save(Transaction transaction) {
        // 1. Fetch all users to bypass the ID mismatch glitch (keeping your stable logic)
        Iterable<UserRecord> allUsers = userRepository.findAll();
        UserRecord sender = null;
        UserRecord recipient = null;

        for (UserRecord user : allUsers) {
            if (user.getId() == transaction.getSenderId()) {
                sender = user;
            }
            if (user.getId() == transaction.getRecipientId()) {
                recipient = user;
            }
        }

        // 2. Process transaction if valid
        if (sender != null && recipient != null && sender.getBalance() >= transaction.getAmount()) {

            // CALL INCENTIVE API (Task 4)
            Incentive incentive = incentiveService.getIncentive(transaction);
            float incentiveAmount = incentive.getAmount();

            // ADJUST BALANCES: Add incentive to recipient only
            sender.setBalance(sender.getBalance() - transaction.getAmount());
            recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

            // SAVE TO DATABASE
            userRepository.save(sender);
            userRepository.save(recipient);

            // Record the transaction with the incentive amount
            transactionRecordRepository.save(new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount));
        }

        // 3. Debug logging for Task 4 target user
        UserRecord wilbur = userRepository.findByName("wilbur");
        if (wilbur != null) {
            System.out.println(">>> WILBUR BALANCE UPDATED: " + (int) wilbur.getBalance());
        }
    }
}