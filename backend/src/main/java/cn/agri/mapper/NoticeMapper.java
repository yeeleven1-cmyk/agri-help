package cn.agri.mapper;
import java.util.*;
public interface NoticeMapper {
    Map<String,Object> findById(Map<String,Object> params);
    List<Map<String,Object>> list(Map<String,Object> params);
    int insert(Map<String,Object> params);
    int update(Map<String,Object> params);
    int delete(Map<String,Object> params);
}
