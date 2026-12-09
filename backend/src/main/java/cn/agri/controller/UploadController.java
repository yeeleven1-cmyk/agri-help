package cn.agri.controller;
import cn.agri.service.UploadService;
import cn.agri.web.SessionUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;
import static cn.agri.common.Rules.*;
@RestController @RequestMapping("/api/uploads")
public class UploadController {
 private final UploadService upload;private final SessionUser session;
 public UploadController(UploadService u,SessionUser s){upload=u;session=s;}
 @PostMapping public Object upload(@RequestParam("file") MultipartFile file,HttpServletRequest r)throws java.io.IOException{return params("url",upload.save(session.require(r),file));}
}
