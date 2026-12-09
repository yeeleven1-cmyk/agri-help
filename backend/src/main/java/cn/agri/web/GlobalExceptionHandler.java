package cn.agri.web;
import cn.agri.common.BusinessException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.slf4j.*;
import java.util.Map;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 private ResponseEntity<?> response(int code,String message){return ResponseEntity.status(code).body(Map.of("message",message));}
 @ExceptionHandler(BusinessException.class) public ResponseEntity<?> business(BusinessException e){return response(e.getStatus(),e.getMessage());}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> data(Exception e){return response(400,"用户名重复或关联数据无效");}
 @ExceptionHandler({IllegalArgumentException.class,org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.multipart.MaxUploadSizeExceededException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class}) public ResponseEntity<?> input(Exception e){return response(400,"输入格式无效或图片超过3MB，请检查输入");}
 @ExceptionHandler(Exception.class) public ResponseEntity<?> unexpected(Exception e){log.error("Request failed: {}",e.getClass().getSimpleName());return response(500,"服务处理失败，请查看后端运行状态");}
}
