package selfark;

import java.time.*;
import java.util.*;
import java.util.function.Consumer;
import static selfark.Ark.*;

final class Flow {
    record Message(String id,String role,String text,ZonedDateTime time) {}
    record Input(String provider,String request,List<Message> messages) {}
    static final String[] KINDS="Knowledge|Skills|Experiences|Emotions|Ideas and beliefs|Values and preferences|Identity and personality|Relationships|Wishes and goals|Body and health".split("[|]");
    static final String[] TERMS={
        "Philosophy and religion|philosophy|religion","Mathematics and logic|algebra|mathematics|logic","Physics and chemistry|physics|chemistry",
        "Astronomy and space|phases of the moon|moon phase|star chart|big dipper|polaris|stargazing","Earth and geography|geography|geology","Life sciences|biology|cell",
        "Medicine and health|medicine|health","Psychology and cognition|psychology|cognition","Computing and information|database|index|programming",
        "Engineering and technology|engineering|technology","History and civilization|history|civilization","Politics and law|politics|law",
        "Economics and finance|economics|finance","Society and education|students|education|stargazing lesson|teaching","Language and art|poetry|artwork|literature",
        "Everyday life|cooking|gardening"};
    // Only matching vocabulary is bilingual. Never rewrite a stored value.
    private static final String[] LEGACY={
        "\u54f2\u5b66\u4e0e\u5b97\u6559|\u54f2\u5b66|\u5b97\u6559",
        "\u6570\u5b66\u4e0e\u903b\u8f91|\u4ee3\u6570|\u6570\u5b66|\u903b\u8f91",
        "\u7269\u7406\u4e0e\u5316\u5b66|\u7269\u7406|\u5316\u5b66",
        "\u5929\u6587\u5b66\u4e0e\u5b87\u5b99|\u6708\u76f8|\u661f\u56fe|\u5317\u6597|\u5317\u6781\u661f|\u89c2\u661f",
        "\u5730\u7403\u4e0e\u5730\u7406|\u5730\u7406|\u5730\u8d28",
        "\u751f\u547d\u79d1\u5b66|\u751f\u7269|\u7ec6\u80de",
        "\u533b\u5b66\u4e0e\u5065\u5eb7|\u533b\u5b66|\u5065\u5eb7",
        "\u5fc3\u7406\u4e0e\u8ba4\u77e5|\u5fc3\u7406|\u8ba4\u77e5",
        "\u8ba1\u7b97\u673a\u4e0e\u4fe1\u606f|\u6570\u636e\u5e93|\u7d22\u5f15|\u7f16\u7a0b",
        "\u5de5\u7a0b\u4e0e\u6280\u672f|\u5de5\u7a0b|\u6280\u672f",
        "\u5386\u53f2\u4e0e\u6587\u660e|\u5386\u53f2|\u6587\u660e",
        "\u653f\u6cbb\u4e0e\u6cd5\u5f8b|\u653f\u6cbb|\u6cd5\u5f8b",
        "\u7ecf\u6d4e\u4e0e\u91d1\u878d|\u7ecf\u6d4e|\u91d1\u878d",
        "\u793e\u4f1a\u4e0e\u6559\u80b2|\u5b66\u5458|\u6559\u80b2|\u89c2\u661f\u8bfe|\u6559\u5b66",
        "\u8bed\u8a00\u4e0e\u827a\u672f|\u8bd7\u6b4c|\u827a\u672f|\u6587\u5b66",
        "\u751f\u6d3b\u4e0e\u5b9e\u8df5|\u70f9\u996a|\u56ed\u827a"};
    private static final String[] EQUIVALENTS={
        "star chart|\u661f\u56fe",
        "big dipper|\u5317\u6597|\u5317\u6597\u4e03\u661f",
        "polaris|\u5317\u6781\u661f",
        "stargazing|\u89c2\u661f",
        "star chart class|\u661f\u56fe\u8bfe",
        "stargazing lesson|\u89c2\u661f\u8bfe",
        "astronomy|\u5929\u6587\u5b66",
        "education|\u6559\u80b2",
        "planning|\u7b79\u5907",
        "trial|\u8bd5\u8bb2",
        "moon phase|phases of the moon|\u6708\u76f8",
        "students|\u5b66\u5458",
        "art|\u827a\u672f",
        "artwork|\u827a\u672f",
        "database|\u6570\u636e\u5e93",
        "index|\u7d22\u5f15",
        "poetry|\u8bd7\u6b4c",
        "topic|\u4e3b\u9898",
        "stage|\u9636\u6bb5",
        "philosophy and religion|\u54f2\u5b66\u4e0e\u5b97\u6559",
        "mathematics and logic|\u6570\u5b66\u4e0e\u903b\u8f91",
        "physics and chemistry|\u7269\u7406\u4e0e\u5316\u5b66",
        "astronomy and space|\u5929\u6587\u5b66\u4e0e\u5b87\u5b99",
        "earth and geography|\u5730\u7403\u4e0e\u5730\u7406",
        "life sciences|\u751f\u547d\u79d1\u5b66",
        "medicine and health|\u533b\u5b66\u4e0e\u5065\u5eb7",
        "psychology and cognition|\u5fc3\u7406\u4e0e\u8ba4\u77e5",
        "computing and information|\u8ba1\u7b97\u673a\u4e0e\u4fe1\u606f",
        "engineering and technology|\u5de5\u7a0b\u4e0e\u6280\u672f",
        "history and civilization|\u5386\u53f2\u4e0e\u6587\u660e",
        "politics and law|\u653f\u6cbb\u4e0e\u6cd5\u5f8b",
        "economics and finance|\u7ecf\u6d4e\u4e0e\u91d1\u878d",
        "society and education|\u793e\u4f1a\u4e0e\u6559\u80b2",
        "language and art|\u8bed\u8a00\u4e0e\u827a\u672f",
        "everyday life|\u751f\u6d3b\u4e0e\u5b9e\u8df5",
        "knowledge|\u77e5\u8bc6",
        "skills|\u6280\u80fd",
        "experiences|\u7ecf\u5386",
        "emotions|\u60c5\u611f",
        "ideas and beliefs|\u601d\u60f3\u4e0e\u4fe1\u5ff5",
        "values and preferences|\u4ef7\u503c\u89c2\u4e0e\u504f\u597d",
        "identity and personality|\u8eab\u4efd\u4e0e\u4eba\u683c",
        "relationships|\u793e\u4f1a\u5173\u7cfb",
        "wishes and goals|\u613f\u671b\u4e0e\u76ee\u6807",
        "body and health|\u8eab\u4f53\u4e0e\u72b6\u6001",
        "philosophy|\u54f2\u5b66",
        "religion|\u5b97\u6559",
        "algebra|\u4ee3\u6570",
        "mathematics|\u6570\u5b66",
        "logic|\u903b\u8f91",
        "physics|\u7269\u7406",
        "chemistry|\u5316\u5b66",
        "geography|\u5730\u7406",
        "geology|\u5730\u8d28",
        "biology|\u751f\u7269",
        "cell|\u7ec6\u80de",
        "medicine|\u533b\u5b66",
        "health|\u5065\u5eb7",
        "psychology|\u5fc3\u7406",
        "cognition|\u8ba4\u77e5",
        "programming|\u7f16\u7a0b",
        "engineering|\u5de5\u7a0b",
        "technology|\u6280\u672f",
        "history|\u5386\u53f2",
        "civilization|\u6587\u660e",
        "politics|\u653f\u6cbb",
        "law|\u6cd5\u5f8b",
        "economics|\u7ecf\u6d4e",
        "finance|\u91d1\u878d",
        "teaching|\u6559\u5b66",
        "cooking|\u70f9\u996a",
        "gardening|\u56ed\u827a"};
    static boolean matches(String value,String query) {
        String hay=value.toLowerCase(Locale.ROOT), needle=query.toLowerCase(Locale.ROOT);
        if (hay.contains(needle)) return true;
        for (String group:EQUIVALENTS) {
            String[] terms=group.split("[|]");
            if (Arrays.asList(terms).contains(needle))
                for (String term:terms) if (hay.contains(term)) return true;
        }
        return false;
    }
    static Map<String,String> classify(String text) {
        Map<String,String> hits=new LinkedHashMap<>();
        for (int i=0;i<TERMS.length;i++) {
            String label=TERMS[i].split("[|]")[0];
            for (String word:(TERMS[i]+"|"+LEGACY[i]).split("[|]")) {
                int at=-1;
                for(int pos=0;pos+word.length()<=text.length();pos++) {
                    if(text.regionMatches(true,pos,word,0,word.length())) { at=pos; break; }
                }
                if(at>=0) { hits.put(label,text.substring(at,at+word.length())+" @"+at); break; }
            }
        }
        return hits;
    }
    private static String required(Object value) {
        if (!(value instanceof String s) || s.isBlank()) throw new IllegalArgumentException();
        return s;
    }
    static Input parse(String raw,boolean json) {
        String body=required(raw).strip();
        if (body.length()>200000) throw new IllegalArgumentException();
        if (!json && !body.startsWith("{") && !body.startsWith("[")) {
            if (body.matches("(?i)(https?://|www\\.)\\S+")) throw new IllegalArgumentException("link");
            return new Input(null,null,List.of(new Message(null,null,raw,null)));
        }
        Map<?,?> root=(Map<?,?>)Json.parse(body);
        if (!"selfark.conversation/1".equals(root.get("schema"))) throw new IllegalArgumentException();
        List<Message> list=new ArrayList<>();
        Set<String> seen=new HashSet<>();
        for (Object o:(List<?>)root.get("messages")) {
            Map<?,?> m=(Map<?,?>)o;
            String id=required(m.get("id"));
            if (required(m.get("text")).strip().matches("(?i)(https?://|www\\.)\\S+")) throw new IllegalArgumentException("link");
            if (!seen.add(id)) throw new IllegalArgumentException();
            list.add(new Message(id,(String)m.get("role"),required(m.get("text")),
                m.get("at")==null ? null : ZonedDateTime.parse(required(m.get("at")))));
        }
        if (list.isEmpty()) throw new IllegalArgumentException();
        return new Input(required(root.get("provider")),required(root.get("request_id")),List.copyOf(list));
    }
    static List<Source> existing(Ark db,Input input) {
        List<Source> found=db.originals().stream().filter(s->input.request!=null &&
            input.request.equals(s.requestId()) && input.provider.equals(s.provider()))
            .sorted(Comparator.comparingLong(Source::seq)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
        if (!found.isEmpty() && !found.stream().map(s->new Message(s.messageId(),s.speaker(),
            s.rawText(),s.occurredAt())).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList)).equals(input.messages)) throw new IllegalArgumentException("conflict");
        return found;
    }
    static String ingest(Ark db,Input in,String object,String kind,String title,String aliases,
                         String text,String reason,boolean adopt,Set<String> topics,Instant effective) {
        synchronized(db) {
            required(title); required(text);
            if (!existing(db,in).isEmpty()) throw new IllegalStateException("duplicate");
            if (object!=null && !db.ids().contains(object)) throw new IllegalArgumentException();
            String id=object==null ? db.create(kind) : object;
            List<String> refs=in.messages.stream().map(m->db.source(in.provider,in.request,m.id,
                m.role,m.text,m.time)).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList));
            db.version(id,adopt ? Action.ADOPT : Action.PROPOSE,null,title,
                Arrays.stream(aliases.split("[,\uFF0C]")).map(String::strip).filter(s->!s.isEmpty()).collect(java.util.stream.Collectors.collectingAndThen(java.util.stream.Collectors.toList(), java.util.Collections::unmodifiableList)),
                text,reason,refs,effective);
            Map<String,Boolean> changes=new HashMap<>();
            for (String tag:topics) changes.put(db.label("Topic",tag),true);
            if (!changes.isEmpty()) db.change(id,effective,null,changes);
            return id;
        }
    }
    static String preview(Ark db,String id,Instant t,Instant k,String version,Set<String> selected,int limit) {
        View v=db.read(id,t,k);
        Version chosen=v.history().stream().filter(x->x.id().equals(version)).findFirst().orElseThrow();
        if (!chosen.sourceRefs().containsAll(selected)) throw new SecurityException();
        StringBuilder b=new StringBuilder("# ").append(chosen.title()).append("\nT ").append(t)
            .append(" · K ").append(k).append("\nAdopted V").append(chosen.number()).append("\n").append(chosen.text());
        for (String ref:chosen.sourceRefs()) if (selected.contains(ref))
            b.append("\nSource ").append(ref).append("\n").append(v.sources().get(ref).rawText());
        String s=b.toString();
        return s.substring(0,s.offsetByCodePoints(0,Math.min(limit,s.codePointCount(0,s.length()))));
    }
    static void send(String preview,boolean confirmed,Consumer<String> receiver) {
        if (confirmed) receiver.accept(preview);
    }
}
