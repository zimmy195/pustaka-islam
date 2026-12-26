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
if __name__=='__main__':
    tj=get('https://api.alquran.cloud/v1/quran/quran-tajweed')['data']['surahs']
    q=[]
    for n in range(1,115):
        s=get('https://equran.id/api/v2/surat/%d'%n)['data']
        t={x['ayat']:x['teks'] for x in get('https://equran.id/api/v2/tafsir/%d'%n)['data']['tafsir']}
        w=tj[n-1]['ayahs']
        assert len(s['ayat'])==len(w) and len(t)==len(w),'Surah %d tidak lengkap'%n
        q.append({'name':s['namaLatin'],'ar':s['nama'],'v':[[a['teksArab'],a['teksIndonesia'],t[a['nomorAyat']],b['text'],a['teksLatin']] for a,b in zip(s['ayat'],w)]})
    assert sum(len(s['v']) for s in q)==6236
    save('quran','var Q',q)
    base='https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/'
    for b in ['bukhari','muslim','abudawud','tirmidhi','nasai','ibnmajah','malik']:
        i=get(base+'ind-'+b+'.json')['hadiths']
        a={h['hadithnumber']:h['text'] for h in get(base+'ara-'+b+'.json')['hadiths']}
        assert i,b
        save(b,'H.'+b,[[h['hadithnumber'],a.get(h['hadithnumber'],''),h['text']] for h in i])
        print(b,len(i))
