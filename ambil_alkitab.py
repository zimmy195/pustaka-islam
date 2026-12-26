import io,re,zipfile,unicodedata,urllib.request
from ambil_data import save,OUT
def usfm(ident):
    req=urllib.request.Request('https://ebible.org/Scriptures/%s_usfm.zip'%ident,headers={'User-Agent':'Mozilla/5.0'})
    z=zipfile.ZipFile(io.BytesIO(urllib.request.urlopen(req,timeout=120).read()))
    books={}
    for f in sorted(z.namelist()):
        if not f.endswith('.usfm'): continue
        s=z.read(f).decode('utf-8-sig')
        code=re.search(r'\\id (\w{3})',s).group(1)
        h=re.search(r'\\h (.+)',s)
        s=re.sub(r'\\(f|x|fe)\s.*?\\\1\*','',s,flags=re.S)
        s=re.sub(r'\|[^\\]*(?=\\\+?\w+\*)','',s)
        s=re.sub(r'(?m)^\\(id|ide|h|toc\d|mt\d?|ms\d?|mr|s\d?|sr|r|rem|cl|sp|is\d?|ip|io\d?|iot)\b.*$','',s)
        v={};c=key=None
        for tok in re.split(r'(\\c \d+|\\v \d+(?:-\d+)?)',s):
            if tok.startswith('\\c '): c=tok[3:];key=None;continue
            if tok.startswith('\\v '): key=c+':'+tok[3:];v[key]='';continue
            if key: v[key]=' '.join((v[key]+' '+re.sub(r'\\\+?[a-z]+\d?',' ',re.sub(r'\\\+?[a-z]+\d?\*','',tok))).split())
        if v: books[code]=(h.group(1).strip() if h else code,v)
    return books
G=dict(zip('αβγδεζηθικλμνξοπρσςτυφχψω',['a','b','g','d','e','z','ē','th','i','k','l','m','n','x','o','p','r','s','s','t','u','ph','ch','ps','ō']))
C=dict(zip('אבגדהוזחטיכךלמםנןסעפףצץקרשת',["'",'v','g','d','h','v','z','ch','t','y','kh','kh','l','m','m','n','n','s',"'",'f','f','ts','ts','q','r','sh','t']))
V={0x5B0:'e',0x5B1:'e',0x5B2:'a',0x5B3:'o',0x5B4:'i',0x5B5:'e',0x5B6:'e',0x5B7:'a',0x5B8:'a',0x5B9:'o',0x5BA:'o',0x5BB:'u',0x5C7:'o'}
def latin(t):
    out=[]
    for w in t.replace('\u05be','- ').split():
        d=unicodedata.normalize('NFD',w.lower());r=''
        if 'יהוה' in ''.join(x for x in d if x in C): out.append('YHWH');continue
        for i,x in enumerate(d):
            nxt=d[i+1:i+4]
            if x in G: r+=G[x]
            elif x=='\u0314': r='h'+r
            elif x in C:
                c=C[x]
                if '\u05bc' in nxt and x in 'בכפ': c={'ב':'b','כ':'k','פ':'p'}[x]
                if x=='ש' and '\u05c2' in nxt: c='s'
                if x=='ו' and '\u05b9' in nxt: c=''
                if x=='ו' and nxt[:1]=='\u05bc': c='u'
                r+=c
            elif ord(x) in V: r+=V[ord(x)]
            elif x=='-': r+=x
        out.append(r)
    return ' '.join(out)
def main():
    ind=usfm('indayt');asli=usfm('hboWLC');asli.update(usfm('grctr'))
    daftar=[]
    for code,(nama,v) in ind.items():
        if code not in asli: continue
        o=asli[code][1]
        save('b_'+code,'B.'+code if not code[0].isdigit() else 'B["%s"]'%code,[[k,o.get(k,''),latin(o.get(k,'')),t] for k,t in v.items()])
        daftar.append([code,nama])
    assert len(daftar)==66,'Alkitab tidak lengkap: %d'%len(daftar)
    save('alk','var L',daftar)
main()
