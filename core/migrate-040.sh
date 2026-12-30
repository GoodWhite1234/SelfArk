#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/old" "$out/new"
git archive 8a5dbeb80df8cf9572c4eeba54c5e00631e1093f core | tar xf - -C "$out/old"
cat > "$out/Old.java" <<'JAVA'
package selfark;
class Old {
    public static void main(String[] args) {
        Ark a=new Ark();
        a.applyBackup(Profiles.example(),false);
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
        for(var p:r.list()) if(!r.startupEnabled(p.id())) throw new AssertionError();
        System.out.println("PASS 0.4.0 two-profile backup unchanged, preload defaults on");
    }
}
JAVA
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/old" "$out/old/core/"*.java "$out/Old.java"
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/new" core/*.java "$out/New.java"
java -cp "$out/old" selfark.Old | java -cp "$out/new" selfark.New
