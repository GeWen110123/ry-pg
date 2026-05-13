package com.ruoyi.module.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class WebTitleFetcher {

    public static String getTitleFromDomain(String domain) {
        if (!domain.startsWith("http")) {
            domain = "http://" + domain; // 默认添加 http
        }

        try {
            Document doc = Jsoup.connect(domain)
                    .timeout(5000)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/122.0.0.0 Safari/537.36")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Referer", "https://www.google.com/")
                    .get();
            String title = doc.title();
            return title.isEmpty() ? "" : title;

        } catch (Exception e) {
            return "";
        }
    }

//    public static void main(String[] args) {
//        String[] domains = {
//                "example.com",
//                "youtube.com",
//                "www.xjtlu.edu.cn",
//                "unsafe.sh",
//                "https://starmicronics.com/global/",
//                "sslvpn.mattone.com"
//        };
//
//        for (String domain : domains) {
//            System.out.println("Domain: " + domain);
//            System.out.println("Title: " + getTitleFromDomain(domain));
//            System.out.println();
//        }
//    }
}
