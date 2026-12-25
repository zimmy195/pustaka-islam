import json,os,time,urllib.request
OUT='app/src/main/assets/data/'
os.makedirs(OUT,exist_ok=True)
def get(u):
    for n in range(4):
        try:
            req=urllib.request.Request(u,headers={'User-Agent':'Mozilla/5.0'})
            return json.load(urllib.request.urlopen(req,timeout=90))
        except Exception:
            if n==3: raise
            time.sleep(10)
def save(name,var,data):
    with open(OUT+name+'.js','w',encoding='utf-8') as f:
        f.write(var+'='+json.dumps(data,ensure_ascii=False)+';')
ar,idn,tf=[get('https://api.alquran.cloud/v1/quran/'+e)['data']['surahs'] for e in ('quran-uthmani','id.indonesian','id.jalalayn')]
q=[{'name':a['englishName'],'ar':a['name'],'v':[[x['text'],y['text'],z['text']] for x,y,z in zip(a['ayahs'],b['ayahs'],c['ayahs'])]} for a,b,c in zip(ar,idn,tf)]
assert len(q)==114 and sum(len(s['v']) for s in q)==6236,'Data Quran tidak lengkap'
save('quran','var Q',q)
base='https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/'
for b in ['bukhari','muslim','abudawud','tirmidhi','nasai','ibnmajah','malik']:
    i=get(base+'ind-'+b+'.json')['hadiths']
    a={h['hadithnumber']:h['text'] for h in get(base+'ara-'+b+'.json')['hadiths']}
    assert i,b
    save(b,'H.'+b,[[h['hadithnumber'],a.get(h['hadithnumber'],''),h['text']] for h in i])
    print(b,len(i))
