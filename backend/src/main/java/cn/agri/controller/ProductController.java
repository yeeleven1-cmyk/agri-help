package cn.agri.controller;
import cn.agri.service.ProductService;
import cn.agri.web.SessionUser;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import static cn.agri.common.Rules.*;
@RestController @RequestMapping("/api")
public class ProductController {
 private final ProductService products;private final SessionUser session;
 public ProductController(ProductService p,SessionUser s){products=p;session=s;}
 @GetMapping("/categories") public Object categories(){return products.categories();}
 @GetMapping("/products") public Object list(@RequestParam Map<String,String> q,HttpServletRequest r){return products.list(q,session.get(r,false));}
 @GetMapping("/products/{id}") public Object detail(@PathVariable long id,HttpServletRequest r){return products.detail(id,session.get(r,false));}
 @PostMapping("/products") public Object create(@RequestBody Map<String,Object> m,HttpServletRequest r){return params("id",products.save(session.require(r),null,m));}
 @PutMapping("/products/{id}") public Object edit(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){return params("id",products.save(session.require(r),id,m));}
 @PostMapping("/products/{id}/review") public void review(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){products.review(session.require(r),id,m);}
 @PostMapping("/products/{id}/status") public void status(@PathVariable long id,@RequestBody Map<String,Object> m,HttpServletRequest r){products.status(session.require(r),id,text(m,"status",20));}
}
