"""Document à signer avant de tailler une pierre confiée (page 1) et formulaire de
rétractation (page 2) : public/documents/accord-taille-gems-of-rod.pdf, joint à l'accusé
de réception des demandes de devis (functions/api/demande.js). Clause de casse, durée du
devis et acompte lus dans data/ : relancer après une modification.

  pip install reportlab fonttools brotli pypdf pillow && python3 tools/accord.py
"""
import json, tempfile
from pathlib import Path
from fontTools.ttLib import TTFont as Police
from fontTools.varLib.instancer import instantiateVariableFont
from PIL import Image
from reportlab.pdfgen import canvas
from reportlab.lib.pagesizes import A4
from reportlab.lib.colors import HexColor,Color
from reportlab.lib.styles import ParagraphStyle
from reportlab.platypus import Paragraph
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
SITE=str(Path(__file__).resolve().parent.parent)+'/'
D=tempfile.mkdtemp();F_OUT=SITE+'public/documents/accord-taille-gems-of-rod.pdf'
for n,w,N in(('r',330,'GeologicaTexte'),('b',600,'GeologicaGras')):
    t=Police(SITE+'public/fonts/geologica-latin.woff2')
    t=instantiateVariableFont(t,{a.axisTag:(w if a.axisTag=='wght' else a.defaultValue) for a in t['fvar'].axes});t.flavor=None
    for r in t['name'].names:
        if r.nameID in(1,3,4,6,16): t['name'].setName(N,r.nameID,r.platformID,r.platEncID,r.langID)
    t.save(f'{D}/{n}.ttf')
im=Image.open(SITE+'public/img/logo/logo.webp').convert('RGBA');im=im.crop(im.getbbox());im.thumbnail((420,420));im.save(D+'/logo.png')
M=json.load(open(SITE+'data/maison.json'));G=M['legal'];CL=json.load(open(SITE+'data/tarifs.json'))['clause_casse']
pdfmetrics.registerFont(TTFont('R',D+'/r.ttf'));pdfmetrics.registerFont(TTFont('B',D+'/b.ttf'))
pdfmetrics.registerFontFamily('R',normal='R',bold='B',italic='R',boldItalic='B')
W,H=A4;X=48;L=W-2*X
BX,OR,TX,MU=HexColor('#5a1028'),HexColor('#b08d4a'),HexColor('#231418'),HexColor('#6d5a60')
c=canvas.Canvas(F_OUT,pagesize=A4)
c.setTitle('Accord avant taille ou retaille d’une pierre confiée');c.setAuthor('Gems of Rod')
ty=lambda s:s.replace("'",'’')
def P(t,y,size=10.2,x=X,w=L,col=TX,lead=None):
    p=Paragraph(ty(t),ParagraphStyle('p',fontName='R',fontSize=size,leading=lead or size*1.42,textColor=col))
    _,h=p.wrap(w,900);p.drawOn(c,x,y-h);return y-h
def head(t,sub):
    c.drawImage(D+'/logo.png',X,H-88,width=62,height=50,preserveAspectRatio=True,anchor='w',mask='auto')
    c.setFillColor(BX);c.setFont('B',15.5);c.drawString(X+76,H-58,t)
    c.setFillColor(MU);c.setFont('R',8.6);c.drawString(X+76,H-73,sub)
    c.setStrokeColor(OR);c.setLineWidth(.8);c.line(X,H-98,W-X,H-98)
def h2(t,y):
    c.setFillColor(BX);c.setFont('B',12);c.drawString(X,y-10,t);return y-20
def field(n,label,x,y,w,tip=None,h=15):
    lw=pdfmetrics.stringWidth(label,'R',8.4)+5
    c.setFillColor(MU);c.setFont('R',8.4);c.drawString(x,y,label)
    c.setStrokeColor(HexColor('#cbbcc0'));c.setLineWidth(.6);c.line(x+lw,y-3,x+w,y-3)
    c.acroForm.textfield(name=n,tooltip=tip or label,x=x+lw,y=y-3,width=w-lw,height=h,borderWidth=0,fillColor=Color(1,1,1,0),textColor=TX,fontName='Helvetica',fontSize=9,forceBorder=False,maxlen=140)
def box(n,t,y,tip):
    c.setStrokeColor(BX);c.setLineWidth(1);c.rect(X+1.5,y-12.5,11,11)
    c.acroForm.checkbox(name=n,tooltip=tip,x=X+1,y=y-13,size=12,borderWidth=1,borderColor=BX,fillColor=HexColor('#ffffff'),textColor=BX,buttonStyle='check',checked=False)
    return P(t,y,x=X+22,w=L-22)-10
def foot(n):
    c.setFont('R',7.2);c.setFillColor(MU)
    c.drawString(X,30,ty(f"{G['raison_sociale']} · SIRET {G['siret']} · {G['mention_tva']}"));c.drawRightString(W-X,30,f'{n}/2')
half=(L-16)/2
head('Accord avant taille ou retaille','Pierre confiée par le client · à signer avant toute intervention')
y=H-114
y=P(f"<b>{G['raison_sociale']}</b><br/>{G['adresse']} · {G['telephone']} · {M['email']}",y,9.2,col=MU)-14
y=h2('Le client et sa pierre',y)-12
R2=X+half+16
field('nom','Nom et prénom',X,y,half);field('tel','Téléphone',R2,y,half);y-=24
field('email','Email',X,y,half);field('adresse','Adresse',R2,y,half);y-=24
field('pierre','Pierre',X,y,half);field('poids','Poids et dimensions',R2,y,half);y-=24
field('travail','Travail demandé',X,y,L);y-=24
field('devis','Devis n°',X,y,half,'Devis n° (rempli par Gems of Rod)');field('datedevis','Date et montant du devis',R2,y,half);y-=26
y=h2('1. Risque de casse',y)-3
y=P('« '+CL+' »',y)-7
y=box('casse',"<b>J'ai lu cette clause et j'accepte ce risque.</b> J'envoie la pierre seule, sans monture.",y,'J’accepte la clause de risque de casse')-10
y=h2('2. Délai de rétractation de 14 jours',y)-3
y=P("Je dispose de 14 jours à compter de la commande pour changer d'avis, sans donner de motif, par email ou avec le formulaire joint en page 2. <b>Je coche une seule case :</b>",y)-6
y=box('attendre',"<b>J'attends la fin des 14 jours.</b> Le travail commence ensuite.",y,'Commencer après les 14 jours')
y=box('commencer',"<b>Je demande expressément que le travail commence avant la fin des 14 jours.</b> Je reconnais perdre mon droit de rétractation une fois la prestation entièrement exécutée. Si je me rétracte en cours d'exécution, je paie la part déjà réalisée.",y,'Commencer avant la fin des 14 jours')-3
y=P(f"Les <b>conditions générales de vente</b> (article 9) sont sur gemsofrod.com/cgv. Le devis est valable {M['devis_validite_jours']} jours. L'acompte de {M['acompte_pourcent']} % versé à la commande vaut validation ferme.",y,8.4,col=MU)-14
hh=104
c.setStrokeColor(OR);c.setLineWidth(.7);c.rect(X,y-hh,L,hh)
c.setFillColor(BX);c.setFont('B',9);c.drawString(X+10,y-15,'Signature du client');
field('lieu','Fait à',X+10,y-34,half-30);field('date','Le',X+10,y-56,half-30)
c.setFillColor(MU);c.setFont('R',7.8);c.drawString(R2,y-15,ty("Précédée de « lu et approuvé »"))
y-=hh+12
y=P(f"À renvoyer signé à {M['email']} (photo ou scan accepté), ou à glisser dans le colis avec la pierre. Gardez-en une copie.",y,8.2,col=MU)
assert y>42
foot(1);c.showPage()
head('Formulaire de rétractation','À garder. À renvoyer uniquement si vous changez d’avis')
y=H-122
y=P("<i>Veuillez compléter et renvoyer le présent formulaire uniquement si vous souhaitez vous rétracter du contrat.</i>",y,9.6)-14
y=P(f"À l'attention de Gems of Rod, {G['raison_sociale'].split(',')[0]}, {G['adresse']}, {M['email']} :",y,9.6)-12
y=P("Je vous notifie par la présente ma rétractation du contrat pour la prestation de services ci-dessous :",y,9.6)-26
for n,l in [('r_presta','Prestation'),('r_date','Commandée le'),('r_nom','Nom du client'),('r_adr','Adresse du client'),('r_dt','Date')]:
    field(n,l,X,y,L);y-=27
P("Signature du client (uniquement si ce formulaire est envoyé sur papier) :",y+6,9)
foot(2);c.save()
# coches dessinées (aucune police de symboles) : même rendu dans tous les lecteurs
from pypdf import PdfReader,PdfWriter
from pypdf.generic import DictionaryObject,NameObject as N,StreamObject,ArrayObject,BooleanObject,FloatObject as F
f=F_OUT;w=PdfWriter();w.append(PdfReader(f));k=0
cadre=b'q 1 1 1 rg 0.353 0.063 0.157 RG 1 w 0.5 0.5 11 11 re B '
for p in w.pages:
    for a in p.get('/Annots',[]):
        a=a.get_object()
        if a.get('/FT')!='/Btn': continue
        def ap(b):
            s=StreamObject();s._data=b
            s.update({N('/Type'):N('/XObject'),N('/Subtype'):N('/Form'),N('/BBox'):ArrayObject(map(F,(0,0,12,12))),N('/Resources'):DictionaryObject()});return w._add_object(s)
        on=ap(cadre+b'1.6 w 1 J 1 j 2.8 6.2 m 5 3.6 l 9.3 9 l S Q');off=ap(cadre+b'Q')
        a[N('/AP')]=DictionaryObject({N(s):DictionaryObject({N('/Yes'):on,N('/Off'):off}) for s in('/N','/D')});k+=1
        a.pop('/MK',None)
assert k==3
af=w._root_object['/AcroForm'].get_object();af.pop('/NeedAppearances',None);af[N('/NeedAppearances')]=BooleanObject(False)
z=w._add_object(DictionaryObject({N('/Type'):N('/Font'),N('/Subtype'):N('/Type1'),N('/BaseFont'):N('/ZapfDingbats')}))
dr=af.setdefault(N('/DR'),DictionaryObject()).get_object();fo=dr.setdefault(N('/Font'),DictionaryObject()).get_object();fo[N('/ZaDb')]=z
w.write(f)
