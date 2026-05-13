package com.ruoyi.module.utils;


import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.Base64Codec;

public class JwtUtils {
    /**
     * token 过期时间, 单位: 毫秒. 这个值表示 30 天
     */
    private static final long TOKEN_EXPIRED_TIME =60*1000;

    public static final String jwtId = "apitokenfor1000coins";

    /**
     * jwt 加密解密密钥(可自行填写)
     */
    final static Base64.Decoder decoder = Base64.getDecoder();
    final static Base64.Encoder encoder = Base64.getEncoder();
    
    private static String JWT_SECRET ="*WRt^%4CZ@%hyYe&FKEmtuFOa^@$&B!0pYz9JlG2GUlcNbHi&XqbvhIUhfY%9r796zYzfu2JaOWZGnN0HxR32PD4hO0X3EeoWk6NfZwtDm0PvmuAJz2vidM7JTXFPE6tDdqUDl9/+4MTsmKlJSs";
   static {
	    byte[] textByte = null;
		try {
			textByte = JWT_SECRET.getBytes("UTF-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		JWT_SECRET = encoder.encodeToString(textByte);
   }
    
   // private static final String JWT_SECRET1 = "KldSdF4lNENaQCVoeVllJkZLRW10dUZPYV5AJCZCITBwWXo5SmxHMkdVbGNOYkhpJlhxYnZoSVVoZlklOXI3OTZ6WXpmdTJKYU9XWkduTjBIeFIzMlBENGhPMFgzRWVvV2s2TmZad3REbTBQdm11QUp6MnZpZE03SlRYRlBFNnREZHFVRGw5Lys0TVRzbUtsSlNz";

    /**
     * 创建JWT
     */
    public static String createJWT(Map<String, Object> claims, Long time) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS512; //指定签名的时候使用的签名算法，也就是header那部分，jjwt已经将这部分内容封装好了。
        Date now = new Date(System.currentTimeMillis());

        //SecretKey secretKey = generalKey();
        long nowMillis = System.currentTimeMillis();//生成JWT的时间
        //下面就是在为payload添加各种标准声明和私有声明了
        JwtBuilder builder = Jwts.builder() //这里其实就是new一个JwtBuilder，设置jwt的body
                .setClaims(claims)          //如果有私有声明，一定要先设置这个自己创建的私有的声明，这个是给builder的claim赋值，一旦写在标准的声明赋值之后，就是覆盖了那些标准的声明的
                .setId(jwtId)                  //设置jti(JWT ID)：是JWT的唯一标识，根据业务需要，这个可以设置为一个不重复的值，主要用来作为一次性token,从而回避重放攻击。
                .setIssuedAt(now)           //iat: jwt的签发时间
                .signWith(signatureAlgorithm, JWT_SECRET);//设置签名使用的签名算法和签名使用的秘钥
        if (time >= 0) {
            long expMillis = nowMillis + time;
            Date exp = new Date(expMillis);
            builder.setExpiration(exp);     //设置过期时间
        }
        return builder.compact();
    }


    /**
     * 验证jwt
     */
    public static Claims verifyJwt(String token) {
        //签名秘钥，和生成的签名的秘钥一模一样
        //SecretKey key = generalKey();
        Claims claims;
        try {
            claims = Jwts.parser()  //得到DefaultJwtParser
                    .setSigningKey(JWT_SECRET )       //设置签名的秘钥
                    .parseClaimsJws(token).getBody();
        } catch (Exception e) {
            claims = null;
        }//设置需要解析的jwt
        return claims;

    }

     public static void main(String[] args) {
        // 生成token
    	Map<String, Object> map = new HashMap<>();
        map.put("status", "success");
        String token=createJWT(map, TOKEN_EXPIRED_TIME);
        //System.err.println("token:"+token);
        // 验证
        Claims claims = verifyJwt("eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdGF0dXMiOiJzdWNjZXNzIiwiaWF0IjoxNjI4NTg5NzAzLjgxNjYzMzcsImV4cCI6MTYzMjE4OTcwMy44MTY2MzM3fQ.1v_MAz9DYekdUynek7z3T20ChyDeiAVkFGoT5wkxGkXVMRmLFP7q0FX-wepuKkrcRf-9TpZt6eWbG_SD_8ZtSg");
         Date d1 = claims.getIssuedAt();
        Date d2 = claims.getExpiration();
       SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        //System.out.println("令牌签发时间：" + sdf.format(d1));
        //System.out.println("令牌过期时间：" + sdf.format(d2));
        String status = (String)claims.get("status");
        //System.err.println("status:" + status);
    } 
}