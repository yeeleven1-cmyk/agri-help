package cn.agri.mapper;
import java.util.*;
public interface CategoryMapper {
    Map<String,Object> findById(Map<String,Object> params);
    List<Map<String,Object>> list(Map<String,Object> params);
}
