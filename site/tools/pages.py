"""Pages fixes du site : commande, remerciement et pages légales.

Les informations légales viennent de data/maison.json (clé "legal"). Tant qu'une
information manque, la page l'affiche surlignée « à compléter » et le build le
signale : ne jamais inventer un SIRET, une adresse ou un médiateur.
"""
import html

e = lambda s: html.escape(str(s), quote=True)
MISSING = []


def val(m, key, label, sub="legal"):
    v = (m.get(sub, {}) if sub else m).get(key)
    if v in (None, ""):
        MISSING.append(label)
        return f'<mark class="todo">{e(label)} : à compléter</mark>'
    return e(v)


def mediation(m):
    """Mention fournie par CM2C (espace adhérent, 12/12/2026), reproduite telle quelle.
    Champs vides -> « à compléter »."""
    L = lambda k, l: val(m, k, l)
    g = m["legal"]
    saisine = g.get("mediateur_saisine") or g.get("mediateur_site")
    lien = (f'<a href="{e(saisine)}" target="_blank" rel="noopener">{e(saisine)}</a>'
            if saisine else L('mediateur_site', 'Site internet du médiateur'))
    tel = f"<br>Tél. : {e(g['mediateur_tel'])}" if g.get("mediateur_tel") else ""
    mail = (f'<br>Mail : <a href="mailto:{e(g["mediateur_mail"])}">{e(g["mediateur_mail"])}</a>'
            if g.get("mediateur_mail") else "")
    return (f"<p>Conformément aux dispositions du Code de la consommation concernant « le processus de médiation "
            f"des litiges de la consommation », après nous avoir sollicités et à défaut de réponse vous satisfaisant, "
            f"vous avez la possibilité de recourir gratuitement à une procédure de médiation de la consommation "
            f"auprès de :</p>\n<p><strong>{L('mediateur_nom', 'Nom du médiateur de la consommation')}</strong><br>"
            f"{L('mediateur_adresse', 'Adresse du médiateur')}{tel}<br>Site internet : {lien}{mail}</p>")


def prix_livraison(m):
    z = m.get("livraison", {}).get("FR", {})
    if not isinstance(z.get("prix"), (int, float)):
        MISSING.append("Frais de port France")
        return '<mark class="todo">frais de port : à compléter</mark>'
    return "offerte" if z["prix"] == 0 else f'{z["prix"]:.2f}'.replace(".", ",") + " €"


def legal_wrap(title, updated, inner):
    return f"""
<section class="band" style="padding-top:clamp(28px,4vw,56px)">
 <div class="wrap legal-page">
  <h1>{title}</h1>
  <p class="lead" style="margin-top:10px">Dernière mise à jour : {updated}</p>
  {inner}
 </div>
</section>"""


def mentions(m, updated):
    L = lambda k, l: val(m, k, l)
    return legal_wrap("Mentions légales", updated, f"""
<h2>Éditeur du site</h2>
<p>Le site gemsofrod.com est édité par {L('raison_sociale', 'Nom ou raison sociale')}, {L('forme_juridique', 'Forme juridique (ex. entreprise individuelle, micro-entreprise)')}.</p>
<p>SIRET : {L('siret', 'Numéro SIRET')}<br>Adresse : {L('adresse', 'Adresse du siège')}<br>
Email : <a href="mailto:{e(m.get('email', ''))}">{e(m.get('email', ''))}</a>{('<br>Téléphone : ' + e(m['legal']['telephone'])) if m['legal'].get('telephone') else ''}<br>
TVA : {L('mention_tva', 'Numéro de TVA intracommunautaire ou mention « TVA non applicable, art. 293 B du CGI »')}</p>
<p>Directeur de la publication : {L('directeur_publication', 'Directeur de la publication')}.</p>
<h2>Hébergement</h2>
<p>{L('hebergeur', 'Hébergeur')}.</p>
<h2>Propriété intellectuelle</h2>
<p>Les textes, photographies, le logo et la marque Gems of Rod sont la propriété de leur éditeur. Toute reproduction, même partielle, sans autorisation écrite est interdite.</p>
<p>Polices de caractères Cormorant Garamond et Jost, sous licence SIL Open Font License 1.1, servies depuis ce site.</p>
<h2>Médiation de la consommation</h2>
{mediation(m)}
<h2>Contact</h2>
<p>Pour toute question : <a href="mailto:{e(m.get('email', ''))}">{e(m.get('email', ''))}</a>.</p>""")


def cgv(m, updated):
    L = lambda k, l: val(m, k, l)
    retour = ("Les frais de retour sont à la charge du client." if m.get("retour_frais") == "client"
              else "Les frais de retour sont pris en charge par Gems of Rod.")
    exp = m.get("expedition_sous_jours_ouvres")
    exp_txt = (f"La commande est expédiée sous {exp} jours ouvrés après réception du paiement."
               if exp else val(m, "expedition_sous_jours_ouvres", "Délai d'expédition après paiement", sub=None))
    return legal_wrap("Conditions générales de vente", updated, f"""
<p>Les présentes conditions générales de vente (CGV) s'appliquent à toute commande passée sur le site gemsofrod.com auprès de {L('raison_sociale', 'Nom ou raison sociale')}, SIRET {L('siret', 'Numéro SIRET')}, {L('adresse', 'Adresse du siège')} (ci-après « Gems of Rod »), par un client consommateur. Elles sont acceptées par le client au moment de la commande.</p>

<h2>Article 1 – Produits</h2>
<p>Gems of Rod vend des pierres précieuses et des pierres fines naturelles, des pierres de synthèse clairement désignées comme telles, des bijoux et du matériel de gemmologie. Chaque fiche indique les caractéristiques essentielles de la pièce : espèce, poids, taille, dimensions, traitement et, lorsqu'elle peut être établie, l'origine.</p>
<p>Les pierres sont des pièces uniques. Les photographies sont prises au plus près de la réalité ; la perception de la couleur peut toutefois varier légèrement selon l'écran et l'éclairage. Une fiche d'identification est disponible sur demande.</p>

<h2>Article 2 – Prix</h2>
<p>Les prix sont indiqués en euros et constituent le prix final de la pièce, hors frais de livraison. {L('mention_tva', 'Numéro de TVA intracommunautaire ou mention « TVA non applicable, art. 293 B du CGI »')}. Les frais de livraison sont indiqués avant le paiement et s'ajoutent au prix des articles. Le prix applicable est celui affiché au moment de la validation de la commande.</p>

<h2>Article 3 – Commande</h2>
<p>Le client ajoute les pièces choisies à son panier, renseigne ses coordonnées et son adresse de livraison, prend connaissance des présentes CGV et les accepte, puis procède au paiement. La commande est ferme dès l'acceptation du paiement. Un email de confirmation récapitulant la commande est alors adressé au client.</p>
<p>Les pierres étant des pièces uniques, une pièce payée simultanément par deux clients est attribuée au premier paiement accepté ; le second client est intégralement remboursé.</p>

<h2>Article 4 – Paiement</h2>
<p>Le paiement s'effectue par carte bancaire sur la page de paiement sécurisée de SumUp. Gems of Rod n'a jamais accès aux données de la carte du client.</p>

<h2>Article 5 – Livraison</h2>
<p>Les commandes sont livrées en France métropolitaine par Colissimo, en envoi suivi et assuré. Frais de livraison : {prix_livraison(m)}. {exp_txt} L'acheminement prend ensuite 1 à 3 jours ouvrés. Le numéro de suivi est communiqué au client lors de l'expédition.</p>
<p>Le risque de perte ou d'endommagement est transféré au client lorsque celui-ci, ou un tiers qu'il a désigné, prend physiquement possession du colis. Le client est invité à vérifier l'état du colis à la réception et à signaler toute anomalie au transporteur et à Gems of Rod dans les meilleurs délais.</p>

<h2>Article 6 – Droit de rétractation</h2>
<p>Conformément aux articles L221-18 et suivants du Code de la consommation, le client dispose d'un délai de quatorze jours à compter de la réception de sa commande pour exercer son droit de rétractation, sans avoir à justifier de motif. Il en informe Gems of Rod par une déclaration dénuée d'ambiguïté, par exemple par email à <a href="mailto:{e(m.get('email', ''))}">{e(m.get('email', ''))}</a>, puis renvoie la pièce dans les quatorze jours suivant cette déclaration, dans son état d'origine et avec ses documents. {retour} Un envoi suivi et assuré est vivement recommandé.</p>
<p>Gems of Rod rembourse la totalité des sommes versées, frais de livraison initiaux compris (sur la base du mode de livraison standard), au plus tard quatorze jours après avoir été informé de la rétractation. Ce remboursement peut être différé jusqu'à la réception de la pièce retournée. Il est effectué par le même moyen de paiement que celui utilisé pour la commande.</p>
<p>Conformément à l'article L221-28 du Code de la consommation, le droit de rétractation ne s'applique pas aux biens confectionnés selon les spécifications du client ou nettement personnalisés, notamment les bijoux créés sur mesure et les pierres vendues par Gems of Rod et taillées à la demande. La taille ou la retaille d'une pierre confiée par le client relève de l'article 9.</p>

<h2>Article 7 – Garanties légales</h2>
<p>Le client bénéficie de la garantie légale de conformité (articles L217-3 et suivants du Code de la consommation) pendant deux ans à compter de la délivrance du bien, et de la garantie des vices cachés (articles 1641 et suivants du Code civil) pendant deux ans à compter de la découverte du vice. Au titre de la garantie de conformité, le client peut obtenir la réparation ou le remplacement du bien, ou à défaut une réduction du prix ou la résolution de la vente ; il n'a pas à prouver l'existence du défaut de conformité apparu dans les deux ans suivant la délivrance.</p>

<h2>Article 8 – Sur-mesure</h2>
<p>Les créations sur mesure font l'objet d'un devis valable {e(m.get('devis_validite_jours', ''))} jours. Un acompte de {e(m.get('acompte_pourcent', ''))} % est demandé à la commande ; son versement vaut validation ferme de la commande.</p>

<h2>Article 9 – Taille et retaille de pierres confiées par le client</h2>
<p>Les présentes conditions s'appliquent aussi aux prestations commandées sur devis. Le devis est valable {e(m.get('devis_validite_jours', ''))} jours. Un acompte de {e(m.get('acompte_pourcent', ''))} % est demandé à la commande ; son versement vaut validation ferme.</p>
<p>Le client envoie la pierre seule, sans monture, et signe la clause de risque de casse avant toute intervention.</p>
<p>Il dispose d'un délai de rétractation de 14 jours à compter de la commande. S'il demande expressément que la prestation commence avant la fin de ce délai, il reconnaît perdre ce droit une fois la prestation entièrement exécutée. S'il se rétracte en cours d'exécution, il paie la part déjà réalisée.</p>

<h2>Article 10 – Données personnelles</h2>
<p>Les données nécessaires au traitement des commandes sont traitées conformément à la <a href="confidentialite.html">politique de confidentialité</a>.</p>

<h2 id="mediation">Article 11 – Réclamations et médiation</h2>
<p>Toute réclamation peut être adressée à <a href="mailto:{e(m.get('email', ''))}">{e(m.get('email', ''))}</a>.</p>
{mediation(m)}
<p>Le médiateur ne peut être saisi qu'après une réclamation écrite adressée au préalable à Gems of Rod, et dans un délai d'un an à compter de cette réclamation.</p>

<h2>Article 12 – Droit applicable</h2>
<p>Les présentes CGV sont soumises au droit français. En cas de litige, le client consommateur peut saisir la juridiction de son lieu de domicile ou du lieu de livraison.</p>""")


def livraison(m, updated):
    """Livraison et retours : doit rester identique aux réglages déclarés dans Google Merchant Center
    (10/12/2026 : France, Colissimo, préparation 1-2 j ouvrés, transport 1-3 j, retours 14 j, neufs/état d'origine,
    par courrier, renvoi à la charge du client, sans frais de remise en stock, remboursement sous 14 j, pas d'échange)."""
    client = m.get("retour_frais") == "client"
    retour = "à la charge du client" if client else "pris en charge par Gems of Rod"
    mail = f'<a href="mailto:{e(m.get("email", ""))}">{e(m.get("email", ""))}</a>'
    exp = e(m.get("expedition_sous_jours_ouvres", "1 à 2"))
    rows = [("Destination", "France métropolitaine"), ("Transporteur", "Colissimo, envoi suivi et assuré"),
            ("Frais de livraison", prix_livraison(m)), ("Préparation", f"{exp} jours ouvrés après le paiement"),
            ("Acheminement", "1 à 3 jours ouvrés"), ("Expéditions", "du lundi au vendredi"),
            ("Délai de retour", "14 jours à compter de la réception"), ("État accepté", "pièce neuve, dans son état d'origine, avec ses documents"),
            ("Mode de retour", "par envoi postal suivi et assuré"), ("Frais de renvoi", retour),
            ("Frais de remise en stock", "aucun"), ("Remboursement", "sous 14 jours, par le moyen de paiement utilisé"),
            ("Échange", "non proposé : la pièce est remboursée")]
    table = "".join(f"<tr><th>{k}</th><td>{v}</td></tr>" for k, v in rows)
    return legal_wrap("Livraison et retours", updated, f"""
<table class="specs"><caption>En bref</caption><tbody>{table}</tbody></table>
<h2>Livraison</h2>
<p>Toutes les commandes partent par Colissimo, en envoi suivi et assuré, dans un emballage discret. Livraison en France métropolitaine : {prix_livraison(m)}. Chaque commande est préparée sous {exp} jours ouvrés après le paiement, puis acheminée en 1 à 3 jours ouvrés. Les expéditions ont lieu du lundi au vendredi.</p>
<p>Pour une livraison hors de France métropolitaine, écrivez-nous avant de commander : {mail}.</p>
<h2>Retours</h2>
<p>Vous disposez de quatorze jours à compter de la réception pour changer d'avis, que la pièce présente un défaut ou non. Prévenez-nous par email à {mail}, puis renvoyez la pièce par la poste, neuve et dans son état d'origine, avec ses documents, en envoi suivi et assuré. Les frais de renvoi sont {retour} ; aucun frais de remise en stock n'est retenu.</p>
<h2>Remboursement</h2>
<p>Le remboursement couvre le prix de la pièce et les frais de livraison initiaux (sur la base du mode de livraison standard). Il intervient au plus tard quatorze jours après votre demande, par le moyen de paiement utilisé lors de la commande, et peut attendre la réception de la pièce retournée.</p>
<h2>Échanges</h2>
<p>Nos pierres étant le plus souvent des pièces uniques, nous ne proposons pas d'échange : la pièce retournée est remboursée, et vous restez libre de passer une nouvelle commande.</p>
<h2>Exceptions</h2>
<p>Les bijoux créés sur mesure et les pierres vendues par Gems of Rod et taillées à la demande ne peuvent pas être retournés, sauf défaut de conformité. La taille ou la retaille d'une pierre que vous nous confiez suit l'article 9 des <a href="cgv.html">conditions générales de vente</a>.</p>""")


def confidentialite(m, updated):
    return legal_wrap("Politique de confidentialité", updated, f"""
<p>Le responsable du traitement est {val(m, 'raison_sociale', 'Nom ou raison sociale')}, joignable à <a href="mailto:{e(m.get('email', ''))}">{e(m.get('email', ''))}</a>.</p>
<h2>Données collectées et pourquoi</h2>
<ul>
<li><b>Commandes</b> : nom, prénom, email, téléphone, adresse de livraison et contenu de la commande, pour préparer, expédier et facturer la commande (exécution du contrat), puis conservés pour les obligations comptables (dix ans pour les pièces comptables).</li>
<li><b>Paiement</b> : traité directement par SumUp sur sa page sécurisée. Gems of Rod ne voit ni ne conserve les données de carte bancaire.</li>
<li><b>Demande de devis</b> : nom, email, téléphone si vous l'indiquez et description de votre pierre, pour répondre à votre demande et préparer le devis. La copie gardée sur le site est effacée au bout de 90 jours.</li>
<li><b>Lettre d'information</b> : votre adresse email, uniquement si vous cochez la case d'accord, pour vous écrire au sujet des nouvelles pierres. Vous pouvez vous désinscrire à tout moment par le lien présent dans chaque lettre, en répondant à un message ou en nous écrivant.</li>
<li id="compte"><b>Compte client</b> (facultatif) : votre email, votre mot de passe sous forme d'empreinte chiffrée (nous ne connaissons jamais votre mot de passe), votre prénom et, si vous l'enregistrez, votre adresse de livraison, pour vous permettre de retrouver vos commandes et de commander plus vite. Ces données sont gardées tant que le compte existe ; vous pouvez le supprimer à tout moment depuis la page « Mon compte », les commandes passées restant conservées pour les obligations comptables.</li>
<li><b>Emails envoyés</b> : nos réponses et vos échanges avec nous, le temps de traiter votre demande.</li>
</ul>
<h2>Qui reçoit ces données</h2>
<p>Uniquement les prestataires nécessaires : SumUp (paiement), Cloudflare (hébergement du site, stockage des commandes et mesure d'audience), Brevo (envoi de la lettre d'information, des emails du compte client et des demandes de devis), Resend (envoi des emails de confirmation) et La Poste – Colissimo (livraison). Vos données ne sont jamais vendues ni louées.</p>
<h2 id="cookies">Cookies et mesure d'audience</h2>
<p>Le site ne dépose aucun cookie publicitaire ni de mesure d'audience. Un seul cookie peut être créé : le cookie de connexion « gor_s », uniquement si vous vous connectez à votre compte client. Strictement nécessaire à ce service que vous demandez, il ne sert qu'à vous garder connecté (30 jours au plus, effacé à la déconnexion) et n'exige donc pas de consentement. Votre panier est simplement gardé dans votre navigateur (stockage local), ce qui ne nécessite pas de consentement. Les polices de caractères sont servies depuis le site lui-même, sans appel à un service tiers.</p>
<p>Pour connaître la fréquentation du site, nous utilisons Cloudflare Web Analytics, une mesure d'audience sans cookie : rien n'est enregistré sur votre appareil, vous n'êtes pas suivi d'un site à l'autre, et nous ne voyons que des statistiques globales (pages consultées, pays, type d'appareil).</p>
<h2>Vos droits</h2>
<p>Vous pouvez accéder à vos données, les faire rectifier ou effacer, vous opposer à leur traitement, en demander la limitation ou la portabilité, en écrivant à <a href="mailto:{e(m.get('email', ''))}">{e(m.get('email', ''))}</a>. Vous pouvez aussi adresser une réclamation à la CNIL (cnil.fr).</p>""")


def commande(m):
    pays = "".join(f'<option value="{e(k)}">{e(z["nom"])}</option>' for k, z in m.get("livraison", {}).items())
    return f"""
<section class="band" style="padding-top:clamp(28px,4vw,56px)">
 <div class="wrap">
  <h1>Votre commande</h1>
  <div class="checkout">
   <form id="orderForm" class="form" novalidate><div class="hp" aria-hidden="true"><input id="f-hp" name="gor_verif" type="text" tabindex="-1" autocomplete="off"></div>
    <h2>Livraison</h2>
    <div class="fields">
     <label>Prénom<input id="f-prenom" name="prenom" autocomplete="given-name" required></label>
     <label>Nom<input id="f-nom" name="nom" autocomplete="family-name" required></label>
     <label>Email<input id="f-email" name="email" type="email" autocomplete="email" required></label>
     <label>Téléphone <small>(pour le transporteur)</small><input id="f-telephone" name="telephone" type="tel" autocomplete="tel"></label>
     <label class="full">Adresse<input id="f-adresse" name="adresse" autocomplete="address-line1" required></label>
     <label class="full">Complément <small>(bâtiment, étage…)</small><input id="f-complement" name="complement" autocomplete="address-line2"></label>
     <label>Code postal<input id="f-code_postal" name="code_postal" autocomplete="postal-code" inputmode="numeric" required></label>
     <label>Ville<input id="f-ville" name="ville" autocomplete="address-level2" required></label>
     <label class="full">Pays<select id="f-pays" name="pays">{pays}</select></label>
     <label class="full">Un message pour l'atelier <small>(facultatif)</small><textarea id="f-message" name="message" rows="3"></textarea></label>
    </div>
    <label class="check"><input type="checkbox" id="f-cgv"> <span>J'ai lu et j'accepte les <a href="cgv.html">conditions générales de vente</a>.</span></label>
    <p style="margin-top:8px;color:var(--mute);font-size:12.5px;line-height:1.55">En cas de litige, après nous avoir sollicités et à défaut de réponse vous satisfaisant, vous pouvez recourir gratuitement à la médiation de la consommation auprès de {e(m['legal'].get('mediateur_nom', ''))}, {e(m['legal'].get('mediateur_adresse', ''))} (<a href="{e(m['legal'].get('mediateur_saisine', ''))}" target="_blank" rel="noopener">déclarer un litige</a>, {e(m['legal'].get('mediateur_mail', ''))}). Voir <a href="cgv.html#mediation">l'article 11 des CGV</a>.</p>
    <button class="btn solid wide" type="submit" id="orderPay">Payer par carte</button>
    <p class="msg" id="orderMsg" aria-live="polite"></p>
    <p class="small">Vous serez dirigé vers la page de paiement sécurisée de SumUp. Gems of Rod ne voit jamais les données de votre carte.</p>
   </form>
   <div class="acask" id="acAsk" role="dialog" aria-modal="true" aria-labelledby="acAskT" hidden><div class="acask-box">
    <button class="icon-btn acask-x" id="acAskX" type="button" aria-label="Fermer">×</button>
    <h2 id="acAskT">Créez votre compte avant de commander</h2>
    <p class="small">Retrouvez vos commandes et votre adresse de livraison à chaque visite. C'est facultatif : vous pouvez aussi commander sans compte.</p>
    <form class="form" id="acAskSign" novalidate><div class="hp" aria-hidden="true"><input id="acAskHp" type="text" tabindex="-1" autocomplete="off"></div>
     <div class="fields">
      <label class="full">Prénom <small>(facultatif)</small><input id="acAskPrenom" autocomplete="given-name" maxlength="60"></label>
      <label class="full">Email<input id="acAskEmail" type="email" autocomplete="email" required></label>
      <label class="full">Mot de passe <small>(10 caractères au moins)</small><input id="acAskPw" type="password" autocomplete="new-password" minlength="10" maxlength="200" required></label>
     </div>
     <button class="btn solid wide" type="submit">Créer mon compte et continuer</button>
    </form>
    <form class="form" id="acAskLog" novalidate hidden>
     <div class="fields">
      <label class="full">Email<input id="acAskLEmail" type="email" autocomplete="email" required></label>
      <label class="full">Mot de passe<input id="acAskLPw" type="password" autocomplete="current-password" maxlength="200" required></label>
     </div>
     <button class="btn solid wide" type="submit">Se connecter et continuer</button>
    </form>
    <p class="msg" id="acAskMsg" aria-live="polite"></p>
    <p class="ac-links"><button type="button" class="ac-link" id="acAskSwap">J'ai déjà un compte</button><button type="button" class="ac-link" id="acAskSkip">Continuer sans compte</button></p>
   </div></div>
   <aside class="summary" aria-label="Récapitulatif">
    <h2>Récapitulatif</h2>
    <div id="sumList"></div>
    <div class="sumrow"><span>Livraison</span><span id="sumShip"></span></div>
    <div class="sumrow total"><span>Total</span><b id="sumTotal"></b></div>
    <ul class="assur" style="margin-top:18px">{"".join(f"<li>{e(t)}</li>" for t in m["conditions"])}</ul>
   </aside>
  </div>
 </div>
</section>"""


def merci():
    return """
<section class="band" style="padding-top:clamp(40px,6vw,88px)">
 <div class="wrap" style="max-width:760px">
  <div id="thanks" class="thanks">
   <h1>Merci</h1>
   <p class="lead" id="thanksMsg">Nous vérifions votre paiement…</p>
   <div id="thanksList"></div>
   <div class="ctas"><a class="btn" href="boutique.html">Retour à la boutique <span class="arrow">→</span></a></div>
  </div>
 </div>
</section>"""


def compte(m):
    """Espace client : connexion, ouverture de compte, mot de passe oublié, commandes et
    adresse de livraison (src/compte.js, /api/compte). Un compte reste facultatif pour commander."""
    pays = '<option value="">—</option>' + "".join(f'<option value="{e(k)}">{e(z["nom"])}</option>' for k, z in m.get("livraison", {}).items())
    pw = lambda i, auto, lab="Mot de passe": f'<label class="full">{lab}<input id="{i}" type="password" autocomplete="{auto}" minlength="10" maxlength="200" required></label>'
    return f"""
<section class="band acct" style="padding-top:clamp(28px,4vw,56px)">
 <div class="wrap" style="max-width:760px">
  <h1>Mon compte</h1>
  <p class="lead" id="acLead">Retrouvez vos commandes et gardez votre adresse de livraison. Un compte reste facultatif : vous pouvez toujours commander sans en ouvrir.</p>
  <p class="msg" id="acMsg" aria-live="polite"></p>

  <form class="form ac-box" id="acLogin" novalidate hidden>
   <h2>Se connecter</h2>
   <div class="fields">
    <label class="full">Email<input id="acLoginEmail" type="email" autocomplete="email" required></label>
    {pw("acLoginPw", "current-password")}
   </div>
   <button class="btn solid wide" type="submit">Se connecter</button>
   <p class="ac-links"><button type="button" class="ac-link" data-go="acForgot">Mot de passe oublié ?</button><button type="button" class="ac-link" data-go="acSignup">Créer un compte</button></p>
  </form>

  <form class="form ac-box" id="acSignup" novalidate hidden><div class="hp" aria-hidden="true"><input id="acHp" type="text" tabindex="-1" autocomplete="off"></div>
   <h2>Créer un compte</h2>
   <div class="fields">
    <label class="full">Prénom <small>(facultatif)</small><input id="acSignPrenom" autocomplete="given-name" maxlength="60"></label>
    <label class="full">Email<input id="acSignEmail" type="email" autocomplete="email" required></label>
    {pw("acSignPw", "new-password")}
   </div>
   <p class="small">10 caractères au moins. Un email de confirmation vous sera envoyé : vos commandes s'affichent une fois votre adresse confirmée. Vos données sont traitées comme l'explique notre <a href="confidentialite.html#compte">politique de confidentialité</a>.</p>
   <button class="btn solid wide" type="submit">Créer mon compte</button>
   <p class="ac-links"><button type="button" class="ac-link" data-go="acLogin">J'ai déjà un compte</button></p>
  </form>

  <form class="form ac-box" id="acForgot" novalidate hidden>
   <h2>Mot de passe oublié</h2>
   <p class="small">Indiquez l'adresse de votre compte : nous vous envoyons un lien pour choisir un nouveau mot de passe.</p>
   <div class="fields"><label class="full">Email<input id="acForgotEmail" type="email" autocomplete="email" required></label></div>
   <button class="btn solid wide" type="submit">Recevoir le lien</button>
   <p class="ac-links"><button type="button" class="ac-link" data-go="acLogin">Retour à la connexion</button></p>
  </form>

  <form class="form ac-box" id="acReset" novalidate hidden>
   <h2>Nouveau mot de passe</h2>
   <div class="fields">{pw("acResetPw", "new-password", "Nouveau mot de passe")}</div>
   <p class="small">10 caractères au moins.</p>
   <button class="btn solid wide" type="submit">Enregistrer</button>
  </form>

  <div class="ac-space" id="acSpace" hidden>
   <div class="ac-hello"><h2 id="acHello">Bienvenue</h2><span class="small" id="acWho"></span><button class="btn" type="button" id="acLogout">Se déconnecter</button></div>
   <h2>Mes commandes</h2>
   <div id="acOrders"></div>
   <form class="form" id="acProfile" novalidate>
    <h2>Mon adresse de livraison</h2>
    <p class="small">Elle remplit pour vous le formulaire de commande.</p>
    <div class="fields">
     <label>Prénom<input id="ap-prenom" autocomplete="given-name" maxlength="60"></label>
     <label>Nom<input id="ap-nom" autocomplete="family-name" maxlength="60"></label>
     <label class="full">Téléphone <small>(pour le transporteur)</small><input id="ap-telephone" type="tel" autocomplete="tel" maxlength="30"></label>
     <label class="full">Adresse<input id="ap-adresse" autocomplete="address-line1" maxlength="120"></label>
     <label class="full">Complément <small>(bâtiment, étage…)</small><input id="ap-complement" autocomplete="address-line2" maxlength="120"></label>
     <label>Code postal<input id="ap-code_postal" autocomplete="postal-code" inputmode="numeric" maxlength="12"></label>
     <label>Ville<input id="ap-ville" autocomplete="address-level2" maxlength="80"></label>
     <label class="full">Pays<select id="ap-pays">{pays}</select></label>
    </div>
    <button class="btn solid wide" type="submit">Enregistrer mon adresse</button>
   </form>
   <details class="ac-del">
    <summary>Supprimer mon compte</summary>
    <form class="form" id="acDelete" novalidate>
     <p class="small">Votre compte et votre adresse enregistrée sont effacés. Les commandes déjà passées restent conservées par la maison pour ses obligations comptables.</p>
     <div class="fields">{pw("acDelPw", "current-password", "Mot de passe, pour confirmer")}</div>
     <button class="btn wide" type="submit">Supprimer définitivement mon compte</button>
    </form>
   </details>
  </div>
 </div>
</section>
<script src="assets/compte.js?v=COMPTEVER"></script>"""
