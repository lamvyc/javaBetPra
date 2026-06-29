package com.admin.backend.controller;

import com.admin.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // GET /api/users?pageNum=1&pageSize=10
    @GetMapping
    public Object list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize) {
        return userService.listUsers(pageNum, pageSize);
    }

    // PUT /api/users/{id}/status   body: {"status": 0}
    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id,
                                            @RequestBody Map<String, Integer> body) {
        userService.updateStatus(id, body.get("status"));
        return Map.of("message", "操作成功");
    }
}
