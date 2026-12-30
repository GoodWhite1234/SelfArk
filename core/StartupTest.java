package selfark;

import java.time.Instant;
import java.util.*;
import java.nio.charset.StandardCharsets;
import static selfark.ArkTest.check;
import static selfark.ProfileTest.deny;
import static selfark.Profiles.*;
import static selfark.Startup.State.*;

public class StartupTest {
    static Startup.Result load(Startup grant,String p) {
        return Startup.begin(grant,p,grant.session());
    }
    static String bundle(Profiles r,String p,String query) {
        var result=load(r.authorizeStartup(p,query),p);
        check(result.state()==LOADED,"load");
        return result.json();
    }
    static void budget(String json) {
        Map<?,?> root=(Map<?,?>)Json.parse(json);
        for(String name:List.of("aiOrigin","humanEditable")) {
            Map<?,?> part=(Map<?,?>)root.get(name);
            int n=Json.encode(part.get("records")).getBytes(StandardCharsets.UTF_8).length;
            check(n<=4096 && Json.encode(part.get("usedBytes")).equals(""+n)
                && Json.encode(part.get("limitBytes")).equals("4096"),"UTF-8 allocation");
        }
    }
    public static void main(String[] args) throws Exception {
        Instant t=Instant.parse("2026-12-30T10:00:00Z");
        Ark db=new Ark(()->t);
        Profiles r=db.profiles();
        String a=r.create("A"),b=r.create("A");
        check(r.startupEnabled(a) && Startup.begin(null,a,"").state()==REFUSED,"default is not consent");
        deny(()->r.authorizeStartup("missing",""));
        String other=r.draft(b,null,Category.AI,Kind.ROLE,Speaker.AI,"role","OTHER","source",true,t);
        r.approve(b,other);
        String ai=r.draft(a,null,Category.AI,Kind.ROLE,Speaker.AI,"role","ORIGINAL","PROOF",true,t);
        r.approve(a,ai);
        String human=r.draft(a,null,Category.SHARED,Kind.EVENT,Speaker.USER,"sky","TOPIC","source",false,t);
        r.approve(a,human);
        var old=Ark.reopen(db.checkedSnapshot(),()->t);
        check(!db.archive().contains("startupOff") && old.profiles().startupEnabled(a),"legacy default");
        var grant=r.authorizeStartup(a,"sky");
        List<String> received=new ArrayList<>();
        check(!grant.firstTurn(b,grant.session(),received::add) && !grant.firstTurn(a,"wrong",received::add)
            && received.isEmpty(),"isolation");
        String json=load(grant,a).json();
        budget(json);
        check(json.contains("ORIGINAL") && json.contains("TOPIC") && json.contains(ai)
            && !json.contains("PROOF") && !json.contains("OTHER") && received.isEmpty(),"preview");
        check(grant.firstTurn(a,grant.session(),received::add) && !grant.firstTurn(a,grant.session(),received::add)
            && received.equals(List.of(json)),"one delivery");
        var pending=r.authorizeStartup(a,"");
        check(load(grant,a).state()==REFUSED,"superseded");
        r.revoke();
        check(!pending.firstTurn(a,pending.session(),received::add) && received.size()==1,"revocation");
        deny(()->r.draft(a,ai,Category.AI,Kind.ROLE,Speaker.AI,"x","rewrite","source",true,t));
        deny(()->r.appendObservation(b,ai,"x","rewrite","source",true,t));
        String more=r.appendObservation(a,ai,"role","CORRECTION","source",true,t);
        String edit=r.draft(a,human,Category.SHARED,Kind.EVENT,Speaker.USER,"sky","EDIT","source",true,t);
        check(bundle(r,a,"").contains("ORIGINAL") && !bundle(r,a,"").contains("CORRECTION"),"review");
        r.approve(a,more); r.approve(a,edit);
        String next=bundle(r,a,"");
        check(next.contains("CORRECTION") && next.contains("EDIT") && r.history(a,t,t).size()==4
            && r.history(a,t,t).get(0).text().equals("ORIGINAL"),"append");
        r.exclude(a,ai,true);
        check(!bundle(r,a,"").contains("CORRECTION"),"all revisions excluded");
        r.setStartup(a,false);
        check(load(r.authorizeStartup(a,""),a).state()==SKIPPED && r.startupEnabled(b),"off");
        Ark blank=new Ark(()->t);
        String before=blank.backup();
        var plan=Ark.inspectBackup(db.backup());
        deny(()->blank.restore(db.archive().replace("\"startupOff\":[","\"startupOff\":[\"unknown\","),true));
        deny(()->blank.restore(db.archive().replace("\"startupExcluded\":[","\"startupExcluded\":[\"unknown\","),true));
        check(before.equals(blank.backup()),"rollback");
        blank.applyBackup(plan,false);
        check(blank.backup().equals(db.backup()) && !blank.profiles().startupEnabled(a)
            && blank.profiles().excluded(a,more),"settings restored");
        r.setStartup(a,true); r.delete(a,ai);
        check(!db.backup().contains("ORIGINAL") && !db.archive().contains("startupExcluded"),"delete");
        String big=r.draft(a,null,Category.AI,Kind.NOTE,Speaker.AI,"sky","🌠".repeat(1100),"source",true,t);
        r.approve(a,big);
        String limited=bundle(r,a,"");
        budget(limited);
        check(limited.contains("\"omitted\":1") && !limited.contains("🌠") && limited.contains("EDIT"),"no borrowing");
        String topical=r.draft(a,null,Category.MINE,Kind.NOTE,Speaker.USER,"sky","MATCH","source",false,t.minusSeconds(10));
        r.approve(a,topical);
        String ordered=bundle(r,a,"sky");
        check(ordered.contains("MATCH") && ordered.indexOf("EDIT")<ordered.indexOf("MATCH")
            && !bundle(r,a,"").contains("MATCH"),"core before matching topic");
        var afterDelete=r.authorizeStartup(a,"sky");
        r.remove(a);
        check(load(afterDelete,a).state()==REFUSED && !db.archive().contains("MATCH"),"profile removal");
        boolean[] fail={false};
        Profiles broken=new Profiles(()->{ if(fail[0]) throw new IllegalStateException(); return t; });
        String p=broken.create("test");
        var bad=broken.authorizeStartup(p,"");
        fail[0]=true;
        check(load(bad,p).state()==REFUSED && load(bad,p).json().isEmpty(),"read failure");
        System.out.println("PASS session defaults, consent, isolation, one-shot delivery, revocation, read failure, append, history, exclusion, deletion, equal byte limits, restore rollback");
    }
}
