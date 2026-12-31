package selfark;

import java.time.*;
import java.util.*;
import static selfark.ArkTest.check;
import static selfark.ProfileTest.deny;
import static selfark.Profiles.*;
import static selfark.ProfileTags.*;
import static selfark.ProfileTags.Match.*;

public class ProfileTagsTest {
    private static final Instant START=Instant.parse("2026-01-01T08:00:00Z");
    private static Instant now=START;
    private static final Duration WEEK=Duration.ofDays(7);
    private static final List<String> NONE=List.of();
    private static final Ark db=new Ark(()->now);
    private static final Profiles repo=db.profiles();
    private static final String p=repo.create("Nova"), q=repo.create("Nova");
    private static String draft(String profile,String body) {
        return repo.draft(profile,null,Category.SHARED,Kind.EVENT,Speaker.USER,
            "journal",body,"fictional excerpt",false,now);
    }
    private static Entry add(String profile,String text,List<String> labels,String... origins) {
        String rev=draft(profile,text);
        repo.approve(profile,rev,labels,List.of(origins));
        return repo.history(profile,now,now).stream().filter(e->e.revision().equals(rev)).findFirst().orElseThrow();
    }
    private static List<Tagged> search(String profile,Match mode,String... query) {
        return repo.browseTagged(profile,now,now,"",WEEK,List.of(query),mode);
    }
    private static Mark mark(Entry e,String label) {
        for(Tagged row:search(e.profile(),ALL,label)) if(row.hit().entry().id().equals(e.id()))
            for(Mark m:row.marks()) if(m.label().name().equals(label)) return m;
        throw new AssertionError(label);
    }
    private static List<Trail> trace(Entry e) { return repo.outcomes(e.profile(),e.id(),now,now); }
    private static String names(Trail trail) {
        StringJoiner s=new StringJoiner(" -> ");
        for(Mark m:trail.path()) s.add(m.label().name());
        return s.toString();
    }
    private static void restoreDenied(String archive) {
        Ark blank=new Ark(()->now);
        deny(()->blank.restore(archive,true));
        check(blank.empty(),"bad journal applied");
    }
    private static void facets() {
        String legacy=db.backup();
        Ark original=new Ark(()->now);
        original.restore(legacy,false);
        check(!legacy.contains("tagJournalV1") && legacy.equals(original.backup()),"legacy round trip");
        Entry e=add(p,"We rehearsed a conversation.",List.of("学习","感情","生活","技能锻炼","学习"));
        check(search(p,ALL,"学习","技能锻炼").get(0).marks().size()==4,"four labels");
        check(search(p,ANY,"生活","unknown").size()==1 && search(p,ALL,"生活","unknown").isEmpty(),"any/all");
        check(repo.changeTags(p,e.id(),List.of(" 生活 ","C#","C++","CAFÉ","cafe\u0301"),NONE)==3,"normalization");
        check(search(p,ALL,"C++","c#","cafe\u0301").size()==1,"multilingual");
        String snapshot=db.backup();
        deny(()->repo.changeTags(p,e.id(),List.of("first","  "),NONE));
        deny(()->repo.changeTags(p,e.id(),List.of("x"),List.of("X")));
        deny(()->repo.changeTags(q,e.id(),List.of("other"),NONE));
        deny(()->repo.changeTags(p,e.id(),List.of("x","\uD800"),NONE));
        check(repo.changeTags(p,e.id(),List.of("学习"),List.of("unknown"))==0,"repeated edit");
        check(snapshot.equals(db.backup()),"atomic change");
        var g=repo.authorizeStartup(p,"journal");
        now=now.plusSeconds(1);
        repo.changeTags(p,e.id(),List.of("独立标签"),List.of("生活"));
        check(StartupTest.load(g,p).state()==Startup.State.REFUSED,"stale grant");
        check(search(p,ALL,"生活").isEmpty() &&
            repo.browseTagged(p,START,now,"",WEEK,List.of("生活"),ALL).size()==1,"history");
        check(!StartupTest.bundle(repo,p,"journal").contains("独立标签"),"private in session");
        check(!repo.authorize(p,now,now,"journal",Set.of(e.revision())).preview(p).contains("独立标签"),"private in markdown");
        String rev=repo.draft(p,e.revision(),Category.SHARED,Kind.EVENT,Speaker.USER,"journal",
            "We practiced again.","new excerpt",false,null);
        repo.approve(p,rev);
        check(search(p,ALL,"独立标签").get(0).hit().entry().revision().equals(rev)
            && repo.history(p,now,now).contains(e),"stable memory identity");
        repo.delete(p,rev);
        check(db.backup().equals(legacy),"last journal removed");
        System.out.println("PASS Many-to-many labels, normalization, exact ALL/ANY, history, atomic edits, scope and revision stability");
    }
    private static void branches() {
        now=now.plusSeconds(10);
        Entry a=add(p,"Cycling.",List.of("锻炼","生活"));
        Entry unrelated=add(p,"Another activity.",List.of("锻炼"));
        Entry other=add(q,"Different profile.",List.of("锻炼"));
        String ax=mark(a,"锻炼").id(),foreign=mark(other,"锻炼").id();
        check(!ax.equals(mark(unrelated,"锻炼").id())
            && mark(a,"锻炼").label().id().equals(mark(unrelated,"锻炼").label().id()),"occurrence scope");
        Instant day1=now;
        now=now.plus(Duration.ofDays(10));
        Entry b=add(p,"A training routine.",List.of("健身"),ax);
        String bx=mark(b,"健身").id();
        Instant day2=now;
        now=now.plus(Duration.ofDays(8));
        String fail=draft(p,"A draft.");
        String before=db.backup();
        deny(()->repo.approve(p,fail,List.of("Bad"),List.of(ax,foreign)));
        check(db.backup().equals(before),"atomic approval failure");
        repo.delete(p,fail);
        Entry c=add(p,"Bodybuilding and form.",List.of("健美","审美"),bx);
        String cx=mark(c,"健美").id(), dx=mark(c,"审美").id();
        Instant day3=now;
        check(repo.outcomes(p,a.id(),day1,day1).isEmpty(),"nothing predicted");
        check(repo.outcomes(p,a.id(),day1,day2).size()==1,"no future branch");
        List<Trail> paths=repo.outcomes(p,a.id(),day1,day3);
        check(paths.size()==3 && paths.get(0).hops()==1 && paths.get(2).hops()==2,"retroactive view");
        check(names(paths.get(1)).equals("锻炼 -> 健身 -> 健美")
            && names(paths.get(2)).equals("锻炼 -> 健身 -> 审美"),"paths");
        check(paths.stream().allMatch(t->t.origin().id().equals(ax)),"sibling label unaffected");
        check(trace(unrelated).isEmpty() && trace(other).isEmpty(),"same name, separate histories");
        check(search(p,ALL,"健美").size()==1 && repo.leadingTo(p,"健美",now,now).equals(Set.of(a.id(),b.id()))
            && repo.leadingTo(p,"健美",day1,now).equals(Set.of(a.id())),"direct versus derived lookup");
        check(repo.history(p,now,now).contains(a) && repo.tagHistory(p,a.id(),day1,now).size()==2,"original unchanged");
        for(Trail t:paths) System.out.println("TRACE "+names(t));
        String snapshot=db.backup();
        deny(()->repo.develop(p,a.id(),List.of("new","锻炼"),List.of(cx)));
        deny(()->repo.develop(p,c.id(),List.of("bad"),List.of(foreign)));
        deny(()->repo.develop(p,c.id(),List.of("健美"),List.of(cx)));
        check(repo.develop(p,c.id(),List.of("健美","审美"),List.of(bx))==0,"idempotent link");
        check(snapshot.equals(db.backup()),"rejected cycles and foreign links");
        String raw=db.checkedSnapshot();
        restoreDenied(raw.replace("\""+ax+"\",\""+bx+"\",\"\"","\""+bx+"\",\""+ax+"\",\"\""));
        restoreDenied(raw.replace("\""+ax+"\",\""+bx+"\",\"\"","\""+foreign+"\",\""+bx+"\",\"\""));
        restoreDenied(raw.replace("\""+ax+"\",\""+a.id()+"\"","\""+ax+"\",\""+other.id()+"\""));
        restoreDenied(raw.replace(foreign,ax));
        check(repo.leadingToMark(p,cx,day1,now).equals(Set.of(a.id())),"specific reverse trace");
        deny(()->repo.leadingToMark(p,foreign,now,now));
        restoreDenied(raw.replace("\"LEADS_TO\"","\"UNKNOWN\""));
        Ark copy=new Ark(()->now);
        copy.restore(snapshot,false);
        check(snapshot.equals(copy.backup()) && copy.profiles().outcomes(p,a.id(),day1,now).size()==3,"round trip");
        copy.profiles().delete(p,b.revision());
        check(!copy.backup().contains(bx) && copy.profiles().outcomes(p,a.id(),day1,now).isEmpty(),"purge middle node");
        copy.profiles().remove(p);
        check(!copy.checkedSnapshot().contains(ax) && copy.backup().contains(foreign),"purge profile");
        now=now.plusSeconds(1);
        repo.unlink(p,bx,dx);
        check(trace(a).size()==2 && trace(b).size()==1 && search(p,ALL,"审美").size()==1,"withdraw one edge");
        check(repo.outcomes(p,a.id(),day1,day3).size()==3,"previous relationship retained");
        now=now.plusSeconds(1);
        repo.develop(p,c.id(),List.of("审美"),List.of(bx));
        check(trace(a).size()==3,"confirmed relink");
        repo.develop(p,c.id(),List.of("健美"),List.of(ax));
        check(trace(a).size()==3 && trace(a).stream().anyMatch(path->path.end().id().equals(cx) && path.hops()==1),
            "two routes, one shortest result");
        repo.unlink(p,ax,cx);
        check(trace(a).size()==3 && trace(a).stream().anyMatch(path->path.end().id().equals(cx) && path.hops()==2),
            "alternate path survives");
        now=now.plusSeconds(1);
        repo.changeTags(p,b.id(),NONE,List.of("健身"));
        repo.changeTags(p,b.id(),List.of("健身"),NONE);
        check(trace(a).isEmpty() && trace(b).isEmpty() && !bx.equals(mark(b,"健身").id()),"no resurrection");
        check(repo.leadingTo(p,"健美",now,now).isEmpty(),"no stale reverse label");
        check(Ark.reopen(db.checkedSnapshot(),()->now).profiles().outcomes(p,a.id(),day1,day3).size()==3,
            "replay after withdrawal");
        System.out.println("PASS Branches, cutoffs, selective withdrawal, alternate paths, deletion, restore, malformed journals");
    }
    private static void convergence() {
        String profile=repo.create("Sol");
        Entry x=add(profile,"First workshop.",List.of("practice","design"));
        String first=mark(x,"practice").id(),other=mark(x,"design").id();
        now=now.plusSeconds(1);
        repo.develop(profile,x.id(),List.of("prototype"),List.of(first,other));
        String middle=mark(x,"prototype").id();
        Entry y=add(profile,"Final workshop.",List.of("model"),middle);
        check(trace(x).size()==5 && repo.leadingTo(profile,"model",now,now).equals(Set.of(x.id())),
            "two sources on the same memory and a shared endpoint");
        repo.unlink(profile,first,middle);
        now=now.plusSeconds(1);
        repo.develop(profile,x.id(),List.of("prototype"),List.of(first));
        check(trace(x).stream().anyMatch(t->t.origin().id().equals(first) && t.end().memory().equals(y.id())
            && t.linkedAt().equals(now)),"whole path confirmation time");
        check(trace(x).stream().filter(t->t.origin().id().equals(other))
            .allMatch(t->t.linkedAt().isBefore(now)),"other route retains original time");
        repo.remove(profile);
        System.out.println("PASS Same-memory links, converging roots and per-path confirmation times");
    }
    private static void scale() {
        Ark many=new Ark(()->now);
        Profiles r=many.profiles();
        String who=r.create("Test");
        String rev=r.draft(who,null,Category.MINE,Kind.NOTE,Speaker.USER,"demo","One event","example",false,null);
        List<String> labels=new ArrayList<>();
        for(int i=1;i<=10000;i++) labels.add("标签"+i);
        r.approve(who,rev,labels,NONE);
        String backup=many.backup();
        Ark loaded=new Ark(()->now);
        loaded.restore(backup,false);
        List<Tagged> hits=loaded.profiles().browseTagged(who,now,now,"",WEEK,List.of("标签1","标签10000"),ALL);
        check(hits.size()==1 && hits.get(0).marks().size()==10000 && backup.equals(loaded.backup()),"scale restore");
        System.out.println("PASS 10000 tags on 1 memory, 1 hit after restore, full backup bytes="+
            backup.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
    }
    public static void main(String[] args) { facets(); branches(); convergence(); scale(); }
}
