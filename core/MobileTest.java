package selfark;

import java.util.*;
import java.time.*;
import javax.crypto.*;
import static selfark.ArkTest.*;
import static selfark.Flow.*;

public class MobileTest {
    static void reject(Runnable r) {
        try { r.run(); throw new AssertionError("expected refusal"); }
        catch (RuntimeException expected) { /* rejected */ }
    }
    public static void main(String[] args) throws Exception {
        fixture();
        KeyGenerator gen=KeyGenerator.getInstance("AES");
        gen.init(256);
        SecretKey key=gen.generateKey();
        byte[] data=Seal.encrypt(key,db.archive());
        check(!Arrays.equals(data,Seal.encrypt(key,db.archive())),"random nonce");
        Ark copy=Ark.reopen(Seal.decrypt(key,data),()->now);
        check(copy.read(id,now,now).equals(db.read(id,now,now)),"restart");
        data[13]^=1;
        try { Seal.decrypt(key,data); throw new AssertionError("tamper"); }
        catch (AEADBadTagException expected) { /* denied */ }
        System.out.println("PASS AES-GCM 随机 IV 篡改拒绝 内存快照重开");
        String raw=db.originals().iterator().next().rawText();
        String e1="观星课上，我准备先讲星图，再带学员找北斗七星。";
        String json=Json.encode(Map.of("schema","selfark.conversation/1","provider","demo-a",
            "request_id","sky-001","messages",List.of(Map.of("id","m1","role","unknown","text",e1,
            "at","2026-03-02T09:00:00+08:00"))));
        check(classify(e1).size()==2 && classify("月相变化").containsKey("天文学与宇宙")
            && classify("数据库索引").containsKey("计算机与信息")
            && classify("对诗歌的赏析").containsKey("语言与艺术") && classify("呃呃").isEmpty(),"classification");
        now=time("03-02T09:00");
        Ark a=new Ark(()->now);
        Input input=parse(json,true);
        String obj=ingest(a,input,null,"知识",TITLE,"星图课","先讲星图，再找北斗","",true,Set.of("人工"),null);
        check(existing(a,input).size()==1 && existing(a,input).get(0).speaker().equals("unknown"),"retry");
        reject(()->existing(a,parse(json.replace("北斗","南方"),true)));
        reject(()->parse("{",true)); reject(()->parse("",false)); reject(()->parse("https://demo.invalid",false));
        reject(()->parse(json.replace(e1,"https://demo.invalid"),true));
        reject(()->parse(json.replace("sky-001",""),true));
        reject(()->parse(json.replace("m1",""),true));
        reject(()->parse(json+"garbage",true));
        check(parse(json,false).equals(input),"pasted json");
        check(a.originals().size()==1 && a.ids().size()==1,"no partial records");
        classify(e1);
        check(a.read(obj,now,now).tags().size()==1,"manual");
        Instant march=now;
        now=time("04-10T10:00");
        ingest(a,parse("我改主意了，先找北斗，再用星图核对",false),obj,"知识",TITLE,"星图课","先找北斗","",true,Set.of(),null);
        var v=a.read(obj,march,march).current();
        String out=preview(a,obj,march,march,v.id(),Set.copyOf(v.sourceRefs()),300);
        List<String> received=new ArrayList<>();
        send(out,false,received::add);
        check(received.isEmpty(),"cancel");
        send(out,true,received::add);
        check(received.equals(List.of(out)) && out.contains(e1) && !out.contains("改主意") && out.length()<=300,"receiver");
        reject(()->preview(a,obj,march,march,v.id(),Set.copyOf(a.read(obj,now,now).current().sourceRefs()),300));
        check(Json.parse(Json.encode(raw+"🪐\n\"")).equals(raw+"🪐\n\""),"unicode");
        System.out.println("PASS 双入口 分类与人工更正 重试 冲突 损坏 空白 链接 未知角色 限选预览 本地接收 取消零发送");
    }
}
