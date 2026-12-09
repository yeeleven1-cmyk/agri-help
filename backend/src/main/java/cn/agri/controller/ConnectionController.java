package cn.agri.controller;
import cn.agri.service.ConnectionService;
import cn.agri.web.SessionUser;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import static cn.agri.common.Rules.*;
@RestController @RequestMapping("/api")
public class ConnectionController {
 private final ConnectionService connections;private final SessionUser session;
 public ConnectionController(ConnectionService c,SessionUser s){connections=c;session=s;}
 @PostMapping("/products/{id}/applications") public Object apply(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){return params("id",connections.apply(session.require(r),id,m));}
 @GetMapping("/applications") public Object list(HttpServletRequest r){return connections.list(session.require(r));}
 @PostMapping("/applications/{id}/status") public void status(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){connections.status(session.require(r),id,text(m,"status",20));}
}
