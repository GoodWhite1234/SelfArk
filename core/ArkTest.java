package selfark;

import java.time.*;
import java.util.*;
import static selfark.Ark.*;

public class ArkTest {
    static final ZoneId Z = ZoneId.of("Asia/Shanghai");
    static Instant time(String s) {
        return LocalDateTime.parse("2026-" + s).atZone(Z).toInstant();
    }
    static Instant now;
    static final Ark db = new Ark(() -> now);
    static String id, prep, trial, sky, school, pending;
    static final String TITLE = "How to teach a stargazing lesson";
    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
    static String message(String provider, String req, String role, String text) {
        return db.source(provider, req, "m1", role, text, now.atZone(Z));
    }
    static String write(Action action, String target, String text, String source) {
        return db.version(id, action, target, TITLE, List.of("Star chart class"), text, "",
            source == null ? List.of() : List.of(source), null);
    }
    static void fixture() {
        now = time("03-02T09:00");
        String a = message("demo-a","sky-001","user","In my stargazing lesson, I plan to explain the star chart first, then help students find the Big Dipper.");
        id = db.create("Knowledge");
        prep = db.tag("Stage","Planning",null);
        trial = db.tag("Stage","Trial",null);
        sky = db.tag("Topic","Astronomy and space",null);
        school = db.tag("Topic","Society and education",null);
        write(Action.ADOPT,null,"Explain the star chart first, then find the Big Dipper",a);
        db.change(id,null,a,Map.of(prep,true,sky,true,school,true));
        now = time("04-10T10:00");
        String b = message("B","2","user","I changed my mind. Find the Big Dipper first, then check the star chart.");
        write(Action.ADOPT,null,"Find the Big Dipper first, then check the star chart",b);
        now = time("04-18T14:00");
        String c = message("B","3","assistant","We could add a section on identifying Polaris");
        pending = write(Action.PROPOSE,null,"We could add a section on identifying Polaris",c);
        now = time("05-06T11:00");
        Instant start = time("04-12T09:00");
        String d = db.source(null,null,null,"user","The trial started at 9 a.m. on April 12",start.atZone(Z));
        db.change(id,start,d,Map.of(prep,false,trial,true));
        now = time("05-20T08:00");
        db.change(id,null,null,Map.of(trial,false,prep,true));
        now = time("06-01T00:00");
    }
    static void row(int n, Instant t, boolean review, int v, String phase, boolean candidate) {
        View view = db.read(id,t,review ? now : t);
        check(view.current().number()==v && view.history().size()==v,"T0"+n+" version");
        check(view.tags().keySet().equals(Set.of(sky,school,phase)),"T0"+n+" tags");
        check(view.pending().stream().map(Version::id).toList()
              .equals(candidate ? List.of(pending) : List.of()),"T0"+n+" candidates");
        System.out.printf("PASS T0%d V%d %s suggestions=%d%n",n,view.current().number(),
            view.tags().get(phase).name(),view.pending().size());
    }
    public static void main(String[] args) {
        fixture();
        Instant march = db.end(YearMonth.of(2026,3),Z);
        Instant april = db.end(YearMonth.of(2026,4),Z);
        row(1,march,false,1,prep,false);
        row(2,time("04-10T10:00"),false,2,prep,false);
        row(3,time("04-12T08:59"),true,2,prep,false);
        row(4,time("04-12T09:00"),true,2,trial,false);
        row(5,april,false,2,prep,true);
        row(6,april,true,2,trial,true);
        row(7,time("05-06T11:00"),false,2,trial,true);
        row(8,time("05-20T08:00"),false,2,prep,true);
        extra(march,april);
    }
    static void extra(Instant march, Instant april) {
        View old = db.read(id,march,march);
        check(old.sources().size()==1 && !old.toString().contains("Polaris")
            && db.search("changed my mind",march,march).isEmpty(),"strict");
        check(db.read(id,april,april).events().size()==3 &&
            db.read(id,april,now).events().stream().filter(ObjectTag::late).count()==2,"late");
        check(db.read(id,time("04-12T09:00").minusNanos(1),now).tags().containsKey(prep),"edge");
        check(db.read(id,time("05-20T08:00").minusNanos(1),now).tags().containsKey(trial),"restart");
        check(march.plusNanos(1).equals(time("04-01T00:00")) &&
            db.end(Year.of(2026),Z).equals(now) &&
            db.end(LocalDate.of(2026,3,8),ZoneId.of("America/New_York"))
                .plusNanos(1).equals(Instant.parse("2026-03-09T04:00:00Z")),"calendar");
        String other = db.create("Knowledge");
        db.version(other,Action.ADOPT,null,TITLE,List.of(),"Independent","",List.of(),null);
        check(db.search(TITLE,now,now).equals(Set.of(id,other)),"same name");
        for (String key : List.of("Star chart class","Astronomy","Society and education","students"))
            check(db.search(key,now,now).equals(Set.of(id)),key);
        write(Action.DISMISS,pending,"",null);
        check(db.read(id,now,now).pending().isEmpty() && db.read(id,april,now).pending().size()==1,"dismiss");
        String p = write(Action.PROPOSE,null,"Edit",null);
        write(Action.ADOPT,p,"Adopt",null);
        write(Action.ADOPT,null,"Same-time correction",null);
        db.version(id,Action.ADOPT,null,"Old title",List.of(),"Late entry","",List.of(),march);
        View today = db.read(id,now,now);
        check(today.pending().isEmpty() && today.current().number()==4 &&
            today.current().text().equals("Same-time correction") && db.read(id,march,now).current().number()==5,"seq");
        check(db.read(id,march,march).equals(old),"no contamination");
        try {
            db.change(id,null,null,Map.of(prep,false,"missing",true));
            throw new AssertionError("invalid batch");
        } catch (IllegalArgumentException expected) {
            check(today.equals(db.read(id,now,now)),"atomic");
        }
        String future = db.source("A","r","later",null,"Future excerpt",now.plusSeconds(10).atZone(Z));
        String unknown = db.source(null,null,null,null,"Unknown excerpt",null);
        db.version(id,Action.ADOPT,null,"New title",List.of("New alias"),"Revision","",
            List.of(future,unknown),april);
        View review = db.read(id,april,now);
        check(review.current().sourceRefs().isEmpty() && !review.toString().contains("excerpt"),"refs");
        check(db.read(id,now,now).history().stream().anyMatch(v -> v.number()==6 && v.sourceRefs().equals(List.of(unknown))),"unknown");
        db.change(id,now.plusSeconds(10),null,Map.of(prep,false));
        check(db.read(id,Instant.MAX,Instant.MAX).tags().containsKey(prep),"future");
        now = now.plusSeconds(10);
        check(!db.read(id,now,now).tags().containsKey(prep)
            && db.read(id,now,now).sources().containsKey(future),"future edge");
        db.change(id,null,null,Map.of(prep,true));
        db.change(id,null,null,Map.of(prep,false));
        check(!db.read(id,now,now).tags().containsKey(prep),"same instant tags");
        check(db.search("New alias",april,april).isEmpty(),"hidden alias");
        System.out.println("PASS Atomic batch, future activation, unknown dates, source references, simultaneous tags and historical aliases");
        System.out.println("PASS Historical isolation, late entries, nanosecond boundaries, time zones, identity, search, suggestions and ordering");
    }
}
