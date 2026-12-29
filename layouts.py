"""Rewrites the casts of a declaration's handle to that of its modifiers, and of an expression's to that of what all
expressions have, to calls. Run it in a checkout, also in one that it has already changed."""
import re, subprocess

def argument(text, start):
    """The text from `start` to the `.h }` that ends the literal, and where the literal ends. None if it isn't just that."""
    depth, i = 0, start
    while i < len(text):
        c = text[i]
        if c in '({[': depth += 1
        elif c in ')}]':
            if depth == 0: break
            depth -= 1
        elif c == '\n': return None
        i += 1
    inner = text[start:i].rstrip()
    if inner.startswith('std.NonZeroU32(') and inner.endswith(')'): inner = inner[15:-1]
    return (inner[:-2], i + 1) if inner.endswith('.h') and re.fullmatch(r'[\w.]+(\([^{}]*\)[\w.()]*)?', inner[:-2]) else None

METHOD = {'ModifiersPtr': 'modifiers()', 'ExprBasePtr': 'base()', 'CalleePtr': 'callee()'}
PRIMARY = re.compile(r'(?:syntax\.)?ModifiersPtr \{ h: (?:std\.NonZeroU32\()?(\w+)\.part \{ it => rt\.place\(mut it\.ctor_mods\) \}\)? \}')
count = 0
for path in subprocess.run(['git', 'ls-files', 'compiler/*.blood'], capture_output=True, text=True, check=True).stdout.split():
    if path in ('compiler/syntax/types.blood', 'compiler/syntax/expression.blood', 'compiler/syntax/modifiers.blood'): continue
    old = text = open(path, encoding='utf-8').read()
    text = PRIMARY.sub(r'\1.constructor_modifiers()', text)
    at = 0
    while m := re.compile(r'(?:syntax\.|check\.)?(ModifiersPtr|ExprBasePtr|CalleePtr) \{ h: ').search(text, at):
        found = argument(text, m.end())
        if not found or found[0].startswith('rt.Ptr.new('): at = m.end(); continue
        text = text[:m.start()] + found[0] + '.' + METHOD[m[1]] + text[found[1]:]
        at = m.start()
    text = text.replace('.as_callee()', '.callee()')
    # The parentheses around a literal are of no use around a call.
    text = re.sub(r'(?<![\w)\]>])\(([\w.()]+\.(?:modifiers|base|callee|constructor_modifiers)\(\))\)(?=\.)', r'\1', text)
    if path.startswith('compiler/codegen/'):
        text = re.sub(r'(?<![\w.])(?<!fn )modifiers_of\((\w+)\)', r'\1.modifiers()', text)
        text = re.sub(r'(?<![\w.])(?<!fn )constructor_modifiers\((\w+)\)', r'\1.constructor_modifiers()', text)
    if text != old: open(path, 'w', encoding='utf-8').write(text); count += 1
print(count, 'files changed')
