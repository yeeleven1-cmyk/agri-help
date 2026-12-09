package cn.agri.service;
import cn.agri.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.*;
import java.util.*;
import java.time.LocalDate;
import static cn.agri.common.Rules.*;
@Service
public class ProductService {
    private static final Logger log=LoggerFactory.getLogger(ProductService.class);
    private final ProductMapper products;private final CategoryMapper categories;private final ReviewMapper reviews;private final ConnectionMapper connections;
    public ProductService(ProductMapper p,CategoryMapper c,ReviewMapper r,ConnectionMapper a){products=p;categories=c;reviews=r;connections=a;}
    public List<Map<String,Object>> categories(){return categories.list(params());}
    public Map<String,Object> lock(long pid){return found(products.lock(params("id",pid)));}
    public Map<String,Object> detail(long pid,Map<String,Object> actor){Map<String,Object> p=found(products.findById(params("id",pid)));boolean privileged=actor!=null&&(actor.get("role").equals("ADMIN")||id(actor,"id")==id(p,"owner_id"));if(!privileged)checkPublic(p);p.put("reviews",privileged?reviews.listByProduct(params("product_id",pid)):List.of());return p;}
    public void checkPublic(Map<String,Object> p){check(p.get("status").equals("APPROVED")&&!date(p.get("supply_date").toString()).isBefore(LocalDate.now())&&id(p,"owner_enabled")==1&&id(p,"category_enabled")==1,"信息未公开、已过期或已失效");}
    public Map<String,Object> list(Map<String,String> query,Map<String,Object> actor){Map<String,Object> q=new LinkedHashMap<>(query);String scope=query.getOrDefault("scope","public");check(List.of("public","mine","admin").contains(scope),"查询范围无效");q.remove("owner_id");q.remove("publicOnly");if(scope.equals("mine")){role(actor,"FARMER");q.put("owner_id",id(actor,"id"));}else if(scope.equals("admin"))role(actor,"ADMIN");else q.put("publicOnly",true);
        int page=Integer.parseInt(query.getOrDefault("page","1"));check(page>=1&&page<=1000000,"页码无效");for(String key:List.of("min_price","max_price"))if(q.containsKey(key)&&!q.get(key).toString().isBlank())q.put(key,number(q,key,true));if(q.containsKey("since")&&!q.get("since").toString().isBlank())q.put("since",date(q.get("since").toString()).toString());q.put("size",9);q.put("offset",(page-1)*9);return params("items",products.list(q),"total",products.countFiltered(q),"page",page);}
    @Transactional public long save(Map<String,Object> actor,Long pid,Map<String,Object> input){role(actor,"FARMER");if(pid!=null){Map<String,Object> old=lock(pid);allowed(id(old,"owner_id")==id(actor,"id"));check(!old.get("status").equals("SOLD"),"已售出记录不能修改");noActive(pid);}
        Map<String,Object> m=params("owner_id",id(actor,"id"),"name",text(input,"name",100),"origin",text(input,"origin",120),"quantity",number(input,"quantity",false),"unit",text(input,"unit",10),"price",number(input,"price",true),"reason",text(input,"reason",1500),"phone",phone(input));long cid=Long.parseLong(text(input,"category_id",20));Map<String,Object> c=found(categories.findById(params("id",cid)));check(id(c,"enabled")==1,"分类已停用");m.put("category_id",cid);String day=text(input,"supply_date",10),start=text(input,"supply_start",10);check(!date(day).isBefore(LocalDate.now()),"供应截止日期不能早于今天");check(!date(start).isAfter(date(day)),"供应开始日期不能晚于截止日期");m.put("supply_date",day);m.put("supply_start",start);String image=text(input,"image",200);check(image.matches("/uploads/[a-f0-9-]+\\.(png|jpg)")||List.of("/demo/fruit.svg","/demo/vegetable.svg","/demo/grain.svg").contains(image),"请先上传产品图片");if(image.startsWith("/uploads/"))check(java.nio.file.Files.isRegularFile(java.nio.file.Paths.get(image.substring(1))),"产品图片不存在，请重新上传");m.put("image",image);
        if(pid==null)products.insert(m);else{m.put("id",pid);products.update(m);}log.info("Product submitted id={} actor={}",m.get("id"),actor.get("id"));return id(m,"id");}
    public void noActive(long pid){check(connections.countActive(params("product_id",pid))==0,"请先处理该登记所有进行中的申请");}
    @Transactional public void review(Map<String,Object> actor,long pid,Map<String,Object> input){role(actor,"ADMIN");Map<String,Object> p=lock(pid);check(p.get("status").equals("PENDING"),"仅待审核记录可以审核");String result=text(input,"result",20);check(List.of("APPROVED","REJECTED").contains(result),"审核结果无效");String comment=text(input,"comment",500);products.updateStatus(params("id",pid,"status",result));reviews.insert(params("product_id",pid,"admin_id",id(actor,"id"),"result",result,"comment",comment));log.info("Product reviewed id={} result={} admin={}",pid,result,actor.get("id"));}
    @Transactional public void status(Map<String,Object> actor,long pid,String next){Map<String,Object> p=lock(pid);allowed(actor.get("role").equals("ADMIN")||id(actor,"id")==id(p,"owner_id"));check(List.of("WITHDRAWN","SOLD").contains(next),"登记状态无效");check(!List.of("WITHDRAWN","SOLD").contains(p.get("status")),"登记已结束");noActive(pid);products.updateStatus(params("id",pid,"status",next));}
}
