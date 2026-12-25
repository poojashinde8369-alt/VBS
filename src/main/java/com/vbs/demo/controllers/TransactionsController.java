package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.hibernate.boot.registry.selector.spi.StrategyCreator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionsController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        double newbalance = user.getBalance() + obj.getAmount();
        user.setBalance(newbalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(newbalance);
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs. "+obj.getAmount()+ " deposited successfully");
        t.setUserId(obj.getId());
        transactionsRepo.save(t);
        return "Deposit successful";
    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        double newbalance = user.getBalance() - obj.getAmount();
        if(newbalance<0)
            return "Insufficient Balance";
        user.setBalance(newbalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(newbalance);
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs. "+obj.getAmount()+ " withdrawal successful");
        t.setUserId(obj.getId());
        transactionsRepo.save(t);
        return "Withdrawal  successful";
    }

    @PostMapping("/transfer")
    public String tranfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec == null) return "Username not found";
        if(obj.getAmount()<1) return "Invalid amount";
        if(sender.getId() == rec.getId()) return "cannot do self transfer";
        double sBalance = sender.getBalance() - obj.getAmount();
        if(sBalance<0) return "Insufficient balance";
        sender.setBalance(sBalance);
        rec.setBalance(rec.getBalance()+obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);
        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sBalance);
        t1.setDescription("Rs "+ obj.getAmount() + " sent to "+ rec.getUsername());
        t1.setUserId(obj.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("Rs "+ obj.getAmount() + " received from "+ sender.getUsername());
        t2.setUserId(rec.getId());

        transactionsRepo.save(t1);
        transactionsRepo.save(t2);
        return "Transfer completed successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return  transactionsRepo.findAllByUserId(id);
    }
}
