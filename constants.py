"""Turns the basic types that lay at fixed addresses (types.IntType, check.noWant and so on) into Blood constants.
Run it in the root of a checkout: python3 constants.py. A second run changes nothing."""
import re
import subprocess

TYPES = dict(AnyType='Any', BoolType='Bool', ByteType='Byte', CharType='Char', DoubleType='Double', FloatType='Float',
             IntType='Int', InvalidType='Invalid', LongType='Long', NothingType='Nothing', NullType='Null, N: true',
             RangeType='Range', ShortType='Short', StringType='String', UnitType='Unit')
MARKS = dict(cyclicParamType='D: true, B: true', declUnresolvedParam='D: true, F: true, Q: true',
             dynamicType='D: true, E: true', errorNotNull='D: true', noBound='', noWant='',
             placeholderType='D: true, F: true', uninferredType='Q: true')
NAME = r'\b(types\.(?:' + '|'.join(TYPES) + r')|check\.(?:' + '|'.join(MARKS) + r'))\b'
changed = 0


def edit(path, change):
    global changed
    old = open(path, encoding='utf-8').read()
    new = change(old)
    if new != old:
        open(path, 'w', encoding='utf-8').write(new)
        changed += 1


def uses(s):
    s = re.sub(NAME + r'\.get_\(\)', r'\1', s)
    s = s.replace('b.C == types.TypePtr.C(types.AnyType)', 'b.C.is_nil()')
    s = s.replace('types.TypePtr.K(types.StringType)', 'types.String')
    s = re.sub(r'(\bKnown: |\.set_Known\()' + NAME + r'(?=[ ,)])', r'\1types.TypePtr.new_(\2)', s)
    s = re.sub(r'(?m)^    check\.(?:noWant|noBound)\.set_\(types\.InvalidType\)\n', '', s)
    # Blood takes no method call on a constant of a package.
    return re.sub(NAME + r'\.([A-Z]\w+)\((\))?',
                  lambda m: f'types.Type.{m[2]}({m[1]}' + (')' if m[3] else ', '), s)


def constants(values, prefix):
    def change(s):
        for name, value in values.items():
            fields = f'{{ {prefix}{value} }}' if prefix or value else '{}'
            s = re.sub(rf'(?m)^pub const {name}: types\.TypePtr = .*$',
                       lambda m: f'pub const {name}: types.Type = types.Type {fields}', s)
        return s
    return change


def array_functions(s):
    if '        let t = element.get_()\n' not in s: return s
    return s.replace('        let t = element.get_()\n', '').replace('for (name, element) in [', 'for (name, t) in [')


def startup_data(s):
    """The words that held these types."""
    for name in ('BEFORE_CASES_3', 'BEFORE_CASES_7'):
        s = re.sub(rf'priv const {name}: \[u64; (?:62|3)\] = \[[^\]]*\]\n\n', '', s)
        s = re.sub(rf'    store_words\((?:2387192|2393032), {name}\)\n', '', s)
    m = re.search(r'priv const BEFORE_CASES: \[u64; 1331\] = \[([^\]]*)\]', s)
    if not m: return s
    words = re.findall(r'\d+', m[1])[:1286]
    while words[-1] == '0': words.pop()
    lines = ''.join('    ' + ', '.join(words[i:i + 8]) + ',\n' for i in range(0, len(words), 8))
    return s[:m.start()] + f'priv const BEFORE_CASES: [u64; {len(words)}] = [\n{lines}]' + s[m.end():]


for path in subprocess.run(['git', 'ls-files', '*.blood'], capture_output=True, text=True, check=True).stdout.split():
    if not path.endswith(('types/const.blood', 'check/const.blood')): edit(path, uses)
edit('compiler/types/const.blood', constants(TYPES, 'K: types.'))
edit('compiler/check/const.blood', constants(MARKS, ''))
edit('compiler/check/arrayfuns.blood', array_functions)
edit('compiler/gen/data.blood', startup_data)
print(changed, 'files changed')
