package selfark;


import java.util.*;
import java.util.stream.Collectors;

/** Restricted exchange grammar: strings, integer counters, arrays, objects and null. */
final class Json {
    private record Numeric(String token) {}
    private static final java.util.regex.Pattern NUMBER=java.util.regex.Pattern.compile(
        "-?(0|[1-9][0-9]*)([.][0-9]+)?([eE][+-]?[0-9]+)?");
    private final String input;
    private int pos;
    private Json(String input) { this.input = input; }
    static Object parse(String input) {
        Json j = new Json(input);
        Object result = j.value(0);
        j.space();
        if (j.pos != input.length()) throw new IllegalArgumentException();
        return result;
    }
    private void space() {
        while (pos<input.length() && " \t\r\n".indexOf(input.charAt(pos))>=0) pos++;
    }
    private boolean take(char c) {
        space();
        if (pos<input.length() && input.charAt(pos)==c) { pos++; return true; }
        return false;
    }
    private void expect(char c) { if (!take(c)) throw new IllegalArgumentException(); }
    private String string() {
        expect('"');
        StringBuilder s = new StringBuilder();
        while (true) {
            char c = input.charAt(pos++);
            if (c=='"') {
                for(int i=0;i<s.length();i++) if(Character.isSurrogate(s.charAt(i))) {
                    if(i+1==s.length() || !Character.isSurrogatePair(s.charAt(i),s.charAt(i+1)))
                        throw new IllegalArgumentException();
                    i++;
                }
                return s.toString();
            }
            if (c<32) throw new IllegalArgumentException();
            if (c=='\\') {
                char e = input.charAt(pos++);
                if (e=='u') {
                    String hex = input.substring(pos,pos+4);
                    if (!hex.matches("[0-9a-fA-F]{4}")) throw new IllegalArgumentException();
                    c=(char)Integer.parseInt(hex,16);
                    pos+=4;
                } else {
                    int n="\"\\/bfnrt".indexOf(e);
                    if (n<0) throw new IllegalArgumentException();
                    c="\"\\/\b\f\n\r\t".charAt(n);
                }
            }
            s.append(c);
        }
    }
    private Object value(int depth) {
        if (depth>16) throw new IllegalArgumentException();
        if (take('{')) {
            Map<String,Object> m=new LinkedHashMap<>();
            if (!take('}')) {
                do {
                    String k=string();
                    expect(':');
                    if (m.containsKey(k)) throw new IllegalArgumentException();
                    m.put(k,value(depth+1));
                } while (take(','));
                expect('}');
            }
            return m;
        }
        if (take('[')) {
            List<Object> l=new ArrayList<>();
            if (!take(']')) {
                do { l.add(value(depth+1)); } while (take(','));
                expect(']');
            }
            return l;
        }
        if (input.startsWith("null",pos)) { pos+=4; return null; }
        if (input.startsWith("true",pos)) { pos+=4; return true; }
        if (input.startsWith("false",pos)) { pos+=5; return false; }
        if (input.charAt(pos)=='"') return string();
        var number=NUMBER.matcher(input).region(pos,input.length());
        if (!number.lookingAt()) throw new IllegalArgumentException();
        String token=number.group();
        pos=number.end();
        if(token.equals("-0")) return new Numeric(token);
        try { return Long.valueOf(token); }
        catch(NumberFormatException ex) { return new Numeric(token); }
    }
    static String encode(Object x) {
        if(x instanceof Numeric n) return n.token;
        if (x==null || x instanceof Number || x instanceof Boolean) return String.valueOf(x);
        if (x instanceof Collection<?> l)
            return l.stream().map(Json::encode).collect(Collectors.joining(",","[","]"));
        if (x instanceof Map<?,?> m)
            return m.entrySet().stream().map(e->encode(e.getKey())+":"+encode(e.getValue()))
                .collect(Collectors.joining(",","{","}"));
        if (x instanceof Ark.MemoryObject r) {
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",r.id());
            m.put("kind",r.kind());
            m.put("createdAt",r.createdAt());
            m.put("seq",r.seq());
            return encode(m);
        }
        if (x instanceof Ark.Source r) {
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",r.id());
            m.put("provider",r.provider());
            m.put("requestId",r.requestId());
            m.put("messageId",r.messageId());
            m.put("speaker",r.speaker());
            m.put("rawText",r.rawText());
            m.put("occurredAt",r.occurredAt());
            m.put("recordedAt",r.recordedAt());
            m.put("seq",r.seq());
            return encode(m);
        }
        if (x instanceof Ark.Tag r) {
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",r.id());
            m.put("group",r.group());
            m.put("name",r.name());
            m.put("parentId",r.parentId());
            return encode(m);
        }
        if (x instanceof Ark.Version r) {
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",r.id());
            m.put("objectId",r.objectId());
            m.put("seq",r.seq());
            m.put("number",r.number());
            m.put("action",r.action());
            m.put("targetId",r.targetId());
            m.put("title",r.title());
            m.put("aliases",r.aliases());
            m.put("text",r.text());
            m.put("reason",r.reason());
            m.put("sourceRefs",r.sourceRefs());
            m.put("effectiveAt",r.effectiveAt());
            m.put("recordedAt",r.recordedAt());
            return encode(m);
        }
        if (x instanceof Ark.ObjectTag r) {
            Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",r.id());
            m.put("objectId",r.objectId());
            m.put("tagId",r.tagId());
            m.put("on",r.on());
            m.put("effectiveAt",r.effectiveAt());
            m.put("recordedAt",r.recordedAt());
            m.put("seq",r.seq());
            m.put("sourceRef",r.sourceRef());
            return encode(m);
        }
        StringBuilder b=new StringBuilder("\"");
        String value=x.toString();
        for (int i=0;i<value.length();i++) {
            char c=value.charAt(i);
            // Match the reader before Vault replaces a previously readable snapshot.
            if (Character.isHighSurrogate(c) && (i+1==value.length() || !Character.isLowSurrogate(value.charAt(i+1))))
                throw new IllegalArgumentException("Unpaired high surrogate");
            if (Character.isLowSurrogate(c) && (i==0 || !Character.isHighSurrogate(value.charAt(i-1))))
                throw new IllegalArgumentException("Unpaired low surrogate");
            if (c<32 || Character.isSurrogate(c)) b.append(String.format(Locale.ROOT,"\\u%04x",(int)c));
            else {
                if (c=='"' || c=='\\') b.append('\\');
                b.append(c);
            }
        }
        return b.append('"').toString();
    }
}
