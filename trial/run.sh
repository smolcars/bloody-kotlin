# Compiles with files, folders, links and streams as a user on Windows has them. The argument is the folder with kc.exe and stdlib.jar.
cd "$1"; K=$PWD/kc.exe; [ -x "$K" ] || exit 1; mkdir -p w; cd w; J=$(cygpath -w "$1/stdlib.jar"); export MSYS2_ARG_CONV_EXCL='*'
say() { echo "== $1"; shift; timeout 60 "$@"; echo "exit $?"; }
cat > a.kt <<'K'
fun main() { println("hello " + listOf(1, 2).map { it * 2 } + " äöü") }
K
printf 'fun f(): Int = "x"\n' > bad.kt; printf 'val q = 1\n' > "größe 名.kt"; mkdir -p d/e; cp a.kt d/e/b.kt; printf 'fun main() { print(2) }\n' > d/c.kt
say version "$K" -version
say hello "$K" -cp "$J" -d o a.kt; java -Dstdout.encoding=UTF-8 -cp "o;$J" AKt; find o
say jar "$K" -cp "$J" -d o.jar a.kt; java -cp "o.jar;$J" AKt
say bad "$K" -cp "$J" -d o1 bad.kt
say missing "$K" none.kt
say folder "$K" -cp "$J" -d o2 d; find o2
say backslash "$K" -cp "$J" -d 'o3\x\y' 'd\e\b.kt'; find o3
say absolute "$K" -cp "$J" -d "$(cygpath -w "$PWD")\\o4" "$(cygpath -w "$PWD")\\a.kt"; find o4
say forward "$K" -cp "$J" -d "$(cygpath -m "$PWD")/o5" "$(cygpath -m "$PWD")/a.kt"; find o5
say prefix "$K" -cp "$J" -d "\\\\?\\$(cygpath -w "$PWD")\\o6" "\\\\?\\$(cygpath -w "$PWD")\\a.kt"; find o6
say unicode "$K" -cp "$J" -d o7 "größe 名.kt"; find o7
say unicodeout "$K" -cp "$J" -d "aus 名" a.kt; find "aus 名"
say no_library "$K" -cp none.jar -d o8 a.kt
say file_as_folder "$K" -cp "$J" -d a.kt a.kt
say below_file "$K" -cp "$J" -d a.kt/x a.kt
say bad_name "$K" -cp "$J" -d 'o<9' a.kt
say nul "$K" -cp "$J" -d o10 NUL
long=$(printf 'l%.0s' $(seq 100)); say long "$K" -cp "$J" -d "$long/$long/$long" a.kt; find l* | wc -l
echo "== read only"; cp a.kt r.kt; "$K" -cp "$J" -d o11 r.kt; attrib +R 'o11\RKt.class'; "$K" -cp "$J" -d o11 r.kt; echo "exit $?"; attrib -R 'o11\RKt.class'
echo "== link"; cmd /c "mklink /D ln d" 2>&1; "$K" -cp "$J" -d o12 ln; echo "exit $?"; find o12
echo "== pipe"; "$K" -cp "$J" -d o13 bad.kt 2>&1 | cat; echo "exit ${PIPESTATUS[0]}"
echo "== serve"; printf '%s\n' "[\"-cp\",\"${J//\\/\\\\}\",\"-d\",\"o14\",\"a.kt\"]" '["none.kt"]' | timeout 60 "$K" -serve; echo "exit ${PIPESTATUS[1]}"; find o14
echo "== jdk"; JAVA_HOME= "$K" -cp "$J" -d o15 a.kt; echo "exit $?"

echo "== link to file"; cmd /c "mklink lf.kt a.kt"; "$K" -cp "$J" -d o16 lf.kt; echo "exit $?"; find o16
echo "== link to nothing"; cmd /c "mklink ln2.kt nothing.kt"; "$K" -cp "$J" -d o17 ln2.kt; echo "exit $?"
echo "== junction out"; cmd /c "mklink /J ju d"; "$K" -cp "$J" -d ju/out a.kt; echo "exit $?"; find d
exit 0
