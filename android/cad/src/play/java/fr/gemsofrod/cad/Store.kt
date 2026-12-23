package fr.gemsofrod.cad

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/**
 * Version Play Store : Studio Pro par Google Play Billing.
 * Produits à créer dans la Play Console (mêmes identifiants) :
 *  - abonnement « studio_pro », forfaits de base « mensuel » (12,99 €) et « annuel » (99,99 €,
 *    offre d'essai gratuit de 7 jours sur l'annuel) ;
 *  - produit unique « studio_pro_a_vie » (249 €).
 * Les prix affichés viennent toujours de Google Play (devise et taxes de l'acheteur).
 * Chaque achat est confirmé (acknowledge) sinon Google le rembourse au bout de 3 jours ;
 * si la clé de licence est fournie à la compilation (PLAY_LICENSE_KEY), sa signature est vérifiée.
 */
object Store : PurchasesUpdatedListener {
    /** Période de test : tout est gratuit (BuildConfig.PRO_FREE), aucun écran d'achat ne s'affiche. */
    val PAID = !BuildConfig.PRO_FREE
    const val SUB = "studio_pro"
    const val LIFETIME = "studio_pro_a_vie"
    private const val PREF = "pro"

    private var client: BillingClient? = null
    private var appCtx: Context? = null
    /** Offre choisie → produit Google Play et jeton d'offre à passer au paiement. */
    private val tokens = mutableMapOf<String, Pair<ProductDetails, String?>>()

    fun start(ctx: Context) {
        if (!PAID) { Pro.active = true; return }
        if (client != null) return
        val app = ctx.applicationContext; appCtx = app
        Pro.active = prefs()?.getBoolean(PREF, false) ?: false   // dernier état connu, rafraîchi par Google Play
        client = BillingClient.newBuilder(app).setListener(this)
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .build()
        connect { queryOffers(); refresh(false) }
    }

    private fun prefs() = appCtx?.getSharedPreferences("studio-cao", Context.MODE_PRIVATE)

    private fun connect(then: () -> Unit) {
        val c = client ?: return
        if (c.isReady) { then(); return }
        c.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(r: BillingResult) {
                if (r.responseCode == BillingClient.BillingResponseCode.OK) then()
                else Pro.message = "Google Play n’est pas joignable pour le moment (${r.responseCode})."
            }
            override fun onBillingServiceDisconnected() {}   // reconnexion au prochain achat ou à la prochaine restauration
        })
    }

    private fun product(id: String, type: String) = QueryProductDetailsParams.Product.newBuilder().setProductId(id).setProductType(type).build()

    private fun queryOffers() {
        val c = client ?: return
        // une requête par type de produit (abonnement, produit unique)
        c.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(listOf(product(SUB, BillingClient.ProductType.SUBS))).build()) { r, res ->
            if (r.responseCode == BillingClient.BillingResponseCode.OK) res.productDetailsList.firstOrNull()?.let { subOffers(it) }
            publish()
        }
        c.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(listOf(product(LIFETIME, BillingClient.ProductType.INAPP))).build()) { r, res ->
            if (r.responseCode == BillingClient.BillingResponseCode.OK) res.productDetailsList.firstOrNull()?.let { pd ->
                pd.oneTimePurchaseOfferDetailsList?.firstOrNull()?.let { o -> synchronized(tokens) { tokens["a_vie"] = pd to o.offerToken }; lifetimePrice = o.formattedPrice }
            }
            publish()
        }
    }

    private val subPrices = mutableMapOf<String, Pair<String, String>>()   // forfait → prix, détail (essai)
    private var lifetimePrice: String? = null

    private fun subOffers(pd: ProductDetails) {
        val all = pd.subscriptionOfferDetails.orEmpty()
        for (plan in listOf("mensuel", "annuel")) {
            val ofPlan = all.filter { it.basePlanId == plan }
            // une offre d'essai (offerId non nul) n'est renvoyée que si l'utilisateur y a droit : elle passe en premier
            val o = ofPlan.firstOrNull { it.offerId != null } ?: ofPlan.firstOrNull() ?: continue
            val phases = o.pricingPhases.pricingPhaseList
            val recurring = phases.last()
            val trial = phases.firstOrNull { it.priceAmountMicros == 0L }
            val detail = buildString {
                if (trial != null) append("${period(trial.billingPeriod)} d’essai gratuit, puis ")
                append(if (plan == "mensuel") "renouvelé chaque mois" else "renouvelé chaque année")
                append(" · résiliable à tout moment")
            }
            synchronized(tokens) { tokens[plan] = pd to o.offerToken }
            subPrices[plan] = recurring.formattedPrice to detail
        }
    }

    /** « P7D » → « 7 jours », « P1W » → « 1 semaine », « P1M » → « 1 mois ». */
    private fun period(p: String): String {
        val n = p.drop(1).dropLast(1).toIntOrNull() ?: return p
        return when (p.last()) { 'D' -> "$n jour${if (n > 1) "s" else ""}"; 'W' -> if (n == 1) "1 semaine" else "$n semaines"; 'M' -> "$n mois"; 'Y' -> "$n an${if (n > 1) "s" else ""}"; else -> p }
    }

    private fun publish() {
        Pro.offers = buildList {
            subPrices["mensuel"]?.let { (p, d) -> add(ProOffer("mensuel", "Mensuel", "$p / mois", d)) }
            subPrices["annuel"]?.let { (p, d) -> add(ProOffer("annuel", "Annuel", "$p / an", d)) }
            lifetimePrice?.let { add(ProOffer("a_vie", "À vie", it, "Un seul paiement · toutes les mises à jour")) }
        }
    }

    fun buy(activity: Activity, offerId: String) {
        if (!PAID) return
        connect {
            val t = synchronized(tokens) { tokens[offerId] }
            if (t == null) { Pro.message = "Cette formule n’est pas encore disponible sur Google Play."; queryOffers(); return@connect }
            val (pd, token) = t
            val item = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(pd).apply { if (token != null) setOfferToken(token) }.build()
            activity.runOnUiThread {
                val r = client?.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(item)).build())
                if (r != null && r.responseCode != BillingClient.BillingResponseCode.OK) Pro.message = "Paiement impossible (${r.responseCode})."
            }
        }
    }

    override fun onPurchasesUpdated(r: BillingResult, purchases: MutableList<Purchase>?) {
        when (r.responseCode) {
            BillingClient.BillingResponseCode.OK -> purchases?.let { handle(it, it.isNotEmpty()) }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> refresh(true)
            BillingClient.BillingResponseCode.USER_CANCELED -> {}
            else -> Pro.message = "L’achat n’a pas abouti (${r.responseCode})."
        }
    }

    /** Restaurer les achats (nouveau téléphone, réinstallation) : Google Play les retrouve par le compte. */
    fun restore() { if (!PAID) return; Pro.busy = true; connect { refresh(true) } }

    private fun refresh(tell: Boolean) {
        val c = client ?: run { Pro.busy = false; return }
        c.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()) { r1, subs ->
            c.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { r2, inapp ->
                Pro.busy = false
                // en cas d'erreur (hors ligne…), on garde le dernier état connu plutôt que de retirer le Pro
                if (r1.responseCode != BillingClient.BillingResponseCode.OK || r2.responseCode != BillingClient.BillingResponseCode.OK) {
                    if (tell) Pro.message = "Google Play n’a pas répondu, réessayez dans un instant."
                    return@queryPurchasesAsync
                }
                handle(subs + inapp, true)
                if (tell) Pro.message = if (Pro.active) "Studio Pro est actif sur ce compte Google." else "Aucun achat Studio Pro sur ce compte Google."
            }
        }
    }

    private fun handle(list: List<Purchase>, authoritative: Boolean) {
        val ours = list.filter { p -> p.products.any { it == SUB || it == LIFETIME } && verified(p) }
        ours.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }.forEach { p ->
            client?.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
        }
        if (ours.any { it.purchaseState == Purchase.PurchaseState.PENDING }) Pro.message = "Paiement en attente : Studio Pro s’activera dès qu’il sera confirmé."
        val active = ours.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        if (active || authoritative) { Pro.active = active; prefs()?.edit()?.putBoolean(PREF, active)?.apply() }
    }

    /** Signature de l'achat contrôlée avec la clé publique de licence de l'app (si fournie à la compilation). */
    private fun verified(p: Purchase): Boolean {
        val key = BuildConfig.PLAY_LICENSE_KEY.ifBlank { return true }
        return runCatching {
            val pub = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(Base64.decode(key, Base64.DEFAULT)))
            Signature.getInstance("SHA1withRSA").run { initVerify(pub); update(p.originalJson.toByteArray()); verify(Base64.decode(p.signature, Base64.DEFAULT)) }
        }.getOrDefault(false)
    }

    /** Gérer ou résilier l'abonnement : page Google Play des abonnements. */
    fun manage(ctx: Context) {
        val uri = Uri.parse("https://play.google.com/store/account/subscriptions?sku=$SUB&package=${ctx.packageName}")
        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
