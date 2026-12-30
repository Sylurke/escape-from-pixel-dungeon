"""The game's own texts in more languages.

    languages.py dump <folder>        numbered English and Polish texts, in parts of 210
    languages.py build <folder> <xx>  builds custom_xx.properties from <folder>/<xx>-*.tsv (number, tab, text)
                                      and checks that placeholders and highlights survived
"""
import sys, re, glob, collections, subprocess
M = 'core/src/main/assets/messages/custom/custom'

def read(path):
    return open(path, encoding='utf-8').read().split('\n')

def entries(lines):
    return [l.split('=', 1) for l in lines if l and l[0] != '#' and '=' in l]

#upstream's texts that were rewritten for this game in English (tonics, printouts, flashlights...):
#upstream's other languages still have the old words, so they go into custom_xx too.
#Numbered after the game's own texts, names first
IMPORT = 'ca17673'
RENAMED = 2000
BASE = ['actors', 'items', 'journal', 'levels', 'misc', 'plants', 'ui', 'windows', 'scenes']

def renamed():
    own = dict(entries(read(M + '.properties')))
    found = []
    for f in BASE:
        path = 'core/src/main/assets/messages/%s/%s.properties' % (f, f)
        old = dict(entries(subprocess.run(['git', 'show', IMPORT + ':' + path], capture_output=True,
                                          encoding='utf-8', check=True).stdout.split('\n')))
        found += [(k, v) for k, v in entries(read(path)) if v != old.get(k) and k not in own]
    return sorted(found, key=lambda e: not e[0].endswith(('name', 'title')))

def marks(text):
    """what must be the same in every language"""
    found = collections.Counter(re.findall(r'%(?:\d+\$)?[-+0,]*\d*(?:\.\d+)?[sdfi%]', text))
    found['_'] = text.count('_') % 2
    return +found

if sys.argv[1] == 'dump':
    en, pl = entries(read(M + '.properties')), dict(entries(read(M + '_pl.properties')))
    for part in range(0, len(en), 210):
        with open('%s/part%d.txt' % (sys.argv[2], part // 210 + 1), 'w', encoding='utf-8') as f:
            for n, (key, value) in enumerate(en[part:part + 210], part + 1):
                f.write('%d\t%s\t%s\n' % (n, key, value))
    for n, (key, value) in enumerate(renamed(), RENAMED):
        part = (n - RENAMED) // 140 + 1
        with open('%s/ren%d.txt' % (sys.argv[2], part), 'a', encoding='utf-8') as f:
            f.write('%d\t%s\n' % (n, value))
else:
    folder, lang = sys.argv[2:4]
    done = {}
    for path in sorted(glob.glob('%s/%s-*.tsv' % (folder, lang))):
        for line in read(path):
            if line.strip():
                number, text = line.split('\t', 1)
                done[int(number)] = text
    out, n, wrong, left = [], 0, [], 0
    for line in read(M + '.properties'):
        if line and line[0] != '#' and '=' in line:
            n += 1
            key, value = line.split('=', 1)
            if n not in done:
                wrong.append('%d is missing: %s' % (n, key))
            elif marks(done[n]) != marks(value):
                wrong.append('%d marks differ: %s | %s | %s' % (n, key, value, done[n]))
            line = key + '=' + done.get(n, value)
        out.append(line)
    total = n + len(renamed())
    for n, (key, value) in enumerate(renamed(), RENAMED):
        if n not in done:
            #left out: the game then shows upstream's translation, with the old words
            left += 1
            continue
        if marks(done[n]) != marks(value):
            wrong.append('%d marks differ: %s | %s | %s' % (n, key, value, done[n]))
        out.append(key + '=' + done[n])
    for w in wrong[:40]:
        print(w)
    print(lang, total, 'texts,', len(wrong), 'problems,', left, 'rewritten texts not translated yet')
    if not wrong:
        open('%s_%s.properties' % (M, lang), 'w', encoding='utf-8').write('\n'.join(out))
