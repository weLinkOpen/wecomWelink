package welink;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Method;
import java.util.*;

/** Every enterprise HTTP operation is exercised against a local fixture. */
public class JavaRouteTest {
 static volatile String wireMethod,wirePath,wireQuery,wireBody,contentType;
 static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
 static String camel(String value){String[] parts=value.split("[._-]");StringBuilder result=new StringBuilder(parts[0]);for(int i=1;i<parts.length;i++)result.append(Character.toUpperCase(parts[i].charAt(0))).append(parts[i].substring(1));return result.toString();}
 public static void main(String[] argv)throws Exception{
  HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  server.createContext("/",ex->{
   wireMethod=ex.getRequestMethod();wirePath=ex.getRequestURI().getRawPath();wireQuery=ex.getRequestURI().getRawQuery();contentType=ex.getRequestHeaders().getFirst("Content-Type");wireBody=new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
   byte[] reply="{\"code\":0,\"data\":{\"ok\":true}}".getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","application/json");ex.sendResponseHeaders(200,reply.length);ex.getResponseBody().write(reply);ex.close();
  });server.start();int count=0;
  try{
   WeLink wx=new WeLink("key_test","http://127.0.0.1:"+server.getAddress().getPort());
   Map<?,?> ref=(Map<?,?>)WeLink.Json.read(Files.readString(Path.of("docs/reference.json")));
   for(Object entry:(List<?>)ref.get("endpoints")){
    Map<?,?> e=(Map<?,?>)entry;if(Boolean.TRUE.equals(e.get("streaming")))continue;
    String id=(String)e.get("id"),path=(String)e.get("path");List<?> params=(List<?>)e.getOrDefault("params",null);if(params==null)params=List.of();
    List<Object> args=new ArrayList<>();List<Class<?>> types=new ArrayList<>();Map<String,Object> opts=new LinkedHashMap<>();boolean upload=false;
    for(Object value:params){Map<?,?> p=(Map<?,?>)value;String name=(String)p.get("name"),type=(String)p.get("type");Object sample=type.equals("boolean")?false:type.equals("integer")?0:type.equals("array")?List.of("a","b"):type.equals("object")||type.equals("any")?Map.of("fixture",true):type.equals("file")?"file-fixture".getBytes(StandardCharsets.UTF_8):"fixture";
     if("path".equals(p.get("in"))){args.add("a/b ?");types.add(String.class);path=path.replace("{"+name+"}",URLEncoder.encode("a/b ?",StandardCharsets.UTF_8).replace("+","%20"));}else opts.put(name,sample);
     if(name.equals("file")&&type.equals("file"))upload=true;
    }
    if(upload){args.add("fixture.bin");types.add(String.class);args.add("file-fixture".getBytes(StandardCharsets.UTF_8));types.add(byte[].class);}
    boolean hasOptions=false;for(Object value:params){Map<?,?> p=(Map<?,?>)value;if(!"path".equals(p.get("in"))&&!("file".equals(p.get("name"))&&"file".equals(p.get("type"))))hasOptions=true;}
    if(hasOptions){args.add(opts);types.add(Map.class);}
    Method fn=WeLink.class.getMethod(camel(id),types.toArray(new Class<?>[0]));fn.invoke(wx,args.toArray());count++;
    check(wireMethod.equals(e.get("method"))&&wirePath.equals("/v1"+path),id+" route");
    Map<?,?> body=wireBody.startsWith("{")?(Map<?,?>)WeLink.Json.read(wireBody):Map.of();
    for(Object value:params){Map<?,?> p=(Map<?,?>)value;String name=(String)p.get("name");if("path".equals(p.get("in")))continue;
     if("query".equals(p.get("in"))){check(wireQuery!=null&&wireQuery.contains(name+"="),id+" query "+name);}
     else if(upload){check(contentType.startsWith("multipart/form-data")&&wireBody.contains("name=\""+name+"\""),id+" form "+name);if("original".equals(name))check(wireBody.contains("\r\n\r\nfalse\r\n"),id+" boolean");}
     else check(body.containsKey(name)&&String.valueOf(body.get(name)).equals(String.valueOf(opts.get(name))),id+" body "+name);
    }
   }
   check(!wx.platformUserWebsocket(Map.of("cursor","evt_test")).contains("key_test"),"URL leaked auth");
   System.out.println("Java enterprise routes passed: "+count);
  }finally{server.stop(0);}
 }
}
