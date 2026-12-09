package cn.agri.service;
import cn.agri.mapper.*;
import org.springframework.stereotype.Service;
import java.util.*;
import static cn.agri.common.Rules.*;
@Service
public class StatisticsService {
    private final UserMapper users;private final ProductMapper products;private final ConnectionMapper connections;
    public StatisticsService(UserMapper u,ProductMapper p,ConnectionMapper a){users=u;products=p;connections=a;}
    public Map<String,Object> get(Map<String,Object> actor){role(actor,"ADMIN");return params("users",users.count(params()),"products",products.count(params()),"applications",connections.count(params()),"pending",products.countByStatus(params("status","PENDING")),"approved",products.countByStatus(params("status","APPROVED")),"completed",connections.countCompleted(params()),"byCategory",products.byCategory(params()));}
}
