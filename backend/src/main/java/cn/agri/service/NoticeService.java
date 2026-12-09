package cn.agri.service;
import cn.agri.mapper.NoticeMapper;
import org.springframework.stereotype.Service;
import java.util.*;
import static cn.agri.common.Rules.*;
@Service
public class NoticeService {
    private final NoticeMapper notices;public NoticeService(NoticeMapper n){notices=n;}
    public List<Map<String,Object>> list(Map<String,Object> actor){return notices.list(params("all",actor!=null&&actor.get("role").equals("ADMIN")));}
    public long save(Map<String,Object> actor,Long id,Map<String,Object> input){role(actor,"ADMIN");Map<String,Object> m=params("title",text(input,"title",120),"content",text(input,"content",5000),"admin_id",id(actor,"id"));String status=Objects.toString(input.getOrDefault("status","PUBLISHED"));check(List.of("DRAFT","PUBLISHED").contains(status),"公告状态无效");m.put("status",status);if(id==null)notices.insert(m);else{found(notices.findById(params("id",id)));m.put("id",id);notices.update(m);}return id(m,"id");}
    public void delete(Map<String,Object> actor,long id){role(actor,"ADMIN");found(notices.findById(params("id",id)));notices.delete(params("id",id));}
}
