package cn.agri.controller;
import cn.agri.service.*;
import cn.agri.web.SessionUser;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
 private final UserService users;private final StatisticsService stats;private final SessionUser session;
 public AdminController(UserService u,StatisticsService s,SessionUser a){users=u;stats=s;session=a;}
 @GetMapping("/users") public Object users(@RequestParam(defaultValue="") String keyword,HttpServletRequest r){return users.list(session.require(r),keyword);}
 @PutMapping("/users/{id}") public void update(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){users.updateUser(session.require(r),id,m);}
 @GetMapping("/stats") public Object stats(HttpServletRequest r){return stats.get(session.require(r));}
}
