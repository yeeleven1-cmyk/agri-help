package cn.agri;
import cn.agri.mapper.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.time.LocalDate;
import static cn.agri.common.Rules.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
/** Real MySQL tests; every test transaction is rolled back, leaving seed/user data intact. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
class WorkflowTest {
 @Autowired MockMvc mvc;@Autowired ObjectMapper json;@Autowired UserMapper users;@Autowired ProductMapper products;@Autowired ConnectionMapper applications;
 Map<String,Object> farmer,buyer,admin,other;MockHttpSession fs,bs,as,os;
 Map<String,Object> account(String role)throws Exception{Map<String,Object> m=params("username","t"+UUID.randomUUID().toString().replace("-","").substring(0,16),"password",Passwords.hash("Demo123456"),"name","测试"+role,"phone","13800138000","role",role);users.insert(m);return m;}
 MockHttpSession login(Map<String,Object> u)throws Exception{return (MockHttpSession)mvc.perform(post("/api/auth/login").contentType("application/json").content(json.writeValueAsString(params("username",u.get("username"),"password","Demo123456")))).andExpect(status().isOk()).andReturn().getRequest().getSession();}
 @BeforeEach void setup()throws Exception{farmer=account("FARMER");buyer=account("BUYER");admin=account("ADMIN");other=account("FARMER");fs=login(farmer);bs=login(buyer);as=login(admin);os=login(other);}
 Map<String,Object> product(){return params("name","测试农产品"+UUID.randomUUID().toString().substring(0,8),"category_id",1,"origin","湖南长沙","quantity",100,"price",2.5,"unit","斤","supply_start",LocalDate.now().toString(),"supply_date",LocalDate.now().plusDays(10).toString(),"image","/demo/fruit.svg","reason","集中上市，寻找渠道","phone","13800138000");}
 long create(Map<String,Object> p)throws Exception{return ((Number)json.readValue(mvc.perform(post("/api/products").session(fs).contentType("application/json").content(json.writeValueAsString(p))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),Map.class).get("id")).longValue();}
 void review(long pid,String result)throws Exception{mvc.perform(post("/api/products/"+pid+"/review").session(as).contentType("application/json").content(json.writeValueAsString(params("result",result,"comment","测试审核意见")))).andExpect(status().isOk());}
 void transition(long aid,MockHttpSession session,String status,int expected)throws Exception{mvc.perform(post("/api/applications/"+aid+"/status").session(session).contentType("application/json").content(json.writeValueAsString(params("status",status)))).andExpect(status().is(expected));}
 @Test void completeWorkflowAndPermissions()throws Exception{
  mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());mvc.perform(get("/api/admin/stats").session(bs)).andExpect(status().isForbidden());
  Map<String,Object> p=product();p.put("quantity",-1);mvc.perform(post("/api/products").session(fs).contentType("application/json").content(json.writeValueAsString(p))).andExpect(status().isBadRequest());p.put("quantity",100);long pid=create(p);
  mvc.perform(get("/api/products/"+pid)).andExpect(status().isBadRequest());
  mvc.perform(put("/api/products/"+pid).session(os).contentType("application/json").content(json.writeValueAsString(p))).andExpect(status().isForbidden());
  mvc.perform(post("/api/products/"+pid+"/review").session(bs).contentType("application/json").content("{\"result\":\"APPROVED\",\"comment\":\"越权审核\"}")).andExpect(status().isForbidden());review(pid,"APPROVED");
  mvc.perform(get("/api/products").param("name",p.get("name").toString()).param("origin","长沙").param("category_id","1").param("min_price","2").param("max_price","3").param("since",LocalDate.now().toString())).andExpect(jsonPath("$.total").value(1));
  mvc.perform(get("/api/products?page=abc")).andExpect(status().isBadRequest());
  String input=json.writeValueAsString(params("quantity",20,"note","食堂采购","phone","13800138000"));
  long aid=((Number)json.readValue(mvc.perform(post("/api/products/"+pid+"/applications").session(bs).contentType("application/json").content(input)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),Map.class).get("id")).longValue();
  mvc.perform(post("/api/products/"+pid+"/applications").session(bs).contentType("application/json").content(input)).andExpect(status().isBadRequest());
  mvc.perform(put("/api/products/"+pid).session(fs).contentType("application/json").content(json.writeValueAsString(p))).andExpect(status().isBadRequest());
  transition(aid,os,"ACCEPTED",403);transition(aid,bs,"ACCEPTED",400);transition(aid,fs,"ACCEPTED",200);transition(aid,bs,"COMPLETED",200);transition(aid,fs,"CANCELLED",400);
  mvc.perform(post("/api/products/"+pid+"/status").session(fs).contentType("application/json").content("{\"status\":\"SOLD\"}")).andExpect(status().isOk());
  mvc.perform(get("/api/products").param("name",p.get("name").toString())).andExpect(jsonPath("$.total").value(0));assertFalse(farmer.get("password").equals("Demo123456"));
 }
 @Test void rejectResubmitWithdrawAndExpire()throws Exception{
  Map<String,Object> p=product();long pid=create(p);review(pid,"REJECTED");mvc.perform(get("/api/products/"+pid).session(fs)).andExpect(jsonPath("$.reviews[0].result").value("REJECTED"));
  mvc.perform(put("/api/products/"+pid).session(fs).contentType("application/json").content(json.writeValueAsString(p))).andExpect(status().isOk());mvc.perform(get("/api/products/"+pid).session(fs)).andExpect(jsonPath("$.status").value("PENDING"));
  mvc.perform(post("/api/products/"+pid+"/status").session(fs).contentType("application/json").content("{\"status\":\"WITHDRAWN\"}")).andExpect(status().isOk());
  Map<String,Object> expired=product();expired.put("owner_id",id(farmer,"id"));expired.put("supply_date",LocalDate.now().minusDays(1).toString());expired.put("image","/demo/fruit.svg");products.insert(expired);products.updateStatus(params("id",expired.get("id"),"status","APPROVED"));mvc.perform(get("/api/products").param("name",expired.get("name").toString())).andExpect(jsonPath("$.total").value(0));
 }
 @Test void cancellationRejectionPaginationAndRequiredFields()throws Exception{
  Map<String,Object> missing=product();missing.remove("image");mvc.perform(post("/api/products").session(fs).contentType("application/json").content(json.writeValueAsString(missing))).andExpect(status().isBadRequest());missing=product();missing.put("supply_start",LocalDate.now().plusDays(20).toString());mvc.perform(post("/api/products").session(fs).contentType("application/json").content(json.writeValueAsString(missing))).andExpect(status().isBadRequest());
  String group="分页测试"+UUID.randomUUID().toString().substring(0,7);long pid=0;for(int i=0;i<11;i++){Map<String,Object> p=product();p.put("name",group+i);pid=create(p);}
  mvc.perform(get("/api/products").session(fs).param("scope","mine").param("name",group).param("page","1")).andExpect(jsonPath("$.total").value(11)).andExpect(jsonPath("$.items.length()").value(9));mvc.perform(get("/api/products").session(fs).param("scope","mine").param("name",group).param("page","2")).andExpect(jsonPath("$.items.length()").value(2));
  review(pid,"APPROVED");String input=json.writeValueAsString(params("quantity",10,"note","取消与拒绝流程测试","phone","13800138000"));
  long aid=((Number)json.readValue(mvc.perform(post("/api/products/"+pid+"/applications").session(bs).contentType("application/json").content(input)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),Map.class).get("id")).longValue();transition(aid,bs,"CANCELLED",200);transition(aid,fs,"ACCEPTED",400);
  long second=((Number)json.readValue(mvc.perform(post("/api/products/"+pid+"/applications").session(bs).contentType("application/json").content(input)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),Map.class).get("id")).longValue();transition(second,fs,"REJECTED",200);transition(second,bs,"COMPLETED",400);
  mvc.perform(put("/api/admin/users/"+other.get("id")).session(as).contentType("application/json").content("{\"name\":\"管理员修改资料\",\"phone\":\"13900139001\"}")).andExpect(status().isOk());assertEquals("管理员修改资料",users.findById(params("id",other.get("id"))).get("name"));mvc.perform(get("/api/admin/stats").session(as)).andExpect(status().isOk()).andExpect(jsonPath("$.byCategory.length()").value(5));
 }
 @Test void userNoticeAndImage()throws Exception{
  String username="r"+UUID.randomUUID().toString().substring(0,8);Map<String,Object> input=params("username",username,"password","Demo123456","name","注册用户","phone","13900139000","role","ADMIN");mvc.perform(post("/api/auth/register").contentType("application/json").content(json.writeValueAsString(input))).andExpect(status().isBadRequest());input.put("role","BUYER");mvc.perform(post("/api/auth/register").contentType("application/json").content(json.writeValueAsString(input))).andExpect(status().isOk());mvc.perform(post("/api/auth/register").contentType("application/json").content(json.writeValueAsString(input))).andExpect(status().isBadRequest());
  mvc.perform(put("/api/profile").session(bs).contentType("application/json").content("{\"name\":\"更新资料\",\"phone\":\"13900139000\"}")).andExpect(jsonPath("$.name").value("更新资料"));
  mvc.perform(put("/api/admin/users/"+buyer.get("id")).session(as).contentType("application/json").content("{\"enabled\":0}")).andExpect(status().isOk());mvc.perform(get("/api/applications").session(bs)).andExpect(status().isUnauthorized());
  Map<String,Object> notice=params("title","测试草稿","content","活动说明","status","DRAFT");long nid=((Number)json.readValue(mvc.perform(post("/api/notices").session(as).contentType("application/json").content(json.writeValueAsString(notice))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),Map.class).get("id")).longValue();notice.put("status","PUBLISHED");mvc.perform(put("/api/notices/"+nid).session(as).contentType("application/json").content(json.writeValueAsString(notice))).andExpect(status().isOk());mvc.perform(delete("/api/notices/"+nid).session(as)).andExpect(status().isOk());
  byte[] png=Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jRZkAAAAASUVORK5CYII=");org.springframework.mock.web.MockMultipartFile file=new org.springframework.mock.web.MockMultipartFile("file","test.png","image/png",png);
  String url=json.readValue(mvc.perform(multipart("/api/uploads").file(file).session(fs)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(),Map.class).get("url").toString();mvc.perform(get(url)).andExpect(status().isOk());java.nio.file.Files.deleteIfExists(java.nio.file.Path.of(url.substring(1)));
  mvc.perform(multipart("/api/uploads").file(new org.springframework.mock.web.MockMultipartFile("file","fake.png","image/png","bad".getBytes())).session(fs)).andExpect(status().isBadRequest());
 }
}
