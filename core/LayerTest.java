package selfark;

import java.time.*;
import java.util.*;
import static selfark.ArkTest.check;
import static selfark.Profiles.*;
import static selfark.Profiles.Layer.*;
import static selfark.Startup.Policy.LAYERED;

/** All examples here are fictional. */
public class LayerTest {
    private static final Instant FIRST=Instant.parse("2026-06-01T10:00:00Z");
    private static final Duration WEEK=Duration.ofDays(7);
    private static Instant now=FIRST;
    private static String add(Profiles r,String p,Category category,Kind kind,Speaker who,
                              String topic,String body,boolean core) {
        String rev=r.draft(p,null,category,kind,who,topic,body,"source stays local",core,null);
        r.approve(p,rev);
        return rev;
    }
    private static String layered(Profiles r,String p,String topic) {
        String json=StartupTest.load(r.authorizeStartup(p,topic,LAYERED),p).json();
        StartupTest.budget(json);
        check(!json.contains("source stays local") && !json.contains("layers"),"private fields");
        return json;
    }
    private static void views() {
        Ark db=new Ark(()->now);
        Profiles r=db.profiles();
        String a=r.create("Nova"),b=r.create("Nova");
        String rev=add(r,a,Category.SHARED,Kind.EVENT,Speaker.USER,"观星","We drew a star map.",false);
        add(r,b,Category.SHARED,Kind.EVENT,Speaker.USER,"观星","Elsewhere",false);
        String original=db.backup();
        var hits=r.browseLayers(a,now,now,"stargazing",WEEK);
        check(hits.size()==1 && hits.get(0).layers().equals(Set.of(SHARED,TOPIC,RECENT)),"one hit, three layers");
        var first=hits.get(0).entry();
        try { hits.get(0).layers().clear(); throw new AssertionError("mutable layers"); }
        catch(UnsupportedOperationException ok) { /* read-only */ }
        now=FIRST.plus(WEEK);
        var past=r.browseLayers(a,now,now,"",WEEK).get(0);
        check(past.entry().equals(first) && past.layers().equals(Set.of(SHARED,TOPIC)),"boundary, no copy");
        check(r.browseLayers(a,now,now,"",Duration.ofDays(8)).equals(hits),"change window");
        check(r.browseLayers(a,FIRST,FIRST,"",WEEK).equals(hits),"historical viewpoint");
        check(r.browseLayers(a,now,now,"",Duration.ZERO).get(0).layers().equals(past.layers()),"disable recent");
        ProfileTest.deny(()->r.browseLayers(a,now,now,"",Duration.ofSeconds(-1)));
        check(original.equals(db.backup()),"views never change archive");
        check(!layered(r,a,"").contains(rev) && !layered(r,a,"art").contains(rev),"no implicit scope");
        String json=layered(r,a,"观星");
        check(json.contains(rev) && json.indexOf(rev)==json.lastIndexOf(rev) && !json.contains("Elsewhere"),
            "once per revision and profile");
        String update=r.draft(a,rev,Category.SHARED,Kind.EVENT,Speaker.USER,"map","We finished it.",
            "a second excerpt",false,now);
        Instant pending=now;
        check(r.browseLayers(a,now,now,"",WEEK).equals(List.of(past)),"no draft replacement");
        now=now.plusSeconds(1);
        r.approve(a,update);
        check(r.browseLayers(a,now,pending,"",WEEK).equals(List.of(past)),"approval cutoff");
        check(r.browseLayers(a,now,now,"观星",WEEK).isEmpty(),"match after revision resolution");
        var revised=r.browseLayers(a,now,now,"map",WEEK).get(0);
        check(revised.entry().id().equals(first.id()) && revised.entry().revision().equals(update)
            && revised.layers().contains(RECENT),"one lineage");
        check(r.browseLayers(a,FIRST,now,"",WEEK).equals(hits),"effective cutoff");
        Ark copy=new Ark(()->now);
        copy.restore(db.backup(),false);
        check(copy.profiles().browseLayers(a,now,now,"",WEEK).equals(List.of(revised)),"rebuild after restore");
        r.delete(a,rev);
        check(r.browseLayers(a,now,now,"",WEEK).isEmpty(),"no stale references");
        System.out.println("PASS One approved event in three layers, then two. Time, profiles, revisions, restore and deletion");
    }
    private static void capacity() {
        Profiles r=new Profiles(()->now);
        String a=r.create("Lyra");
        for(int i=0;i<10;i++)
            add(r,a,Category.MINE,Kind.PREFERENCE,Speaker.USER,"习惯",
                "第"+i+"条练习偏好，先看一张示意图，再看例子，最后独立完成。",true);
        now=now.plusSeconds(10);
        String topic=add(r,a,Category.SHARED,Kind.EVENT,Speaker.USER,"观星","观测从周六改到周日，集合地点保持不变。",false);
        var views=r.browseLayers(a,now,now,"",WEEK);
        check(views.size()==11 && views.stream().filter(h->h.layers().contains(STYLE)).count()==10,"style count");
        String old=StartupTest.bundle(r,a,"观星"),next=layered(r,a,"观星");
        StartupTest.budget(old);
        check(!old.contains(topic) && next.contains(topic) && old.contains("\"omitted\":1")
            && next.contains("\"omitted\":1"),"one topic fits by displacing one preference");
        check(!StartupTest.bundle(r,a,"观星").contains(topic),"new policy is opt-in");
        System.out.println("PASS 10 preferences + 1 topic, 4096 UTF-8 bytes per speaker. Default 10 + 0, layered 9 + 1");
        String role=add(r,a,Category.MINE,Kind.ROLE,Speaker.USER,"role","I am the coordinator.",true);
        String ai=add(r,a,Category.AI,Kind.INTERACTION,Speaker.AI,"观星","I ask about the weather.",false);
        String sample=add(r,a,Category.SHARED,Kind.SAMPLE,Speaker.AI,"sky","For example",false);
        check(r.browseLayers(a,now,now,"role",WEEK).get(0).layers().contains(IDENTITY),"identity");
        var example=r.browseLayers(a,now,now,"sky",WEEK).get(0);
        check(example.entry().revision().equals(sample) && example.layers().equals(Set.of(SHARED,STYLE,TOPIC,RECENT)),
            "shared style");
        now=now.plusSeconds(1);
        String last=add(r,a,Category.MINE,Kind.NOTE,Speaker.USER,"观星","Meet at noon.",false);
        now=now.plusSeconds(1);
        String big=add(r,a,Category.MINE,Kind.NOTE,Speaker.USER,"观星","🌠".repeat(1100),false);
        String json=layered(r,a,"观星");
        check(json.contains(last) && json.contains(role) && json.contains(ai) && !json.contains(big)
            && !json.contains(sample) && !json.contains(topic),"role and newest fitting topic, speakers and overflow");
        r.exclude(a,last,true);
        String after=layered(r,a,"观星");
        check(!after.contains(last) && after.contains(topic) && after.contains(ai),"honor exclusion");
        var grant=r.authorizeStartup(a,"观星",LAYERED);
        r.revoke();
        check(StartupTest.load(grant,a).state()==Startup.State.REFUSED,"revocation");
        r.setStartup(a,false);
        check(StartupTest.load(r.authorizeStartup(a,"观星",LAYERED),a).state()==Startup.State.SKIPPED,"disabled");
        System.out.println("PASS Identity, style, scope, oversized records, speaker limits, exclusion, revocation and opt-out");
    }
    public static void main(String[] args) { views(); capacity(); }
}
