package cn.agri.controller;
import cn.agri.service.NoticeService;
import cn.agri.web.SessionUser;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import static cn.agri.common.Rules.*;
@RestController @RequestMapping("/api/notices")
public class NoticeController {
 private final NoticeService notices;private final SessionUser session;
 public NoticeController(NoticeService n,SessionUser s){notices=n;session=s;}
 @GetMapping public Object list(HttpServletRequest r){return notices.list(session.get(r,false));}
 @PostMapping public Object create(@RequestBody Map<String,Object> m,HttpServletRequest r){return params("id",notices.save(session.require(r),null,m));}
 @PutMapping("/{id}") public void edit(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){notices.save(session.require(r),id,m);}
 @DeleteMapping("/{id}") public void delete(@PathVariable long id,HttpServletRequest r){notices.delete(session.require(r),id);}
}
