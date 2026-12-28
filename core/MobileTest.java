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
        System.out.println("PASS AES-GCM random IV, tamper rejection and snapshot reopen");
        String raw=db.originals().iterator().next().rawText();
        String e1="In my stargazing lesson, I plan to explain the star chart first, then help students find the Big Dipper.";
        String json=Json.encode(Map.of("schema","selfark.conversation/1","provider","demo-a",
            "request_id","sky-001","messages",List.of(Map.of("id","m1","role","unknown","text",e1,
            "at","2026-03-02T09:00:00+08:00"))));
        check(classify(e1).size()==2 && classify("Phases of the Moon").containsKey("Astronomy and space")
            && classify("Database indexes").containsKey("Computing and information")
            && classify("An appreciation of poetry").containsKey("Language and art") && classify("xyzzy").isEmpty(),"classification");
        now=time("03-02T09:00");
        Ark a=new Ark(()->now);
        Input input=parse(json,true);
        String obj=ingest(a,input,null,"Knowledge",TITLE,"Star chart class","Explain the star chart first, then find the Big Dipper","",true,Set.of("Manual"),null);
        check(existing(a,input).size()==1 && existing(a,input).get(0).speaker().equals("unknown"),"retry");
        reject(()->existing(a,parse(json.replace("Big Dipper","Southern Cross"),true)));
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
        ingest(a,parse("I changed my mind. Find the Big Dipper first, then check the star chart.",false),obj,"Knowledge",TITLE,"Star chart class","Find the Big Dipper first","",true,Set.of(),null);
        var v=a.read(obj,march,march).current();
        String out=preview(a,obj,march,march,v.id(),Set.copyOf(v.sourceRefs()),300);
        List<String> received=new ArrayList<>();
        send(out,false,received::add);
        check(received.isEmpty(),"cancel");
        send(out,true,received::add);
        check(received.equals(List.of(out)) && out.contains(e1) && !out.contains("changed my mind") && out.length()<=300,"receiver");
        reject(()->preview(a,obj,march,march,v.id(),Set.copyOf(a.read(obj,now,now).current().sourceRefs()),300));
        check(Json.parse(Json.encode(raw+"🪐\n\"")).equals(raw+"🪐\n\""),"unicode");
        reject(()->Json.encode("unpaired"+(char)0xd800));
        reject(()->Json.encode("unpaired"+(char)0xdc00));
        System.out.println("PASS Both inputs, classification, corrections, retry, conflict, invalid input, links, unknown roles, preview, receipt and cancellation");
    }
}
