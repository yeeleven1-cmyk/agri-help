package cn.agri.common;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public final class Rules {
    private Rules(){}
    public static void check(boolean valid,String message){if(!valid)throw new BusinessException(400,message);}
    public static Map<String,Object> params(Object...pairs){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i<pairs.length;i+=2)m.put(pairs[i].toString(),pairs[i+1]);return m;}
    public static Map<String,Object> found(Map<String,Object> row){if(row==null)throw new BusinessException(404,"记录不存在");return row;}
    public static long id(Map<String,Object> m,String key){return ((Number)m.get(key)).longValue();}
    public static String text(Map<String,Object> m,String key,int max){String s=Objects.toString(m.get(key),"").trim();check(!s.isEmpty()&&s.length()<=max,key+" 必填且长度不超过"+max);return s;}
    public static BigDecimal number(Map<String,Object> m,String key,boolean zero){try{BigDecimal n=new BigDecimal(text(m,key,20));check(n.scale()<=2&&n.compareTo(new BigDecimal("9999999999"))<=0&&(zero?n.signum()>=0:n.signum()>0),key+" 数值无效，最多两位小数");return n;}catch(NumberFormatException e){throw new BusinessException(400,key+" 必须为数字");}}
    public static String phone(Map<String,Object> m){String p=text(m,"phone",30);check(p.matches("[0-9+() -]{6,30}"),"请输入有效联系电话");return p;}
    public static LocalDate date(String value){try{return LocalDate.parse(value);}catch(Exception e){throw new BusinessException(400,"日期格式必须为 yyyy-MM-dd");}}
    public static void role(Map<String,Object> u,String role){if(u==null)throw new BusinessException(401,"请先登录");if(!role.equals(u.get("role")))throw new BusinessException(403,"当前角色无权操作");}
    public static void allowed(boolean valid){if(!valid)throw new BusinessException(403,"无权操作该记录");}
    public static Map<String,Object> safe(Map<String,Object> u){Map<String,Object> m=new LinkedHashMap<>(u);m.remove("password");return m;}
}
