package cn.agri.mapper;
import java.util.*;
public interface ConnectionMapper {
    Map<String,Object> findById(Map<String,Object> params);
    Map<String,Object> lock(Map<String,Object> params);
    long countActive(Map<String,Object> params);
    List<Map<String,Object>> list(Map<String,Object> params);
    int insert(Map<String,Object> params);
    int updateStatus(Map<String,Object> params);
    long count(Map<String,Object> params);
    long countCompleted(Map<String,Object> params);
}
