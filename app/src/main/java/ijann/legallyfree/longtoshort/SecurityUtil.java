package ijann.legallyfree.longtoshort;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Base64;
import android.widget.Toast;

import com.scottyab.rootbeer.RootBeer;
import com.google.android.play.core.integrity.IntegrityManager;
import com.google.android.play.core.integrity.IntegrityManagerFactory;
import com.google.android.play.core.integrity.IntegrityTokenResponse;
import com.google.android.play.core.integrity.IntegrityTokenRequest;
// import com.google.android.play.core.integrity.IntegrityTokenResponseListener;

import okhttp3.CertificatePinner;
import okhttp3.OkHttpClient;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SecurityUtil {
    private static final String[] PINNED_CERTS = {
            // Example SHA-256 pins for your API domain (replace with real values)
            "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
            "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="
    };

    /**
     * Perform a set of security checks at app start.
     */
    public static void checkSecurity(Context context) {
        // 1. Root detection
        RootBeer rootBeer = new RootBeer(context);
        if (rootBeer.isRooted()) {
            Toast.makeText(context, "Device appears to be rooted – security features may be limited.", Toast.LENGTH_LONG).show();
        }

        // 2. Signature verification (basic example – compare SHA‑256 of signing certificate)
        try {
            PackageManager pm = context.getPackageManager();
            String packageName = context.getPackageName();
            PackageInfo pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
            byte[] certBytes = pkgInfo.signingInfo.getApkContentsSigners()[0].toByteArray();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(certBytes);
            String certHash = Base64.encodeToString(digest, Base64.NO_WRAP);
            // Replace the placeholder hash with the expected value for your release key
            String expectedHash = "<YOUR_RELEASE_CERT_SHA256_BASE64>";
            if (!certHash.equals(expectedHash)) {
                Toast.makeText(context, "App signature mismatch – possible tampering detected.", Toast.LENGTH_LONG).show();
            }
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException e) {
            // ignore – verification failed silently
        }

        // 3. Play Integrity / SafetyNet attestation (asynchronous)
        IntegrityManager integrityManager = IntegrityManagerFactory.create(context);
        IntegrityTokenRequest request = IntegrityTokenRequest.builder()
                .setNonce("random_nonce")
                .build();
        Executor executor = Executors.newSingleThreadExecutor();
        integrityManager.requestIntegrityToken(request)
                .addOnSuccessListener(executor, response -> {
                    // In a real app you would send the token to your backend for verification.
                    // Here we just log success.
                    // Log.d("SecurityUtil", "Integrity token received");
                })
                .addOnFailureListener(executor, e -> {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        Toast.makeText(context, "Integrity check failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                });
    }

    /**
     * Provide an OkHttpClient with SSL pinning for your API domain.
     */
    public static OkHttpClient getPinnedOkHttpClient() {
        CertificatePinner pinner = new CertificatePinner.Builder()
                .add("api.yourdomain.com", PINNED_CERTS[0])
                .add("api.yourdomain.com", PINNED_CERTS[1])
                .build();
        return new OkHttpClient.Builder()
                .certificatePinner(pinner)
                .build();
    }
}
