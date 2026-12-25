package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ser.std.DelegatingSerializer;

import java.util.List;

@RestController //To tell its controller
@CrossOrigin(origins = "*") //For cors error, to connect ports
public class UserController {
    @Autowired //to create object of interface
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;
    @Autowired
    HistoryRepo historyRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Registration Successful";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());
        if(user == null)
            return "User not found";
        if(!u.getPassword().equals(user.getPassword()))
            return "Password is incorrect";
        if(!u.getRole().equals(user.getRole()))
            return "Role is incorrect";
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if (obj.getKey().equalsIgnoreCase("name")) {
            if (user.getName().equals(obj.getValue())) return "Name cannot be same";
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password")) {
            if (user.getPassword().equals(obj.getValue())) return "Password cannot be same";
            user.setPassword(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("email")) {
            if (user.getEmail().equals(obj.getValue())) return "Email cannot be same";
            User user2 = userRepo.findByEmail(obj.getValue());
            if (user2 != null) return "Email already exsits";
            user.setEmail(obj.getValue());
        }
        else return "Invalid value";
        userRepo.save(user);
        return "Update completed successfully";
    }

    @PostMapping("/add/{adminId}")
    public String adduser(@RequestBody User user,@PathVariable int adminId)
    {
        History h1=new History();
        h1.setDescription("Admin "+adminId+" created user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);

        Transactions t=new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setUserId(user.getId());
        t.setDescription("Rs "+user.getBalance()+" deposited successfully");
        transactionsRepo.save(t);

        return "User added successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order)
    {
        Sort sort;
        if (order.equalsIgnoreCase("desc"))
        {
            sort= Sort.by(sortBy).descending();
        }
        else
        {
            sort= Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword)    //search
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");

    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h1= new History();
        h1.setDescription("Admin "+adminId+" deleted user "+userId);
        historyRepo.save(h1);
        userRepo.delete(user);

        return "Deleted user successfully";
    }
    @GetMapping("/histories")
    public List<History> giveHistory()
    {
        return historyRepo.findAll();
    }
}
