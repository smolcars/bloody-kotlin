from pathlib import Path
import re
def ed(p,*prs):
    if not Path('compiler/'+p).exists(): print('NO FILE',p); return
    f=Path('compiler/'+p); s=f.read_text()
    for a,b in prs:
        if s.count(a)!=1: print('NOT FOUND' if not s.count(a) else 'TWICE',p,a[:90].replace('\n','|')); continue
        s=s.replace(a,b)
    f.write_text(s)
def fn(p,start,new,end='\n}\n'):
    """Replaces the function that starts with start."""
    if not Path('compiler/'+p).exists(): print('NO FILE',p); return
    f=Path('compiler/'+p); s=f.read_text()
    if s.count(start)!=1: print('FN',p,start[:80]); return
    i=s.index(start); j=s.index(end,i)+len(end); s=s[:i]+new+s[j:]; f.write_text(s)
N=' needs { rt.Go } '
ed('check/argument_source.blood',('''display.format(rt.text("'\\\\u%04x'"), rt.slice_of<rt.Iface>([bridge.integer(c.to_i64())]))''','''rt.Str.of("'\\\\u${std.text.fmt_hex_u64(c.to_u64(), 4)}'")'''))
ed('check/assignable.blood',('''c.errorf(p, name, rt.text("type mismatch: inferred type is %s but %s was expected"), rt.slice_of<rt.Iface>([f, t]))''','''c.report(p, name.to_str(), "type mismatch: inferred type is $f but $t was expected")'''),
 ('''// The types themselves are kept otherwise: a builder's lambda renders
// its errors' types again with what its variables are inferred as (see
// pclaLate).
''','''// Otherwise they are as shown names them.
'''),('-> (rt.Iface, rt.Iface) needs','-> (str, str) needs'),('return (bridge.kotlin_type(a), bridge.kotlin_type(b))','return (c.shown(a), c.shown(b))'),
 ('return (bridge.text(c.qualifiedTypeText(a, r#as)), bridge.text(c.qualifiedTypeText(b, bs)))','return (c.qualifiedTypeText(a, r#as).to_str(), c.qualifiedTypeText(b, bs).to_str())'))
ed('check/branchtypes.blood',('''    let args = rt.slice_of<rt.Iface>([bridge.kotlin_type(t), bridge.kotlin_type(want)])
    c.errorf(syntax.StartPos(x), rt.text("TYPE_MISMATCH"), rt.text("type mismatch: inferred type is %s but %s was expected"), args)
''','''    c.report(syntax.StartPos(x), "TYPE_MISMATCH", "type mismatch: inferred type is ${c.shown(t)} but ${c.shown(want)} was expected")
'''))
# the reporters of the checker
s=Path('compiler/check/checker.blood').read_text(); i=s.index('// warnf reports'); j=s.index('// eachChecker calls fn')
s=s[:i]+'''/// Reports a warning that kotlinc calls `name`. It is for the passes over checked code, after speculative checks are done: a warning
/// isn't rolled back with errors. One at the same place with the same name and text is reported once.
pub fn CheckerPtr.warning(c: CheckerPtr, at: syntax.Pos, name: str, message: str) needs { rt.Go } { c.warn(at, name, message, false) }

/// `is_robust` is whether literals alone judge it, see `syntax.Error.Robust`.
fn CheckerPtr.warn(c: CheckerPtr, at: syntax.Pos, name: str, message: str, is_robust: bool) needs { rt.Go } {
    let key = check.WarnKey { p: at, name: rt.Str.of(name), msg: rt.Str.of(message) }
    if c.warned().get(key) { return }
    if c.warned().is_nil() { c.set_warned(rt.Map.make<check.WarnKey, bool>(0)) }
    c.warned().set(key, true)
    c.set_warns(c.warns().push(syntax.ErrorPtr.new_(syntax.Error { File: c.file().Path(), Pos: at, Msg: key.msg, Severity: syntax.SevWarning, Name: key.name, Robust: is_robust })))
}

/// Reports an error of a table in `checks`: kotlinc's name for it, and its text with `%s` for each of the `values`.
pub fn CheckerPtr.refuse(c: CheckerPtr, at: syntax.Pos, error: (str, str), values: [str]) needs { rt.Go } { c.report(at, error.0, filled(error.1, values)) }

/// `text` with the values in the places of its `%s`.
fn filled(text: str, values: [str]) -> str {
    let parts = text.split("%s")
    let out = parts[0].clone()
    for i in 1..parts.len() {
        out.push(values[i - 1])
        out.push(parts[i])
    }
    out
}

/// Reports an error that kotlinc calls `name`. The name is empty for one about this compiler's own limits, or if kotlinc reports it
/// differently. A Kotlin type in `message` comes from `shown`.
pub fn CheckerPtr.report(c: CheckerPtr, at: syntax.Pos, name: str, message: str) needs { rt.Go } {
    let error = syntax.ErrorPtr.new_(syntax.Error { File: c.file().Path(), Pos: at, Msg: rt.Str.of(c.worded(message)), Name: rt.Str.of(name) })
    c.set_errs(c.errs().push(error))
    if message.contains(LATE_NAME) { c.word_later(error, message) }
}

/// Reports the use of a Kotlin feature that this compiler doesn't support, with a stable name for it, as the parser does.
pub fn CheckerPtr.unsupported(c: CheckerPtr, at: syntax.Pos, feature: str, message: str) needs { rt.Go } {
    c.set_errs(c.errs().push(syntax.ErrorPtr.new_(syntax.Error { File: c.file().Path(), Pos: at, Msg: rt.Str.of(message), Feature: rt.Str.of(feature) })))
}

'''+s[j:]; Path('compiler/check/checker.blood').write_text(s)
ed('check/compose.blood',('c.errorf(at, rt.Str.of(why.name()), rt.Str.of(why.text()), rt.Slice<rt.Iface> {})','c.report(at, why.name(), why.text())'))
p=Path('compiler/check/constexpr.blood'); s=p.read_text(); s=re.sub(r'(report_const\(.*), \[\]\)',r'\1)',s); p.write_text(s)
ed('check/constexpr.blood',('c.report_const(at_modifier, .Type, [c.shown(t)])','''c.report(at_modifier, "TYPE_CANT_BE_USED_FOR_CONST_VAL", "const 'val' has type '${c.shown(t)}'. Only primitive types and String are allowed")'''),
 ('problem: checks.ConstProblem, parts: [rt.Iface])','problem: checks.ConstProblem)'),('c.errorf(at, rt.Str.of(error), rt.Str.of(text), rt.slice_of(parts))','c.report(at, error, text)'))
fn('check/declared_conflicts.blood','/// Reports an error with this text about the declaration `name`.\n','')
ed('check/declared_conflicts.blood',('"conflicting declarations: %s" } else { "redeclaration: %s" }','"conflicting declarations" } else { "redeclaration" }'),('site.c.report_conflict(site.position, error, text, rt.Str.of(named[i].name))','site.c.report(site.position, error, "$text: ${named[i].name}")'))
p=Path('compiler/check/equality_bound_overrides.blood'); s=p.read_text()
s=re.sub(r'c\.report_bounds\((.*?), "(\w+)", "%s clashes with %s( from delegation)?: equality bounds are incompatible\.", (class), (.*)\)\n',lambda m:f'c.report({m[1]}, "{m[2]}", "${{equals_text({m[4]})}} clashes with ${{equals_text({m[5]})}}{m[3] or ""}: equality bounds are incompatible.")\n',s); p.write_text(s)
fn('check/equality_bound_overrides.blood','priv fn CheckerPtr.report_bounds(','')
ed('check/equality_bound_overrides.blood',('''        c.report_bounds(at, "EQUALITY_BOUND_MISMATCH_ON_INHERITANCE", "%s clashes with %s: equality bounds are incompatible.", if implementation.class.is_nil() { class } else { implementation.class }, other)
''','''        let above = if implementation.class.is_nil() { class } else { implementation.class }
        c.report(at, "EQUALITY_BOUND_MISMATCH_ON_INHERITANCE", "${equals_text(above)} clashes with ${equals_text(other)}: equality bounds are incompatible.")
'''),
 ('''priv fn equals_text(class: types.ClassSymPtr) -> rt.Str needs { rt.Go } {
    rt.text("'fun equals(other: Any?): Boolean' defined in '").concat(class.DisplayName()).concat(rt.text("'"))
}''','''priv fn equals_text(class: types.ClassSymPtr) -> str needs { rt.Go } {
    "'fun equals(other: Any?): Boolean' defined in '${class.DisplayName().to_str()}'"
}'''))
ed('check/explicitapi.blood',('c.warning(at, "${error}_WARNING", text, [])','c.warning(at, "${error}_WARNING", text)'),('c.errorf(at, rt.Str.of(error), rt.Str.of(text), rt.Slice<rt.Iface> {})','c.report(at, error, text)'))
ed('check/extension.blood',('display.format(rt.text("%p"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_types_FunSymPtr, d: f.h.to_u64() }]))','rt.Str.of("@${f.h}")'))
ed('check/inherited.blood',('c.errorf(d.P(), rt.Str.of(error), rt.text(ACCESS_TEXT), rt.slice_of([bridge.text(check.visibilityName(written)), bridge.text(name), bridge.text(owner.DisplayName())]))',
 'c.report(d.P(), error, weakened(written, name, owner))'),
 ('let written = bridge.text(check.visibilityName(implementation.setterVis))','let written = implementation.setterVis'),
 ('c.warnf(d.P(), rt.text("CANNOT_WEAKEN_ACCESS_PRIVILEGE_WARNING"), rt.text(ACCESS_TEXT), rt.slice_of([written, bridge.text(name), bridge.text(implementation.owner.DisplayName())]))','c.warning(d.P(), "CANNOT_WEAKEN_ACCESS_PRIVILEGE_WARNING", weakened(written, name, implementation.owner))'),
 ('''c.warnf(d.P(), rt.text("CANNOT_CHANGE_ACCESS_PRIVILEGE_WARNING"), rt.text("cannot change access privilege '%s' for '%s' in '%s'. This will be prohibited in the future."), rt.slice_of([written, bridge.text(name), bridge.text(property.owner.DisplayName())]))''','''c.warning(d.P(), "CANNOT_CHANGE_ACCESS_PRIVILEGE_WARNING", "cannot change access privilege '${check.visibilityName(written).to_str()}' for '${name.to_str()}' in '${property.owner.DisplayName().to_str()}'. This will be prohibited in the future.")'''),
 ('''priv const ACCESS_TEXT: str = "cannot weaken access privilege '%s' for '%s' in '%s'"
''','''priv fn weakened(written: u8, name: rt.Str, owner: types.ClassSymPtr) -> str needs { rt.Go } {
    "cannot weaken access privilege '${check.visibilityName(written).to_str()}' for '${name.to_str()}' in '${owner.DisplayName().to_str()}'"
}
'''))
ed('check/jvmannot.blood',('    let message = rt.slice_of<rt.Iface>([bridge.text(rt.Str.of(report.message))])\n',''),('c.warnf(at, rt.Str.of(report.error), rt.text("%s"), message)','c.warning(at, report.error, report.message)'),('c.errorf(at, rt.Str.of(report.error), rt.text("%s"), message)','c.report(at, report.error, report.message)'))
ed('check/lambda.blood',('check.pclaLogf(rt.text("  %v %T %v%s\\n"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_syntax_Pos, k: 3, d: rt.Ptr.new<syntax.Pos>(syntax.node(x).Pos()).h.to_u64() }, x.any(), bridge.kotlin_type(syntax.node(x).Type()), bridge.text(extra)]))','check.pcla_log("  ${syntax.node(x).Pos().String().to_str()} ${syntax.node(x).Type().String().to_str()}${extra.to_str()}\\n")'))
ed('check/less_visible_in_inline.blood',('text: str, arguments: rt.Slice<rt.Iface>)','message: str)'),('    let message = display.format(rt.Str.of(text), arguments)\n','    let message = rt.Str.of(message)\n'),('c.report(at, error, "${message.to_str()}")','c.report(at, error, message.to_str())'))
ed('check/metroannot.blood',('display.format(rt.text("\\\\u%04x"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_int32, d: r.to_u64() }]))','rt.Str.of("\\\\u${std.text.fmt_hex_u64(r.to_u64(), 4)}")'),
 ('''rt.text("'\\\\u").concat(display.format(rt.text("%04x"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_int64, d: v.num.to_u64() }]))).concat(rt.text("'"))''','''rt.Str.of("'\\\\u${std.text.fmt_hex_u64(v.num.to_u64(), 4)}'")'''))
ed('check/metrograph.blood',('display.format(rt.text("`$%s%c%d`"), rt.slice_of<rt.Iface>([bridge.text(gr.prefix()), rt.Iface { t: typeid.T_uint8, d: kind.to_u64() }, bridge.integer(n)]))','rt.Str.of("`$$${gr.prefix().to_str()}${rt.Str.from_rune(kind.to_i32()).to_str()}$n`")'))
fn('check/metrograph.blood','pub fn MGraphPtr.unsupported(','''pub fn MGraphPtr.unsupported(gr: check.MGraphPtr, message: str) needs { rt.Go } {
    gr.set_failed(true)
    gr.m().unsupported(gr.c(), gr.pos(), message)
}
''')
fn('check/metrograph.blood','pub fn MGraphPtr.errorf(','''pub fn MGraphPtr.report(gr: check.MGraphPtr, message: str) needs { rt.Go } {
    gr.set_failed(true)
    gr.m().report(gr.c(), gr.pos(), "", message)
}
''')
ed('check/metroplan.blood',('display.format(rt.text("Dynamic%sImpl_%05x"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_string, k: 1, d: rt.Str.replace_all(graph.DisplayName(), rt.text("."), rt.Str { v: 0 }).v }, rt.Iface { t: typeid.T_uint32, d: (std.hash.fnv1a32(key.raw()) & 1048575).to_u64() }]))',
 'rt.Str.of("Dynamic${graph.DisplayName().to_str().replace(".", "")}Impl_${std.text.fmt_hex_u64((std.hash.fnv1a32(key.raw()) & 1048575).to_u64(), 5)}")'))
fn('check/metroplan.blood','pub fn MetroAnalysisPtr.errorf(','''pub fn MetroAnalysisPtr.report(m: check.MetroAnalysisPtr, c: check.CheckerPtr, p: syntax.Pos, name: str, message: str) needs { rt.Go } {
    m.set_errs(m.errs().push(syntax.ErrorPtr.new_(syntax.Error { File: c.file().Path(), Pos: p, Msg: rt.Str.of(message), Name: rt.Str.of(name) })))
}
''')
fn('check/metroplan.blood','pub fn MetroAnalysisPtr.unsupported(','''pub fn MetroAnalysisPtr.unsupported(m: check.MetroAnalysisPtr, c: check.CheckerPtr, p: syntax.Pos, message: str) needs { rt.Go } {
    m.set_errs(m.errs().push(syntax.ErrorPtr.new_(syntax.Error { File: c.file().Path(), Pos: p, Msg: rt.Str.of(message), Feature: rt.text("metro") })))
}
''')
# abstract members: the text without the member, which comes last
p=Path('compiler/check/missing_members.blood'); s=p.read_text()
def about(m):
    words=re.findall(r'[^,]+(?:\([^)]*\))?',m[4]); words=[w.strip() for w in words if w.strip()]; t=m[3]
    for w in words: t=t.replace('%s','${'+w+'.to_str()}',1)
    assert t.endswith(" '%s'"),t
    return f'i.report({m[1]}, {m[2]}, "{t[:-5]}", {m[5]})'
s=re.sub(r'i\.report\((.*?), ("\w+"|error), "([^"]*)", \[(.*?)\], (\w+)\)',about,s); p.write_text(s)
ed('check/missing_members.blood',('/// Reports `member`, or adds it to the error of this name that is there already.','/// Reports `member` with `text` before it, or adds it to the error of this name that is there already.'),('text: str, about: [rt.Str], member: rt.Str)','text: str, member: rt.Str)'),('''    let parts = [bridge.text(name) for name in about]
    parts.push(bridge.text(member))
    i.c.errorf(at, place.kind, rt.Str.of(text), rt.slice_of(parts))
''','''    i.c.report(at, error, "$text '${member.to_str()}'")
'''))
ed('check/modifiers.blood',('error: str, text: str, parts: [rt.Iface])','error: str, message: str)'),('m.c.errorf(at, key.name, rt.Str.of(text), rt.slice_of(parts))','m.c.report(at, error, message)'))
fn('check/overrides.blood','/// Reports an error whose text has these parts in it.\n','')
ed('check/overrides.blood',('    let parts = [check.visibilityName(overridden), name, owner.DisplayName()]\n','''    let access = "access privilege '${check.visibilityName(overridden).to_str()}' for '${name.to_str()}' in '${owner.DisplayName().to_str()}'"
'''),('''c.report_about(at, "CANNOT_CHANGE_ACCESS_PRIVILEGE", "cannot change access privilege '%s' for '%s' in '%s'", parts)''','c.report(at, "CANNOT_CHANGE_ACCESS_PRIVILEGE", "cannot change $access")'),('''c.report_about(at, "CANNOT_WEAKEN_ACCESS_PRIVILEGE", "cannot weaken access privilege '%s' for '%s' in '%s'", parts)''','c.report(at, "CANNOT_WEAKEN_ACCESS_PRIVILEGE", "cannot weaken $access")'))
ed('check/parcelize.blood',('c.errorf(class.P(), rt.Str.of(name), rt.Str.of(text), rt.Slice<rt.Iface> {})','c.report(class.P(), name, text)'))
fn('check/pcla.blood','// pclaLogf logs for','''/// Logs for `$KC_PCLA_DEBUG`.
pub fn pcla_log(message: str) needs { rt.Go } {
    if check.pclaDebug.get() { disk.print(.Errors, std.bytes.of_str(message)) }
}
''')
ed('check/pcla.blood',('check.pclaLogf(rt.text("  %v <: %s <: %v\\n"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T___types_Type, k: 3, d: rt.Ptr.new<rt.Slice<types.Type>>(tv.lower()).h.to_u64() }, bridge.text(tv.v().Name()), rt.Iface { t: typeid.T___types_Type, k: 3, d: rt.Ptr.new<rt.Slice<types.Type>>(tv.upper()).h.to_u64() }]))','check.pcla_log("  ${shown_types(tv.lower())} <: ${tv.v().Name().to_str()} <: ${shown_types(tv.upper())}\\n")'),
 ('// buildShared returns the system that','''priv fn shown_types(list: rt.Slice<types.Type>) -> str needs { rt.Go } { "[${std.text.join([t.String().to_str() for t in list.view()], " ")}]" }

// buildShared returns the system that'''))
fn('check/pcla.blood','// pclaLate records how','')
fn('check/pcla.blood','@overflow(wrap)\npub fn CheckerPtr_pclaLate_f1','')
fn('check/pcla.blood','// pclaReword words the errors','''/// Words the errors that `word_later` keeps again, with what `inferred` says.
pub fn CheckerPtr.pclaReword(c: check.CheckerPtr, errors: rt.Slice<syntax.ErrorPtr>, inferred: rt.Map<types.TypeParamSymPtr, types.Arg>) needs { rt.Go } {
    for i in 0i64..errors.len() {
        let (message, is_kept) = c.pclaMsgs().get2(errors.at(i))
        if is_kept { c.word_again(errors.at(i), message.to_str(), inferred) }
    }
}
''')
fn('check/pcla.blood','@overflow(wrap)\npub fn CheckerPtr_pclaReword_has','')
p=Path('compiler/check/types.blood'); s=p.read_text(); s=s.replace('rt.Map<syntax.ErrorPtr, check.PclaMsg>','rt.Map<syntax.ErrorPtr, rt.Str>'); p.write_text(s)
fn('check/types.blood','@repr(C)\n@derive(Copy)\npub struct PclaMsg {','','\n}\n\n')
ed('check/late_names.blood',('rt.Map.make<syntax.ErrorPtr, check.PclaMsg>(0)','rt.Map.make<syntax.ErrorPtr, rt.Str>(0)'),('check.PclaMsg { format: rt.Str.of(std.text.join(parts, LATE_NAME)) }','rt.Str.of(std.text.join(parts, LATE_NAME))'))
# serialization
for f in('seriallib','serial_bodies'):
    p=Path(f'compiler/check/{f}.blood'); s=p.read_text()
    def problem(m):
        t=m[1]
        for w in [w.strip() for w in re.split(r', (?=bridge|err)',m[2]) if w.strip()]:
            w2='gen.m_Error(err).to_str()' if w=='err' else w[12:-1]+'.to_str()'; t=re.sub('%[sv]',lambda _:'${'+w2+'}',t,count=1)
        return f'SerialProblem {{ text: "{t}" }}'
    s=re.sub(r'SerialProblem \{ text: "([^"]*)", parts: \[(.*?)\] \}(?=[ \n])',problem,s); p.write_text(s)
ed('check/serial_bodies.blood',("/// Why a class can't be serialized. `parts` are the values of the `%s` in `text`.\nstruct SerialProblem { text: str, parts: Vec<rt.Iface> }","/// Why a class can't be serialized.\nstruct SerialProblem { text: str }"),
 ('SerialProblem { text, parts } =>','SerialProblem { text } =>'),('c.serial_unsupported(s.class.P(), text, parts)','c.serial_unsupported(s.class.P(), text)'),
 ('let t = bridge.kotlin_type(s.source(property.ty))','let t = s.source(property.ty).String().to_str()'),
 ('''let text = if why is .Unknown { "serialization can't write the superclass's property %s of type %s" } else { "serialization can't make the serializer of the superclass's property %s of type %s" }''','''let what = if why is .Unknown { "write" } else { "make the serializer of" }'''),
 ('c.serial_unsupported(class.P(), text, [bridge.text(p.Sym().Name()), t])','''c.serial_unsupported(class.P(), "serialization can't $what the superclass's property ${p.Sym().Name().to_str()} of type $t")'''),
 ('''"serialization can't make %s for a property of type %s", [bridge.text(rt.Str.of(serializer)), t])''','''"serialization can't make $serializer for a property of type $t")'''),('''"serialization can't write a property of type %s", [t])''','''"serialization can't write a property of type $t")'''))
ed('check/serial_info.blood',('UNWRITABLE_ARGUMENT, [])','UNWRITABLE_ARGUMENT)'))
p=Path('compiler/check/serialization.blood'); s=p.read_text()
s=re.sub(r'c\.errorf\((c\.serializable_annotation\(annotations\)\.P\(\)), rt\.text\("(\w+)"\), rt\.text\("this class is a companion object for a @Serializable class %s\.([^"]*)"\), rt\.slice_of<rt\.Iface>\(\[bridge\.text\(parent\.Name\(\)\)\]\)\)',r'c.report(\1, "\2", "this class is a companion object for a @Serializable class ${parent.Name().to_str()}.\3")',s); p.write_text(s)
ed('check/serialization.blood',("/// Reports what this compiler can't do. `parts` are the values of the `%s` in `text`.","/// Reports what this compiler can't do."),('text: str, parts: [rt.Iface])','message: str)'),('c.unsupported(at, rt.text("serialization"), rt.Str.of(text), rt.slice_of(parts))','c.unsupported(at, "serialization", message)'))
ed('check/variance.blood',('''    let declared = bridge.text(rt.Str.of(declared_variance(parameter.Var()).text()))
    let position = bridge.text(rt.Str.of(place.position.text()))
''',''),('''c.errorf(checked.at, rt.Str.of(error), rt.text("type parameter %s is declared as '%s' but occurs in '%s' position in type %s"), rt.slice_of([bridge.text(parameter.Name()), declared, position, bridge.kotlin_type(checked.whole)]))''','''c.report(checked.at, error, "type parameter ${parameter.Name().to_str()} is declared as '${declared_variance(parameter.Var()).text()}' but occurs in '${place.position.text()}' position in type ${c.shown(checked.whole)}")'''))
p=Path('compiler/check/versionoverload.blood'); s=p.read_text(); s=s.replace('c.report_text(','c.report('); p.write_text(s)
fn('check/versionoverload.blood','priv fn CheckerPtr.report_text(','')
ed('check/warn_conv.blood',('    let operator = bridge.text(rt.Str.of(operator))\n',''),('''"'%s' on arrays compares only references. Replace '%s' with '%scontentEquals' to compare the arrays' contents or use '%s=' to remove the warning.",
        [operator, operator, bridge.text(rt.Str.of(negation)), operator])''','''"'$operator' on arrays compares only references. Replace '$operator' with '${negation}contentEquals' to compare the arrays' contents or use '$operator=' to remove the warning.")'''))
p=Path('compiler/check/warn_identity.blood'); s=p.read_text(); s=s.replace("\"identity equality for arguments of types '%s' and '%s' ",'"').replace('c.warning(syntax.StartPos(x.X()), name, text, [bridge.kotlin_type(t[2]), bridge.kotlin_type(t[3])])',"c.warning(syntax.StartPos(x.X()), name, \"identity equality for arguments of types '${t[2].String().to_str()}' and '${t[3].String().to_str()}' $text\")"); p.write_text(s)
p=Path('compiler/check/warn_inplace.blood'); s=p.read_text(); s=s.replace("'%s: %s'\", [name, t])","'$name: $t'\")").replace("\"wrong invocation kind '%s' for '%s: %s' specified, the actual invocation kind is '%s'\", [bridge.text(p.effect.Kind), name, t, bridge.text(found.kind())])","\"wrong invocation kind '${p.effect.Kind.to_str()}' for '$name: $t' specified, the actual invocation kind is '${found.kind().to_str()}'\")").replace('-> (rt.Iface, rt.Iface) needs { rt.Go } { (bridge.text(p.parameter.Name()), bridge.kotlin_type(p.parameter.Sym().Type())) }','-> (str, str) needs { rt.Go } { (p.parameter.Name().to_str(), p.parameter.Sym().Type().String().to_str()) }'); p.write_text(s)
p=Path('compiler/check/warn_java.blood'); s=p.read_text()
s=s.replace('actual: rt.Iface, wanted: rt.Iface)','actual: str, wanted: str)').replace("\"Java type mismatch: inferred type is '%s', but '%s' was expected.\", [actual, wanted])","\"Java type mismatch: inferred type is '$actual', but '$wanted' was expected.\")").replace('-> rt.Iface needs { rt.Go } {\n    let t = syntax.node(x).Type()\n    bridge.kotlin_type(if t.P { t.Nullable() } else { t })','-> str needs { rt.Go } {\n    let t = syntax.node(x).Type()\n    (if t.P { t.Nullable() } else { t }).String().to_str()').replace('bridge.kotlin_type(t.NonNull())','t.NonNull().String().to_str()').replace('nullable_as_shown(x), bridge.text(wanted)','nullable_as_shown(x), wanted.to_str()')
s=re.sub(r'(java_mismatch\(.*?), bridge\.kotlin_type\((\w+)\), bridge\.kotlin_type\((\w+)\)\)',r'\1, \2.String().to_str(), \3.String().to_str())',s); p.write_text(s)
p=Path('compiler/check/warn_unusedvar.blood'); s=p.read_text(); s=s.replace('let name = bridge.text(v.symbol.Name())','let name = v.symbol.Name().to_str()').replace("'%s' is never used\", [name])","'$name' is never used\")").replace("'%s' is assigned but never accessed\", [name])","'$name' is assigned but never accessed\")"); p.write_text(s)
# useless type arguments
for f in('warn_uselessargs','reflect','inner'):
    p=Path(f'compiler/check/{f}.blood'); s=p.read_text()
    s=re.sub(r'uselessArgs\((.*?), rt\.text\(("\w+")\), rt\.text\((".*?")\), rt\.Slice<rt\.Iface> \{\}\)',r'uselessArgs(\1, \2, \3)',s); p.write_text(s)
ed('check/warn_uselessargs.blood',('is_error: bool, text: rt.Str)','is_error: bool, text: str)'),('c.errorf(at, rt.text("TYPE_ARGUMENTS_NOT_ALLOWED"), text, rt.Slice<rt.Iface> {})','c.report(at, "TYPE_ARGUMENTS_NOT_ALLOWED", text)'),('c.uselessArgs(at, rt.text("TYPE_ARGUMENTS_NOT_ALLOWED_WARNING"), text, rt.Slice<rt.Iface> {})','c.uselessArgs(at, "TYPE_ARGUMENTS_NOT_ALLOWED_WARNING", text)'),
 ('name: rt.Str, text: rt.Str, parts: rt.Slice<rt.Iface>)','name: str, text: str)'),('c.errorf(at, error_of(name), text, parts)','c.report(at, error_of(name), text)'),('c.warnf(at, name, text.concat(rt.text(". This will become an error in language version 2.6. See: https://youtrack.jetbrains.com/issue/KTLC-390")), parts)','c.warning(at, name, "$text. This will become an error in language version 2.6. See: https://youtrack.jetbrains.com/issue/KTLC-390")'),
 ('''rt.text("WRONG_NUMBER_OF_TYPE_ARGUMENTS_IN_GET_CLASS_WARNING"), rt.text("%s expected for 'typealias %s%s = %s'"),
        rt.slice_of([bridge.text(check.countArgs(count)), bridge.text(alias.Name()), bridge.text(types.TypeParamsString(alias.TypeParams())), bridge.kotlin_type(alias.Type())]))''','''"WRONG_NUMBER_OF_TYPE_ARGUMENTS_IN_GET_CLASS_WARNING", "${check.countArgs(count).to_str()} expected for 'typealias ${alias.Name().to_str()}${types.TypeParamsString(alias.TypeParams()).to_str()} = ${c.shown(alias.Type())}'")'''))
p=Path('compiler/check/warn_uselessargs.blood'); s=p.read_text(); s=s.replace('segment.P, !c.u().isPackage(prefix.concat(next)), rt.text("type arguments are not allowed for packages")','segment.P, !c.u().isPackage(prefix.concat(next)), "type arguments are not allowed for packages"').replace('is_error, rt.text("type arguments are not allowed when static member is accessed")','is_error, "type arguments are not allowed when static member is accessed"')
i=s.index('priv fn error_of('); j=s.index('\n}\n',i); s=s[:i]+re.sub(r'rt\.text\(("\w+")\)',r'\1',s[i:j]).replace('(warning: rt.Str) -> rt.Str needs { rt.Go }','(warning: str) -> str').replace('match warning.to_str()','match warning').replace('rt.Str.empty()','""')+s[j:]; p.write_text(s)
# elsewhere
ed('checks/constants.blood',('    Type\n    NoInitializer\n','    NoInitializer\n'),(' That of `Type` has a place for the type.',''))
ed('checks/constants.blood',('''        .Type => ("TYPE_CANT_BE_USED_FOR_CONST_VAL", "const 'val' has type '%s'. Only primitive types and String are allowed")
''',''))
ed('classfile/class_handles.blood',('display.format(rt.text("element value tag %q"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_uint8, d: v.Tag.to_u64() }]))','''rt.Str.of("element value tag '${rt.Str.from_rune(v.Tag.to_i32()).to_str()}'")'''))
ed('codegen/expr.blood',('display.format(rt.text("unsupported expression %T"), rt.slice_of<rt.Iface>([x.any()]))','rt.Str.of("unsupported expression at ${syntax.node(x).Pos().String().to_str()}")'))
ed('driver/workers.blood',('display.format(rt.text("%v\\nthe other files take too long after that"), rt.slice_of<rt.Iface>([failures.join(known)]))','gen.m_Error(failures.join(known)).concat(rt.text("\\nthe other files take too long after that"))'))
ed('driver/driver.blood',('display.format(rt.text("%-8s %v\\n"), rt.slice_of<rt.Iface>([bridge.text(name), rt.Iface { t: typeid.T_time_Duration, d: rt.duration.round(now.since(start.get()), rt.duration.MICROSECOND).to_u64() }]))','rt.Str.of("${name.to_str()}${" ".repeat(if name.len() < 8 { 8 - name.len().to_u64() } else { 0 })} ${rt.duration.format(rt.duration.round(now.since(start.get()), rt.duration.MICROSECOND))}\\n")'))
# why a function can't be inlined
def why(m):
    t=m[1]
    for w in [w for w in re.split(r', (?=bridge|text_of|wrong|class)',m[2]) if w]:
        if w.startswith('bridge.text('): h=w[12:-1]+'.to_str()'
        elif w.startswith('bridge.integer('): h=w[15:-1]
        elif w=='wrong': h='gen.m_Error(wrong).to_str()'
        else: h=w
        k=re.search('%[sdvq]',t)
        if k[0]=='%q': h=f'display.quote({h})'
        t=t[:k.start()]+'${'+h+'}'+t[k.end():]
    return f'refuse("{t}")'
for f in('inline','templates'):
    p=Path(f'compiler/inline/{f}.blood'); s=p.read_text(); s=re.sub(r'refuse\("([^"]*)", \[(.*?)\]\)(?=[ )\n])',why,s); p.write_text(s)
ed('inline/inline.blood',('fn refuse(format: str, values: [rt.Iface]) -> rt.Iface needs { rt.Go } { r#fail(rt.Str.of(format), rt.slice_of<rt.Iface>(values)) }','''fn refuse(why: str) -> rt.Iface needs { rt.Go } {
    rt.Iface { t: typeid.T_inline_ErrorPtr, d: ErrorPtr.new_(Error { Why: rt.Str.of(why) }).h.to_u64() }
}'''))
fn('inline/body.blood','pub fn r#fail(format','')
ed('codegen/annotations.blood',('display.format(rt.text("%d:%d: annotation argument %v isn\'t a number"), rt.slice_of<rt.Iface>([bridge.integer(syntax.node(x).Pos().Line), bridge.integer(syntax.node(x).Pos().Col), v]))','rt.Str.of("${syntax.node(x).Pos().Line}:${syntax.node(x).Pos().Col}: annotation argument isn\'t a number")'))
p=Path('compiler/driver/libraries.blood'); s=p.read_text(); i=s.index('    let _ = b.WriteString(display.format(rt.text("jdk=')
j=s.index('\n',i); s=s[:i]+'''    let _ = b.WriteString(rt.Str.of("jdk=${display.quote(jdk.to_str())} release=${opts.JDKRelease} friends=${quoted_list(opts.FriendPaths)} javatypes=${opts.JavaTypes} serialization=${opts.Serialization} parcelize=${opts.Parcelize} markers=${quoted_list(opts.ParcelAnnotations)} compose=${opts.Compose} nojvmdefault=${opts.NoJVMDefault} jvmdefaultcompat=${opts.JVMDefaultCompat} api=${display.quote(opts.APIVersion.to_str())} nullness=${opts.Nullness.text()}\\n"))'''+s[j:]; s=s.replace('// libraryKey returns what','''priv fn quoted_list(texts: rt.Slice<rt.Str>) -> str needs { rt.Go } {
    std.text.join([display.quote(text.to_str()) for text in texts.view()], " ")
}

// libraryKey returns what''',1); p.write_text(s)
ed('inline/inline.blood',('-> rt.Iface needs { rt.Go } { bridge.text(rt.Str.of(m.pool().decoded(text))) }','-> str needs { rt.Go } { "${m.pool().decoded(text)}" }'))
ed('inline/templates.blood',('    let class = bridge.text(name)\n','    let class = name.to_str()\n'))

# errors
ed('inline/inline.blood',("""priv fn failure(format: str, values: [i64]) -> rt.Iface needs { rt.Go } {
    display.failure(rt.Str.of(format), rt.slice_of<rt.Iface>([bridge.integer(n) for n in values]))
}""","""priv fn failure(text: str) -> rt.Iface needs { rt.Go } { failures.message(rt.Str.of(text)) }"""),
 ('failure("stack underflow at %d", [at.to_i64()])','failure("stack underflow at $at")'),('failure("inconsistent stack at %d", [at.to_i64()])','failure("inconsistent stack at $at")'),
 ('failure("inconsistent stack depth at %d", [at.to_i64()])','failure("inconsistent stack depth at $at")'),('failure("branch to %d, which is not an instruction", [at])','failure("branch to $at, which is not an instruction")'),
 ('failure("code falls off the end", [])','failure("code falls off the end")'),('failure("the frame at %d has %d stack values, the code %d", [at.to_i64(), frame.to_i64(), code.to_i64()])','failure("the frame at $at has $frame stack values, the code $code")'),
 ('refuse("${unsupported.Error().to_str()}")','refuse(unsupported.Error().to_str())'))
p=Path('compiler/inline/templates.blood'); s=p.read_text(); s=s if re.search(r'fn copy_refusal\([^\n]*-> rt\.Iface',s) else ''; i=s.index('priv fn copy_refusal('); j=s.index('\n}\n',i)+3
s=s[:i]+"""priv fn copy_refusal(pool: jvm.Pool, name: [u8], a: Arguments, e: CopyRefusal) -> rt.Iface needs { rt.Go } {
    let class = std.text.from_utf8_lossy(name)
    failures.message(rt.Str.of(match e {
        .NoArgument(parameter) => "no type argument for reified type parameter ${pool.decoded(parameter)}"
        .NoShortConstant(argument) => "class $class: no one-byte constant for reified type parameter ${std.text.from_utf8_lossy(a.list[argument].class)}"
        .TooManyConstants => "class $class: constant pool overflow"
        .NullableCheck => "class $class: a nullable type check kc can't reify"
        .Cast => "class $class: a cast kc can't reify"
    }))
}
"""+s[j:]; p.write_text(s)
p=Path('compiler/classfile/errors.blood'); s=p.read_text()
s=re.sub(r'about\(rt\.text\("(@\S+) %s: %w"\), argument, problem\)',r'failures.about("\1 $argument", describe(problem))',s); p.write_text(s)
fn('classfile/errors.blood','priv fn about(format','')
ed('classfile/errors.blood',('display.failure(rt.text("unknown opcode %#x at offset %d"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_uint8, d: opcode.to_u64() }, bridge.integer(at.to_i64())]))','failures.message(rt.Str.of("unknown opcode 0x${std.text.fmt_hex_u64(opcode.to_u64(), 1)} at offset $at"))'))
p=Path('compiler/failures/errors.blood'); s=p.read_text(); a='pub fn description(err: rt.Iface)'; assert a in s
s=s.replace(a,"""/// An error that says where or what about `because`.
@repr(C)
@derive(Copy)
priv struct Reason { text: rt.Str, because: rt.Iface }

/// `what`, a colon and the text of `because`.
pub fn about(what: str, because: rt.Iface) -> rt.Iface needs { rt.Go } { reason(rt.Str.of("$what: ").concat(gen.m_Error(because)), because) }

/// The text of `because` and then `more`.
pub fn extended(because: rt.Iface, more: str) -> rt.Iface needs { rt.Go } { reason(gen.m_Error(because).concat(rt.Str.of(more)), because) }

priv fn reason(text: rt.Str, because: rt.Iface) -> rt.Iface needs { rt.Go } {
    rt.Iface { t: typeid.T_fmt_wrapErrorPtr, d: rt.Ptr.new(Reason { text, because }).h.to_u64() }
}

/// The text and the cause of such an error.
pub fn reason_text(error: rt.Iface) -> rt.Str needs { rt.Go } { rt.load<Reason>(rt.addr(error.d.to_u32())).text }
pub fn reason_cause(error: rt.Iface) -> rt.Iface needs { rt.Go } { rt.load<Reason>(rt.addr(error.d.to_u32())).because }

"""+a); p.write_text(s)

ed('classfile/bodies.blood',("""        let names = rt.slice_of<rt.Iface>([bridge.text(r.class()), bridge.text(e.name), bridge.text(e.desc), issue(e2)])
        return (MethodPtr {}, display.failure(rt.text("%s.%s%s: %w"), names))
""","""        return (MethodPtr {}, failures.about("${r.class().to_str()}.${e.name.to_str()}${e.desc.to_str()}", issue(e2)))
"""))
ed('classfile/read.blood',("""            let missing = rt.slice_of<rt.Iface>([ErrNotFound, bridge.text(name), bridge.text(desc)])
            return (MethodAnnotationsPtr {}, display.failure(rt.text("%w: %s%s"), missing))
""","""            return (MethodAnnotationsPtr {}, failures.extended(ErrNotFound, ": ${name.to_str()}${desc.to_str()}"))
"""))
p=Path('compiler/gen/method.blood'); s=p.read_text()
s=re.sub(r' *226 => \{ [^\n]*\n','',s); s=re.sub(r'(?:@[^\n]*\n)*priv fn m_Error_case20\([^\n]*\n\n?','',s)
s=s.replace('42 | 226 => true','42 => true').replace('| 225 | 226 |','| 225 |').replace('display.cause(i)','failures.reason_cause(i)').replace('display.description(i)','failures.reason_text(i)'); p.write_text(s)
p=Path('compiler/typeid/ids.blood'); s=p.read_text(); s=re.sub(r'pub const T_fmt_wrapErrorsPtr:.*\n','',s); p.write_text(s)
Path('compiler/display/errors.blood').unlink()
p=Path('compiler/display/display_test_.blood'); s=p.read_text()
i=s.index('    let single = display.failure('); j=s.index('    require_tree(t, gen.type_name(0)')
s=s[:i]+'''    let one = failures.about("reason", a)
    require_tree(t, gen.m_Error(one).eq(rt.Str.of("reason: a")) && failures.cause(one).d == a.d, "single cause identity")
'''+s[j:]; s=s.replace('    let b = failures.message(rt.text("b"))\n',''); p.write_text(s)
import subprocess
for f in subprocess.check_output(['git','diff','--name-only','HEAD'],text=True).split():
    q=Path(f)
    if q.exists() and f.endswith('.blood'): q.write_text(q.read_text().rstrip('\n')+'\n')
# from the rewrite of the arrays (#210)
if Path('compiler/check/arrayliteral.blood').exists() and 'report_literal_type' in Path('compiler/check/arrayliteral.blood').read_text():
    ed('check/arrayliteral.blood',('expected: rt.Iface) needs','expected: str) needs'),('actual: rt.Str, expected','actual: str, expected'),
     ('c.errorf(at, rt.text("ARGUMENT_TYPE_MISMATCH"), rt.text("argument type mismatch: actual type is %s but %s was expected"), rt.slice_of([bridge.text(actual), expected]))','c.report(at, "ARGUMENT_TYPE_MISMATCH", "argument type mismatch: actual type is $actual but $expected was expected")'))
    p=Path('compiler/check/arrayliteral.blood'); s=p.read_text()
    s=re.sub(r'(c\.report_literal_type\([^\n]*, )rt\.text\(("[^"]*")\), bridge\.kotlin_type\((\w+)\)\)',r'\1\2, c.shown(\3))',s); p.write_text(s)
    ed('check/arrayliteral.blood',('rt.text("Array<").concat(actual).concat(rt.text(">")), bridge.text(element.concat(rt.text("Array")))','"Array<${actual.to_str()}>", "${element.to_str()}Array"'),
     ('rt.text("Array<???>"), bridge.text(rt.text("Array<out T>"))','"Array<???>", "Array<out T>"'))
f='check/arrays.blood'
if Path('compiler/'+f).exists() and 'c.errorf(at, rt.text("UNSUPPORTED"), rt.Str.of(text)' in Path('compiler/'+f).read_text():
    ed(f,('c.errorf(at, rt.text("UNSUPPORTED"), rt.Str.of(text), rt.Slice<rt.Iface> {})','c.report(at, "UNSUPPORTED", text)'))

# the tables of `checks` (#192, #208, #209)
for f in ['alias','anon','inner','typeref']:
    p=Path(f'compiler/check/{f}.blood')
    if p.exists(): s=p.read_text(); p.write_text(s.replace('parts: [rt.Iface]) needs { rt.Go } { c.refuse(at, problem.error(), parts) }','values: [str]) needs { rt.Go } { c.refuse(at, problem.error(), values) }'))
p=Path('compiler/checks/type_references.blood')
if p.exists(): s=p.read_text(); p.write_text(re.sub(r'(function types with more than )%d',r'\1%s',s))
if Path('compiler/checks/type_references.blood').exists():
    ed('check/alias.blood',('    let parts: Vec<rt.Iface> = if violation is .OfAlias { [bridge.text(alias.Name())] } else { [] }\n    for part in [bridge.text(parameter.Name()), bridge.kotlin_type(bound), bridge.kotlin_type(argument)] { parts.push(part) }\n    c.refuse(at, violation.error(), parts)',
     '    let values: Vec<str> = if violation is .OfAlias { [alias.Name().to_str()] } else { [] }\n    values.push(parameter.Name().to_str())\n    values.push(c.shown(bound))\n    values.push(c.shown(argument))\n    c.refuse(at, violation.error(), values)'))
    ed('check/typeref.blood',('let parts = [bridge.text(parameter.Name()), bridge.kotlin_type(bound), bridge.kotlin_type(a.T)]','let values = [parameter.Name().to_str(), c.shown(bound), c.shown(a.T)]'),
     ('[bridge.text(a.Name()), parts[0], parts[1], parts[2]]','[a.Name().to_str(), values[0].clone(), values[1].clone(), values[2].clone()]'),('{ .BoundViolated }, parts)','{ .BoundViolated }, values)'))
    ed('check/reified.blood',('c.warning(pos, name, text, [bridge.text(tp), bridge.text(rt.Str.join(parts, rt.text(" & ")))])','c.warning(pos, name, filled(text, [tp.to_str(), std.text.join(bounds, " & ")]))'),
     ('c.warning(pos, name, text, [bridge.text(t.Param().Name())])','c.warning(pos, name, filled(text, [t.Param().Name().to_str()]))'),
     ("""        let parts = rt.Slice<rt.Str> {}
        for i in 0..t.Param().Bounds().len() { parts = parts.push(rt.text("'").concat(t.Param().Bounds().at(i).String()).concat(rt.text("'"))) }
""","""        let bounds: Vec<str> = []
        for i in 0..t.Param().Bounds().len() { bounds.push("'${t.Param().Bounds().at(i).String().to_str()}'") }
"""))
if Path('compiler/checks/delegates.blood').exists():
    ed('check/delegated.blood',('    let name = bridge.text(function.Name())\n','    let name = function.Name().to_str()\n'),
     ('display.format(rt.Str.of(text), if receiver == .Nothing { rt.slice_of<rt.Iface>([name]) } else { rt.slice_of<rt.Iface>([name, bridge.kotlin_type(type)]) })','rt.Str.of(filled(text, [name.clone(), type.String().to_str()]))'))
    ed('check/inlinefun.blood',("""        let text = rt.text("passing inline parameter '%s' to '%s' isn't supported: kc doesn't copy its finally block")
        c.unsupported(name.P(), rt.text("non-local jump from a try"), text, rt.slice_of([bridge.text(name.Name()), bridge.text(f.Name())]))
""","""        c.unsupported(name.P(), "non-local jump from a try", "passing inline parameter '${name.Name().to_str()}' to '${f.Name().to_str()}' isn't supported: kc doesn't copy its finally block")
"""))
if 'fn Node.shown' in Path('compiler/syntax/nodes.blood').read_text():
    ed('syntax/nodes.blood',('/// The kind of a node, as the value of a message.\npub fn Node.shown(n: Node) -> rt.Iface needs { rt.Go } { bridge.text(rt.Str.of(n.kind.name())) }','/// The kind of a node, for messages.\npub fn Node.shown(n: Node) -> str { n.kind.name() }'))
p=Path('compiler/check/taken_from_overridden.blood')
if p.exists() and 'let listed = ""' in p.read_text():
    s=p.read_text(); s=re.sub(r'    let text = "more than one function overridden by \'%s\' declares a default value for \'%s: %s\': %s\\n([^\n]*)"\n    c\.warning\(p\.P\(\), ("\w+"), text, [^\n]*\n',
     lambda m:"    c.warning(p.P(), "+m[2]+", \"more than one function overridden by '${f.Name().to_str()}' declares a default value for '${p.Name().to_str()}: ${f.Sym().Params().at(parameter).Type().String().to_str()}': $listed\\n"+m[1]+"\")\n",s); p.write_text(s)
    ed('check/typeref.blood',('c.warning(p, name, text, [bridge.text(tp.Name()), bridge.kotlin_type(bound.Platform()), bridge.kotlin_type(t)])','c.warning(p, name, filled(text, [tp.Name().to_str(), bound.Platform().String().to_str(), t.String().to_str()]))'))
for f in ['inlinefun','suppress']:
    p=Path(f'compiler/check/{f}.blood'); s=p.read_text()
    s=re.sub(r'(\.warning\([^\n]*), \[\]\)',r'\1)',s)
    s=s.replace('name, message, [bridge.text(rt.Str.of(names[i].name))])','name, filled(message, ["${names[i].name}"]))'); p.write_text(s)
ed('check/equality.blood',('let parts = [bridge.kotlin_type(left), bridge.kotlin_type(right)]','let (l, r) = (c.shown(left), c.shown(right))'),
 ('[bridge.text(syntax.Kind_String(op)), parts[0], parts[1]]','[syntax.Kind_String(op).to_str(), l, r]'),('c.refuse(p, problem.error(), parts)','c.refuse(p, problem.error(), [l, r])'),
 ('c.warning(syntax.StartPos(x.as_node()), checks.EQUALITY_WARNING.0, checks.EQUALITY_WARNING.1, [bridge.text(syntax.Kind_String(x.Op())), bridge.kotlin_type(left), bridge.kotlin_type(right)])',
  'c.warning(syntax.StartPos(x.as_node()), checks.EQUALITY_WARNING.0, filled(checks.EQUALITY_WARNING.1, [syntax.Kind_String(x.Op()).to_str(), left.String().to_str(), right.String().to_str()]))'))

# Placeholders that `filled` doesn't know
ed('checks/exceptions.blood',("takes %d arguments","takes %s arguments"),("what the `%s` and `%d` stand for","what each `%s` stands for"))
ed('check/serialization.blood',('both class %[1]s and','both class ${parent.Name().to_str()} and'))
ed('check/warn_uselessargs.blood',('${c.shown(alias.Type())}','${alias.Type().String().to_str()}'))
# Paths can have bytes that no str can hold.
ed('codegen/gen.blood',('failures.message(rt.Str.of("${g.file().Path().to_str()}: code generation failed: ${rt.panic_text().to_str()}"))','failures.message(g.file().Path().concat3(rt.Str.of(": code generation failed: "), rt.panic_text()))'))
ed('driver/driver.blood',('failures.message(rt.Str.of("${f.Path().to_str()}: duplicate JVM class name ${t39_.to_str()} (also from ${prev.to_str()})"))','failures.message(f.Path().concat(rt.Str.of(": duplicate JVM class name ${t39_.to_str()} (also from ")).concat3(prev, rt.Str.of(")")))'),
 ('failures.message(rt.Str.of("${prev.to_str()}: duplicate JVM class name ${name.to_str()} (also a multi-file class)"))','failures.message(prev.concat(rt.Str.of(": duplicate JVM class name ${name.to_str()} (also a multi-file class)")))'),
 ('failures.message(rt.Str.of("can\'t write class ${display.quote(name.to_str())}: its name would put its file outside ${outDir.to_str()}"))','failures.message(rt.Str.of("can\'t write class ${display.quote(name.to_str())}: its name would put its file outside ").concat(outDir))'))
ed('driver/driver.blood',('priv fn shown_time(nanos: i64) -> rt.Iface needs { rt.Go } {\n    bridge.text(rt.Str.of(rt.duration.format(rt.duration.round(nanos, rt.duration.MICROSECOND))))\n','priv fn shown_time(nanos: i64) -> str needs { rt.Go } {\n    rt.duration.format(rt.duration.round(nanos, rt.duration.MICROSECOND))\n'),
 ('display.format(rt.text("%-8s %v\\n"), rt.slice_of<rt.Iface>([bridge.text(rt.Str.of(name)), shown_time(now.since(start))]))','rt.Str.of("$name${" ".repeat(if name.len() < 8 { 8 - name.len() } else { 0 })} ${shown_time(now.since(start))}\\n")'))
