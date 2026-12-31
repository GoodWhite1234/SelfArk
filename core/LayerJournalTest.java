package selfark;

import java.time.*;
import java.util.*;
import static selfark.ArkTest.check;
import static selfark.ProfileTest.deny;
import static selfark.Profiles.*;

public class LayerJournalTest {
    static Instant now=Instant.parse("2026-12-31T12:00:00Z");
    public static void main(String[] args) throws Exception {
        Ark db=new Ark(()->now);
        Profiles r=db.profiles();
        String a=r.create("A"), b=r.create("B");
        String rev=r.draft(a,null,Category.MINE,Kind.NOTE,Speaker.USER,"sky","A record","evidence",true,null);
        r.approve(a,rev);
        String m=r.history(a,now,now).get(0).id();
        Instant first=now;
        now=now.plusSeconds(1);
        Startup grant=r.authorizeStartup(a,"",Startup.Policy.LAYERED);
        deny(()->r.setLayer(b,m,Layer.IDENTITY,true));
        r.setLayer(a,m,Layer.IDENTITY,true);
        check(StartupTest.load(grant,a).state()==Startup.State.REFUSED,"layer revokes");
        r.setLayer(a,m,Layer.TOPIC,false);
        r.setLayer(a,m,Layer.RECENT,true);
        Duration window=Duration.ofDays(7);
        check(r.browseLayers(a,first,now,"",window).get(0).layers().equals(Set.of(Layer.TOPIC,Layer.RECENT)),"before change");
        check(r.browseLayers(a,now,first,"",window).get(0).layers().contains(Layer.TOPIC),"K cutoff");
        check(r.browseLayers(a,now,now,"",window).get(0).layers().equals(Set.of(Layer.IDENTITY,Layer.RECENT)),"manual");
        now=first.plus(window);
        check(r.browseLayers(a,now,now,"",window).get(0).layers().equals(Set.of(Layer.IDENTITY)),"natural expiry");
        r.setLayer(a,m,Layer.IDENTITY,false);
        check(r.browseLayers(a,now,now,"",window).get(0).layers().isEmpty(),"all removed");
        deny(()->r.changeTags(a,m,List.of("x".repeat(513)),List.of()));
        r.changeTags(a,m,List.of("Exercise","Fitness","Bodybuilding","Aesthetics"),List.of());
        var marks=r.tagHistory(a,m,now,now);
        String x=marks.get(0).a(),y=marks.get(1).a(),z=marks.get(2).a();
        deny(()->r.linkMarks(b,x,y));
        r.linkMarks(a,x,y); r.linkMarks(a,y,z); r.linkMarks(a,y,marks.get(3).a());
        deny(()->r.linkMarks(a,x,y)); deny(()->r.linkMarks(a,z,x));
        check(r.fromMark(a,m,x,now,now).size()==3 && r.fromMark(a,m,z,now,now).isEmpty(),"mark-specific");
        String json=StartupTest.bundle(r,a,"");
        check(!json.contains("Exercise") && !json.contains("layerJournal") && !json.contains(x),"private metadata");
        Ark blank=new Ark(()->now);
        String old=blank.backup();
        deny(()->blank.restore(db.archive().replace("IDENTITY","BAD"),true));
        deny(()->blank.restore(db.archive().replace("\""+a+"\",\""+m+"\",\"IDENTITY","\""+b+"\",\""+m+"\",\"IDENTITY"),true));
        check(old.equals(blank.backup()),"rollback");
        blank.restore(db.backup(),false);
        check(db.backup().equals(blank.backup()),"round trip");
        var saved=blank.profiles();
        saved.delete(a,rev);
        check(!blank.backup().contains("JournalV1") && !blank.backup().contains("Exercise"),"purge");
        Ark demo=new Ark(); demo.applyBackup(Profiles.example(),false);
        var sample=demo.profiles();
        String nova=sample.list().get(0).id();
        check(sample.leadingTo(nova,"Polaris",Instant.MAX,Instant.MAX).size()==2,"Android seed");
        System.out.println("PASS manual layer changes, expiry, scope, directed mark selection, consent, rollback, migration and purge");
    }
}
