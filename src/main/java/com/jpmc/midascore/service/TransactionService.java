package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    public void processTransaction(String senderName, String recipientName, float amount) {
        // Corrected: Removed .orElse(null) because findByName returns UserRecord directly
        UserRecord sender = userRepository.findByName(senderName);
        UserRecord recipient = userRepository.findByName(recipientName);

        if (sender == null || recipient == null) {
            return;
        }

        if (sender.getBalance() < amount) {
            return;
        }

        // Update balances
        sender.setBalance(sender.getBalance() - amount);
        recipient.setBalance(recipient.getBalance() + amount);

        // Save updates
        userRepository.save(sender);
        userRepository.save(recipient);

        // Save transaction record
        TransactionRecord record = new TransactionRecord(sender, recipient, amount);
        transactionRecordRepository.save(record);

        // To answer the Task: check Waldorf
        UserRecord waldorf = userRepository.findByName("waldorf");
        if (waldorf != null) {
            System.out.println("WALDORF BALANCE: " + (int) waldorf.getBalance());
        }
    }
}