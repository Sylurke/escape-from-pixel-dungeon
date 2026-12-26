/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.shatteredpixel.shatteredpixeldungeon.raid.support.Support;
import com.watabou.utils.GameSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The shop of Google Play. Everything that can be bought is bought once and for good, and all of it gives the same,
 * so the only thing to know is whether the player has any of it.
 */
class Payments implements Support.Shop, PurchasesUpdatedListener, BillingClientStateListener {

	//remembered, so that what was paid for also works offline
	private static final String KEY = "support_owned";

	private static Payments instance;

	private Activity activity;
	private final BillingClient client;
	private final ProductDetails[] products = new ProductDetails[Support.PRODUCTS.length];
	private volatile boolean owned;
	private Runnable done;

	static void start( Activity activity ){
		if (instance == null){
			instance = new Payments( activity );
			instance.client.startConnection( instance );
		}
		instance.activity = activity;
		Support.shop = instance;
	}

	/** Prices, refunds, and payments that were made on another device or confirmed later. */
	static void refresh(){
		if (instance != null && instance.client.isReady()) instance.query();
	}

	private Payments( Activity activity ){
		owned = GameSettings.getBoolean( KEY, false );
		client = BillingClient.newBuilder( activity.getApplicationContext() )
				.setListener( this )
				.enablePendingPurchases( PendingPurchasesParams.newBuilder().enableOneTimeProducts().build() )
				.enableAutoServiceReconnection()
				.build();
	}

	@Override
	public void onBillingSetupFinished( BillingResult result ) {
		if (ok( result )) query();
	}

	@Override
	public void onBillingServiceDisconnected() {}

	private static boolean ok( BillingResult result ){
		return result.getResponseCode() == BillingClient.BillingResponseCode.OK;
	}

	private void query(){
		List<QueryProductDetailsParams.Product> wanted = new ArrayList<>();
		for (String id : Support.PRODUCTS){
			wanted.add( QueryProductDetailsParams.Product.newBuilder()
					.setProductId( id ).setProductType( BillingClient.ProductType.INAPP ).build() );
		}
		client.queryProductDetailsAsync( QueryProductDetailsParams.newBuilder().setProductList( wanted ).build(), (result, found) -> {
			if (!ok( result )) return;
			for (ProductDetails details : found.getProductDetailsList()){
				for (int i = 0; i < products.length; i++){
					if (Support.PRODUCTS[i].equals( details.getProductId() )) products[i] = details;
				}
			}
		} );

		client.queryPurchasesAsync( QueryPurchasesParams.newBuilder().setProductType( BillingClient.ProductType.INAPP ).build(), (result, purchases) -> {
			if (!ok( result )) return;
			boolean any = false;
			for (Purchase purchase : purchases) any |= accept( purchase );
			own( any );
		} );
	}

	/** Returns whether it's paid for. Google gives the money back if a purchase isn't acknowledged within 3 days. */
	private boolean accept( Purchase purchase ){
		if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) return false;
		if (!purchase.isAcknowledged()){
			client.acknowledgePurchase( AcknowledgePurchaseParams.newBuilder()
					.setPurchaseToken( purchase.getPurchaseToken() ).build(), result -> {} );
		}
		return true;
	}

	private void own( boolean now ){
		if (owned == now) return;
		owned = now;
		GameSettings.put( KEY, now );
	}

	private static ProductDetails.OneTimePurchaseOfferDetails offer( ProductDetails details ){
		if (details == null) return null;
		List<ProductDetails.OneTimePurchaseOfferDetails> offers = details.getOneTimePurchaseOfferDetailsList();
		return offers == null || offers.isEmpty() ? null : offers.get( 0 );
	}

	@Override
	public boolean real() {
		return true;
	}

	@Override
	public String price( int product ) {
		ProductDetails.OneTimePurchaseOfferDetails offer = offer( products[product] );
		return offer == null ? null : offer.getFormattedPrice();
	}

	@Override
	public boolean owned() {
		return owned;
	}

	@Override
	public void buy( int product, Runnable done ) {
		ProductDetails details = products[product];
		ProductDetails.OneTimePurchaseOfferDetails offer = offer( details );
		if (offer == null) return;
		this.done = done;
		BillingFlowParams.ProductDetailsParams.Builder chosen = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails( details );
		if (offer.getOfferToken() != null) chosen.setOfferToken( offer.getOfferToken() );
		BillingFlowParams params = BillingFlowParams.newBuilder()
				.setProductDetailsParamsList( Collections.singletonList( chosen.build() ) ).build();
		activity.runOnUiThread( () -> {
			if (!ok( client.launchBillingFlow( activity, params ) )) Support.tell( "failed" );
		} );
	}

	@Override
	public void onPurchasesUpdated( BillingResult result, List<Purchase> purchases ) {
		switch (result.getResponseCode()){
			case BillingClient.BillingResponseCode.OK:
				if (purchases == null) return;
				boolean paid = false;
				for (Purchase purchase : purchases) paid |= accept( purchase );
				if (paid){
					own( true );
					if (done != null) done.run();
					done = null;
				} else {
					Support.tell( "pending" );
				}
				break;
			case BillingClient.BillingResponseCode.USER_CANCELED:
				break;
			case BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED:
				query();
				break;
			default:
				Support.tell( "failed" );
		}
	}
}
