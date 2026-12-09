package cn.agri.controller;
import cn.agri.service.UserService;
import cn.agri.web.SessionUser;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.*;
import java.util.*;
import static cn.agri.common.Rules.*;
@RestController @RequestMapping("/api")
public class AuthController {
 private final UserService users;private final SessionUser session;
 public AuthController(UserService u,SessionUser s){users=u;session=s;}
 @PostMapping("/auth/register") public Object register(@RequestBody Map<String,Object> m){return users.register(m);}
 @PostMapping("/auth/login") public Object login(@RequestBody Map<String,Object> m,HttpServletRequest r){Map<String,Object> u=users.login(m);HttpSession old=r.getSession(false);if(old!=null)old.invalidate();HttpSession current=r.getSession(true);current.setMaxInactiveInterval(7200);current.setAttribute("uid",u.get("id"));return u;}
 @PostMapping("/auth/logout") public Object logout(HttpServletRequest r){HttpSession s=r.getSession(false);if(s!=null)s.invalidate();return params("ok",true);}
 @GetMapping("/auth/me") public Object me(HttpServletRequest r){Map<String,Object> u=session.get(r,false);return u==null?params("guest",true):safe(u);}
 @PutMapping("/profile") public Object profile(@RequestBody Map<String,Object> m,HttpServletRequest r){return users.profile(session.require(r),m);}
}
