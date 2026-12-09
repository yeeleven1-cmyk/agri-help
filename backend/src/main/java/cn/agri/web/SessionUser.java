package cn.agri.web;
import cn.agri.service.UserService;
import cn.agri.common.BusinessException;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import java.util.Map;
@Component
public class SessionUser {
    private final UserService users;public SessionUser(UserService users){this.users=users;}
    public Map<String,Object> get(HttpServletRequest request,boolean required){HttpSession session=request.getSession(false);Object uid=session==null?null:session.getAttribute("uid");if(uid==null){if(required)throw new BusinessException(401,"请先登录");return null;}try{return users.current(((Number)uid).longValue());}catch(BusinessException e){session.invalidate();throw e;}}
    public Map<String,Object> require(HttpServletRequest request){return get(request,true);}
}
