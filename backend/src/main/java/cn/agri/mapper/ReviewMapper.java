package cn.agri.mapper;
import java.util.*;
public interface ReviewMapper {
    List<Map<String,Object>> listByProduct(Map<String,Object> params);
    int insert(Map<String,Object> params);
}
