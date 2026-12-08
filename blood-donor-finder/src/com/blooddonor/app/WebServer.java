package com.blooddonor.app;

import com.blooddonor.model.Donor;
import com.blooddonor.model.InvalidDonorException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// Built-in localhost:8080 website using the same BloodBank OOP classes
public class WebServer {
    private static final BloodBank bank = new BloodBank();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", ex -> send(ex, 200, "text/html; charset=UTF-8", html()));
        server.createContext("/api/donors", WebServer::handleSearch);
        server.createContext("/api/register", WebServer::handleRegister);
        server.createContext("/api/status", WebServer::handleStatus);
        server.start();
        System.out.println("Website running at http://localhost:8080 (Press Ctrl+C to stop)");
    }

    private static void handleSearch(HttpExchange ex) throws IOException {
        Map<String, String> q = parse(ex.getRequestURI().getRawQuery());
        String bg = q.getOrDefault("bg", "").trim();
        String city = q.getOrDefault("city", "").trim();
        String mode = q.getOrDefault("mode", "compatible");

        Donor[] list;
        if (bg.isEmpty()) list = bank.getAllDonors();
        else {
            SearchStrategy s = mode.equals("exact") ? new ExactMatchSearch() : new CompatibleSearch();
            list = city.isEmpty() ? bank.searchDonors(bg, s) : bank.searchDonors(bg, city, s);
        }

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < list.length; i++) {
            Donor d = list[i];
            if (i > 0) json.append(",");
            int p = bg.isEmpty() ? 0 : BloodBank.getPriority(d.getBloodGroup(), bg);
            json.append(String.format("{\"id\":\"%s\",\"name\":\"%s\",\"bg\":\"%s\",\"city\":\"%s\",\"phone\":\"%s\",\"status\":\"%s\",\"p\":%d}",
                    esc(d.getId()), esc(d.getName()), esc(d.getBloodGroup()), esc(d.getCity()), esc(d.getPhone()), esc(d.getStatus()), p));
        }
        send(ex, 200, "application/json", json.append("]").toString());
    }

    private static void handleRegister(HttpExchange ex) throws IOException {
        Map<String, String> f = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        try {
            Donor d = bank.addDonor(f.get("name"), Integer.parseInt(f.get("age")), f.get("phone"), f.get("city"), f.get("bg"));
            send(ex, 200, "application/json", "{\"ok\":true,\"id\":\"" + esc(d.getId()) + "\"}");
        } catch (InvalidDonorException | IllegalArgumentException e) {
            send(ex, 400, "application/json", "{\"ok\":false,\"err\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private static void handleStatus(HttpExchange ex) throws IOException {
        Map<String, String> f = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        boolean ok = bank.updateStatus(f.getOrDefault("id", ""), f.getOrDefault("status", "Available"));
        send(ex, ok ? 200 : 404, "application/json", "{\"ok\":" + ok + "}");
    }

    private static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    private static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) return m;
        for (String pair : s.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0) m.put(URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8),
                             URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8));
        }
        return m;
    }

    private static String esc(String s) { return s == null ? "" : s.replace("\"", "\\\""); }

    private static String html() {
        return """
        <!DOCTYPE html><html><head><meta charset="UTF-8"><title>Blood Donor Finder</title>
        <style>
          body{font-family:Segoe UI,sans-serif;margin:0;background:#f8fafc}
          header{background:#b91c1c;color:#fff;padding:16px 24px}
          .wrap{max-width:1000px;margin:20px auto;display:grid;grid-template-columns:1fr 2fr;gap:16px;padding:0 12px}
          .card{background:#fff;padding:16px;border-radius:8px;box-shadow:0 2px 6px #0001}
          input,select,button{width:100%;padding:8px;margin:6px 0;box-sizing:border-box}
          button{background:#dc2626;color:#fff;border:0;border-radius:5px;cursor:pointer;font-weight:600}
          table{width:100%;border-collapse:collapse;font-size:14px}th,td{padding:8px;border-bottom:1px solid #e2e8f0;text-align:left}
        </style></head><body>
        <header><h2>Emergency Blood Donor Finder</h2></header>
        <div class="wrap">
          <div class="card"><h3>Register Donor</h3>
            <form id="rf">
              <input name="name" placeholder="Name" required>
              <input name="age" type="number" min="18" max="65" placeholder="Age (18-65)" required>
              <input name="phone" placeholder="Phone (10 digits)" required>
              <input name="city" placeholder="City" required>
              <select name="bg"><option>O-</option><option>O+</option><option>A+</option><option>A-</option><option>B+</option><option>B-</option><option>AB+</option><option>AB-</option></select>
              <button type="submit">Register</button><div id="msg"></div>
            </form>
          </div>
          <div class="card"><h3>Search Donors</h3>
            <div style="display:flex;gap:8px">
              <select id="bg"><option value="">All</option><option>O-</option><option>O+</option><option>A+</option><option>A-</option><option>B+</option><option>B-</option><option>AB+</option><option>AB-</option></select>
              <input id="city" placeholder="City (optional)">
              <select id="mode"><option value="compatible">Compatible</option><option value="exact">Exact</option></select>
              <button onclick="load()">Search</button>
            </div>
            <table><thead><tr><th>ID</th><th>Name</th><th>Group</th><th>City</th><th>Phone</th><th>Status</th></tr></thead><tbody id="tb"></tbody></table>
          </div>
        </div>
        <script>
          async function load(){
            const r=await fetch('/api/donors?bg='+encodeURIComponent(bg.value)+'&city='+encodeURIComponent(city.value)+'&mode='+mode.value);
            const d=await r.json();
            tb.innerHTML=d.map(x=>`<tr><td>${x.id}</td><td>${x.name} ${x.p==1?'(Exact)':x.p==2?'(Compatible)':''}</td><td><b>${x.bg}</b></td><td>${x.city}</td><td>${x.phone}</td><td><select onchange="st('${x.id}',this.value)"><option ${x.status=='Available'?'selected':''}>Available</option><option ${x.status=='Recently Donated'?'selected':''}>Recently Donated</option><option ${x.status=='Unavailable'?'selected':''}>Unavailable</option></select></td></tr>`).join('');
          }
          async function st(id,s){await fetch('/api/status',{method:'POST',body:'id='+id+'&status='+encodeURIComponent(s)});load();}
          rf.onsubmit=async e=>{e.preventDefault();const r=await fetch('/api/register',{method:'POST',body:new URLSearchParams(new FormData(rf))});const d=await r.json();msg.innerText=d.ok?'Saved ID: '+d.id:d.err;if(d.ok){rf.reset();load();}};
          load();
        </script></body></html>""";
    }
}
