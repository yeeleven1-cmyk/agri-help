package cn.agri.service;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import cn.agri.common.BusinessException;
import java.util.*;
import java.nio.file.*;
import java.io.*;
import static cn.agri.common.Rules.*;
@Service
public class UploadService {
 public String save(Map<String,Object> actor,MultipartFile file)throws IOException{role(actor,"FARMER");check(file.getSize()<=3*1024*1024,"图片不能超过3MB");byte[] bytes=file.getBytes();String ext=null;if(bytes.length>8&&bytes[0]==(byte)137&&bytes[1]==80&&bytes[2]==78&&bytes[3]==71)ext="png";else if(bytes.length>3&&bytes[0]==(byte)255&&bytes[1]==(byte)216&&bytes[2]==(byte)255)ext="jpg";check(ext!=null,"仅支持 PNG 或 JPEG 图片");try{check(javax.imageio.ImageIO.read(new ByteArrayInputStream(bytes))!=null,"图片文件无效");}catch(IOException e){throw new BusinessException(400,"图片文件损坏");}Path dir=Paths.get("uploads").toAbsolutePath();Files.createDirectories(dir);String name=UUID.randomUUID()+"."+ext;Files.write(dir.resolve(name),bytes,StandardOpenOption.CREATE_NEW);return "/uploads/"+name;}
}
