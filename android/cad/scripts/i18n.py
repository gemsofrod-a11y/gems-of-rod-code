#!/usr/bin/env python3
"""Traductions de Studio CAO (12/12/2026).

Le texte français du code est la clé : tr("Taille de la pierre"), tr("{0} mm", d). Ce script rassemble toutes les
clés et contrôle les fichiers assets/i18n/<langue>.json :
  python3 scripts/i18n.py            rapport : clés manquantes ou en trop par langue
  python3 scripts/i18n.py --check    échoue s'il manque une traduction ou si un {n} est inventé (CI)
  python3 scripts/i18n.py --todo en  clés encore à traduire en anglais (JSON clé → "")
Sources des clés : appels tr("…") du code Kotlin, libellés de engine/catalog.json (pierres, tailles, motifs…) et
noms de pièces du moteur 3D (traduits par trName, morceau par morceau autour de « · », nombres en {n}).
"""
import glob, json, os, re, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LANGS = ['en', 'es', 'it', 'de', 'pt', 'ru', 'nl', 'zh']
LETTER = re.compile(r'[A-Za-zÀ-ÿ]')

def scan_code(s,i,stop):
    """Lit du code depuis i jusqu'au caractère stop (non inclus, au niveau 0) ; renvoie (parts, j). parts: liste de ('code',txt) / ('str',lit)"""
    parts=[]; buf=[]; depth=0; n=len(s)
    while i<n:
        c=s[i]
        if stop and c==stop and depth==0: break
        if c in '({[': depth+=1
        elif c in ')}]': depth-=1
        if s.startswith('//',i):
            j=s.find('\n',i); j=n if j<0 else j; buf.append(s[i:j]); i=j; continue
        if s.startswith('/*',i):
            j=s.find('*/',i+2)+2; buf.append(s[i:j]); i=j; continue
        if c=="'":
            m=re.match(r"'(\\u[0-9a-fA-F]{4}|\\.|[^'\\])'",s[i:])
            if m: buf.append(m.group(0)); i+=len(m.group(0)); continue
        if s.startswith('"""',i):
            j=s.find('"""',i+3)+3
            while j<n and s[j]=='"': j+=1
            buf.append(s[i:j]); i=j; continue
        if c=='"':
            if buf: parts.append(('code',''.join(buf))); buf=[]
            lit,i=scan_str(s,i); parts.append(('str',lit)); continue
        buf.append(c); i+=1
    if buf: parts.append(('code',''.join(buf)))
    return parts,i
def scan_str(s,i):
    """s[i]=='"' ; renvoie (lit,j) avec lit = liste de ('t',texte brut) / ('v',ident) / ('e',parts)"""
    i+=1; lit=[]; buf=[]
    while True:
        c=s[i]
        if c=='\\': buf.append(s[i:i+2]); i+=2; continue
        if c=='"': i+=1; break
        if c=='$' and i+1<len(s) and s[i+1]=='{':
            if buf: lit.append(('t',''.join(buf))); buf=[]
            parts,j=scan_code(s,i+2,'}'); lit.append(('e',parts)); i=j+1; continue
        if c=='$':
            m=re.match(r'\$([A-Za-z_][A-Za-z0-9_]*)',s[i:])
            if m:
                if buf: lit.append(('t',''.join(buf))); buf=[]
                lit.append(('v',m.group(1))); i+=len(m.group(0)); continue
        buf.append(c); i+=1
    if buf: lit.append(('t',''.join(buf)))
    return lit,i

def text_of(lit): return ''.join(v for k, v in lit if k == 't')
def unescape(s): return re.sub(r'\\(u[0-9a-fA-F]{4}|.)', lambda m: chr(int(m.group(1)[1:], 16)) if m.group(1)[0] == 'u' else {'n': '\n', 't': '\t', 'r': '\r'}.get(m.group(1), m.group(1)), s)

def kotlin_keys():
    keys = set()
    def walk(parts):
        for i, (k, v) in enumerate(parts):
            if k != 'str': continue
            pre = parts[i - 1][1] if i and parts[i - 1][0] == 'code' else ''
            if re.search(r'(?<![A-Za-z.])tr\(\s*$', pre): keys.add(unescape(text_of(v)))
            for kk, vv in v:
                if kk == 'e': walk(vv)
    for f in glob.glob(os.path.join(ROOT, 'src/*/java/**/*.kt'), recursive=True):
        walk(scan_code(open(f, encoding='utf-8').read(), 0, None)[0])
    return keys

def catalog_keys():
    keys = set()
    def walk(o, field=None):
        if isinstance(o, dict):
            for k, v in o.items(): walk(v, k)
        elif isinstance(o, list):
            for v in o: walk(v, field)
        elif isinstance(o, str) and field in ('label', 'name', 'group', 'family', 'groups') and LETTER.search(o): keys.add(o)
    walk(json.load(open(os.path.join(ROOT, 'src/main/assets/engine/catalog.json'), encoding='utf-8')))
    return keys

def generalize(s):
    """Nom de pièce du moteur → clés de trName : morceaux autour de « · », nombres et ${…} remplacés par {n}."""
    out = set()
    for part in s.split(' · '):
        n = [0]
        def ph(m): n[0] += 1; return '{%d}' % (n[0] - 1)
        k = re.sub(r'\$\{[^}]*\}|\d+(?:[.,]\d+)?', ph, part).strip()
        core = re.sub(r'\{\d+\}', '', k)
        if len(core.strip()) > 1 and LETTER.search(core) and (' ' in core.strip() or core[:1].isupper()) and not re.fullmatch(r'[a-z0-9_.:\-/%{} ]*', k):
            out.add(k)
    return out

def engine_keys():
    """Textes du moteur 3D montrés par l'app (noms de pièces au toucher, contrôles des liaisons, messages)."""
    keys = set()
    for f in glob.glob(os.path.join(ROOT, 'engine/src/*.js')):
        if f.endswith(('catalogue.js', 'thumbs.js')): continue
        s = re.sub(r'//[^\n]*', '', open(f, encoding='utf-8').read())
        for m in re.finditer(r"'((?:[^'\\\n]|\\.)*)'|`((?:[^`\\]|\\.)*)`", s):
            v = m.group(1) if m.group(1) is not None else m.group(2)
            if re.match(r'[A-ZÀ-ÜÉ]', v) and re.search(r'[a-zé]', v) and not re.search(r'[<>=;]|function|WEBGL|EvenOdd', v):
                keys |= generalize(v)
    return keys

def all_keys():
    return {'code': kotlin_keys(), 'catalogue': catalog_keys(), 'moteur': engine_keys()}

def placeholders(s): return set(re.findall(r'\{\d+\}', s))

def main():
    groups = all_keys(); keys = set().union(*groups.values())
    if '--todo' in sys.argv:
        lang = sys.argv[sys.argv.index('--todo') + 1]
        have = load(lang)
        print(json.dumps({k: '' for k in sorted(keys) if k not in have}, ensure_ascii=False, indent=1)); return
    bad = 0
    print(f"{len(keys)} clés ({', '.join(f'{k} {len(v)}' for k, v in groups.items())})")
    for lang in LANGS:
        have = load(lang)
        missing = [k for k in keys if not have.get(k)]
        extra = [k for k in have if k not in keys]
        wrong = [k for k in keys if have.get(k) and not placeholders(have[k]) <= placeholders(k)]
        print(f"{lang} : {len(keys) - len(missing)}/{len(keys)} traduites, {len(extra)} en trop, {len(wrong)} {{n}} inventés")
        for k in wrong[:5]: print('   {n} :', k, '→', have[k])
        bad += len(missing) + len(wrong)
    if '--check' in sys.argv and bad: sys.exit(1)

def load(lang):
    p = os.path.join(ROOT, f'src/main/assets/i18n/{lang}.json')
    return json.load(open(p, encoding='utf-8')) if os.path.exists(p) else {}

if __name__ == '__main__': main()
