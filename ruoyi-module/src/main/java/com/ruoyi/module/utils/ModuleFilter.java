package com.ruoyi.module.utils;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
public class ModuleFilter implements Filter {
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");//设置日期格式
    //单位时间内最大访问数
    private static final Integer MAX_COUNT = 50;
    //单位时间
    private static final Integer UNIT_TIME = 60 * 1000;//秒
    //限制时长
    private static final Long BlACK_TIME = 10L;//加入黑名单时间

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        System.out.println(getUrlFrom(servletRequest).indexOf("/module/merge/createOrder") > -1);
        System.out.println(getUrlFrom(servletRequest));
        if (!"/favicon.ico".equals(getUrlFrom(servletRequest))
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/createUs") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/getCodeList") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/getAddPrice") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/getPrice") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/charges") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/renewal") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/added") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/order/list") > -1)
                && !(getUrlFrom(servletRequest).indexOf("/module/merge/getOrder") > -1)) {
            HttpServletRequest request = (HttpServletRequest) servletRequest;
            HttpServletResponse response = (HttpServletResponse) servletResponse;
            String ip = request.getHeader("realIp");//python服务器传过来的真实ip
            String serverGetIp = getIPAddress(request);//服务器本身获取到的ip
            ip = serverGetIp;
            //System.err.println("python_realIp:"+ip);//System.err.println("本地get到ip:"+serverGetIp);
//        	if(!("127.0.0.1".equals(serverGetIp)//白名单
//        			||"165.232.168.134".equals(serverGetIp)
//        			||"165.232.168.105".equals(serverGetIp)
//                    ||"149.28.30.214".equals(serverGetIp)
//        	     )){
//        		//System.err.println("未通过python服务器进行请求，拦截！");
//        		renderString(response);
//        		return;
//        	}else {
            //System.out.println("the request of {}："+request.getServletPath().toString());
            //ip频繁检测
            if (StringUtils.isNotEmpty(ip) && !"null".equals(ip) && !"unknown".equals(ip) && !"0.0.0.0".equals(ip)) {//python端穿过来的ip不为空
                //过滤黑名单
                if (redisTemplate.hasKey("filter:ip:black:" + ip)) {
                    //System.out.println("ip可能是恶意ip 已被限制=>" + ip + " 倒计时" + redisTemplate.getExpire("filter:ip:black:" + ip,TimeUnit.SECONDS));
                    renderString(response, "ip It could be a malicious IP address=>" + ip + " The countdown" + redisTemplate.getExpire("filter:ip:black:" + ip, TimeUnit.SECONDS));
                    return;
                }
                //判断ip是否首次访问
                if (redisTemplate.opsForHash().hasKey("filter:ip:normal", "count:" + ip)) {
                    //判断最大访问次数
                    Integer maxCount = Integer.valueOf(redisTemplate.opsForHash().get("filter:ip:normal", "count:" + ip).toString());
                    //System.out.println("ip：" + ip + " 访问" + maxCount + "次");
                    Long maxTime = Long.valueOf(redisTemplate.opsForHash().get("filter:ip:normal", "time:" + ip).toString());
                    if (System.currentTimeMillis() - maxTime < UNIT_TIME) {
                        if (maxCount > MAX_COUNT) {//单位时间访问次数超限
                            redisTemplate.opsForValue().set("filter:ip:black:" + ip, "1", BlACK_TIME, TimeUnit.MINUTES);
                            String str[] = {"count:" + ip, "time:" + ip};
                            redisTemplate.opsForHash().delete("filter:ip:normal", str);
                            renderString(response, "IP Access to too much");
                            return;
                        } else {//单位时间内访问次数加1
                            redisTemplate.opsForHash().put("filter:ip:normal", "count:" + ip, Integer.toString(maxCount + 1));
                        }
                    } else {//ip访问未频繁
                        initVisitsIP(ip);
                    }
                } else {
                    initVisitsIP(ip);
                }
            } else {
                //System.err.println("真实ip为空，不走ip过滤方法");
            }
            //访问限制结束
            String token = request.getHeader("token");//token
            if (StringUtils.isEmpty(token)) {
                System.out.println("no token");
                renderString(response, "no token");
                return;
            } else {
                try {
                    System.out.println("token:" + token);
                    String resToken = Aes128Utils.decrypt(token);
                    JSONObject json = JSONObject.parseObject(resToken);
                    String oldTimestamp = json.getString("timestamp");
                    Long nowDateTimeStamp = System.currentTimeMillis();
                    System.out.println("new");
                    System.out.println("now:" + sdf.format(new Date(nowDateTimeStamp)));
                    System.out.println("new");
                    System.out.println(nowDateTimeStamp);
                    System.out.println("old");
                    Long timeMinute = (nowDateTimeStamp - Long.parseLong(oldTimestamp)) / (1000 * 120);
                    if (timeMinute > 1) {    //一分钟内有效，>1说明超出一分钟
                        renderString(response, "token failure");
                        return;
                    }
                } catch (Exception e) {
                    //
                    //System.out.println("传过来的token"+token);
                    renderString(response, "token fail");
                    return;
                }

            }
            filterChain.doFilter(servletRequest, servletResponse);
        } else {//过滤通过（请求图标）
//            HttpServletRequest request = (HttpServletRequest) servletRequest;
//            HttpServletResponse response = (HttpServletResponse) servletResponse;
//            String ip = request.getHeader("realIp");
//            //python服务器传过来的真实ip
//            String serverGetIp = getIPAddress(request);//服务器本身获取到的ip
//            ip = serverGetIp;
//            //System.err.println("python_realIp:"+ip);//System.err.println("本地get到ip:"+serverGetIp);
//            if (!("127.0.0.1".equals(serverGetIp)//白名单
//                    || "103.27.109.221".equals(serverGetIp)
//            )) {
//                //System.err.println("未通过python服务器进行请求，拦截！");
//                renderString(response, "1232111111");
//                return;
//            }
            filterChain.doFilter(servletRequest, servletResponse);
        }

    }

    @Override
    public void destroy() {
        //System.err.println("ssss结束");
    }


    private String getUrlFrom(ServletRequest servletRequest) {
        if (servletRequest instanceof HttpServletRequest) {
            return ((HttpServletRequest) servletRequest).getServletPath().toString();
        }
        return "";
    }

    public static String getIPAddress(HttpServletRequest request) {
        String ip = null;

        //X-Real-IP：nginx服务代理
        String ipAddresses = request.getHeader("X-Real-IP");

        if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
            //X-Forwarded-For：Squid 服务代理
            ipAddresses = request.getHeader("X-Forwarded-For");
        }

        if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
            //Proxy-Client-IP：apache 服务代理
            ipAddresses = request.getHeader("Proxy-Client-IP");
        }

        if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
            //WL-Proxy-Client-IP：weblogic 服务代理
            ipAddresses = request.getHeader("WL-Proxy-Client-IP");
        }

        if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
            //HTTP_CLIENT_IP：有些代理服务器
            ipAddresses = request.getHeader("HTTP_CLIENT_IP");
        }

        //有些网络通过多层代理，那么获取到的ip就会有多个，一般都是通过逗号（,）分割开来，并且第一个ip为客户端的真实IP
        if (ipAddresses != null && ipAddresses.length() != 0) {
            ip = ipAddresses.split(",")[0];
        }

        //还是不能获取到，最后再通过request.getRemoteAddr();获取
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }


    public static String renderString(HttpServletResponse response, String mssage) {
        try {
            response.setStatus(401);
            response.getWriter().print(mssage);
            response.getWriter().close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 初始化访问ip
     *
     * @param ip
     */
    private void initVisitsIP(String ip) {
        redisTemplate.opsForHash().put("filter:ip:normal", "count:" + ip, "1");
        redisTemplate.opsForHash().put("filter:ip:normal", "time:" + ip, String.valueOf(System.currentTimeMillis()));
    }

}