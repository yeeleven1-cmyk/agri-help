package cn.agri.mapper;
import java.util.*;
public interface UserMapper {
    Map<String,Object> findById(Map<String,Object> params);
    Map<String,Object> findByUsername(Map<String,Object> params);
    int insert(Map<String,Object> params);
    int updateProfile(Map<String,Object> params);
    int updateEnabled(Map<String,Object> params);
    List<Map<String,Object>> list(Map<String,Object> params);
    long count(Map<String,Object> params);
}
