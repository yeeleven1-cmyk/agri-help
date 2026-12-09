package cn.agri.service;
import cn.agri.mapper.ConnectionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.*;
import java.util.*;
import java.math.BigDecimal;
import static cn.agri.common.Rules.*;
@Service
public class ConnectionService {
    private final ConnectionMapper connections;private final ProductService products;
    private static final Logger log=LoggerFactory.getLogger(ConnectionService.class);
    public ConnectionService(ConnectionMapper c,ProductService p){connections=c;products=p;}
    @Transactional public long apply(Map<String,Object> actor,long pid,Map<String,Object> input){role(actor,"BUYER");products.lock(pid);Map<String,Object> p=products.detail(pid,actor);products.checkPublic(p);check(connections.countActive(params("product_id",pid,"buyer_id",id(actor,"id")))==0,"已有进行中的申请，请勿重复提交");BigDecimal qty=number(input,"quantity",false);check(qty.compareTo(new BigDecimal(p.get("quantity").toString()))<=0,"意向数量超过供应量");Map<String,Object> m=params("product_id",pid,"buyer_id",id(actor,"id"),"quantity",qty,"note",text(input,"note",1000),"phone",phone(input));connections.insert(m);log.info("Connection created id={} buyer={}",m.get("id"),actor.get("id"));return id(m,"id");}
    public List<Map<String,Object>> list(Map<String,Object> actor){Map<String,Object> q=params();switch(actor.get("role").toString()){case "FARMER"->q.put("owner_id",id(actor,"id"));case "BUYER"->q.put("buyer_id",id(actor,"id"));case "ADMIN"->{}default->throw new cn.agri.common.BusinessException(403,"角色无效");}return connections.list(q);}
    @Transactional public void status(Map<String,Object> actor,long aid,String next){Map<String,Object> hint=found(connections.findById(params("id",aid)));products.lock(id(hint,"product_id"));Map<String,Object> a=found(connections.lock(params("id",aid)));boolean owner=id(actor,"id")==id(a,"owner_id"),buyer=id(actor,"id")==id(a,"buyer_id");allowed(owner||buyer);String prev=a.get("status").toString();boolean valid=(prev.equals("PENDING")&&((owner&&List.of("ACCEPTED","REJECTED").contains(next))||next.equals("CANCELLED")))||(prev.equals("ACCEPTED")&&List.of("COMPLETED","CANCELLED").contains(next));check(valid,"不允许该状态转换；已结束申请不能重复处理");connections.updateStatus(params("id",aid,"status",next));log.info("Connection updated id={} status={} actor={}",aid,next,actor.get("id"));}
}
