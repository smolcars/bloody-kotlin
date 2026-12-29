#!/bin/bash
# run.sh KC: what the compiler says and does with odd files, streams and signals
kc=$1; W=$(mktemp -d); cd $W; export TMPDIR=$W
LIB=$KOTLIN_LIB; o="-no-stdlib -cp $LIB"
echo 'fun main() { println("a") }' > a.kt; echo 'fun b() = 1' > b.kt
t() { echo "== $1"; shift; "$@" > out.txt 2> err.txt < /dev/null; echo "exit $?"; head -c 600 out.txt; head -c 600 err.txt; [ -d o ] && (cd o; find . -type f | sort | xargs -r md5sum); rm -rf o; }
t plain $kc -cp $LIB -d o a.kt
t two $kc -cp $LIB -d o a.kt b.kt
t missing $kc -cp $LIB -d o none.kt
t missingfolder $kc -cp $LIB -d o none/none.kt
t underfile $kc -cp $LIB -d o a.kt/b.kt
mkdir dir; cp a.kt dir/z.kt; cp b.kt dir/b.kt; mkdir dir/sub; echo 'class S' > dir/sub/s.kt; ln -s ../a.kt dir/link.kt; ln -s sub dir/linkdir; ln -s nowhere dir/dangling.kt; echo x > dir/readme.txt
t folder $kc -cp $LIB -d o dir
rm dir/dangling.kt dir/link.kt
t folder2 $kc -cp $LIB -d o dir
t folderslash $kc -cp $LIB -d o dir/
t linkfolder $kc -cp $LIB -d o dir/linkdir
mkdir emptydir; t emptyfolder $kc -cp $LIB -d o emptydir
mkdir ktdir.kt; t folderAsKt $kc -cp $LIB -d o ktdir.kt
chmod 000 b.kt; t unreadable $kc -cp $LIB -d o b.kt; chmod 644 b.kt
mkdir closed; cp a.kt closed; chmod 000 closed; t closedfolder $kc -cp $LIB -d o closed; t inclosed $kc -cp $LIB -d o closed/a.kt; chmod 755 closed
touch file; t outIsFile $kc -cp $LIB -d file a.kt
t outUnderFile $kc -cp $LIB -d file/x a.kt
mkdir ro; chmod 555 ro; t outReadOnly $kc -cp $LIB -d ro a.kt; t outReadOnly2 $kc -cp $LIB -d ro/x/y a.kt
t outFull $kc -cp $LIB -d /dev/full a.kt
mkdir -p o/AKt.class; t classIsFolder $kc -cp $LIB -d o a.kt
t nocp $kc -cp none.jar -d o a.kt
t badcp $kc -cp a.kt -d o a.kt
t emptycp $kc -cp "" -d o a.kt
t foldercp $kc -cp $LIB:dir -d o a.kt
head -c 5000 $LIB > cut.jar; t cutjar $kc -cp cut.jar -d o a.kt
: > empty.jar; t emptyjar $kc -cp empty.jar -d o a.kt
printf 'fun f() = "\xff\xfe"\n' > bad.kt; t badutf8 $kc -cp $LIB -d o bad.kt
n=$(printf 'n\xff.kt'); cp b.kt "$n"; t badname $kc -cp $LIB -d o "$n"; d=$(printf 'd\xff'); mkdir "$d"; cp b.kt "$d/b.kt"; t badfolder $kc -cp $LIB -d o "$d"
cp b.kt "ö€😀.kt"; t unicode $kc -cp $LIB -d "o/ü" "ö€😀.kt"
long=$(printf 'x%.0s' $(seq 300)); t longname $kc -cp $LIB -d o $long.kt; t longout $kc -cp $LIB -d $long a.kt
ln -s loop loop; t loop $kc -cp $LIB -d o loop; t loop2 $kc -cp $LIB -d o loop/a.kt
echo "-cp $LIB -d o a.kt" > args; t argfile $kc @args; t noargfile $kc @noargs; t argfolder $kc @dir
mkfifo p; (cat a.kt > p &) ; t fifo $kc -cp $LIB -d o p
t devnull $kc -cp $LIB -d o /dev/null
t version $kc -version; t help $kc -help; t none $kc; t emptyarg $kc -cp $LIB -d o ""
echo "== stdin source"; $kc -cp $LIB -d o /dev/stdin < a.kt; echo "exit $?"; ls o; rm -rf o
echo "== closed out"; $kc -version >&-; echo "exit $?"
echo "== closed err"; $kc none.kt 2>&-; echo "exit $?"
echo "== full out"; $kc -help > /dev/full; echo "exit $?"
echo "== broken pipe"; ($kc -help; echo "exit $?" >&2) | true
echo "== broken err"; ( ($kc nix.kt; echo "exit $?" > code) 2>&1 | true ); cat code
echo "== PATH java"; J=$JAVA_HOME; mkdir bin; ln -s $J/bin/java bin/java; ln -s ../bin l; (unset JAVA_HOME; PATH=$W/bin:/usr/bin:/bin t viaPath $kc -cp $LIB -d o a.kt; PATH=/nix t noJava $kc -cp $LIB -d o a.kt; PATH=:/nix:$W/bin t emptyEntry $kc -cp $LIB -d o a.kt; PATH=bin t relative $kc -cp $LIB -d o a.kt)
JAVA_HOME= t emptyHome $kc -cp $LIB -d o a.kt; JAVA_HOME=/none t wrongHome $kc -cp $LIB -d o a.kt
KC_PCLA_DEBUG=1 t debug $kc -cp $LIB -d o a.kt
echo "== serve"; printf '%s\n' '["-cp","'$LIB'","-d","o","a.kt"]' '["none.kt"]' 'junk' | $kc -serve | sed 's/"\(ms\|time\)":[0-9.]*//'; echo "exit ${PIPESTATUS[1]}"; ls o; rm -rf o
echo "== serve no newline"; printf '%s' '["none.kt"]' | $kc -serve; echo "exit $?"
echo "== serve closed in"; $kc -serve <&-; echo "exit $?"
echo "== serve folder in"; $kc -serve < dir; echo "exit $?"
for s in TERM HUP USR1 ALRM; do echo "== $s"; mkfifo in$s; (timeout -s KILL 20 $kc -serve < in$s > out$s & p=$!; exec 7> in$s; sleep 0.3; kill -$s $(pgrep -f -- "^$kc -serve"); wait $p; echo "exit $?"); done
cd /; chmod -R u+rwx $W; rm -rf $W
