#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/old" "$out/new"
git archive efb641988875d85a903a3770f0fec642dc63a482 core | tar xf - -C "$out/old"
cat > "$out/Old.java" <<'JAVA'
package selfark;
class Old {
    public static void main(String[] args) {
        Ark a=new Ark();
        a.applyBackup(Profiles.example(),false);
        Profiles r=a.profiles();
        String p=r.list().get(0).id();
        r.setStartup(p,false);
        r.exclude(p,r.history(p,java.time.Instant.MAX,java.time.Instant.MAX).get(0).revision(),true);
        System.out.print(a.backup());
    }
}
JAVA
cat > "$out/New.java" <<'JAVA'
package selfark;
class New {
    public static void main(String[] args) throws Exception {
        String raw=new String(System.in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        Ark a=new Ark();
        a.restore(raw,false);
        Profiles r=a.profiles();
        if(!raw.equals(a.backup()) || r.list().size()!=2) throw new AssertionError();
        String p=r.list().get(0).id();
        if(r.startupEnabled(p) || !r.excluded(p,r.history(p,java.time.Instant.MAX,java.time.Instant.MAX).get(0).revision())) throw new AssertionError();
        System.out.println("PASS 0.4.1 backup identical with exclusion and preload off");
    }
}
JAVA
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/old" "$out/old/core/"*.java "$out/Old.java"
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/new" core/*.java "$out/New.java"
java -cp "$out/old" selfark.Old | java -cp "$out/new" selfark.New
